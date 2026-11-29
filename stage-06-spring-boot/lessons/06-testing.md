# 레슨 06. 테스트

> **요약** (기준일 2026-11-29)
>
> - 테스트는 3종으로 구분: 단위(MockK, 컨텍스트 없음), 슬라이스(`@WebMvcTest`, `@DataJpaTest`), 전체(`@SpringBootTest`)
> - 설정이 같은 테스트 클래스는 컨텍스트 1개를 공유: 클래스 11개에 컨텍스트 4개
> - Kotlin 테스트는 생성자 `@Autowired` 주입, 백틱 함수 이름, `@TestConfiguration`으로 등록한 MockK 목 객체 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 모듈 테스트 | 51개, 클래스 11개 | 레슨 동작 31개, 퀴즈 검증 20개 |
> | 컨텍스트 생성 | 4회 | 컨텍스트를 사용하는 클래스 9개 |
> | 컨텍스트 시작 시간 | 0.201~1.243초 | 첫 컨텍스트(1.243초)는 JVM 초기화 포함 |
> | 테스트 실행 시간 합계 | 4.095초 | Gradle `test` 작업 5초 (`--rerun`, 2026-11-29) |
>
> **다음 작업**: 그림의 4열 중 Service를 목 객체로 교체하는 열을 찾고 3절 코드와 비교하십시오.

![테스트 종류별 생성 Bean 범위](../images/06-test-slices.svg)

## 1. 테스트 구성: 3종, 클래스 11개

**1-1. 이 모듈의 테스트 클래스와 대상은 아래와 같습니다.** 실행 명령은 `./gradlew :stage-06-spring-boot:test`입니다.

| 클래스 | 종류 | 테스트 수 | 대상 |
| --- | --- | --- | --- |
| [`SolveServiceTest`](../src/test/kotlin/solvelog/solve/SolveServiceTest.kt) | 단위 | 4 | Service 규칙, Repository 호출 |
| `ParseAcceptedTest` | 단위 | 1 | `accepted.txt` 줄 해석 |
| [`SolveControllerTest`](../src/test/kotlin/solvelog/solve/SolveControllerTest.kt) | `@WebMvcTest` | 9 | 상태 코드, 검증, 오류 형식 (레슨 03, 04) |
| [`SolveRepositoryTest`](../src/test/kotlin/solvelog/solve/SolveRepositoryTest.kt) | `@DataJpaTest` | 4 | 저장, 조회, 통계, 변경 감지 (레슨 05) |
| [`EntityDesignTest`](../src/test/kotlin/solvelog/solve/EntityDesignTest.kt) | `@DataJpaTest` | 5 | 단계 README 3절 엔티티 설계 기준 |
| [`DiTest`](../src/test/kotlin/solvelog/DiTest.kt) | `@SpringBootTest` | 5 | 주입, 속성, 프로파일 (레슨 02) |
| [`SolveApiTest`](../src/test/kotlin/solvelog/SolveApiTest.kt) | `@SpringBootTest` | 2 | API 6개 연속 호출 (레슨 07) |
| [`AcceptedImportTest`](../src/test/kotlin/solvelog/importer/AcceptedImportTest.kt) | `@SpringBootTest` | 1 | `import` 프로파일 가져오기 (레슨 07) |
| [`QuizAnswersTest`](../src/test/kotlin/QuizAnswersTest.kt) 외 2개 | 전체, 슬라이스 | 20 | 레슨 퀴즈 정답, 흔한 실수 표 |

## 2. 단위 테스트: MockK, 컨텍스트 없음

**2-1. 단위 테스트는 생성자에 목 객체를 전달하여 클래스 1개만 실행합니다.** 컨텍스트를 만들지 않으므로 `SolveServiceTest` 4개의 실행 시간은 0.072초입니다. MockK의 주요 함수는 아래와 같습니다.

| 함수 | 용도 | 예 |
| --- | --- | --- |
| `mockk<T>()` | 목 객체 생성, stub 없는 호출은 `MockKException` | `mockk<SolveRepository>()` |
| `mockk<T>(relaxed = true)` | stub 없는 호출에 기본값 반환 | `count()`는 0 |
| `every { ... } returns 값` | 호출 결과 지정 | `every { repository.findById(99) } returns Optional.empty()` |
| `every { ... } answers { ... }` | 인자를 사용한 결과 계산 | 저장 객체에 id 7 대입 후 반환 |
| `slot<T>()`, `capture(slot)` | 전달된 인자 보관 | 저장된 엔티티의 `createdAt` 검사 |
| `verify(exactly = n) { ... }` | 호출 횟수 검증 | `save` 0회 |

```kotlin
@Test
fun `create는 Clock 시각으로 엔티티 생성 후 저장`() {
    val captured = slot<Solve>()
    every { repository.save(capture(captured)) } answers { captured.captured.apply { id = 7 } }

    val response = service.create(SolveCreateRequest(2178, "0x09", "필수", "오답", 45))

    assertEquals(7, response.id)
    assertEquals(now, captured.captured.createdAt)
}
```

**2-2. Kotlin 확장 함수는 내부에서 호출하는 멤버 함수를 stub합니다.** `findByIdOrNull(id)`는 `findById(id).orElse(null)`을 실행하는 Spring Data 확장 함수이므로 `every { repository.findById(99) }`로 결과를 지정합니다.

## 3. Controller 슬라이스: @WebMvcTest

**3-1. `@WebMvcTest(SolveController::class, StatsController::class)`는 웹 계층 Bean만 생성합니다.** Controller, `@RestControllerAdvice`, Jackson, 검증기, MockMvc가 생성되고 `@Service`, Repository, DB는 생성되지 않습니다. Controller가 주입받는 `SolveService`는 테스트에서 제공해야 합니다.

**3-2. MockK 목 객체는 `@TestConfiguration`의 `@Bean`으로 등록합니다.** springmockk 같은 추가 라이브러리 없이 목 객체를 컨텍스트에 등록하는 방법입니다. 컨텍스트가 캐시되어 테스트 간 목 객체가 공유되므로 `@BeforeEach`에서 `clearMocks`로 stub과 호출 기록을 초기화합니다.

```kotlin
@TestConfiguration
class MockSolveServiceConfig {
    @Bean
    fun solveService(): SolveService = mockk()
}

@WebMvcTest(SolveController::class, StatsController::class)
@Import(MockSolveServiceConfig::class)
class SolveControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val service: SolveService,
) {
    @BeforeEach
    fun resetMock() = clearMocks(service)
    ...
}
```

**3-3. MockMvc는 Kotlin DSL로 요청과 기대값을 작성합니다.** `jsonPath`로 응답 JSON 필드를 검사합니다.

```kotlin
mockMvc.get("/solves/99").andExpect {
    status { isNotFound() }
    content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
    jsonPath("$.title") { value("풀이 기록 없음") }
}
```

## 4. Repository 슬라이스: @DataJpaTest

**4-1. `@DataJpaTest`는 JPA Bean과 H2만 생성하고 테스트마다 트랜잭션을 롤백합니다.** 한 테스트에서 저장한 기록은 다음 테스트에서 조회되지 않습니다. 실행 SQL이 `Hibernate: insert into solve ...` 형식으로 콘솔에 출력됩니다.

**4-2. 저장 후 바로 조회하면 SQL 없이 1차 캐시 객체가 반환됩니다.** DB 제약과 실제 SELECT 결과를 검사하려면 `TestEntityManager`의 `flush()`로 SQL을 실행하고 `clear()`로 1차 캐시를 비우십시오.

```kotlin
val saved = repository.save(solve(1926, "0x09", 30))
assertSame(saved, repository.findByIdOrNull(saved.id!!))   // 1차 캐시

em.flush()
em.clear()
val loaded = repository.findByIdOrNull(saved.id!!)!!     // SELECT 실행
assertNotSame(saved, loaded)
```

## 5. 전체 테스트: @SpringBootTest

**5-1. `@SpringBootTest`는 애플리케이션의 모든 Bean과 H2를 생성합니다.** `@AutoConfigureMockMvc`를 추가하면 내장 Tomcat 없이 MockMvc로 요청합니다. `SolveApiTest`는 등록, 목록, 단건, 수정, 통계, 삭제를 실제 Bean으로 연속 호출합니다.

**5-2. 전체 테스트는 기본으로 롤백하지 않습니다.** 같은 컨텍스트의 다른 테스트가 저장한 기록이 남으므로 `SolveApiTest`와 `QuizAnswersTest`는 `@BeforeEach`에서 `repository.deleteAll()`을 실행합니다.

**5-3. 시각은 `@Import(FixedClockConfig::class)`로 고정합니다.** [레슨 02](02-di-and-beans.md) 6절의 `@Primary` Bean이 `SolveService`에 주입되어 `createdAt`이 `2027-03-22T00:00:00Z`입니다.

## 6. 컨텍스트 캐시: 설정 조합 4종

**6-1. Spring 테스트는 설정 조합이 같은 컨텍스트를 재사용합니다.** 조합은 테스트 어노테이션, `@Import` 클래스, 활성 프로파일, 속성으로 결정됩니다. 2026-11-29 실행 로그의 `Started` 줄은 4개입니다.

| 설정 조합 | 공유 클래스 | 시작 시간 |
| --- | --- | --- |
| `@DataJpaTest` | `SolveRepositoryTest`, `EntityDesignTest`, `QuizAnswersJpaTest` | 1.243초 (첫 컨텍스트) |
| `@WebMvcTest` + `MockSolveServiceConfig` | `SolveControllerTest`, `QuizAnswersWebMvcTest` | 0.201초 |
| `@SpringBootTest` + MockMvc + `FixedClockConfig` | `DiTest`, `SolveApiTest`, `QuizAnswersTest` | 0.361초 |
| `@SpringBootTest` + `import` 프로파일 | `AcceptedImportTest` | 0.358초 |

**6-2. 설정이 1개라도 다르면 컨텍스트가 추가로 생성됩니다.** 2026-11-29 작성 중 `QuizAnswersWebMvcTest`의 Controller 목록을 `SolveController` 1개로 지정했을 때 컨텍스트는 5개였고, `SolveControllerTest`와 같은 2개로 맞춘 뒤 4개로 감소했습니다.

## 7. Kotlin 테스트 작성 규칙: 이름, 주입, 검증 함수

**7-1. 테스트 함수 이름은 백틱으로 문장형 설명을 작성합니다.** 이름이 테스트 보고서에 그대로 표시됩니다. JVM 이름 규칙상 `.`은 사용할 수 없으므로 `plugin_jpa`처럼 작성합니다.

**7-2. 테스트 클래스도 생성자로 주입받습니다.** `class SolveApiTest(@Autowired private val mockMvc: MockMvc)` 형식이고, `lateinit var` 필드가 필요 없습니다.

**7-3. 결과 검증 함수는 `kotlin.test`를 사용합니다.** `assertEquals`, `assertFailsWith<T> { }`, `assertIs<T>()`는 1단계 테스트와 같은 `kotlin.test` 패키지 함수입니다.

## 8. Java Spring과 비교: 목 객체, Bean 교체, 이름

| 항목 | Java | Kotlin (이 모듈) |
| --- | --- | --- |
| 목 객체 결과 지정 | `when(repo.findById(1L)).thenReturn(...)` | `every { repository.findById(1) } returns ...` |
| 컨텍스트 Bean 교체 | `@MockitoBean` | `@TestConfiguration` + `mockk()` |
| 테스트 이름 | `@DisplayName("...")` | 백틱 함수 이름 |
| 테스트 클래스 주입 | `@Autowired` 필드 | 생성자 `@Autowired` 매개변수 |
| 인자 매처 | `any()` | `any()` (MockK, Kotlin null 검사 통과) |

## 9. 퀴즈

**Q1.** `@WebMvcTest(SolveController::class, StatsController::class)` 컨텍스트에 `SolveRepository` Bean이 있습니까?

<details><summary>정답</summary>

없습니다. 웹 계층 Bean만 생성하므로 Repository와 DB는 생성되지 않습니다. `SolveService`도 생성되지 않으므로 `MockSolveServiceConfig`의 목 객체를 등록합니다.

</details>

**Q2.** `@DataJpaTest` 클래스의 첫 테스트에서 기록 1개를 저장하면 다음 테스트의 `repository.count()`는 무엇입니까?

<details><summary>정답</summary>

0입니다. 테스트마다 트랜잭션을 롤백합니다.

</details>

**Q3.** `mockk<SolveRepository>()`에 stub 없이 `count()`를 호출하면 어떤 결과가 나옵니까? `relaxed = true`이면 어떻습니까?

<details><summary>정답</summary>

`MockKException`이 발생합니다. `mockk<SolveRepository>(relaxed = true)`는 반환 타입 기본값 0을 반환합니다.

</details>

## 10. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| Kotlin에서 Mockito `any()`를 non-null 매개변수에 전달 | `NullPointerException`, `any(...) must not be null` | MockK `any()` |
| 공유 목 객체의 `clearMocks` 누락 | 이전 테스트 호출 기록 누적, `verify(exactly = 1)` 실패 | `@BeforeEach`에서 `clearMocks` |
| `@DataJpaTest`에서 flush 없이 검증 | UPDATE 미실행, 컬럼 길이 초과 미검출 | `em.flush()` 후 검증, flush 시 `Value too long for column` |
| `@WebMvcTest` Controller 목록을 클래스마다 다르게 지정 | 컨텍스트 추가 생성 (2026-11-29 측정 5개, 정렬 후 4개) | 같은 슬라이스 설정 통일 |

## 11. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `SolveServiceTest`에 없는 id 삭제 테스트 추가 | `SolveNotFoundException`, `repository.delete` 0회 |
| `SolveControllerTest`에 PATCH 성공 테스트 추가 | 200, `service.update(1, SolveUpdateRequest(result = "정답"))` 호출 검증 |
| `SolveRepositoryTest`에 강의 2개, 기록 5개 통계 테스트 추가 | 강의 id 순서, 평균 소수 첫째 자리 |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-06-spring-boot:test --rerun` 실행, 로그의 `Started` 줄 수 확인 | 2027-04-01 | 학습자 |
| 연습 과제 3개 | 2027-04-02 | 학습자 |
| [레슨 07. 풀이 기록 API 완성](07-mini-project.md) | 2027-04-04 | 학습자 |
