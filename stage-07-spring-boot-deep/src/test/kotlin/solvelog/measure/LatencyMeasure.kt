package solvelog.measure

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import solvelog.solve.ProblemCatalog
import solvelog.solve.RecentSolveService
import solvelog.solve.SolveService

// 레슨 06 변경 전: 캐시 비활성화 (spring.cache.type=none, NoOpCacheManager)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["spring.cache.type=none"])
class NoCacheLatencyMeasure : MeasureSupport() {
    @Autowired
    lateinit var service: SolveService

    @Test
    fun `통계 응답 시간`() {
        seed352()
        report("no-cache /stats/lectures", sequential("/stats/lectures", auth = false))
        report("no-cache service.lectureStats", serviceCalls { service.lectureStats() })
    }
}

// Service 함수 직접 호출 10000회 (예열 10000회)
fun serviceCalls(call: () -> Unit): List<Double> {
    repeat(10_000) { call() }
    return (1..10_000).map { timed(call) }.sorted()
}

// 레슨 02, 05, 06 변경 후: Caffeine 캐시, fetch join, async
class CachedLatencyMeasure : MeasureSupport() {
    @Autowired
    lateinit var service: SolveService

    @Autowired
    lateinit var catalog: ProblemCatalog

    @Autowired
    lateinit var recentService: RecentSolveService

    @Test
    fun `통계, 목록, 검색 응답 시간`() {
        seed352()
        report("caffeine /stats/lectures", sequential("/stats/lectures", auth = false))
        report("caffeine service.lectureStats", serviceCalls { service.lectureStats() })
        report("fetch-join /solves", sequential("/solves"))
        report("search page /solves/search?category=필수", sequential("/solves/search?category=%ED%95%84%EC%88%98"))
    }

    @Test
    fun `최근 기록 5건 제목 조회 - 순차 호출과 async`() {
        seed352()
        val solves = service.recent(5)
        val sequentialMs = (1..20).map { timed { runBlocking { solves.map { catalog.title(it.problemId) } } } }.sorted()
        val asyncMs = (1..20).map { timed { runBlocking { recentService.recent(5) } } }.sorted()
        report("recent sequential", sequentialMs)
        report("recent async", asyncMs)
        report("http /solves/recent?limit=5", sequential("/solves/recent?limit=5", warmup = 5, n = 50))
    }
}
