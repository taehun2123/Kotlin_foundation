# 레슨 05. 코루틴과 가상 스레드

> **요약** (기준일 2026-11-29)
>
> - `suspend` Controller 함수는 `kotlinx-coroutines-reactor`가 있으면 Spring MVC 비동기 요청으로 실행됩니다. 제목 조회 5건을 `async`로 동시 호출하면 응답 시간이 518 ms에서 106 ms가 됩니다.
> - JDK 21에서 `spring.threads.virtual.enabled=true`이면 Tomcat 요청을 가상 스레드로 처리합니다. 100 ms 블로킹 요청의 처리량이 1881~1888 req/s에서 3459~3575 req/s가 됩니다. JDK 17에서는 효과가 없습니다.
> - JPA 트랜잭션 관리자에서 `@Transactional suspend fun`의 본문은 트랜잭션 밖에서 실행됩니다. 트랜잭션 경계는 일반 함수에 두고 `withContext(Dispatchers.IO)`로 호출합니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 추가 API | `GET /solves/recent?limit=5` (`suspend`) | 6단계 suspend 함수 없음 |
> | 라이브러리 | kotlinx-coroutines 1.11.0 (`core`, `reactor`) | Spring Boot 4.2.0 BOM 관리 버전 |
> | 측정 JDK | 응답 시간 JDK 17.0.14, 처리량 JDK 21.0.4 | 가상 스레드는 JDK 21 이상 |
> | 레슨 테스트 | `CoroutineTest` 3개, 퀴즈 검증 2개 | 처리량은 `measure` 태스크 |
>
> **다음 작업**: 그림 2번 막대 4개 중 요청 스레드를 점유하는 막대 1개를 선택하고 4절 설명으로 확인하십시오.

![코루틴 동시 호출과 가상 스레드 처리량](../images/05-thread-usage.svg)

## 1. suspend Controller: 비동기 요청 처리

**1-1. Spring MVC는 `suspend` 함수를 `kotlinx-coroutines-reactor`로 실행합니다.** 2026-11-29에 이 의존성을 임시로 제거하면 `GET /solves/recent` 요청이 `NoClassDefFoundError: kotlinx/coroutines/reactor/MonoKt`로 실패했습니다.

```kotlin
@GetMapping("/recent")
suspend fun recent(@RequestParam(defaultValue = "5") @Min(1) @Max(20) limit: Int): List<RecentSolve> =
    recentService.recent(limit)
```

**1-2. suspend 함수 요청은 서블릿 비동기 처리로 실행됩니다.** 요청 스레드는 코루틴이 대기하는 동안 Tomcat에 반환되고, 완료 후 비동기 디스패치로 응답을 씁니다. MockMvc 테스트는 첫 결과에서 `asyncStarted()`를 확인하고 `asyncDispatch(result)`로 응답 본문을 받습니다. 첫 결과의 본문은 빈 문자열입니다.

```kotlin
val started = mockMvc.get("/solves/recent?limit=2") { with(user()) }
    .andExpect { request { asyncStarted() } }
    .andReturn()
mockMvc.perform(asyncDispatch(started)).andExpect(jsonPath("$[0].title").value("토마토"))
```

## 2. async와 awaitAll: 외부 API 동시 호출

**2-1. [`ProblemCatalog.kt`](../src/main/kotlin/solvelog/solve/ProblemCatalog.kt)는 외부 문제 정보 API의 대체 구현입니다.** `problems.json`의 제목을 반환하고 `delay(100)`(속성 `solvelog.catalog.latency`)으로 네트워크 응답 대기를 모의합니다. 파일이 없으면 빈 제목을 반환합니다.

**2-2. `RecentSolveService`는 DB 조회 1회 후 제목 조회 5건을 동시에 실행합니다.** `coroutineScope` 안의 `async`는 자식 코루틴이고, 하나가 실패하면 나머지를 취소합니다. `awaitAll()` 결과 순서는 `async` 호출 순서와 같습니다.

```kotlin
suspend fun recent(limit: Int): List<RecentSolve> = coroutineScope {
    val solves = withContext(Dispatchers.IO) { service.recent(limit) }
    solves.map { async { RecentSolve(it.id, it.problemId, catalog.title(it.problemId), it.result) } }.awaitAll()
}
```

**2-3. JPA 조회는 블로킹 호출이므로 `Dispatchers.IO`에서 실행합니다.** `service.recent`는 `@Transactional(readOnly = true)`인 일반 함수이므로 트랜잭션이 호출 스레드에서 시작하고 끝납니다.

## 3. 코루틴 안의 블로킹 호출: 디스패처별 실행 스레드

**3-1. `async` 블록 안의 `Thread.sleep`은 같은 스레드의 다른 코루틴도 멈춥니다.** `runBlocking` 안에서 디스패처 없이 `async` 4개를 실행하면 4개 모두 같은 스레드에서 순서대로 실행됩니다. [`QuizAnswersTest.kt`](../src/test/kotlin/QuizAnswersTest.kt)의 레슨 05 흔한 실수 테스트가 실행 스레드 객체 수로 확인합니다.

| 블록 내용 | 디스패처 | 실행 스레드 수 (async 4개) | 동시 실행 |
| --- | --- | --- | --- |
| `Thread.sleep(20)` | 지정 없음 (`runBlocking` 스레드) | 1 | 아님 |
| `Thread.sleep(20)` | `Dispatchers.IO` | 2 이상 | 동시 |
| `delay(20)` | 지정 없음 | 1 | 동시 (대기 중 스레드 반환) |

**3-2. 코루틴 디버그 모드에서는 스레드 이름에 ` @coroutine#번호`가 추가됩니다.** Gradle 테스트는 JVM 단정문(`-ea`)이 켜져 있어 디버그 모드가 자동 적용됩니다. 스레드 비교는 이름 대신 `Thread` 객체로 합니다.

## 4. suspend 함수와 @Transactional: 본문이 트랜잭션 밖에서 실행

**4-1. JPA 트랜잭션 관리자에서 `@Transactional suspend fun`의 본문은 트랜잭션 없이 실행됩니다.** [`LessonExamples.kt`](../src/test/kotlin/solvelog/LessonExamples.kt)의 `SuspendTransactional`로 2026-11-29에 확인한 결과는 아래와 같습니다.

| 함수 | 본문의 `isActualTransactionActive()` | 2건 저장 후 RuntimeException |
| --- | --- | --- |
| `@Transactional suspend fun` | false | 2건 남음 |
| `@Transactional fun` | true | 0건 (롤백) |

**4-2. 같은 코드에서 `kotlinx-coroutines-reactor`를 임시로 제거하면 본문의 트랜잭션 활성 여부가 true였습니다.** 클래스 경로 구성에 따라 결과가 달라지므로 suspend 함수에 `@Transactional`을 지정하지 않습니다. 트랜잭션은 일반 함수에 두고 suspend 함수에서 `withContext(Dispatchers.IO)`로 호출합니다(2-3절).

## 5. 가상 스레드: 블로킹 요청의 처리량

**5-1. `spring.threads.virtual.enabled=true`는 JDK 21 이상에서 Tomcat 요청 처리, `@Async` 실행기를 가상 스레드로 바꿉니다.** JDK 17에서는 조건이 충족되지 않아 기존 스레드 풀이 유지됩니다. `applicationTaskExecutor` Bean 종류로 확인합니다.

| JDK | `applicationTaskExecutor` 종류 | Tomcat 요청 스레드 |
| --- | --- | --- |
| 17.0.14 (로컬 테스트) | `ThreadPoolTaskExecutor` | 플랫폼 스레드, 최대 200 |
| 21 이상 | `SimpleAsyncTaskExecutor` (가상 스레드) | 가상 스레드 (요청 4000건에서 서로 다른 스레드 2074~2600개 관측) |

**5-2. 처리량 측정은 측정 전용 Controller로 실행합니다.** [`MeasureController.kt`](../src/test/kotlin/measure/MeasureController.kt)의 `/measure/blocking`은 `Thread.sleep(100)`, `/measure/suspend`는 `delay(100)`입니다. [`ThroughputMeasure.kt`](../src/test/kotlin/solvelog/measure/ThroughputMeasure.kt)가 클라이언트 스레드 400개로 요청 4000건을 보냅니다.

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :stage-07-spring-boot-deep:measure --tests "*ThreadMeasure"
```

**5-3. 플랫폼 스레드 200개는 요청 200건을 동시에 처리합니다.** 나머지 200건은 대기열에서 기다리므로 p50이 207 ms(대기 100 ms + 처리 100 ms)입니다. 가상 스레드와 suspend 요청은 400건을 동시에 처리하므로 p50이 103~108 ms이고, 처리량은 클라이언트 동시 요청 수 400의 이론 상한 4000 req/s에 가깝습니다.

## 6. 측정 비교: 응답 시간, 동시 요청 처리량

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| 최근 기록 5건 제목 조회 p50 | 517.9~520.7 ms (순차 호출) | 106.2~107.4 ms (`async`) | Service 직접 호출 20회, 제목 조회 1건 100 ms, JDK 17.0.14, 3회 반복 |
| `GET /solves/recent?limit=5` p95 | API 없음 | 113.0~114.0 ms | HTTP 순차 50회, JWT 포함 |
| 블로킹 100 ms 요청 처리량 | 1881~1888 req/s (플랫폼 스레드) | 3459~3575 req/s (가상 스레드) | JDK 21.0.4, 클라이언트 400개, 요청 4000건, 예열 2회, 3회 반복 |
| 블로킹 100 ms 요청 p95 | 214.4~215.1 ms | 129.9~136.7 ms | 같은 조건 |
| suspend `delay(100)` 요청 처리량 | 3512~3590 req/s (플랫폼 스레드) | 3598~3623 req/s (가상 스레드) | 같은 조건 |

**6-1. 측정 환경은 Apple M4 Pro(14코어), 메모리 24 GB, macOS입니다.** 클라이언트와 서버가 같은 JVM에서 실행되므로 절대값보다 같은 조건의 변경 전후 비율을 비교하십시오.

## 7. Java Spring과 비교: 동시 호출, 가상 스레드

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 동시 호출 | `CompletableFuture.supplyAsync` 5개, `allOf().join()` | `async` 5개, `awaitAll()` |
| 취소 전파 | 직접 구현 | `coroutineScope` 자식 취소 |
| 비동기 Controller 반환 타입 | `CompletableFuture<T>`, `DeferredResult<T>` | `suspend fun`, 반환 타입 `T` |
| 가상 스레드 설정 | 같은 속성 (`spring.threads.virtual.enabled`) | 같은 속성 |

## 8. 퀴즈

**Q1.** MockMvc로 `GET /solves/recent`를 요청한 첫 결과의 응답 본문은 무엇입니까?

<details><summary>정답</summary>

빈 문자열입니다. suspend 함수 요청은 비동기 처리로 시작하므로 `asyncDispatch(result)` 후에 본문을 확인합니다.

</details>

**Q2.** JPA 트랜잭션 관리자에서 `@Transactional suspend fun` 본문의 `TransactionSynchronizationManager.isActualTransactionActive()` 결과는 무엇입니까?

<details><summary>정답</summary>

false입니다. 본문이 트랜잭션 없이 실행되므로 예외가 발생해도 앞에서 저장한 기록이 남습니다.

</details>

**Q3.** JDK 17에서 `spring.threads.virtual.enabled=true`로 실행하면 `applicationTaskExecutor` Bean의 종류는 무엇입니까?

<details><summary>정답</summary>

`ThreadPoolTaskExecutor`입니다. 가상 스레드 조건은 JDK 21 이상이므로 속성이 적용되지 않습니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `async` 블록 안에서 `Thread.sleep`, 블로킹 I/O 호출 | 같은 스레드에서 순서대로 실행, 동시 실행 효과 없음 | `async(Dispatchers.IO)` 또는 suspend API(`delay`, 비블로킹 클라이언트) |
| suspend 함수에 `@Transactional` 지정 (JPA) | 본문 트랜잭션 없음, 예외 후 2건 남음 | 트랜잭션은 일반 함수, 호출은 `withContext(Dispatchers.IO)` |
| MockMvc에서 `asyncDispatch` 없이 suspend 함수 응답 확인 | 응답 본문 빈 문자열 | `asyncStarted()` 확인 후 `asyncDispatch(result)` |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `ProblemCatalog.title`의 `delay`를 `Thread.sleep`으로 바꾸고 `CachedLatencyMeasure` 실행 | `recent async`가 `recent sequential`과 같은 수준 (약 500 ms), 확인 후 원복 |
| `server.tomcat.threads.max=400` 지정 후 JDK 21로 `PlatformThreadMeasure` 실행 | 블로킹 요청 처리량이 가상 스레드 측정값 수준으로 증가 |
| 제목 조회 1건이 실패하면 빈 제목을 반환하도록 `async` 블록에 `runCatching` 적용 | 실패 1건이 있어도 나머지 4건 반환 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.solve.CoroutineTest"` 실행 | 2027-04-12 | 학습자 |
| JDK 21로 5-2절 처리량 측정, 6절 표와 비교 | 2027-04-13 | 학습자 |
| [레슨 06. 캐시와 Redis](06-cache-redis.md) | 2027-04-14 | 학습자 |
