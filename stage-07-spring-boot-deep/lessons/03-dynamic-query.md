# 레슨 03. 동적 쿼리

> **요약** (기준일 2026-11-29)
>
> - Kotlin JDSL 3.9.0의 `spring-data-jpa-boot4-support` 모듈은 Spring Boot 4.2.0, Spring Data JPA 4.2.0, Hibernate 7.4.15에서 동작합니다. 대체 수단(Criteria API, Specification)은 사용하지 않았습니다.
> - 검색 조건 4개를 `?.let`으로 감싸 `whereAnd`에 전달하면 null 조건은 WHERE 절에서 제외됩니다. 조합 16가지를 파라미터화 테스트로 검증합니다.
> - 페이지 조회 1건은 내용, 전체 개수, 복습 배치 조회 3회입니다. 첫 페이지 결과가 페이지 크기보다 적으면 개수 쿼리를 생략합니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 검색 조건 | 4개 (`lecture`, `category`, `result`, `maxMinutes`) | 6단계 1개 (`lecture`) |
> | 조건 조합 테스트 | 16개 | 6단계 2가지 (`lecture` 유무) |
> | 페이지 조회 쿼리 수 | 3회 | 레슨 02 배치 조회 크기 100 적용 |
> | 레슨 테스트 | `SolveSearchTest` 20개 (조합 16, 페이지 4), 퀴즈 검증 2개 | 2026-11-29 통과 |
>
> **다음 작업**: 그림의 조건 4개 중 null인 2개가 생성 SQL에서 빠진 위치를 확인하십시오.

![동적 쿼리: null 조건 제외와 페이지 조회](../images/03-dynamic-query.svg)

## 1. 라이브러리 선택: Kotlin JDSL 호환성 확인

**1-1. 2026-11-29 Maven Central의 Kotlin JDSL 최신 버전은 3.9.0이고 Spring Boot 4 전용 모듈이 있습니다.** 모듈 이름은 `spring-data-jpa-boot4-support`이고 POM의 BOM은 Spring Boot 4.0.0입니다. 이 저장소의 Boot 4.2.0과 다르므로 실행으로 호환성을 확인했습니다.

| 확인 항목 | 결과 |
| --- | --- |
| 의존성 3개 (`jpql-dsl`, `jpql-render`, `spring-data-jpa-boot4-support`) | 버전 충돌 없이 해석 |
| `SolveRepository : KotlinJdslJpqlExecutor` Bean 생성 | `@SpringBootTest` 성공 |
| `findPage`, `findAll` 실행 | `SolveSearchTest` 20개, `QuizAnswersTest` 레슨 03 통과 |
| 생성 SQL | `where (s1_0.lecture=?) and (s1_0.result=?) order by s1_0.id offset ? rows fetch first ? rows only` |

**1-2. `@DataJpaTest`에서는 `KotlinJdslAutoConfiguration`을 직접 추가합니다.** 슬라이스 테스트의 자동 구성 목록에 포함되지 않기 때문입니다. 2026-11-29에 [`PersistenceContextTest.kt`](../src/test/kotlin/solvelog/solve/PersistenceContextTest.kt)의 `@ImportAutoConfiguration(KotlinJdslAutoConfiguration::class)`를 임시로 제거하면 Spring Data가 `KotlinJdslJpqlExecutor.update`를 메서드 이름 쿼리로 해석하여 `No property 'update' found for type 'Solve'`로 컨텍스트 시작에 실패했습니다.

## 2. 조건 조합: ?.let과 whereAnd

**2-1. [`SolveService.kt`](../src/main/kotlin/solvelog/solve/SolveService.kt)의 `search`는 조건마다 `?.let`으로 조건 식 또는 null을 만듭니다.** `whereAnd`는 null 인자를 제외하고 나머지를 AND로 연결합니다. 조건 4개의 포함 여부 조합은 2의 4제곱, 16가지입니다.

```kotlin
val result = repository.findPage(PageRequest.of(page, size)) {
    select(entity(Solve::class))
        .from(entity(Solve::class))
        .whereAnd(
            condition.lecture?.let { path(Solve::lecture).eq(it) },
            condition.category?.let { path(Solve::category).eq(it) },
            condition.result?.let { path(Solve::result).eq(it) },
            condition.maxMinutes?.let { path(Solve::minutes).le(it) },
        )
        .orderBy(path(Solve::id).asc())
}
```

**2-2. 조건이 모두 null이면 JPQL은 `WHERE 1 = 1`입니다.** `JpqlRenderer`의 렌더링 결과는 `SELECT Solve FROM Solve AS Solve WHERE 1 = 1`이고 SQL은 `where 1=1`입니다. 결과는 전체 기록입니다.

**2-3. `?.let` 없이 null 값을 `eq`에 전달하면 조건 제외가 아닌 `IS NULL` 조건입니다.** `path(Solve::lecture).eq(null)`의 JPQL은 `WHERE (Solve.lecture IS NULL)`이고, `lecture`가 null인 기록이 없으므로 결과는 0건입니다.

| 코드 | JPQL WHERE 절 | 결과 (기록 1건) |
| --- | --- | --- |
| `lecture?.let { path(Solve::lecture).eq(it) }`, `lecture = null` | `WHERE 1 = 1` | 1건 |
| `path(Solve::lecture).eq(lecture)`, `lecture = null` | `WHERE (Solve.lecture IS NULL)` | 0건 |

**2-4. 조합 검증은 메모리 필터 결과와 비교합니다.** [`SolveSearchTest.kt`](../src/test/kotlin/solvelog/solve/SolveSearchTest.kt)는 기록 352건으로 16가지 조건마다 `search` 결과와 `all.filter { it.matches(condition) }` 결과를 비교합니다. 비트 0~3이 `lecture`, `category`, `result`, `maxMinutes` 포함 여부입니다.

## 3. 페이지 조회: findPage와 개수 쿼리

**3-1. `findPage`는 내용 쿼리와 개수 쿼리를 실행하고 `Page`를 반환합니다.** 개수 쿼리는 JDSL이 같은 WHERE 절로 생성합니다(`select count(1) from solve s1_0 where (s1_0.category=?)`). 응답 DTO `SolvePage`는 `content`, `page`, `size`, `totalElements`, `totalPages` 5개 필드입니다.

| 조건 | 쿼리 | 횟수 |
| --- | --- | --- |
| `category=필수`, page 0, size 20 (전체 243건) | 내용, 개수, 복습 배치 조회 | 3 |
| `lecture=0x09`, page 0, size 20 (전체 20건 미만) | 내용, 복습 배치 조회 | 2 |

**3-2. 첫 페이지 결과가 size보다 적으면 전체 개수를 내용 건수로 계산하고 개수 쿼리를 생략합니다.** Spring Data의 `PageableExecutionUtils` 동작입니다.

**3-3. page는 0부터 시작합니다.** `page=1, size=10`은 11~20번째 기록입니다.

## 4. 검색 API: 매개변수 검증

**4-1. `GET /solves/search`는 조건 4개와 `page`, `size`를 쿼리 매개변수로 받습니다.** 조건 객체는 `@Valid SolveSearchCondition`, 페이지 매개변수는 `@Min`, `@Max`로 검증합니다. `size` 최대값은 100입니다.

```text
$ curl -s "localhost:8080/solves/search?lecture=0x09&size=5" -H "Authorization: Bearer $TOKEN"
{"content":[{"id":1,"problemId":1926,"lecture":"0x09",...,"reviews":[...]}],"page":0,"size":5,"totalElements":1,"totalPages":1}
```

**4-2. 매개변수에 `@Min`, `@Max`가 있으면 Spring MVC 메서드 검증이 실행되고 예외 종류가 바뀝니다.** 예외는 `MethodArgumentNotValidException` 대신 `HandlerMethodValidationException`이고, 기본 처리기의 응답은 `detail` "Validation failure"만 포함합니다. [`ApiExceptionHandler.kt`](../src/main/kotlin/solvelog/solve/ApiExceptionHandler.kt)의 `handleHandlerMethodValidationException`이 6단계와 같은 `errors` 필드를 추가합니다.

```text
GET /solves/search?lecture=0x99&size=500
400 {"detail":"Validation failure","errors":{"lecture":"0x00~0x1F, A~E 중 하나여야 합니다","size":"100 이하여야 합니다"},...}
```

## 5. 측정 비교: 조건 조합 테스트 수, 쿼리 수

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| 검색 조건 조합 테스트 수 | 2가지 (6단계 `lecture` 유무) | 16개 | `SolveSearchTest` 파라미터화 테스트, 기록 352건 |
| 페이지 조회 1건의 쿼리 수 | API 없음 | 3회 (첫 페이지 미만 결과 2회) | `category=필수`, size 20, 기록마다 복습 1건 |
| `GET /solves/search?category=필수` 응답 시간 p95 | API 없음 | 0.98~1.17 ms | JDK 17.0.14, H2 메모리, 예열 200회 후 순차 1000회, 3회 반복 |
| 잘못된 매개변수 응답의 `errors` 필드 | 없음 (기본 처리기) | 필드별 메시지 | `size=101` |

## 6. Java Spring과 비교: 동적 쿼리 도구

| 항목 | Java (QueryDSL, Specification) | Kotlin JDSL |
| --- | --- | --- |
| 코드 생성 | QueryDSL은 APT로 `QSolve` 클래스 생성 | 생성 없음, `Solve::lecture` 프로퍼티 참조 |
| null 조건 처리 | `BooleanBuilder`, `where(null)` 무시 | `whereAnd(null)` 제외, `?.let` 사용 |
| 오타 검출 시점 | 컴파일 (Q 클래스) | 컴파일 (프로퍼티 참조) |
| 페이지 조회 | `fetch()`, `fetchCount()` 분리 호출 | `findPage(pageable) { ... }` |

## 7. 퀴즈

**Q1.** 조건 4개가 모두 null일 때 JDSL이 렌더링한 JPQL의 WHERE 절은 무엇입니까?

<details><summary>정답</summary>

`WHERE 1 = 1`입니다. 전체 JPQL은 `SELECT Solve FROM Solve AS Solve WHERE 1 = 1`입니다.

</details>

**Q2.** 기록 25건에서 `search(SolveSearchCondition(), page = 1, size = 10)`의 결과는 몇 번째 기록입니까?

<details><summary>정답</summary>

11~20번째 기록입니다. page는 0부터 시작합니다.

</details>

**Q3.** 기록 25건, 복습 0건에서 `GET /solves/search?size=30`의 쿼리 수는 몇 회입니까?

<details><summary>정답</summary>

2회입니다. 첫 페이지 결과 25건이 size 30보다 적으므로 개수 쿼리를 생략하고 내용 1회, 복습 배치 조회 1회를 실행합니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `?.let` 없이 null 값을 `eq`에 전달 | `IS NULL` 조건, 결과 0건 | `value?.let { path(...).eq(it) }` |
| 매개변수 `@Max` 검증 예외를 `MethodArgumentNotValidException` 처리기로만 처리 | 400 응답에 `errors` 없음 (`Validation failure`) | `handleHandlerMethodValidationException` 재정의 |
| page를 1부터 시작한다고 가정 | `page=1`은 11~20번째, 첫 10건 누락 | 첫 페이지는 `page=0` |

## 9. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| 조건에 `language` 추가 후 `combinations()`를 32가지로 확장 | `SolveSearchTest` 조합 테스트 32개 통과 |
| `minMinutes` 조건 추가, `minMinutes > maxMinutes`이면 400 응답 | `errors`에 조건 오류 메시지 |
| 정렬 매개변수 `sort=minutes` 추가 (허용 값 `id`, `minutes`만) | `minutes` 오름차순 결과, 그 외 값은 400 |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.solve.SolveSearchTest"` 실행, 생성 SQL 확인 | 2027-04-08 | 학습자 |
| 연습 과제 3개 | 2027-04-09 | 학습자 |
| [레슨 04. Spring Security와 JWT](04-security-jwt.md) | 2027-04-09 | 학습자 |
