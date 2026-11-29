package solvelog

import jakarta.persistence.EntityManagerFactory
import org.hibernate.SessionFactory
import org.hibernate.stat.Statistics
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.cache.CacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.web.servlet.MockMvc
import solvelog.importer.ProblemData
import solvelog.solve.ReviewRepository
import solvelog.solve.Solve
import solvelog.solve.SolveRepository
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.jacksonMapperBuilder
import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

val FIXED_NOW: Instant = Instant.parse("2027-04-05T00:00:00Z")

// 고정 시각 Clock과 레슨 비교 대상 Bean
// - @Primary: ClockConfig의 Clock Bean보다 우선 주입
// - @TestConfiguration: 컴포넌트 스캔 제외, @Import한 테스트에만 등록
@TestConfiguration
@Import(LessonExamples::class)
class TestConfig {
    @Bean
    @Primary
    fun fixedClock(): Clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC)
}

// @SpringBootTest 공통 설정
// - 같은 어노테이션 조합: 테스트 클래스 전체가 컨텍스트 1개 공유
// - 매 테스트 전 DB 행, 캐시 항목 삭제
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig::class)
abstract class ApiTestSupport {
    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var repository: SolveRepository

    @Autowired
    lateinit var reviewRepository: ReviewRepository

    @Autowired
    lateinit var cacheManager: CacheManager

    @Autowired
    lateinit var jsonMapper: JsonMapper

    @Autowired
    private lateinit var emf: EntityManagerFactory

    val statistics: Statistics get() = emf.unwrap(SessionFactory::class.java).statistics

    @BeforeEach
    fun resetState() {
        reviewRepository.deleteAllInBatch()
        repository.deleteAllInBatch()
        cacheManager.cacheNames.forEach { cacheManager.getCache(it)?.clear() }
    }

    // block 실행 중 JDBC 문 실행 수
    fun <T> queries(block: () -> T): Pair<T, Long> {
        statistics.clear()
        val result = block()
        return result to statistics.prepareStatementCount
    }
}

// MockMvc 인증 사용자 (spring-security-test)
// - scope 클레임: JwtGrantedAuthoritiesConverter가 SCOPE_ 권한으로 변환
fun user() = jwt().jwt { it.subject("learner").claim("scope", "USER") }

fun admin() = jwt().jwt { it.subject("admin").claim("scope", "USER ADMIN") }

// 측정 데이터: problems.json 필수, 권장 문제 352건 (1단계 27, 2~4단계 325)
// - minutes: 20~60분, result: 3건마다 오답 1건
fun fixtureSolves(): List<Solve> {
    val data = jacksonMapperBuilder().build().readValue(Path.of("../.vitepress/data/problems.json").toFile(), ProblemData::class.java)
    val stage = data.lectures.associate { it.id to it.stage }
    return data.problems.filter { it.group != "응용" }.mapIndexed { i, p ->
        val language = if (stage[p.lecture] == 1) "Kotlin" else "C++17"
        Solve(p.id, p.lecture, p.group, if (i % 3 == 2) "오답" else "정답", 20 + p.id % 41, null, language, FIXED_NOW)
    }
}
