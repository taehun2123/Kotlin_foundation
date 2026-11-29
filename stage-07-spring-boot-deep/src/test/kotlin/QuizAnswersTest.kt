import com.linecorp.kotlinjdsl.dsl.jpql.jpql
import com.linecorp.kotlinjdsl.render.jpql.JpqlRenderContext
import com.linecorp.kotlinjdsl.render.jpql.JpqlRenderer
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry
import jakarta.persistence.EntityManager
import jakarta.persistence.EntityManagerFactory
import jakarta.persistence.FetchType
import jakarta.persistence.ManyToOne
import jakarta.validation.constraints.Max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.hibernate.LazyInitializationException
import org.hibernate.exception.ConstraintViolationException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration
import org.springframework.boot.data.redis.health.DataRedisHealthIndicator
import org.springframework.boot.health.contributor.Status
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection
import org.springframework.boot.security.autoconfigure.SecurityProperties
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.caffeine.CaffeineCache
import org.springframework.cache.interceptor.SimpleKey
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.SimpleAsyncTaskExecutor
import org.springframework.core.task.TaskExecutor
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer
import org.springframework.data.redis.serializer.SerializationException
import org.springframework.http.MediaType
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.authorization.AuthorityAuthorizationManager
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.UnexpectedRollbackException
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource
import org.springframework.transaction.annotation.EnableTransactionManagement
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.AbstractPlatformTransactionManager
import org.springframework.transaction.support.DefaultTransactionStatus
import org.springframework.transaction.support.TransactionTemplate
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import solvelog.ApiTestSupport
import solvelog.DefaultRuleImporter
import solvelog.FIXED_NOW
import solvelog.MissingIdReader
import solvelog.SelfCallImporter
import solvelog.SelfCallStats
import solvelog.SolvelogApplication
import solvelog.SuspendTransactional
import solvelog.admin
import solvelog.fixtureSolves
import solvelog.integration.languageOrder
import solvelog.integration.memoOrder
import solvelog.integration.solve
import solvelog.cache.redisJson
import solvelog.security.scopes
import solvelog.solve.CsvLineException
import solvelog.solve.LectureStat
import solvelog.solve.Review
import solvelog.solve.ReviewCreateRequest
import solvelog.solve.Solve
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveCsvImporter
import solvelog.solve.SolveResponse
import solvelog.solve.SolveSearchCondition
import solvelog.solve.SolveService
import solvelog.solve.SolveUpdateRequest
import solvelog.solve.brokenReader
import solvelog.user
import java.io.BufferedReader
import java.io.IOException
import java.time.Duration
import java.time.Instant
import javax.crypto.spec.SecretKeySpec
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

// 레슨 문서의 퀴즈 정답과 흔한 실수 표 검증
// - 루트 패키지: 아래 예제 클래스가 solvelog 패키지 컴포넌트 스캔 대상에서 제외

// 레슨 01: @Throws 선언과 롤백 규칙
open class ThrowsDeclared {
    @Throws(IOException::class)
    @Transactional
    open fun run() = Unit
}

// 레슨 01: plugin.spring 대상 어노테이션이 클래스에 없는 final 클래스
class FinalService {
    @Transactional
    fun run() = Unit
}

class NoOpTransactionManager : AbstractPlatformTransactionManager() {
    override fun doGetTransaction() = Any()
    override fun doBegin(transaction: Any, definition: TransactionDefinition) = Unit
    override fun doCommit(status: DefaultTransactionStatus) = Unit
    override fun doRollback(status: DefaultTransactionStatus) = Unit
}

@Configuration
@EnableTransactionManagement
open class FinalServiceConfig {
    @Bean
    open fun transactionManager() = NoOpTransactionManager()

    @Bean
    open fun finalService() = FinalService()
}

// 레슨 03: 매개변수 검증 예외, errors 필드 미추가 처리기
@RestController
class SizeController {
    @GetMapping("/size")
    fun size(@RequestParam @Max(100) size: Int) = size
}

@RestControllerAdvice
class DefaultProblemAdvice : ResponseEntityExceptionHandler()

// 레슨 06: Redis 의존성이 있고 spring.cache.type 미지정
@Configuration
@EnableCaching
open class CachingOnly

// classes 지정: 루트 패키지에서는 @SpringBootConfiguration 탐색 실패, 지정 값이 같으므로 컨텍스트 공유
@SpringBootTest(classes = [SolvelogApplication::class])
class QuizAnswersTest : ApiTestSupport() {
    @Autowired
    lateinit var service: SolveService

    @Autowired
    lateinit var importer: SolveCsvImporter

    @Autowired
    @Qualifier("defaultRuleImporter")
    lateinit var defaultRule: DefaultRuleImporter

    @Autowired
    @Qualifier("selfCallImporter")
    lateinit var selfCall: SelfCallImporter

    @Autowired
    lateinit var missingIdReader: MissingIdReader

    @Autowired
    lateinit var suspendTransactional: SuspendTransactional

    @Autowired
    lateinit var selfCallStats: SelfCallStats

    @Autowired
    lateinit var transactions: TransactionTemplate

    @Autowired
    lateinit var em: EntityManager

    @Autowired
    lateinit var emf: EntityManagerFactory

    @Autowired
    lateinit var users: UserDetailsService

    @Autowired
    lateinit var security: SecurityProperties

    @Autowired
    lateinit var jwtEncoder: JwtEncoder

    @Autowired
    @Qualifier("applicationTaskExecutor")
    lateinit var taskExecutor: TaskExecutor

    private val twoLines = "1926,0x09,필수,정답,30\n2178,0x09,필수,오답,45\n"
    private val thirdInvalid = "1926,0x09,필수,정답,30\n2178,0x09,필수,오답,45\n7576,0x99,필수,정답,50\n"

    private fun create(minutes: Int = 30) = service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", minutes))

    private fun <T> rolledBack(block: (EntityManager) -> T): T = transactions.execute { status ->
        status.setRollbackOnly()
        block(em)
    }!!

    private fun seed352() {
        val solves = repository.saveAll(fixtureSolves())
        reviewRepository.saveAll(solves.map { Review(it, "정답", 15, FIXED_NOW) })
    }

    private fun mvcQueries(path: String) = queries { mockMvc.get(path) { with(user()) } }.second

    @Test
    fun `레슨 01 퀴즈`() {
        // Q1: rollbackFor 미지정, IOException 전 2건 커밋
        assertFailsWith<IOException> { defaultRule.importCsv(brokenReader(twoLines)) }
        assertEquals(2, repository.count())
        repository.deleteAllInBatch()

        // Q2: 내부 호출, 3행 오류 전 2건 커밋
        assertFailsWith<CsvLineException> { selfCall.importText(thirdInvalid) }
        assertEquals(2, repository.count())

        // Q3: @Throws 선언은 롤백 규칙에 영향 없음
        val source = AnnotationTransactionAttributeSource()
        val throwsRule = source.getTransactionAttribute(ThrowsDeclared::class.java.getMethod("run"), ThrowsDeclared::class.java)!!
        assertFalse(throwsRule.rollbackOn(IOException()))
        val importerRule = source.getTransactionAttribute(
            SolveCsvImporter::class.java.getMethod("importCsv", BufferedReader::class.java), SolveCsvImporter::class.java,
        )!!
        assertTrue(importerRule.rollbackOn(IOException()))
    }

    @Test
    fun `레슨 01 흔한 실수`() {
        assertFailsWith<IOException> { importer.importCsv(brokenReader(twoLines)) }
        assertEquals(0, repository.count())

        val id = create().id
        assertFailsWith<UnexpectedRollbackException> { missingIdReader.readAll(listOf(id, id + 1)) }

        val e = assertFailsWith<Exception> { AnnotationConfigApplicationContext(FinalServiceConfig::class.java) }
        assertContains(generateSequence<Throwable>(e) { it.cause }.joinToString { it.message.orEmpty() }, "final class")
    }

    @Test
    fun `레슨 02 퀴즈`() {
        seed352()
        // Q1, Q2: 배치 조회 크기 100, 기록 352건 지연 로딩 1+4
        val (_, lazyCount) = queries {
            transactions.execute { repository.findAll().map { it.reviews.size } }
        }
        assertEquals(5, lazyCount)

        // Q3: Hibernate 7 fetch join은 distinct 없이 루트 엔티티 중복 제거
        val first = repository.findAll().first()
        reviewRepository.save(Review(first, "오답", 20, FIXED_NOW))
        val fetched = transactions.execute { repository.findAllWithReviews().map { it.id to it.reviews.size } }
        assertEquals(352, fetched.size)
        assertEquals(2, fetched.first { it.first == first.id }.second)
    }

    @Test
    fun `레슨 02 흔한 실수`() {
        val id = create().id
        // 트랜잭션 밖 지연 로딩 (open-in-view=false)
        val detached = repository.findById(id).get()
        assertFailsWith<LazyInitializationException> { detached.reviews.size }

        // JPQL 일괄 삭제는 cascade REMOVE 미적용, 외래 키 위반
        service.addReview(id, ReviewCreateRequest("정답", 10))
        val e = assertFailsWith<ConstraintViolationException> {
            transactions.execute { em.createQuery("delete from Solve s where s.id = :id").setParameter("id", id).executeUpdate() }
        }
        assertContains(e.message!!, "Referential integrity constraint violation")
        service.delete(id)
        assertEquals(0, reviewRepository.count())

        // @ManyToOne 기본값 EAGER, Review.solve는 LAZY 지정
        assertEquals(FetchType.EAGER, ManyToOne::class.java.getMethod("fetch").defaultValue)
        assertEquals(FetchType.LAZY, Review::class.java.getDeclaredField("solve").getAnnotation(ManyToOne::class.java).fetch)
    }

    @Test
    fun `레슨 03 퀴즈`() {
        // Q1: 조건이 모두 null이면 JPQL WHERE 1 = 1
        val query = jpql {
            select(entity(Solve::class)).from(entity(Solve::class)).whereAnd(null, null)
        }
        val rendered = JpqlRenderer().render(query, JpqlRenderContext()).query
        assertEquals("SELECT Solve FROM Solve AS Solve WHERE 1 = 1", rendered)

        // Q2: page=1, size=10은 11~20번째
        val ids = (1..25).map { create().id }
        assertEquals(ids.subList(10, 20), service.search(SolveSearchCondition(), 1, 10).content.map { it.id })

        // Q3: 첫 페이지 결과가 size보다 적으면 개수 쿼리 생략 (내용 1, 복습 배치 1)
        assertEquals(2, mvcQueries("/solves/search?size=30"))
    }

    @Test
    fun `레슨 03 흔한 실수`() {
        mockMvc.get("/solves/search?size=101") { with(user()) }.andExpect {
            status { isBadRequest() }
            jsonPath("$.errors.size") { value("100 이하여야 합니다") }
        }
        // 기본 처리기: HandlerMethodValidationException 응답에 필드별 errors 없음
        MockMvcBuilders.standaloneSetup(SizeController()).setControllerAdvice(DefaultProblemAdvice()).build()
            .get("/size?size=101").andExpect {
                status { isBadRequest() }
                jsonPath("$.detail") { value("Validation failure") }
                jsonPath("$.errors") { doesNotExist() }
            }

        // ?.let 없이 null 전달: 조건 제외 대신 IS NULL 조건, 결과 0건
        create()
        val lecture: String? = null
        val withoutLet = jpql { select(entity(Solve::class)).from(entity(Solve::class)).whereAnd(path(Solve::lecture).eq(lecture)) }
        assertContains(JpqlRenderer().render(withoutLet, JpqlRenderContext()).query, "WHERE (Solve.lecture IS NULL)")
        assertEquals(0, repository.findAll { select(entity(Solve::class)).from(entity(Solve::class)).whereAnd(path(Solve::lecture).eq(lecture)) }.size)
        assertEquals(1, repository.findAll { select(entity(Solve::class)).from(entity(Solve::class)).whereAnd(lecture?.let { path(Solve::lecture).eq(it) }) }.size)
    }

    @Test
    fun `레슨 04 퀴즈`() {
        // Q1: 만료 30초 후 토큰은 허용 오차 60초 안이므로 200, 120초 후는 401
        val expiredToken = { seconds: Long ->
            val now = Instant.now()
            val claims = JwtClaimsSet.builder().issuer("solvelog").subject("learner").issuedAt(now.minusSeconds(3600))
                .expiresAt(now.minusSeconds(seconds)).claim("scope", "USER").build()
            jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).tokenValue
        }
        mockMvc.get("/solves") { header("Authorization", "Bearer ${expiredToken(30)}") }.andExpect { status { isOk() } }
        mockMvc.get("/solves") { header("Authorization", "Bearer ${expiredToken(120)}") }.andExpect { status { isUnauthorized() } }

        // Q2: Spring Security 7 Basic 인증 권한 2개
        val auth = DaoAuthenticationProvider(users)
            .authenticate(UsernamePasswordAuthenticationToken.unauthenticated(security.user.name, security.user.password))
        assertEquals(setOf("ROLE_USER", "FACTOR_PASSWORD"), auth.authorities.map { it.authority }.toSet())
        assertEquals("USER", scopes(auth))

        // Q3: USER scope DELETE 403
        val id = create().id
        mockMvc.delete("/solves/$id") { with(user()) }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `레슨 04 흔한 실수`() {
        // JWT 권한은 SCOPE_ 접두사, hasRole("ADMIN")은 ROLE_ADMIN 검사
        val jwtAuth = JwtAuthenticationToken(
            Jwt.withTokenValue("t").header("alg", "HS256").claim("scope", "ADMIN").build(),
            listOf(SimpleGrantedAuthority("SCOPE_ADMIN")),
        )
        assertFalse(AuthorityAuthorizationManager.hasRole<Any>("ADMIN").authorize({ jwtAuth }, Any()).isGranted)
        assertTrue(AuthorityAuthorizationManager.hasAuthority<Any>("SCOPE_ADMIN").authorize({ jwtAuth }, Any()).isGranted)

        // HS256 키 128비트는 서명 실패
        val shortKey = SecretKeySpec(ByteArray(16) { 1 }, "HmacSHA256")
        val claims = JwtClaimsSet.builder().subject("learner").expiresAt(Instant.now().plusSeconds(60)).build()
        val e = assertFailsWith<IllegalArgumentException> {
            NimbusJwtEncoder.withSecretKey(shortKey).build()
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        }
        assertContains(e.message!!, "The secret length must be at least 256 bits")

        // ROLE_ 필터 없이 권한 전체를 scope로 변환한 결과
        val auth = DaoAuthenticationProvider(users)
            .authenticate(UsernamePasswordAuthenticationToken.unauthenticated(security.user.name, security.user.password))
        assertEquals(setOf("USER", "FACTOR_PASSWORD"), auth.authorities.map { it.authority!!.removePrefix("ROLE_") }.toSet())
    }

    @Test
    fun `레슨 05 퀴즈`() {
        // Q1: suspend Controller의 첫 응답 본문은 빈 문자열 (asyncDispatch 전)
        create()
        val started = mockMvc.get("/solves/recent") { with(user()) }.andExpect { request { asyncStarted() } }.andReturn()
        assertEquals("", started.response.contentAsString)

        // Q2: JPA 트랜잭션 관리자, suspend 함수 본문의 트랜잭션 활성 여부
        assertFalse(runBlocking { suspendTransactional.transactionActive() })

        // Q3: spring.threads.virtual.enabled=true, JDK 21 미만은 일반 스레드 풀
        if (Runtime.version().feature() >= 21) {
            assertIs<SimpleAsyncTaskExecutor>(taskExecutor)
        } else {
            assertIs<ThreadPoolTaskExecutor>(taskExecutor)
        }
    }

    @Test
    fun `레슨 05 흔한 실수`() = runBlocking {
        // 스레드 이름 대신 Thread 객체 비교 (디버그 모드 이름에 코루틴 번호 추가)
        // async 안의 Thread.sleep: runBlocking 스레드 1개에서 순서대로 실행
        val sleepThreads = (1..4).map { async { Thread.sleep(20); Thread.currentThread() } }.awaitAll()
        assertEquals(1, sleepThreads.toSet().size)
        // Dispatchers.IO 지정: 스레드 여러 개에서 동시 실행
        val ioThreads = (1..4).map { async(Dispatchers.IO) { Thread.sleep(20); Thread.currentThread() } }.awaitAll()
        assertTrue(ioThreads.toSet().size > 1)
        // delay: 스레드 1개에서 동시 대기
        val delayThreads = (1..4).map { async { delay(20); Thread.currentThread() } }.awaitAll()
        assertEquals(1, delayThreads.toSet().size)

        assertFailsWith<IllegalStateException> { suspendTransactional.saveTwoThenFail() }
        assertEquals(2, repository.count())
    }

    @Test
    fun `레슨 06 퀴즈`() {
        // Q1: 매개변수 없는 함수의 캐시 키
        assertEquals("lectureStats::${SimpleKey.EMPTY}", "lectureStats::SimpleKey []")

        // Q2: update 후 통계 캐시 유지
        val id = create().id
        service.lectureStats()
        service.update(id, SolveUpdateRequest(result = "오답"))
        assertEquals(0, queries { service.lectureStats() }.second)

        // Q3: Caffeine TTL 10분
        val cache = cacheManager.getCache("lectureStats") as CaffeineCache
        assertEquals(Duration.ofMinutes(10), cache.nativeCache.policy().expireAfterWrite().get().expiresAfter)
    }

    @Test
    fun `레슨 06 흔한 실수`() {
        create()
        assertEquals(1, queries { selfCallStats.statsInternal() }.second)
        assertEquals(1, queries { selfCallStats.statsInternal() }.second)

        // Service를 거치지 않은 삭제: 캐시 값 유지
        service.lectureStats()
        repository.deleteAllInBatch()
        assertEquals(1, service.lectureStats().single().count)

        // spring.cache.type 미지정, Redis 자동 구성 존재: RedisCacheManager 선택
        ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(DataRedisAutoConfiguration::class.java, CacheAutoConfiguration::class.java))
            .withUserConfiguration(CachingOnly::class.java)
            .run { ctx -> assertIs<RedisCacheManager>(ctx.getBean(CacheManager::class.java)) }

        // Redis 기본 JDK 직렬화: Serializable 미구현 data class 저장 실패
        assertFailsWith<SerializationException> { JdkSerializationRedisSerializer().serialize(listOf(LectureStat("0x09", 1, 30.0))) }
        // reviews 필드 추가 전 형식의 캐시 값: 역직렬화 실패
        val old = """{"id":1,"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":null,"language":"C++17","createdAt":"2027-04-05T00:00:00Z"}"""
        assertFailsWith<SerializationException> {
            redisJson(jsonMapper, jsonMapper.constructType(SolveResponse::class.java)).deserialize(old.encodeToByteArray())
        }
    }

    @Test
    fun `레슨 07 퀴즈`() {
        // Q1: H2 오름차순 정렬의 null 위치 (PostgreSQL은 마지막, PostgresIntegrationTest)
        assertEquals(listOf(null, "a", "b"), rolledBack(::memoOrder))
        // Q2: H2 대소문자 정렬 (PostgreSQL en_US.utf8은 java, Java, kotlin, Kotlin)
        assertEquals(listOf("Java", "Kotlin", "java", "kotlin"), rolledBack(::languageOrder))
        // Q3: 길이 초과 예외 종류
        assertFailsWith<DataIntegrityViolationException> { repository.saveAndFlush(solve(language = "a".repeat(256))) }
    }

    @Test
    fun `레슨 07 흔한 실수`() {
        // ddl-auto 기본값: 메모리 H2만 내장 DB 판정 (create-drop), 파일 H2와 PostgreSQL은 none
        assertEquals("create-drop", emf.properties["hibernate.hbm2ddl.auto"])
        assertTrue(EmbeddedDatabaseConnection.isEmbedded("org.h2.Driver", "jdbc:h2:mem:solvelog"))
        assertFalse(EmbeddedDatabaseConnection.isEmbedded("org.h2.Driver", "jdbc:h2:file:./solvelog"))
        assertFalse(EmbeddedDatabaseConnection.isEmbedded("org.postgresql.Driver", "jdbc:postgresql://localhost:5432/solvelog"))

        // 오류 메시지 문자열은 DB마다 다름, 예외 종류로 판정
        val e = assertFailsWith<DataIntegrityViolationException> { repository.saveAndFlush(solve(language = "a".repeat(256))) }
        assertContains(e.mostSpecificCause.message!!, "Value too long for column")
    }

    @Test
    fun `레슨 08 퀴즈`() {
        mockMvc.get("/actuator/health").andExpect { status { isOk() }; jsonPath("$.components") { doesNotExist() } }

        mockMvc.post("/solves") {
            with(user())
            contentType = MediaType.APPLICATION_JSON
            content = """{"problemId":1926,"lecture":"0x0C","category":"필수","result":"정답","minutes":30}"""
        }
        val body = mockMvc.get("/actuator/prometheus") { with(admin()) }.andReturn().response.contentAsString
        assertContains(body, "solvelog_solves_registered_total{lecture=\"0x0C\"}")

        mockMvc.get("/actuator/env") { with(admin()) }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `레슨 08 흔한 실수`() {
        // 카운터 이름 끝의 created: Prometheus 형식에서 _created 제거
        val prometheus = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)
        prometheus.counter("demo.jobs.created").increment()
        val scrape = prometheus.scrape()
        assertContains(scrape, "demo_jobs_total 1.0")
        assertFalse(scrape.contains("demo_jobs_created_total"))

        // 태그 값에 id 사용: id 수만큼 시계열 생성
        val registry = SimpleMeterRegistry()
        (1..100).forEach { registry.counter("demo.views", "id", "$it").increment() }
        assertEquals(100, registry.meters.size)

        // Redis 미실행 상태의 Redis 상태 확인 결과
        val factory = LettuceConnectionFactory("localhost", 1).apply { afterPropertiesSet(); start() }
        try {
            assertEquals(Status.DOWN, DataRedisHealthIndicator(factory).health().status)
        } finally {
            factory.destroy()
        }
    }
}
