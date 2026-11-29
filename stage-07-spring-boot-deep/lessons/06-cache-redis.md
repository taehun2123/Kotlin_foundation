# 레슨 06. 캐시와 Redis

> **요약** (기준일 2026-11-29)
>
> - 통계(`lectureStats`)와 단건 조회(`solve`)에 `@Cacheable`을 적용했습니다. 캐시 적중 시 쿼리는 0회이고, 등록, 수정, 삭제 함수가 해당 키를 무효화합니다.
> - 기본 프로파일은 Caffeine(10분 만료, 최대 1000건)이고 `redis` 프로파일은 Redis입니다. Redis 의존성이 있으면 `spring.cache.type` 미지정 시 Redis가 선택되므로 기본 프로파일에 `caffeine`을 지정합니다.
> - Redis 값은 캐시별 대상 타입을 지정한 JSON으로 저장합니다. 기본 JDK 직렬화는 `Serializable`을 구현하지 않은 data class 저장에 실패합니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | `GET /stats/lectures` 쿼리 수 | 0회 (적중) | 변경 전 요청마다 1회 |
> | 통계 Service 호출 p50 | 0.001 ms | 캐시 없음 0.017~0.018 ms |
> | 라이브러리 | Caffeine 3.3.1, Spring Data Redis 4.2.0, Lettuce 7.8.0 | Spring Boot 4.2.0 BOM 관리 버전 |
> | 레슨 테스트 | `CacheTest` 8개, 퀴즈 검증 2개, `RedisCacheIntegrationTest` 2개 (Docker 필요) | 로컬은 Redis 테스트 2개 건너뜀 |
>
> **다음 작업**: 그림 왼쪽 아래 표에서 통계 캐시를 유지하는 함수 1개를 찾고 3절 설명으로 확인하십시오.

![통계 API 캐시: 적중, 누락, 무효화](../images/06-cache-flow.svg)

## 1. 캐시 적용 위치: SolveService 함수 5개

**1-1. [`SolveService.kt`](../src/main/kotlin/solvelog/solve/SolveService.kt)의 캐시 어노테이션은 아래와 같습니다.** 캐시 설정 클래스는 [`CacheConfig.kt`](../src/main/kotlin/solvelog/cache/CacheConfig.kt)의 `@EnableCaching`입니다.

| 함수 | 어노테이션 | 캐시 이름, 키 |
| --- | --- | --- |
| `lectureStats()` | `@Cacheable(LECTURE_STATS)` | `lectureStats`, `SimpleKey.EMPTY` |
| `get(id)` | `@Cacheable(SOLVE, key = "#id")` | `solve`, id 값 |
| `create(request)` | `@CacheEvict(LECTURE_STATS, allEntries = true)` | 통계 전체 삭제 |
| `update(id, request)` | `@CacheEvict(SOLVE, key = "#id")` | 해당 id 삭제, 통계 유지 |
| `delete(id)` | `@Caching(evict = [...])` 2개 | 해당 id, 통계 전체 삭제 |
| `addReview(solveId, request)` | `@CacheEvict(SOLVE, key = "#solveId")` | 해당 id 삭제 |

**1-2. `update`가 통계를 무효화하지 않는 이유는 통계 계산 항목에 없기 때문입니다.** 통계는 강의별 풀이 수와 평균 소요 시간이고, `update`가 바꾸는 필드는 `result`, `memo`입니다. 수정 후 통계 조회의 쿼리는 0회입니다(`QuizAnswersTest` 레슨 06 퀴즈).

## 2. 캐시 키: 매개변수로 생성

**2-1. 키를 지정하지 않으면 `SimpleKeyGenerator`가 매개변수로 키를 만듭니다.** 매개변수가 없으면 `SimpleKey.EMPTY`(문자열 표현 `SimpleKey []`), 1개면 그 값, 2개 이상이면 값 배열의 `SimpleKey`입니다.

**2-2. Redis 키는 `캐시 이름::키 문자열` 형식입니다.** 통계는 `lectureStats::SimpleKey []`, id 3 단건은 `solve::3`입니다. [`RedisCacheIntegrationTest.kt`](../src/test/kotlin/solvelog/integration/RedisCacheIntegrationTest.kt)가 Redis 컨테이너에서 키 목록을 검증합니다. 이 테스트는 Docker가 필요하므로 로컬 실행에서는 건너뛰고 GitHub Actions에서 실행합니다.

**2-3. Redis 캐시에서 `allEntries = true` 무효화는 비동기로 실행될 수 있습니다.** `@CacheEvict`는 메서드 실행 후 `Cache.clear()`를 호출하고, Spring의 `Cache.clear()` 계약은 비동기 또는 지연 삭제를 허용합니다. Spring Data Redis 4.2의 `DefaultRedisCacheWriter.clear`는 비동기 쓰기 설정에서 삭제 완료를 기다리지 않습니다. 2026-11-29 GitHub Actions 실행에서 등록 직후 통계 키가 남아 있는 결과를 확인했고, 테스트는 삭제 완료까지 최대 3초 대기합니다. 즉시 삭제가 필요하면 `beforeInvocation = true`를 지정하십시오. 이 경우 메서드 실행 전에 `Cache.invalidate()`로 삭제하지만, 메서드 실행 중 다른 요청이 통계를 다시 캐시하면 변경 전 값이 남을 수 있습니다.

## 3. 저장소와 TTL: 프로파일별 선택

**3-1. 기본 프로파일은 Caffeine입니다.** `application.properties`의 설정은 아래와 같고, 서버 인스턴스마다 JVM 힙에 별도 값을 보관합니다.

```properties
spring.cache.type=caffeine
spring.cache.caffeine.spec=maximumSize=1000,expireAfterWrite=10m
```

**3-2. `spring.cache.type`을 지정하지 않으면 Redis 자동 구성이 있을 때 `RedisCacheManager`가 선택됩니다.** `spring-boot-starter-data-redis` 의존성만 있어도 Redis 연결 Bean이 생성되기 때문입니다. `ApplicationContextRunner`로 Redis, 캐시 자동 구성과 `@EnableCaching`만 등록한 결과입니다(`QuizAnswersTest` 레슨 06 흔한 실수).

**3-3. `redis` 프로파일은 `application-redis.properties`에서 Redis를 선택하고 TTL을 10분으로 지정합니다.** 서버 인스턴스 여러 대가 같은 캐시 값을 공유합니다.

```bash
./gradlew :stage-07-spring-boot-deep:bootRun --args='--spring.profiles.active=redis'
```

## 4. Redis 직렬화: 캐시별 JSON 타입 지정

**4-1. `RedisCacheConfiguration`의 기본 값 직렬화는 JDK 직렬화입니다.** `LectureStat`은 `Serializable`을 구현하지 않으므로 `JdkSerializationRedisSerializer().serialize(listOf(LectureStat(...)))`는 `SerializationException`입니다.

**4-2. `CacheConfig`는 캐시 이름마다 JSON 대상 타입을 지정합니다.** `JacksonJsonRedisSerializer`에 Spring Boot의 `JsonMapper`(Kotlin 모듈 포함)와 `List<LectureStat>`, `SolveResponse` 타입을 전달합니다. JSON에 클래스 이름을 기록하는 기본 타입 지정(default typing)을 사용하지 않으므로 저장 값은 API 응답과 같은 JSON입니다.

```kotlin
@Bean
@Profile("redis")
fun redisCacheTypes(jsonMapper: JsonMapper) = RedisCacheManagerBuilderCustomizer { builder ->
    val defaults = builder.cacheDefaults()
    val json = { type: JavaType -> defaults.serializeValuesWith(SerializationPair.fromSerializer(redisJson(jsonMapper, type))) }
    builder
        .withCacheConfiguration(LECTURE_STATS, json(lectureStatsType(jsonMapper)))
        .withCacheConfiguration(SOLVE, json(jsonMapper.constructType(SolveResponse::class.java)))
}
```

**4-3. Kotlin 모듈 없는 `JsonMapper`는 기본값 매개변수가 생략된 JSON에서 실패합니다.** 모든 필드가 있는 JSON은 Kotlin 모듈 없이도 역직렬화됩니다. Spring Boot Gradle 플러그인이 Kotlin 컴파일 옵션 `javaParameters`를 켜서 생성자 매개변수 이름이 클래스 파일에 기록되기 때문입니다(2026-11-29 `KotlinPluginAction.enableJavaParametersOption` 확인).

| JSON | Kotlin 모듈 없음 | Spring Boot `JsonMapper` |
| --- | --- | --- |
| `SolveCreateRequest` 7개 필드 전체 | 성공 | 성공 |
| `language` 생략 (기본값 `C++17`) | `SerializationException` | 성공, `C++17` |
| `reviews` 추가 전 `SolveResponse` 형식 | 실패 | `SerializationException` (기본값 없는 필드) |

**4-4. 캐시 값 클래스에 기본값 없는 필드를 추가하고 배포하면 기존 Redis 값의 역직렬화가 실패합니다.** 레슨 02에서 `SolveResponse`에 `reviews`를 추가한 변경이 해당합니다. 배포 전에 캐시를 비우거나 캐시 이름을 바꾸십시오(`solve` → `solve.v2`). TTL 10분이 지나면 이전 값은 삭제됩니다.

## 5. 내부 호출과 우회 변경: 캐시 미적용 경로

**5-1. `@Cacheable`도 `@Transactional`과 같은 프록시 방식입니다.** [`LessonExamples.kt`](../src/test/kotlin/solvelog/LessonExamples.kt)의 `SelfCallStats.statsInternal()`은 같은 클래스의 `stats()`를 호출하므로 호출마다 쿼리 1회입니다. 외부에서 `stats()`를 호출하면 두 번째 호출의 쿼리는 0회입니다.

**5-2. Service를 거치지 않은 DB 변경은 캐시에 반영되지 않습니다.** `repository.deleteAllInBatch()` 후에도 캐시된 통계는 삭제 전 값을 반환합니다. 데이터 변경은 `@CacheEvict`가 있는 Service 함수로만 실행하십시오.

## 6. 측정 비교: 통계 API 응답 시간 p95

**6-1. 측정은 `./gradlew :stage-07-spring-boot-deep:measure --tests "*LatencyMeasure"`입니다.** 변경 전은 `spring.cache.type=none`(`NoOpCacheManager`) 컨텍스트, 변경 후는 기본 Caffeine 컨텍스트입니다. 측정 클래스마다 새 JVM에서 실행합니다(`forkEvery = 1`).

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| `GET /stats/lectures` 요청당 쿼리 수 | 1회 | 0회 (적중), 1회 (등록 직후 첫 요청) | `SolveApiTest`, `CacheTest` 단정문 |
| `lectureStats()` 호출 p50, p95 | 0.017~0.018 ms, 0.021~0.024 ms | 0.001 ms, 0.001~0.002 ms | Service 직접 호출, 예열 10000회 후 10000회, 3회 반복 |
| `GET /stats/lectures` p95 | 1.064~1.103 ms (캐시 없음) | 0.737~0.797 ms (Caffeine) | 토큰 없는 HTTP 요청, 예열 200회 후 순차 1000회, 3회 반복 |
| `GET /stats/lectures` p95, 6단계 기준값 | 0.52~0.66 ms | 해당 없음 | 6단계 코드, Security, Actuator 미적용 |
| Redis 적중 응답 시간, 키 TTL | 미측정 | 미측정 | Docker 필요, 측정 절차 6-3절 |

**6-2. 공통 조건은 기록 352건, JDK 17.0.14, H2 메모리, Apple M4 Pro입니다.** H2 메모리 DB의 통계 쿼리는 Service 기준 0.024 ms 이하이므로 HTTP 응답 시간 대부분은 요청 처리 계층입니다. 7단계 캐시 없음 값에는 레슨 04 Security 필터 체인과 레슨 08 Actuator 관측 필터가 포함되고, 구성 요소별 시간은 분리 측정하지 않았습니다. 원격 PostgreSQL의 통계 쿼리 시간은 미측정입니다.

**6-3. Redis 측정 절차는 아래와 같습니다.**

1. `docker run --rm -p 6379:6379 redis:7`로 Redis를 실행하십시오.
2. `./gradlew :stage-07-spring-boot-deep:bootRun --args='--spring.profiles.active=redis'`로 서버를 실행하십시오.
3. `curl localhost:8080/stats/lectures`를 2회 요청하고 `docker exec <컨테이너> redis-cli TTL "lectureStats::SimpleKey []"`로 남은 초를 확인하십시오.
4. `LatencyMeasure`에 `@ActiveProfiles("redis")` 클래스를 추가하여 p95를 측정하십시오.

## 7. Java Spring과 비교: 캐시 값 클래스

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 캐시 값 클래스 | record 또는 `Serializable` 구현 클래스 | data class, JSON 직렬화 |
| 어노테이션 배열 속성 | `@Caching(evict = {@CacheEvict(...), ...})` | `@Caching(evict = [CacheEvict(...), ...])` |
| 생성자 매개변수 이름 | `-parameters` 컴파일 옵션 | Spring Boot 플러그인이 `javaParameters` 자동 지정 |
| 캐시 이름 상수 | `static final String` | `const val LECTURE_STATS` |

## 8. 퀴즈

**Q1.** 매개변수 없는 `lectureStats()`의 캐시 키를 Redis에 저장하면 키 이름은 무엇입니까?

<details><summary>정답</summary>

`lectureStats::SimpleKey []`입니다. 매개변수가 없으면 키는 `SimpleKey.EMPTY`이고 문자열 표현은 `SimpleKey []`입니다.

</details>

**Q2.** 통계를 1회 조회한 뒤 `update(id, SolveUpdateRequest(result = "오답"))`를 호출하고 통계를 다시 조회하면 쿼리는 몇 회입니까?

<details><summary>정답</summary>

0회입니다. `update`는 `solve` 캐시의 해당 id만 무효화하고 통계 캐시는 유지합니다.

</details>

**Q3.** 기본 프로파일에서 통계 캐시 항목은 저장 후 몇 분 뒤에 만료됩니까?

<details><summary>정답</summary>

10분입니다. `spring.cache.caffeine.spec`의 `expireAfterWrite=10m`이고, Caffeine 정책 `expireAfterWrite().expiresAfter`로 확인합니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 같은 클래스 안에서 `@Cacheable` 함수 호출 | 캐시 미적용, 호출마다 쿼리 1회 | 다른 Bean에서 호출 |
| Repository로 직접 데이터 변경 | 캐시에 변경 전 값 유지 | `@CacheEvict`가 있는 Service 함수 사용 |
| Redis 의존성 추가 후 `spring.cache.type` 미지정 | Redis 미실행 환경에서도 `RedisCacheManager` 선택 | 기본 프로파일에 `spring.cache.type=caffeine` |
| Redis 값 직렬화 미지정 | JDK 직렬화, data class 저장 시 `SerializationException` | 캐시별 `JacksonJsonRedisSerializer` |
| 캐시 값 클래스에 기본값 없는 필드 추가 후 배포 | 기존 캐시 값 역직렬화 실패 | 캐시 이름 변경 또는 배포 전 캐시 삭제 |
| Redis `allEntries = true` 무효화 직후 키 존재 검사 | 비동기 삭제로 이전 키가 남아 검사 실패 | 삭제 완료까지 대기 또는 `beforeInvocation = true` |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `update`의 `@CacheEvict`를 `@CachePut(SOLVE, key = "#id")`로 변경 | 수정 직후 `get(id)` 쿼리 0회, 수정 값 반환 |
| `spring.cache.caffeine.spec`에 `recordStats` 추가 후 `/actuator/metrics/cache.gets` 조회 | `result` 태그 `hit`, `miss` 값 확인 |
| Docker 실행 환경에서 6-3절 절차로 Redis TTL, p95 측정 | 6절 표의 미측정 칸 기록 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.cache.CacheTest"` 실행 | 2027-04-14 | 학습자 |
| `./gradlew :stage-07-spring-boot-deep:measure --tests "*LatencyMeasure"` 실행, 6절 표와 비교 | 2027-04-14 | 학습자 |
| [레슨 07. Testcontainers 통합 테스트](07-testcontainers.md) | 2027-04-15 | 학습자 |
