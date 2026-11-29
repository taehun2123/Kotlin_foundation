package solvelog.integration

import jakarta.persistence.EntityManager
import jakarta.persistence.EntityManagerFactory
import org.hibernate.SessionFactory
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.junit.jupiter.Testcontainers
import solvelog.FIXED_NOW
import solvelog.TestConfig
import solvelog.fixtureSolves
import solvelog.solve.Review
import solvelog.solve.ReviewRepository
import solvelog.solve.SolveRepository
import solvelog.user
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// 레슨 07: PostgreSQL 컨테이너 통합 테스트 (H2DatabaseTest와 같은 시나리오)
// - disabledWithoutDocker: Docker가 없으면 클래스 전체 건너뜀
// - ddl-auto=create-drop: 내장 DB가 아니면 Spring Boot 기본값 none, 테이블 미생성
@SpringBootTest(properties = ["spring.jpa.hibernate.ddl-auto=create-drop"])
@AutoConfigureMockMvc
@Import(TestConfig::class, PostgresContainerConfig::class)
@Testcontainers(disabledWithoutDocker = true)
class PostgresIntegrationTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val repository: SolveRepository,
    @Autowired private val reviewRepository: ReviewRepository,
    @Autowired private val transactions: TransactionTemplate,
    @Autowired private val emf: EntityManagerFactory,
    @Autowired private val em: EntityManager,
) {
    @BeforeEach
    fun clean() {
        reviewRepository.deleteAllInBatch()
        repository.deleteAllInBatch()
    }

    // 트랜잭션 안에서 실행 후 롤백
    private fun <T> rolledBack(block: (EntityManager) -> T): T = transactions.execute { status ->
        status.setRollbackOnly()
        block(em)
    }!!

    @Test
    fun `오름차순 정렬에서 null이 마지막`() {
        assertEquals(listOf("a", "b", null), rolledBack(::memoOrder))
    }

    @Test
    fun `en_US utf8 정렬 규칙은 소문자가 같은 글자의 대문자보다 앞`() {
        assertEquals(listOf("java", "Java", "kotlin", "Kotlin"), rolledBack(::languageOrder))
    }

    @Test
    fun `round(avg(minutes), 1)은 H2와 같은 23_3`() {
        assertEquals(23.3, rolledBack(::roundedAverage))
    }

    @Test
    fun `varchar(255) 초과는 같은 예외 종류, PostgreSQL 오류 메시지`() {
        val e = assertFailsWith<DataIntegrityViolationException> { repository.saveAndFlush(solve(language = "a".repeat(256))) }
        assertContains(e.mostSpecificCause.message!!, "value too long for type character varying(255)")
    }

    @Test
    fun `API 등록, 통계, 요청 1건당 쿼리 수는 H2와 같음`() {
        mockMvc.post("/solves") {
            with(user())
            contentType = MediaType.APPLICATION_JSON
            content = """{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30}"""
        }.andExpect { status { isCreated() } }
        mockMvc.get("/stats/lectures").andExpect { jsonPath("$[0].avgMinutes") { value(30.0) } }

        repository.deleteAllInBatch()
        val solves = repository.saveAll(fixtureSolves())
        reviewRepository.saveAll(solves.map { Review(it, "정답", 15, FIXED_NOW) })
        val statistics = emf.unwrap(SessionFactory::class.java).statistics
        val count = { path: String ->
            statistics.clear()
            mockMvc.get(path) { with(user()) }.andExpect { status { isOk() } }
            statistics.prepareStatementCount
        }
        assertEquals(1, count("/solves"))
        assertEquals(3, count("/solves/search?category=필수"))
    }
}
