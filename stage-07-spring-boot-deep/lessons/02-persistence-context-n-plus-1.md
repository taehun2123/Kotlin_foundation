# 레슨 02. 영속성 컨텍스트와 N+1

> **요약** (기준일 2026-11-29)
>
> - `Solve`에 복습 기록 `Review`(1:N)를 추가하고 응답에 `reviews`를 포함하면 지연 로딩으로 기록마다 SELECT가 실행됩니다. 기록 352건 기준 목록 조회 1건이 353회 쿼리입니다.
> - fetch join과 `@EntityGraph`는 1회, `default_batch_fetch_size=100`은 5회입니다. 페이지 조회에는 배치 조회를 사용합니다.
> - Hibernate 7.4.15는 fetch join 결과의 루트 엔티티 중복을 자동 제거하고, 컬렉션 fetch join과 `setMaxResults`를 하위 쿼리로 처리합니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | `GET /solves` 쿼리 수 | 1회 (fetch join) | 연관 추가 직후 353회, 6단계 1회 (연관 없음) |
> | 엔티티 | 2개 (`Solve`, `Review`) | 6단계 1개 |
> | 레슨 테스트 | `PersistenceContextTest` 6개, `NPlusOneTest` 2개, `LazyLoadingOutsideTransactionTest` 1개, 퀴즈 검증 2개 | 2026-11-29 통과 |
>
> **다음 작업**: 그림의 막대 4개 중 페이지 조회에 사용할 수 있는 방식 1개를 선택하고 4절 표로 확인하십시오.

![목록 조회 1건의 쿼리 수: 352건 기준](../images/02-query-count.svg)

## 1. 영속성 컨텍스트: 1차 캐시와 변경 감지

**1-1. 같은 트랜잭션 안에서 같은 id를 2회 조회하면 SELECT는 1회입니다.** 영속성 컨텍스트가 조회한 엔티티를 id별로 보관하고 두 번째 조회에서 같은 객체를 반환합니다(`assertSame` 통과). 트랜잭션이 끝나면 보관한 엔티티는 준영속 상태가 됩니다.

**1-2. 변경 감지 UPDATE는 flush 시점에 1회 실행됩니다.** 필드 2개(`result`, `memo`)를 바꾸고 flush하면 JDBC 문은 SELECT 1회, UPDATE 1회입니다. 6단계 [레슨 05](../../stage-06-spring-boot/lessons/05-jpa-entities.md) 5절의 동작과 같습니다.

| 동작 | 실행 JDBC 문 | 테스트 |
| --- | --- | --- |
| 같은 id `findByIdOrNull` 2회 | SELECT 1회 | `같은 트랜잭션의 같은 id 조회는 1차 캐시 사용, SELECT 1회` |
| 필드 2개 변경 후 flush | SELECT 1회, UPDATE 1회 | `변경 감지 UPDATE는 flush 시점 1회` |
| 트랜잭션 종료 후 `reviews` 접근 | `LazyInitializationException` | `LazyLoadingOutsideTransactionTest` |

## 2. 연관 엔티티 추가: Review 1:N

**2-1. [`Review.kt`](../src/main/kotlin/solvelog/solve/Review.kt)는 `@ManyToOne(fetch = LAZY)`로 `Solve`를 참조합니다.** 외래 키 컬럼은 `solve_id`입니다. `@ManyToOne`의 JPA 기본값은 즉시 로딩(EAGER)이므로 지연 로딩을 직접 지정합니다.

**2-2. [`Solve.kt`](../src/main/kotlin/solvelog/solve/Solve.kt)는 `reviews`를 클래스 본문에 선언합니다.** `@OneToMany`의 기본값은 지연 로딩입니다. `mappedBy = "solve"`는 외래 키 관리 주체가 `Review.solve`라는 표시이고, `cascade = [CascadeType.REMOVE]`는 풀이 기록 삭제 시 복습 기록을 함께 삭제합니다.

```kotlin
@OneToMany(mappedBy = "solve", cascade = [CascadeType.REMOVE])
@OrderBy("id")
val reviews: MutableList<Review> = mutableListOf()
```

**2-3. 응답 DTO에 `reviews`를 추가했습니다.** [`SolveDtos.kt`](../src/main/kotlin/solvelog/solve/SolveDtos.kt)의 `Solve.toResponse()`가 `reviews.map { it.toResponse() }`를 호출하는 시점이 지연 로딩 컬렉션 초기화 시점입니다. 복습 등록은 `POST /solves/{id}/reviews`(`{"result":"정답","minutes":15}`)입니다.

## 3. N+1 재현: 목록 1회, 기록마다 1회

**3-1. `findAll` 후 기록마다 `reviews`에 접근하면 SELECT가 1 + N회 실행됩니다.** 목록 SELECT 1회 뒤 `toResponse()`가 기록 352건의 컬렉션을 하나씩 초기화합니다. [`PersistenceContextTest.kt`](../src/test/kotlin/solvelog/solve/PersistenceContextTest.kt)의 `NPlusOneTest`가 `default_batch_fetch_size=1` 설정으로 이 상태를 재현합니다.

```sql
select ... from solve s1_0 order by s1_0.id                -- 1회
select ... from review r1_0 where r1_0.solve_id=?          -- 352회
```

**3-2. 쿼리 수는 Hibernate 통계로 측정합니다.** 테스트 전용 설정 파일 `src/test/resources/config/application.properties`에서 `hibernate.generate_statistics=true`를 지정했습니다. `config/` 위치의 파일은 main의 `application.properties`를 대체하지 않고 같은 키만 덮어씁니다. 측정 값은 `Statistics.prepareStatementCount`입니다.

## 4. 해결 방법 3가지: fetch join, @EntityGraph, 배치 조회

**4-1. 세 방법의 쿼리 수와 적용 조건은 아래와 같습니다.** 측정 조건은 기록 352건, 기록마다 복습 1건입니다.

| 방법 | 코드 | 쿼리 수 | 페이지 조회 |
| --- | --- | --- | --- |
| JPQL fetch join | `@Query("select s from Solve s left join fetch s.reviews order by s.id")` | 1 | 컬렉션 fetch join과 함께 사용하지 않음 |
| `@EntityGraph` | `@EntityGraph(attributePaths = ["reviews"])` 메서드 이름 쿼리 | 1 | fetch join과 같은 제약 |
| 배치 조회 크기 | `spring.jpa.properties.hibernate.default_batch_fetch_size=100` | 1 + ceil(N / 100) = 5 | 사용 가능 (레슨 03 검색 API) |

**4-2. [`SolveRepository.kt`](../src/main/kotlin/solvelog/solve/SolveRepository.kt)는 목록에 fetch join, 강의별 목록에 `@EntityGraph`를 사용합니다.** 배치 조회 크기는 `application.properties`의 전역 설정이므로 지연 로딩이 남아 있는 경로(단건 조회, 검색, 최근 기록)에 모두 적용됩니다.

**4-3. 배치 조회는 지연 로딩 컬렉션을 `IN` 조건으로 최대 100건씩 초기화합니다.** 352건은 100, 100, 100, 52건으로 4회입니다.

```sql
select ... from review r1_0 where r1_0.solve_id in (?, ?, ..., ?)   -- 100개씩
```

## 5. Hibernate 7.4 동작: 중복 제거, 하위 쿼리 페이지 처리

**5-1. fetch join 결과는 `distinct` 없이 루트 엔티티 기준으로 중복이 제거됩니다.** SQL 결과 행은 `solve`와 `review`의 조인 행이므로 복습 2건인 기록은 2행입니다. Hibernate 6부터 엔티티 결과의 중복 행을 자동으로 제거하므로 `findAllWithReviews()` 결과 크기는 기록 수 352와 같습니다(`QuizAnswersTest` 레슨 02 퀴즈).

**5-2. 컬렉션 fetch join에 `setMaxResults(5)`를 지정하면 루트 엔티티 하위 쿼리로 페이지 처리합니다.** Hibernate 6 문서와 자료에 있는 메모리 페이지 처리 경고 `HHH90003004`는 출력되지 않았습니다. 2026-11-29 H2 로그의 SQL은 아래와 같고 쿼리는 1회입니다.

```sql
select ... from (select ... from solve s1_0 order by s1_0.id offset ? rows fetch first ? rows only) s
  left join review r1_0 on ...
```

**5-3. 하위 쿼리 처리는 H2 로그로 확인한 동작입니다.** PostgreSQL의 SQL 형태는 확인하지 않았습니다. 검색 API는 이 동작에 의존하지 않고 배치 조회를 사용합니다.

## 6. 측정 비교: 요청 1건당 쿼리 수

**6-1. 쿼리 수는 `PersistenceContextTest`, `NPlusOneTest`, `SolveApiTest`의 단정문으로 검증합니다.** 응답 시간은 `./gradlew :stage-07-spring-boot-deep:measure`의 출력입니다.

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| `GET /solves` 쿼리 수 | 353회 (연관 추가 직후, 지연 로딩) | 1회 (fetch join) | 기록 352건 (1단계 27, 2~4단계 325), 기록마다 복습 1건 |
| 지연 로딩 경로 쿼리 수 | 353회 (배치 조회 크기 1) | 5회 (배치 조회 크기 100) | 같은 데이터, `findAll` 후 `toResponse` |
| `GET /solves?lecture=0x09` 쿼리 수 | 1회 (6단계, 연관 없음) | 1회 (`@EntityGraph`) | 같은 데이터 |
| `GET /solves` 응답 시간 p95 | 1.47~1.76 ms (6단계, 복습 없음, 인증 없음) | 1.77~2.06 ms (복습 352건 포함, JWT 검증) | JDK 17.0.14, Apple M4 Pro, H2 메모리, 예열 200회 후 순차 1000회, 3회 반복 |

**6-2. 6단계 기준값은 이 단계 시작 시점(6단계 코드 복사 직후)에 같은 측정 방법으로 기록했습니다.** 응답 본문에 복습 352건이 추가되고 레슨 04의 JWT 검증이 추가되었으므로 응답 시간은 쿼리 수만의 비교가 아닙니다.

## 7. Java Spring과 비교: 연관 매핑, 조회 결과

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 컬렉션 필드 | `private List<Review> reviews = new ArrayList<>();` | `val reviews: MutableList<Review> = mutableListOf()` |
| 인자 없는 생성자로 생성한 엔티티의 컬렉션 | 필드 초기화 실행 | `plugin.jpa` 생성자는 초기화 미실행, Hibernate가 컬렉션 대입 |
| fetch join 메서드 | 같은 `@Query` | 같은 `@Query`, 여러 줄 문자열은 `"""` |
| 결과 변환 | `stream().map(...).toList()` | `map { it.toResponse() }` |

## 8. 퀴즈

**Q1.** 배치 조회 크기 1, 기록 352건, 기록마다 복습 1건일 때 `findAll(Sort.by("id"))` 후 모든 기록의 `reviews`에 접근하면 쿼리는 몇 회입니까?

<details><summary>정답</summary>

353회입니다. 목록 1회와 기록마다 복습 조회 1회입니다.

</details>

**Q2.** 같은 조건에서 `default_batch_fetch_size=100`이면 쿼리는 몇 회입니까?

<details><summary>정답</summary>

5회입니다. 목록 1회와 `IN` 조건 복습 조회 4회(100, 100, 100, 52건)입니다.

</details>

**Q3.** 기록 1건에 복습이 2건일 때 Hibernate 7에서 `distinct` 없는 fetch join 결과 리스트에 그 기록은 몇 번 나타납니까?

<details><summary>정답</summary>

1번입니다. Hibernate 6부터 엔티티 결과의 중복 행을 자동으로 제거합니다. 352건 데이터에서 결과 크기는 352입니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `open-in-view=false`에서 트랜잭션 밖으로 반환한 엔티티의 컬렉션 접근 | `LazyInitializationException` | Service 트랜잭션 안에서 DTO로 변환 |
| 응답 변환 함수에서 지연 로딩 컬렉션을 목록 전체에 접근 | 기록 수 + 1회 쿼리 | fetch join, `@EntityGraph`, 배치 조회 크기 |
| JPQL 일괄 삭제 `delete from Solve s where ...` | `cascade REMOVE` 미적용, 외래 키 위반 (`Referential integrity constraint violation`) | `repository.delete(entity)` 또는 복습 기록 먼저 삭제 |
| `@ManyToOne` 지연 로딩 미지정 | JPA 기본값 EAGER, 복습 조회 시 `Solve` 함께 조회 | `fetch = FetchType.LAZY` |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `Solve.reviews`에 `@BatchSize(size = 10)` 추가 후 `NPlusOneTest` 실행 | 첫 테스트 쿼리 수 37회 (1 + 36), 단정문 실패 확인 후 원복 |
| `SolveRepository`에 `@EntityGraph(attributePaths = ["reviews"]) fun findAllByOrderById(): List<Solve>` 추가, 쿼리 수 테스트 작성 | 352건 기준 1회 |
| `Review`의 `fetch = FetchType.LAZY` 제거 후 `reviewRepository.findById` SQL 확인 | `review` 조회와 함께 `solve` 조회 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.solve.*Persistence*" --tests "solvelog.solve.NPlusOneTest"` 실행, SQL 로그 확인 | 2027-04-07 | 학습자 |
| 연습 과제 3개 | 2027-04-08 | 학습자 |
| [레슨 03. 동적 쿼리](03-dynamic-query.md) | 2027-04-08 | 학습자 |
