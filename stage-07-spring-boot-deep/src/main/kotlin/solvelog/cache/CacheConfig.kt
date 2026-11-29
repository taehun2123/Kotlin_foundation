package solvelog.cache

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
import solvelog.solve.LECTURE_STATS
import solvelog.solve.LectureStat
import solvelog.solve.SOLVE
import solvelog.solve.SolveResponse
import tools.jackson.databind.JavaType
import tools.jackson.databind.json.JsonMapper

// 캐시 설정 (레슨 06)
// - 기본 프로파일: Caffeine (spring.cache.type=caffeine)
// - redis 프로파일: Redis, TTL은 spring.cache.redis.time-to-live
@Configuration
@EnableCaching
class CacheConfig {
    // Redis 값 직렬화: 캐시별 JSON 대상 타입 지정
    // - 기본값 JDK 직렬화: Serializable 미구현 data class 저장 시 SerializationException
    // - 타입 정보 미기록: 기본 타입 지정(default typing) 없이 캐시 이름으로 타입 결정
    @Bean
    @Profile("redis")
    fun redisCacheTypes(jsonMapper: JsonMapper) = RedisCacheManagerBuilderCustomizer { builder ->
        val defaults = builder.cacheDefaults()
        val json = { type: JavaType -> defaults.serializeValuesWith(SerializationPair.fromSerializer(redisJson(jsonMapper, type))) }
        builder
            .withCacheConfiguration(LECTURE_STATS, json(lectureStatsType(jsonMapper)))
            .withCacheConfiguration(SOLVE, json(jsonMapper.constructType(SolveResponse::class.java)))
    }
}

fun lectureStatsType(jsonMapper: JsonMapper): JavaType =
    jsonMapper.typeFactory.constructCollectionType(List::class.java, LectureStat::class.java)

fun redisJson(jsonMapper: JsonMapper, type: JavaType) = JacksonJsonRedisSerializer<Any>(jsonMapper, type)
