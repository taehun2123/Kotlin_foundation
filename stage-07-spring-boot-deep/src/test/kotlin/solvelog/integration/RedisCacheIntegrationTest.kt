package solvelog.integration

import jakarta.persistence.EntityManagerFactory
import org.hibernate.SessionFactory
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.cache.CacheManager
import org.springframework.cache.interceptor.SimpleKey
import org.springframework.context.annotation.Import
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.junit.jupiter.Testcontainers
import solvelog.TestConfig
import solvelog.solve.LectureStat
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveRepository
import solvelog.solve.SolveService
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

// 레슨 06, 07: redis 프로파일 캐시 (Redis 컨테이너)
@SpringBootTest
@ActiveProfiles("redis")
@Import(TestConfig::class, RedisContainerConfig::class)
@Testcontainers(disabledWithoutDocker = true)
class RedisCacheIntegrationTest(
    @Autowired private val service: SolveService,
    @Autowired private val repository: SolveRepository,
    @Autowired private val redis: StringRedisTemplate,
    @Autowired private val cacheManager: CacheManager,
    @Autowired private val emf: EntityManagerFactory,
) {
    private val statsKey = "lectureStats::${SimpleKey.EMPTY}"

    @BeforeEach
    fun clean() {
        repository.deleteAllInBatch()
        redis.connectionFactory!!.connection.use { it.serverCommands().flushAll() }
    }

    private fun queries(block: () -> Unit): Long {
        val statistics = emf.unwrap(SessionFactory::class.java).statistics
        statistics.clear()
        block()
        return statistics.prepareStatementCount
    }

    @Test
    fun `통계 캐시는 Redis 키 lectureStats__SimpleKey 공백 대괄호, TTL 10분 이하`() {
        assertIs<RedisCacheManager>(cacheManager)
        service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", 30))

        assertEquals(1, queries { service.lectureStats() })
        assertEquals(0, queries { assertEquals(listOf(LectureStat("0x09", 1, 30.0)), service.lectureStats()) })

        assertEquals("lectureStats::SimpleKey []", statsKey)
        assertEquals("""[{"lecture":"0x09","count":1,"avgMinutes":30.0}]""", redis.opsForValue().get(statsKey))
        val ttl = redis.getExpire(statsKey)
        assertTrue(ttl in 1..600, "TTL $ttl")
    }

    @Test
    fun `등록 시 통계 키 삭제, 단건 키는 solve__id`() {
        val id = service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", 30)).id
        service.lectureStats()
        service.get(id)
        assertEquals(setOf(statsKey, "solve::$id"), redis.keys("*"))

        service.create(SolveCreateRequest(2178, "0x09", "필수", "오답", 45))
        // allEntries 무효화는 Cache.clear() 호출이고 Redis 캐시 쓰기 설정에 따라 비동기로 실행됨 (레슨 06 2-3)
        val deadline = System.nanoTime() + 3_000_000_000L
        while (redis.keys("*") != setOf("solve::$id") && System.nanoTime() < deadline) Thread.sleep(20)
        assertEquals(setOf("solve::$id"), redis.keys("*"))
    }
}
