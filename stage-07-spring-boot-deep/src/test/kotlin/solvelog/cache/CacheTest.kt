package solvelog.cache

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.cache.caffeine.CaffeineCache
import org.springframework.cache.interceptor.SimpleKey
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer
import org.springframework.data.redis.serializer.SerializationException
import solvelog.ApiTestSupport
import solvelog.FIXED_NOW
import solvelog.SelfCallStats
import solvelog.solve.LECTURE_STATS
import solvelog.solve.LectureStat
import solvelog.solve.ReviewCreateRequest
import solvelog.solve.SOLVE
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveResponse
import solvelog.solve.SolveService
import solvelog.solve.SolveUpdateRequest
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// 레슨 06: @Cacheable, 캐시 키, TTL, 무효화
class CacheTest : ApiTestSupport() {
    @Autowired
    lateinit var service: SolveService

    @Autowired
    lateinit var selfCallStats: SelfCallStats

    private fun create(minutes: Int = 30) = service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", minutes))

    private fun caffeine(name: String) = (cacheManager.getCache(name) as CaffeineCache).nativeCache

    @Test
    fun `통계 캐시 적중 시 쿼리 0회, 등록 후 무효화`() {
        create(10)
        assertEquals(1, queries { service.lectureStats() }.second)
        assertEquals(0, queries { service.lectureStats() }.second)

        create(20)
        val (stats, count) = queries { service.lectureStats() }
        assertEquals(1, count)
        assertEquals(listOf(LectureStat("0x09", 2, 15.0)), stats)
    }

    @Test
    fun `단건 캐시 키는 id, 수정과 복습 추가 시 해당 키만 무효화`() {
        val a = create().id
        val b = create().id
        service.get(a)
        service.get(b)
        assertEquals(setOf<Any>(a, b), caffeine(SOLVE).asMap().keys)

        service.update(a, SolveUpdateRequest(result = "오답"))
        assertEquals(setOf<Any>(b), caffeine(SOLVE).asMap().keys)
        assertEquals("오답", service.get(a).result)

        service.addReview(a, ReviewCreateRequest("정답", 10))
        assertEquals(1, service.get(a).reviews.size)
    }

    @Test
    fun `매개변수 없는 함수의 캐시 키는 SimpleKey EMPTY`() {
        service.lectureStats()
        assertEquals(setOf<Any>(SimpleKey.EMPTY), caffeine(LECTURE_STATS).asMap().keys)
        assertEquals("SimpleKey []", SimpleKey.EMPTY.toString())
    }

    @Test
    fun `Caffeine 캐시 TTL 10분, 최대 1000건`() {
        service.lectureStats()
        val policy = caffeine(LECTURE_STATS).policy()
        assertEquals(Duration.ofMinutes(10), policy.expireAfterWrite().get().expiresAfter)
        assertEquals(1000, policy.eviction().get().maximum)
    }

    @Test
    fun `같은 클래스 내부 호출은 캐시 미적용`() {
        create()
        assertEquals(1, queries { selfCallStats.stats() }.second)
        assertEquals(0, queries { selfCallStats.stats() }.second)
        assertEquals(1, queries { selfCallStats.statsInternal() }.second)
        assertEquals(1, queries { selfCallStats.statsInternal() }.second)
    }

    @Test
    fun `Redis 값 직렬화 - JDK 직렬화는 실패, 타입 지정 JSON은 왕복 일치`() {
        val stats = listOf(LectureStat("0x09", 3, 23.3))
        assertFailsWith<SerializationException> { JdkSerializationRedisSerializer().serialize(stats) }

        val statsJson = redisJson(jsonMapper, lectureStatsType(jsonMapper))
        assertEquals(stats, statsJson.deserialize(statsJson.serialize(stats)))

        val response = SolveResponse(1, 1926, "0x09", "필수", "정답", 30, null, "C++17", FIXED_NOW, emptyList())
        val solveJson = redisJson(jsonMapper, jsonMapper.constructType(SolveResponse::class.java))
        val bytes = solveJson.serialize(response)
        assertEquals("""{"id":1,"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":null,"language":"C++17","createdAt":"2027-04-05T00:00:00Z","reviews":[]}""", bytes.decodeToString())
        assertEquals(response, solveJson.deserialize(bytes))
    }

    @Test
    fun `Kotlin 모듈 없는 JsonMapper는 기본값 필드 누락 시 역직렬화 실패`() {
        val full = """{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":null,"language":"C++17"}"""
        val noLanguage = """{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30}"""
        val plain = JacksonJsonRedisSerializer(JsonMapper.builder().build(), SolveCreateRequest::class.java)
        val kotlin = JacksonJsonRedisSerializer(jsonMapper, SolveCreateRequest::class.java)

        // 전체 필드: 생성자 매개변수 이름(-java-parameters)으로 성공
        assertEquals("C++17", plain.deserialize(full.encodeToByteArray())!!.language)
        assertFailsWith<SerializationException> { plain.deserialize(noLanguage.encodeToByteArray()) }
        assertEquals("C++17", kotlin.deserialize(noLanguage.encodeToByteArray())!!.language)
    }

    @Test
    fun `필드 추가 전에 저장된 캐시 값은 역직렬화 실패`() {
        // reviews 필드 추가 전 SolveResponse 형식
        val old = """{"id":1,"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":null,"language":"C++17","createdAt":"2027-04-05T00:00:00Z"}"""
        val solveJson = redisJson(jsonMapper, jsonMapper.constructType(SolveResponse::class.java))
        assertFailsWith<SerializationException> { solveJson.deserialize(old.encodeToByteArray()) }
        val plainJson = redisJson(JsonMapper.builder().build(), jsonMapper.constructType(SolveResponse::class.java))
        assertFailsWith<SerializationException> { plainJson.deserialize(old.encodeToByteArray()) }
    }
}
