# 7단계 Spring Boot 심화

> **요약** (기준일 2026-11-29)
>
> - 학습 범위: 트랜잭션, 영속성 컨텍스트와 N+1, 동적 쿼리, 보안, 코루틴과 가상 스레드, 캐시, 통합 테스트, 관측
> - 실습 대상: 6단계 풀이 기록 API(`solvelog`)를 복사한 이 모듈의 코드, 레슨마다 변경 전후 수치 측정
> - 측정 결과 요약: 목록 조회 쿼리 353회 → 1회, 블로킹 요청 처리량 1881~1888 → 3459~3575 req/s, 통계 API p95 1.064~1.103 → 0.737~0.797 ms
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 19~20주차 (2027-04-05 ~ 04-18) | 20주 중 2주 |
> | 학습 시간 | 40시간 | 레슨 8개 |
> | 측정 항목 | 쿼리 수, 응답 시간 p95, 처리량, jar 크기, 시작 시간 | 6단계 코드 복사 직후 값 |
> | 상태 | 레슨 8개, 그림 9개, 테스트 89개 (로컬 통과 82개, Docker 필요 7개 건너뜀) | 레슨 동작 66개, 퀴즈 검증 16개, 컨테이너 7개 |
>
> **다음 작업**: [레슨 01](lessons/01-transactions.md)을 읽고 `./gradlew :stage-07-spring-boot-deep:test`를 실행하십시오.

![요청 1건의 내부 경로와 심화 주제 위치](images/request-lifecycle.svg)

## 1. 레슨 목록: 8개, 40시간

**1-1. 레슨 번호는 그림의 원 안 숫자와 같습니다.**

| 번호 | 레슨 | 시간 | 핵심 내용 | 측정 항목 | 주요 테스트 |
| --- | --- | --- | --- | --- | --- |
| 01 | [트랜잭션과 프록시](lessons/01-transactions.md) | 5시간 | `@Transactional` 프록시, 내부 호출, 전파 속성, Kotlin 예외와 롤백 규칙 | 롤백 여부 테스트 | `TransactionTest` 6 |
| 02 | [영속성 컨텍스트와 N+1](lessons/02-persistence-context-n-plus-1.md) | 6시간 | 1차 캐시, 변경 감지, 지연 로딩, fetch join, `@EntityGraph`, 배치 조회 크기 | 요청 1건당 쿼리 수 | `PersistenceContextTest` 6, `NPlusOneTest` 2 |
| 03 | [동적 쿼리](lessons/03-dynamic-query.md) | 5시간 | Kotlin JDSL, 조건 조합, 페이지 조회 | 검색 조건 조합 테스트 수 | `SolveSearchTest` 20 |
| 04 | [Spring Security와 JWT](lessons/04-security-jwt.md) | 6시간 | Security Kotlin DSL, 필터 체인, JWT 발급과 검증 | 인증 실패 응답 코드 | `SecurityTest` 10 |
| 05 | [코루틴과 가상 스레드](lessons/05-coroutines-virtual-threads.md) | 5시간 | `suspend` 컨트롤러, `async`, `spring.threads.virtual.enabled` | 동시 요청 처리량 | `CoroutineTest` 3 |
| 06 | [캐시와 Redis](lessons/06-cache-redis.md) | 4시간 | `@Cacheable`, 캐시 키, TTL, 무효화 | 통계 API 응답 시간 p95 | `CacheTest` 8 |
| 07 | [Testcontainers 통합 테스트](lessons/07-testcontainers.md) | 4시간 | `@ServiceConnection`, PostgreSQL, Redis 컨테이너 | H2와 PostgreSQL 결과 차이 | `H2DatabaseTest` 4, 컨테이너 7 |
| 08 | [관측과 배포](lessons/08-observability-deploy.md) | 5시간 | Actuator, Micrometer 지표, `bootBuildImage` | 이미지 크기, 시작 시간 | `ObservabilityTest` 4 |

## 2. Kotlin에서 주의할 지점: 롤백, 프록시, 직렬화

**2-1. Kotlin 코드에서 던진 checked exception은 기본 설정에서 롤백되지 않습니다.** Spring은 RuntimeException과 Error만 기본 롤백 대상으로 처리합니다. Kotlin은 `IOException`을 선언 없이 던질 수 있으므로 롤백 누락을 컴파일 시점에 확인할 수 없습니다. 레슨 01의 측정 결과는 IOException 발생 시 2건 커밋(기본 규칙), 0건(`rollbackFor = [Exception::class]`)입니다.

**2-2. 같은 클래스 안의 메서드 호출에는 `@Transactional`, `@Cacheable`이 적용되지 않습니다.** 두 어노테이션 모두 프록시를 거친 호출에만 동작합니다. suspend 함수의 `@Transactional`은 JPA 트랜잭션 관리자에서 본문이 트랜잭션 밖에서 실행됩니다(레슨 05).

**2-3. Redis 캐시 값은 직렬화 형식을 지정합니다.** 기본 JDK 직렬화는 `Serializable`을 구현하지 않은 data class 저장에 실패합니다. Kotlin 모듈이 없는 `JsonMapper`도 모든 필드가 있는 JSON은 역직렬화합니다. Spring Boot Gradle 플러그인이 Kotlin `javaParameters` 옵션을 켜기 때문이고, 기본값 매개변수가 생략된 JSON에서만 실패합니다(레슨 06, 2026-11-29 확인).

## 3. 측정 기록: 형식과 결과 요약

**3-1. 레슨마다 아래 형식으로 변경 전후를 기록합니다.** 변경 전 기준값은 6단계 코드를 이 모듈에 복사한 직후 같은 측정 방법으로 기록한 값입니다.

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| 레슨 01 IOException 발생 시 남은 기록 | 2건 | 0건 | 2행 처리 후 예외, `rollbackFor` 지정 전후 |
| 레슨 02 `GET /solves` 쿼리 수 | 353회 (연관 추가 직후) | 1회 (fetch join) | 기록 352건 (1단계 27, 2~4단계 325), 기록마다 복습 1건 |
| 레슨 03 검색 조건 조합 테스트 | 2가지 | 16개 | 조건 4개 |
| 레슨 04 토큰 없는 `GET /solves` | 200 | 401 | MockMvc |
| 레슨 05 블로킹 100 ms 요청 처리량 | 1881~1888 req/s | 3459~3575 req/s | JDK 21.0.4, 동시 400, 요청 4000건 |
| 레슨 05 제목 조회 5건 p50 | 517.9~520.7 ms | 106.2~107.4 ms | 순차 호출, `async` |
| 레슨 06 `GET /stats/lectures` p95 | 1.064~1.103 ms | 0.737~0.797 ms | 캐시 없음, Caffeine, JDK 17.0.14 |
| 레슨 07 H2와 PostgreSQL 결과 | H2 값 기록 | 미측정 | Docker 필요, CI 실행 대상 |
| 레슨 08 jar 크기, 시작 시간 | 61,962,098 바이트, 1.806~2.069초 | 87,162,854 바이트, 2.795~3.091초 | JDK 17.0.14, 5회 |
| 레슨 08 컨테이너 이미지 크기 | 미측정 | 미측정 | Docker 필요 |

**3-2. 측정 환경은 Apple M4 Pro(14코어), 메모리 24 GB, macOS, H2 메모리 DB입니다.** 응답 시간과 처리량은 `./gradlew :stage-07-spring-boot-deep:measure`로 측정하고, 테스트 단정문에는 넣지 않습니다. 쿼리 수, 응답 코드처럼 결정적인 값은 테스트 단정문으로 검증합니다.

## 4. 모듈 구성과 실행: 버전, 명령, 테스트

**4-1. 사용 버전은 2026-11-29 `./gradlew :stage-07-spring-boot-deep:dependencies` 결과입니다.** 6단계 표의 버전(Spring Boot 4.2.0, Spring Framework 7.1.0, Hibernate 7.4.15.Final, Jackson 3.1.8, H2 2.5.252, PostgreSQL JDBC 42.7.14, JUnit 6.1.3)은 같습니다. 이 단계에서 추가한 라이브러리는 아래와 같습니다.

| 항목 | 버전 | 레슨 |
| --- | --- | --- |
| Kotlin JDSL (`jpql-dsl`, `jpql-render`, `spring-data-jpa-boot4-support`) | 3.9.0 | 03 |
| Spring Data JPA | 4.2.0 | 02, 03 |
| Spring Security, Nimbus JOSE JWT | 7.2.0, 10.9.1 | 04 |
| kotlinx-coroutines (`core`, `reactor`), Reactor | 1.11.0, 3.9.0 | 05 |
| Caffeine | 3.3.1 | 06 |
| Spring Data Redis, Lettuce | 4.2.0, 7.8.0.RELEASE | 06 |
| Testcontainers (`testcontainers-junit-jupiter`, `testcontainers-postgresql`) | 2.0.5 | 07 |
| Micrometer, Prometheus 클라이언트 | 1.18.0, 1.10.0 | 08 |
| Tomcat | 11.0.27 | 05, 08 |

**4-2. 실행과 테스트 명령은 아래와 같습니다.**

| 목적 | 명령 |
| --- | --- |
| 모듈 테스트 | `./gradlew :stage-07-spring-boot-deep:test` |
| 측정 (응답 시간, 처리량 출력) | `./gradlew :stage-07-spring-boot-deep:measure` |
| 처리량 측정 (JDK 21 필요) | `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :stage-07-spring-boot-deep:measure --tests "*ThreadMeasure"` |
| 서버 실행 (H2, Caffeine, 8080 포트) | `./gradlew :stage-07-spring-boot-deep:bootRun` |
| 서버 실행 (Redis 캐시) | `./gradlew :stage-07-spring-boot-deep:bootRun --args='--spring.profiles.active=redis'` |
| 이미지 빌드 (Docker 필요) | `./gradlew :stage-07-spring-boot-deep:bootBuildImage` |

**4-3. 서버 실행 후 토큰 발급과 API 호출은 아래 순서입니다.** 비밀번호는 시작 로그의 `생성된 비밀번호` 값입니다.

```bash
TOKEN=$(curl -s -X POST -u learner:$PASSWORD localhost:8080/auth/token | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
curl -s localhost:8080/solves -H "Authorization: Bearer $TOKEN"
```

**4-4. 테스트 89개는 아래와 같이 구성합니다.** `@SpringBootTest` 테스트는 같은 어노테이션 조합(`ApiTestSupport`)으로 컨텍스트 1개를 공유합니다.

| 종류 | 위치 | 테스트 수 |
| --- | --- | --- |
| `@SpringBootTest` (MockMvc) | `TransactionTest`, `SecurityTest`, `CoroutineTest`, `CacheTest`, `ObservabilityTest`, `SolveApiTest` | 33 |
| `@DataJpaTest` | `PersistenceContextTest`, `NPlusOneTest`, `LazyLoadingOutsideTransactionTest`, `SolveSearchTest`, `H2DatabaseTest` | 33 |
| 퀴즈 검증 | `src/test/kotlin/QuizAnswersTest.kt` | 16 |
| Testcontainers (Docker 없으면 건너뜀) | `PostgresIntegrationTest`, `RedisCacheIntegrationTest` | 7 |
| 측정 (`measure` 태스크, `test` 제외) | `src/test/kotlin/solvelog/measure/` | 5 |

## 5. 완료 조건

- [x] 레슨 8개 문서 작성
- [x] 측정 비교표 8개 작성
- [ ] Testcontainers 통합 테스트 통과 (CI 실행 결과 확인 필요)
- [ ] 컨테이너 이미지 빌드 후 로컬 실행 확인 (Docker 필요)

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~04 | 2027-04-11 | 학습자 |
| 레슨 05~08 | 2027-04-18 | 학습자 |
| Docker 실행 환경에서 레슨 07, 08 미측정 항목 기록 | 2027-04-18 | 학습자 |
| 20주 회고, 응용 문제 진행 계획 수립 | 2027-04-18 | 학습자 |
