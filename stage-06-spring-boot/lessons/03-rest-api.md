# 레슨 03. REST API

> **요약** (기준일 2026-11-29)
>
> - 요청 1건은 핸들러 선택, JSON 변환, 입력 검증, Controller, Service, 응답 변환의 6단계로 처리
> - 필수 여부는 Kotlin 타입으로 결정: non-null 필드 누락은 변환 단계에서 400, `String?` 매개변수는 선택 항목
> - 검증 어노테이션은 `@field:`로 대상 지정, Kotlin 2.4.21 기본 규칙도 생성자 매개변수와 필드 양쪽에 적용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | API | 6개 (`/solves` 5, `/stats/lectures` 1) | 단계 README 2절 스펙 |
> | 요청 필드 제약 | 7개 | `SolveCreateRequest` 필드 7개 |
> | 응답 상태 코드 | 200, 201, 204, 400, 404 | 오류 형식은 레슨 04 |
> | Controller 테스트 | 9개 | `@WebMvcTest`, Service는 목 객체 |
>
> **다음 작업**: 그림의 6단계 중 2단계와 3단계의 실패 응답 차이를 2절 표로 확인하십시오.

![POST /solves 요청 처리 단계](../images/03-request-flow.svg)

## 1. API 6개: 경로, 메서드, 상태 코드

**1-1. 단계 README 2절의 API 6개를 Controller 2개로 구현했습니다.** 코드는 [`SolveController.kt`](../src/main/kotlin/solvelog/solve/SolveController.kt)에 있습니다.

| 메서드 | 경로 | 기능 | 성공 응답 | Controller 함수 |
| --- | --- | --- | --- | --- |
| POST | `/solves` | 풀이 기록 등록 | 201, 생성된 기록 | `SolveController.create` |
| GET | `/solves?lecture=0x09` | 목록, `lecture` 생략 시 전체 | 200, id 순서 목록 | `SolveController.list` |
| GET | `/solves/{id}` | 단건 조회 | 200 | `SolveController.get` |
| PATCH | `/solves/{id}` | 결과, 메모 수정 | 200, 수정된 기록 | `SolveController.update` |
| DELETE | `/solves/{id}` | 삭제 | 204, 본문 없음 | `SolveController.delete` |
| GET | `/stats/lectures` | 강의별 풀이 수, 평균 소요 시간 | 200, 강의 id 순서 | `StatsController.lectures` |

**1-2. 요청 필드와 검증 규칙은 아래와 같습니다.** `language`는 스펙에 없던 필드이고 기본값은 `"C++17"`입니다. 1단계 Kotlin 풀이는 `"Kotlin"`을 지정하십시오.

| 필드 | 타입 | 생략 시 | 검증 |
| --- | --- | --- | --- |
| `problemId` | `Int` | 400 | 1000 이상 |
| `lecture` | `String` | 400 | `0x00`~`0x1F`, `A`~`E` |
| `category` | `String` | 400 | 연습, 필수, 권장, 응용 중 하나 |
| `result` | `String` | 400 | 정답, 오답, 시간 초과 중 하나 |
| `minutes` | `Int` | 400 | 1 이상 |
| `memo` | `String?` | null | 1,000자 이하 |
| `language` | `String` | `"C++17"` | 1~20자 |

**1-3. 응답은 요청 필드에 `id`, `createdAt`을 더한 9개 필드입니다.** `createdAt`은 UTC ISO-8601 문자열(`2026-11-29T07:44:57.064771Z`)입니다.

## 2. 요청 1건 추적: POST /solves 6단계

**2-1. 그림의 요청 1건을 단계별로 따라가면 아래 표와 같습니다.** 2단계와 3단계에서 실패하면 Controller 함수는 실행되지 않습니다.

| 단계 | 처리 객체 | 이 요청의 결과 | 실패 시 응답 |
| --- | --- | --- | --- |
| 1. 핸들러 선택 | `DispatcherServlet` | POST, `/solves`로 `SolveController.create` 선택 | 경로 없음 404, 메서드 불일치 405 |
| 2. JSON 변환 | Jackson 3, Kotlin 모듈 | `SolveCreateRequest(memo = null, language = "C++17")` | 400 `Failed to read request` |
| 3. 입력 검증 | `@Valid`, Hibernate Validator | 제약 7개 통과 | 400 `Invalid request content.`, `errors` |
| 4. Controller | `SolveController.create` | `service.create(request)` 호출 | |
| 5. Service, JPA | `SolveService`, `SolveRepository` | `createdAt` 설정, INSERT, id 1 할당 | |
| 6. 응답 변환 | `toResponse()`, Jackson | `SolveResponse`를 JSON으로 직렬화, 201 | |

## 3. Controller 매핑: 어노테이션 7종

**3-1. Controller는 HTTP 요청을 Service 호출로 변환하는 역할만 담당합니다.** 비즈니스 규칙과 트랜잭션은 Service에 있습니다.

```kotlin
@RestController
@RequestMapping("/solves")
class SolveController(private val service: SolveService) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: SolveCreateRequest): SolveResponse = service.create(request)

    @GetMapping
    fun list(@RequestParam lecture: String?): List<SolveResponse> = service.list(lecture)
    ...
}
```

| 어노테이션 | 역할 |
| --- | --- |
| `@RestController` | 반환값을 JSON 본문으로 직렬화하는 Controller 등록 |
| `@RequestMapping("/solves")` | 클래스 공통 경로 |
| `@PostMapping`, `@GetMapping`, `@PatchMapping`, `@DeleteMapping` | HTTP 메서드별 함수 지정 |
| `@ResponseStatus(HttpStatus.CREATED)` | 성공 상태 코드 지정 (기본 200) |
| `@RequestBody` | 요청 본문 JSON을 매개변수 객체로 변환 |
| `@PathVariable` | 경로의 `{id}`를 `Long`으로 변환 |
| `@RequestParam` | 쿼리 문자열 값 |

**3-2. `@RequestParam`의 필수 여부는 Kotlin 타입으로 결정됩니다.** `lecture: String?`은 생략할 수 있고 생략 시 null이 전달됩니다. `lecture: String`으로 선언하면 생략한 요청은 400입니다. Java의 `@RequestParam(required = false)`와 같은 결과입니다.

## 4. 요청 DTO: Kotlin 타입과 JSON 변환

**4-1. 요청 DTO는 data class이고 필수 여부와 기본값을 생성자에 선언합니다.** 코드는 [`SolveDtos.kt`](../src/main/kotlin/solvelog/solve/SolveDtos.kt)에 있습니다.

```kotlin
data class SolveCreateRequest(
    @field:Min(1000, message = "1000 이상이어야 합니다")
    val problemId: Int,
    @field:Pattern(regexp = LECTURE_PATTERN, message = "0x00~0x1F, A~E 중 하나여야 합니다")
    val lecture: String,
    ...
    @field:Size(max = 1000, message = "1000자 이하여야 합니다")
    val memo: String? = null,
    @field:Size(min = 1, max = 20, message = "1~20자여야 합니다")
    val language: String = "C++17",
)
```

**4-2. non-null 필드를 생략하면 검증 단계 전에 400입니다.** Kotlin 모듈이 필수 생성자 속성 누락(`Missing required creator property 'problemId'`)을 감지하므로 Java의 `@NotNull`이 필요 없습니다. 응답에는 `errors` 필드가 없고 `detail`은 `Failed to read request`입니다. `{"problemId": null}`도 같은 400입니다. Jackson 3은 기본 설정에서 기본형 필드의 null을 거부합니다.

**4-3. `@Pattern`은 문자열 전체 일치로 검사합니다.** `0x[01][0-9A-F]|[A-E]`에 `"0x09 "`(뒤 공백)는 불일치입니다. 정규식에 `^`, `$`를 쓰지 않아도 됩니다.

**4-4. PATCH 요청 DTO는 모든 필드가 null 가능 타입입니다.** `SolveUpdateRequest(result: String? = null, memo: String? = null)`에서 null 필드는 변경하지 않습니다. 따라서 `{"memo": null}`은 메모를 지우지 않습니다. 메모를 비우려면 `{"memo": ""}`를 전송하십시오.

## 5. 검증 어노테이션 적용 대상: @field:

**5-1. Bean Validation은 필드와 getter의 어노테이션을 검사하고 생성자 매개변수의 어노테이션은 검사하지 않습니다.** Kotlin 생성자 프로퍼티 1개는 생성자 매개변수, 필드, getter로 컴파일되므로 어노테이션 위치를 지정해야 합니다. 2026-11-29에 Hibernate Validator로 `problemId = 999`를 검증한 결과입니다.

| 선언 | 바이트코드의 어노테이션 위치 | 위반 수 |
| --- | --- | --- |
| `@field:Min(1000)` | 필드 | 1 |
| `@Min(1000)` (대상 생략, Kotlin 2.4.21 기본 규칙) | 생성자 매개변수, 필드 | 1 |
| `@param:Min(1000)` | 생성자 매개변수 | 0 |
| `@Min(1000)` (대상 생략, `-Xannotation-default-target=first-only`) | 생성자 매개변수 | 0 |

**5-2. 이 모듈은 `@field:`를 명시합니다.** 대상 생략 시의 위치는 컴파일러 규칙에 따라 다릅니다. 표의 4행은 대상 생략 시 첫 번째 적용 가능 대상(생성자 매개변수)만 선택하는 이전 규칙이고, Kotlin 2.4.21에서 이 옵션을 지정하면 `disables a stable language feature` 경고가 출력됩니다. 이전 규칙 기준으로 작성된 자료와 코드는 `@field:` 없이 검증이 실행되지 않습니다.

**5-3. 검증 메시지는 `message` 속성으로 지정했습니다.** 기본 메시지는 요청의 `Accept-Language`와 서버 로캘에 따라 언어가 달라지므로 테스트에서 문자열을 비교할 수 없습니다.

## 6. 응답 DTO: 엔티티를 직접 반환하지 않는 이유

**6-1. Service는 엔티티를 `SolveResponse`로 변환하여 반환합니다.** 변환 함수는 확장 함수 `fun Solve.toResponse()`입니다. 엔티티에 필드를 추가해도 응답 형식은 `SolveResponse`를 수정할 때만 바뀝니다.

**6-2. 지연 로딩 프록시 엔티티를 JSON으로 직렬화하면 내부 필드가 응답에 포함됩니다.** 2026-11-29에 `getReference`로 얻은 `Solve` 프록시를 Jackson 3로 직렬화한 결과에 `"hibernateLazyInitializer":{}`가 포함되었고, 직렬화 중 프록시 초기화 SELECT가 실행되었습니다.

## 7. Java Spring과 비교: 필수 여부, 기본값, 검증 위치

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 요청 DTO | record 또는 클래스, `@NotNull` | data class, non-null 타입 |
| 선택 쿼리 매개변수 | `@RequestParam(required = false) String lecture` | `@RequestParam lecture: String?` |
| 생략 필드 기본값 | 생성자 안 null 검사 | 매개변수 기본값 `= "C++17"` |
| 검증 어노테이션 위치 | 필드 또는 record 구성 요소 | `@field:` 지정 |
| 엔티티를 DTO로 변환 | 정적 팩토리 `SolveResponse.from(solve)` | 확장 함수 `solve.toResponse()` |

## 8. 퀴즈

**Q1.** `{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30}`을 POST하면 응답의 `memo`, `language`는 무엇입니까?

<details><summary>정답</summary>

`memo`는 null, `language`는 `"C++17"`입니다. 상태 코드는 201입니다. 생략한 필드에 data class 기본값이 적용됩니다.

</details>

**Q2.** `@RequestParam lecture: String`(null 불가)으로 선언한 함수에 `lecture` 없이 요청하면 상태 코드는 무엇입니까?

<details><summary>정답</summary>

400입니다. `String?`으로 선언하면 200이고 `lecture`에 null이 전달됩니다.

</details>

**Q3.** Kotlin 2.4.21에서 `data class DefaultTarget(@Min(1000) val problemId: Int)`의 `problemId = 999`는 검증 위반입니까?

<details><summary>정답</summary>

위반입니다(위반 1개). Kotlin 2.4.21의 기본 규칙은 대상을 생략한 어노테이션을 생성자 매개변수와 필드 양쪽에 적용하므로 필드의 `@Min`이 검사됩니다. `@param:Min`이면 위반 0개입니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `@RequestBody` 앞 `@Valid` 누락 | 검증 미실행, 잘못된 값으로 Controller 실행 (200) | `@Valid @RequestBody` |
| POST 함수에 `@ResponseStatus` 미지정 | 201 대신 200 | `@ResponseStatus(HttpStatus.CREATED)` |
| 검증 어노테이션에 `@param:` 지정 | 검증 미실행 | `@field:` |
| 엔티티를 응답으로 직접 반환 | 응답에 `hibernateLazyInitializer` 필드, 엔티티 변경이 API 형식 변경으로 연결 | 응답 DTO와 `toResponse()` |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `GET /solves`에 `result` 쿼리 매개변수(`String?`) 추가 | `?result=오답`은 오답 기록만, 생략 시 전체 반환 |
| POST 응답을 `ResponseEntity.created(URI.create("/solves/$id"))`로 변경 | 201, `Location: /solves/{id}` 헤더 |
| `minutes`에 `@field:Max(600)` 추가 | `minutes: 601` 요청 시 400, `errors.minutes` 표시 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `bootRun` 실행 후 1-1절 API 6개를 curl로 호출 | 2027-03-25 | 학습자 |
| 연습 과제 3개, `SolveControllerTest`에 테스트 추가 | 2027-03-26 | 학습자 |
| [레슨 04. 예외 처리](04-exception-handling.md) | 2027-03-28 | 학습자 |
