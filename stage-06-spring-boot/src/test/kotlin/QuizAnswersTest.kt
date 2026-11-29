import io.mockk.MockKException
import io.mockk.clearMocks
import io.mockk.mockk
import io.mockk.verify
import jakarta.validation.Valid
import jakarta.validation.Validation
import jakarta.validation.constraints.Min
import org.hibernate.Hibernate
import org.hibernate.exception.DataException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestMethodOrder
import org.junit.jupiter.api.io.TempDir
import org.mockito.Mockito
import org.springframework.beans.factory.NoSuchBeanDefinitionException
import org.springframework.beans.factory.NoUniqueBeanDefinitionException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.parsing.BeanDefinitionParsingException
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import solvelog.ClockConfig
import solvelog.FixedClockConfig
import solvelog.SolvelogApplication
import solvelog.importer.AcceptedImporter
import solvelog.importer.ImportProperties
import solvelog.importer.ImportResult
import solvelog.importer.ImportRunner
import solvelog.importer.parseAccepted
import solvelog.solve.MockSolveServiceConfig
import solvelog.solve.Solve
import solvelog.solve.SolveController
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveRepository
import solvelog.solve.SolveResponse
import solvelog.solve.SolveService
import solvelog.solve.StatsController
import solvelog.solve.SolveData
import tools.jackson.databind.exc.ValueInstantiationException
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.jacksonMapperBuilder
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

// 레슨 문서의 퀴즈 정답과 흔한 실수 표 검증
// - 루트 패키지: 아래 예제 클래스가 solvelog 패키지 컴포넌트 스캔 대상에서 제외

private const val VALID_BODY = """{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30}"""

private val now: Instant = Instant.parse("2027-03-22T00:00:00Z")

private fun entity(minutes: Int = 30, language: String = "C++17") =
    Solve(1926, "0x09", "필수", "정답", minutes, null, language, now)

@Configuration
object ObjectConfig {
    @Bean
    fun text() = "x"
}

class FieldInjected {
    @Autowired
    lateinit var service: SolveService
}

class NeedsClock(val clock: Clock)

class NeedsProperties(val properties: ImportProperties)

@Configuration
@EnableConfigurationProperties(ImportProperties::class)
class PropertiesConfig

data class ParamTarget(@param:Min(1000) val problemId: Int)

data class DefaultTarget(@Min(1000) val problemId: Int)

@RestController
class PitfallController {
    @GetMapping("/required")
    fun required(@RequestParam lecture: String) = lecture

    @GetMapping("/optional")
    fun optional(@RequestParam lecture: String?) = lecture ?: "all"

    @PostMapping("/no-valid")
    fun noValid(@RequestBody request: SolveCreateRequest) = request.problemId

    @PostMapping("/no-status")
    fun noStatus(@Valid @RequestBody request: SolveCreateRequest) = request.problemId

    @GetMapping("/nullable/{id}")
    fun nullable(@PathVariable id: Long): SolveResponse? = null

    @GetMapping("/typed/{id}")
    fun typed(@PathVariable id: Long) = id
}

@RestControllerAdvice
class CatchAllAdvice {
    @ExceptionHandler(Exception::class)
    fun handle(e: Exception): ResponseEntity<String> = ResponseEntity.internalServerError().body("error")
}

@RestControllerAdvice
class DuplicateHandlerAdvice : ResponseEntityExceptionHandler() {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handle(e: MethodArgumentNotValidException): ProblemDetail = ProblemDetail.forStatus(400)
}

private val pitfallMvc: MockMvc = MockMvcBuilders.standaloneSetup(PitfallController()).build()

@SpringBootTest(classes = [SolvelogApplication::class])
@AutoConfigureMockMvc
@Import(FixedClockConfig::class)
class QuizAnswersTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val context: ApplicationContext,
    @Autowired private val repository: SolveRepository,
    @Autowired private val service: SolveService,
    @Autowired private val jsonMapper: JsonMapper,
) {
    @BeforeEach
    fun clean() = repository.deleteAll()

    private fun post(body: String) = mockMvc.post("/solves") { contentType = MediaType.APPLICATION_JSON; content = body }

    @Test
    fun `레슨 01 퀴즈`() {
        assertFalse(Modifier.isFinal(SolveService::class.java.modifiers))
        assertTrue(Modifier.isFinal(SolveResponse::class.java.modifiers))

        val body = VALID_BODY
        assertFailsWith<ValueInstantiationException> { JsonMapper.builder().build().readValue(body, SolveCreateRequest::class.java) }
        assertEquals("C++17", jsonMapper.readValue(body, SolveCreateRequest::class.java).language)

        val e = assertFailsWith<BeanDefinitionParsingException> { AnnotationConfigApplicationContext(ObjectConfig::class.java) }
        assertContains(e.message!!, "@Configuration class 'ObjectConfig' may not be final")
    }

    @Test
    fun `레슨 01 흔한 실수`() {
        // plugin.jpa만으로 엔티티 open 처리 (allOpen 블록 없음)
        assertFalse(Modifier.isFinal(Solve::class.java.modifiers))
    }

    @Test
    fun `레슨 02 퀴즈`() {
        assertSame(context.getBean(SolveService::class.java), context.getBean(SolveService::class.java))
        assertTrue(context.getBeansOfType(ImportRunner::class.java).isEmpty())
        assertTrue(context.getBean(ClockConfig::class.java).javaClass.name.startsWith("solvelog.ClockConfig\$\$SpringCGLIB\$\$"))
    }

    @Test
    fun `레슨 02 흔한 실수`() {
        assertFailsWith<UninitializedPropertyAccessException> { FieldInjected().service }

        ApplicationContextRunner().withBean(NeedsProperties::class.java).run { ctx ->
            assertIs<NoSuchBeanDefinitionException>(rootCause(ctx.startupFailure))
        }
        ApplicationContextRunner()
            .withUserConfiguration(PropertiesConfig::class.java)
            .withPropertyValues(
                "solvelog.import.accepted-file=a.txt",
                "solvelog.import.problems-file=b.json",
                "solvelog.import.default-minutes=30",
            )
            .withBean(NeedsProperties::class.java)
            .run { ctx -> assertEquals(30, ctx.getBean(NeedsProperties::class.java).properties.defaultMinutes) }

        ApplicationContextRunner()
            .withBean("systemClock", Clock::class.java, { Clock.systemUTC() })
            .withBean("otherClock", Clock::class.java, { Clock.systemDefaultZone() })
            .withBean(NeedsClock::class.java)
            .run { ctx -> assertIs<NoUniqueBeanDefinitionException>(rootCause(ctx.startupFailure)) }

        assertFailsWith<NoSuchBeanDefinitionException> { context.getBean(ImportRunner::class.java) }
    }

    @Test
    fun `레슨 03 퀴즈`() {
        post(VALID_BODY).andExpect {
            status { isCreated() }
            jsonPath("$.memo") { value(null) }
            jsonPath("$.language") { value("C++17") }
        }

        pitfallMvc.get("/required").andExpect { status { isBadRequest() } }
        pitfallMvc.get("/optional").andExpect { status { isOk() }; content { string("all") } }

        val validator = Validation.buildDefaultValidatorFactory().validator
        assertEquals(1, validator.validate(DefaultTarget(999)).size)
        assertTrue(DefaultTarget::class.java.getDeclaredField("problemId").isAnnotationPresent(Min::class.java))
    }

    @Test
    fun `레슨 03 흔한 실수`() {
        val invalid = """{"problemId":1,"lecture":"0x99","category":"기본","result":"맞음","minutes":0,"language":"C++17"}"""
        pitfallMvc.post("/no-valid") { contentType = MediaType.APPLICATION_JSON; content = invalid }
            .andExpect { status { isOk() }; content { string("1") } }
        pitfallMvc.post("/no-status") { contentType = MediaType.APPLICATION_JSON; content = VALID_BODY }
            .andExpect { status { isOk() } }

        val validator = Validation.buildDefaultValidatorFactory().validator
        assertEquals(0, validator.validate(ParamTarget(999)).size)
        // @Pattern 전체 일치: 뒤 공백 불일치
        assertEquals(1, validator.validate(SolveCreateRequest(1926, "0x09 ", "필수", "정답", 30)).size)
    }

    @Test
    fun `레슨 04 퀴즈`() {
        mockMvc.get("/solves/99").andExpect {
            status { isNotFound() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
            jsonPath("$.title") { value("풀이 기록 없음") }
        }
        mockMvc.get("/solves/abc").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Failed to convert 'id' with value: 'abc'") }
        }
        mockMvc.post("/solves") { contentType = MediaType.TEXT_PLAIN; content = "1926" }.andExpect {
            status { isUnsupportedMediaType() }
            jsonPath("$.title") { value("Unsupported Media Type") }
        }
    }

    @Test
    fun `레슨 04 흔한 실수`() {
        val catchAll = MockMvcBuilders.standaloneSetup(PitfallController()).setControllerAdvice(CatchAllAdvice()).build()
        catchAll.get("/typed/abc").andExpect { status { isInternalServerError() } }

        pitfallMvc.get("/nullable/1").andExpect { status { isOk() }; content { string("") } }

        val e = assertFailsWith<IllegalStateException> {
            MockMvcBuilders.standaloneSetup(PitfallController()).setControllerAdvice(DuplicateHandlerAdvice()).build()
        }
        assertContains(e.message!!, "Ambiguous @ExceptionHandler method mapped")
    }

    @Test
    fun `레슨 05 퀴즈`() {
        assertFalse(entity() == entity())
        assertTrue(SolveData(1926, "정답") == SolveData(1926, "정답"))

        listOf(10, 20, 40).forEach { service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", it)) }
        mockMvc.get("/stats/lectures").andExpect {
            jsonPath("$[0].count") { value(3) }
            jsonPath("$[0].avgMinutes") { value(23.3) }
        }
    }

    @Test
    fun `레슨 05 흔한 실수`() {
        val data = SolveData(1926, "정답")
        val set = hashSetOf(data)
        data.id = 1
        assertFalse(data in set)

        val id = repository.save(entity()).id!!
        // Service 트랜잭션 밖: findById 트랜잭션 종료 후 준영속 상태
        repository.findByIdOrNull(id)!!.result = "오답"
        assertEquals("정답", repository.findByIdOrNull(id)!!.result)

        assertFailsWith<NoSuchElementException> { repository.findById(id + 1).get() }
        assertFailsWith<DataIntegrityViolationException> { repository.save(entity(language = "a".repeat(256))) }
    }

    @Test
    fun `레슨 06 퀴즈`() {
        val strict = mockk<SolveRepository>()
        assertFailsWith<MockKException> { strict.count() }
        assertEquals(0L, mockk<SolveRepository>(relaxed = true).count())
    }

    @Test
    fun `레슨 06 흔한 실수`() {
        val mockitoService = Mockito.mock(SolveService::class.java)
        val npe = assertFailsWith<NullPointerException> { mockitoService.get(Mockito.any()) }
        assertEquals("any(...) must not be null", npe.message)

        val shared = mockk<SolveRepository>(relaxed = true)
        shared.count()
        verify(exactly = 1) { shared.count() }
        shared.count()
        assertFailsWith<AssertionError> { verify(exactly = 1) { shared.count() } }
        clearMocks(shared)
        shared.count()
        verify(exactly = 1) { shared.count() }
    }

    @Test
    fun `레슨 07 퀴즈`(@TempDir dir: Path) {
        val accepted = Files.writeString(dir.resolve("accepted.txt"), "10814\n")
        val importer = AcceptedImporter(ImportProperties(accepted.toString(), "../.vitepress/data/problems.json", 40), service, jsonMapper)
        assertEquals(ImportResult(created = 2, skipped = 0, unknown = emptyList()), importer.importAccepted())
        assertEquals(ImportResult(created = 0, skipped = 2, unknown = emptyList()), importer.importAccepted())

        val id = service.create(SolveCreateRequest(2178, "0x09", "필수", "오답", 45, memo = "방문 표시 위치")).id
        val patch = { body: String ->
            mockMvc.patch("/solves/$id") { contentType = MediaType.APPLICATION_JSON; content = body }
        }
        patch("""{"memo":null}""").andExpect { jsonPath("$.memo") { value("방문 표시 위치") } }
        patch("""{"memo":""}""").andExpect { jsonPath("$.memo") { value("") } }
    }

    @Test
    fun `레슨 07 흔한 실수`() {
        val missing = ImportProperties("accepted.txt", "../.vitepress/data/problems.json", 40)
        assertFailsWith<NoSuchFileException> { AcceptedImporter(missing, service, jsonMapper).importAccepted() }

        mockMvc.get("/stats/lectures").andExpect { content { json("[]") } }

        assertEquals(emptyList(), parseAccepted(listOf("1000 // A+B")))
        assertEquals(listOf(1000), parseAccepted(listOf("1000 # A+B")))
    }

    private fun rootCause(e: Throwable?): Throwable {
        var cause = e!!
        while (cause.cause != null) cause = cause.cause!!
        return cause
    }
}

// 레슨 06: @WebMvcTest 슬라이스의 Bean 범위
@WebMvcTest(SolveController::class, StatsController::class)
@ContextConfiguration(classes = [SolvelogApplication::class])
@Import(MockSolveServiceConfig::class)
class QuizAnswersWebMvcTest(@Autowired private val context: ApplicationContext) {
    @Test
    fun `레슨 06 퀴즈 WebMvcTest`() {
        assertTrue(context.getBeanNamesForType(SolveController::class.java).isNotEmpty())
        assertTrue(context.getBeanNamesForType(SolveRepository::class.java).isEmpty())
    }
}

// 레슨 05, 06: @DataJpaTest 롤백, 프록시, flush 시점
@DataJpaTest
@ContextConfiguration(classes = [SolvelogApplication::class])
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class QuizAnswersJpaTest(
    @Autowired private val repository: SolveRepository,
    @Autowired private val em: TestEntityManager,
) {
    @Test
    @Order(1)
    fun `레슨 06 퀴즈 롤백 1 저장`() {
        repository.save(entity())
        assertEquals(1, repository.count())
    }

    @Test
    @Order(2)
    fun `레슨 06 퀴즈 롤백 2 다음 테스트에서 조회`() {
        assertEquals(0, repository.count())
    }

    @Test
    fun `레슨 05 퀴즈 프록시`() {
        val id = em.persistAndGetId(entity(), Long::class.javaObjectType)
        em.clear()
        val ref = em.entityManager.getReference(Solve::class.java, id)
        assertEquals("Solve\$HibernateProxy", ref.javaClass.simpleName)
        assertFalse(Hibernate.isInitialized(ref))
    }

    @Test
    fun `레슨 03 흔한 실수 엔티티 직접 직렬화`() {
        val id = em.persistAndGetId(entity(), Long::class.javaObjectType)
        em.clear()
        val json = jacksonMapperBuilder().build().writeValueAsString(em.entityManager.getReference(Solve::class.java, id))
        assertContains(json, "\"hibernateLazyInitializer\":{}")
    }

    @Test
    fun `레슨 06 흔한 실수 flush 없는 검증`() {
        val solve = em.persistFlushFind(entity())
        solve.memo = "a".repeat(1001)
        // 1차 캐시 객체 반환, UPDATE 미실행
        assertEquals(1001, em.find(Solve::class.java, solve.id!!)!!.memo!!.length)
        val e = assertFailsWith<DataException> { em.flush() }
        assertContains(e.message!!, "Value too long for column \"MEMO CHARACTER VARYING(1000)\"")
    }
}
