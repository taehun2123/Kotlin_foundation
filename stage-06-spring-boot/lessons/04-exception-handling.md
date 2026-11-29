# 레슨 04. 예외 처리

> **요약** (기준일 2026-11-29)
>
> - Service는 도메인 예외(`SolveNotFoundException`)만 발생시키고, `@RestControllerAdvice`가 RFC 9457 `ProblemDetail`로 변환
> - `ResponseEntityExceptionHandler` 상속으로 Spring MVC 예외(400, 404, 405, 415)도 같은 형식으로 응답
> - 검증 실패 응답에는 확장 필드 `errors`(필드 이름, 메시지)를 추가
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 오류 응답 Content-Type | `application/problem+json` | 성공 응답 `application/json` |
> | 직접 처리 예외 | 1종 (`SolveNotFoundException`) | 상속으로 처리되는 Spring MVC 예외 6종 확인 |
> | 응답 필드 | `detail`, `status`, `title`, 검증 실패 시 `errors` | `type`(기본값 `about:blank`), `instance`는 응답에서 생략 |
> | 예외 처리 코드 | 1개 파일, 33줄 | [`ApiExceptionHandler.kt`](../src/main/kotlin/solvelog/solve/ApiExceptionHandler.kt) |
>
> **다음 작업**: 그림의 빨간 점선을 따라 예외가 Controller 밖으로 전파되는 순서를 2절 표와 비교하십시오.

![GET /solves/99 예외 처리 경로](../images/04-exception-flow.svg)

## 1. 오류 응답 형식: ProblemDetail

**1-1. 오류 응답은 RFC 9457 형식의 `ProblemDetail` 객체로 작성합니다.** Spring Framework 7의 `org.springframework.http.ProblemDetail`이 표준 필드 5개를 제공합니다. 2026-11-29 `bootRun` 응답에는 값이 있는 필드 3개만 포함되었습니다.

| 필드 | 의미 | 이 모듈 응답 |
| --- | --- | --- |
| `type` | 오류 종류 URI | 생략 (기본값 `about:blank`) |
| `title` | 오류 종류 요약 | `풀이 기록 없음`, `Bad Request` 등 |
| `status` | HTTP 상태 코드 | 404, 400 등 |
| `detail` | 이번 요청의 오류 설명 | `id 99 풀이 기록이 없습니다.` |
| `instance` | 오류가 발생한 요청 URI | 생략 |

```text
$ curl -i localhost:8080/solves/99
HTTP/1.1 404
Content-Type: application/problem+json

{"detail":"id 99 풀이 기록이 없습니다.","status":404,"title":"풀이 기록 없음"}
```

**1-2. 표준 필드 외의 값은 `setProperty`로 추가합니다.** 추가한 속성은 JSON 최상위 필드로 직렬화됩니다. 이 모듈은 검증 실패 응답에 `errors`를 추가합니다(5절).

## 2. 예외 흐름 추적: GET /solves/99

**2-1. 그림의 요청 1건을 단계별로 따라가면 아래 표와 같습니다.** 예외는 발생 위치에서 처리하지 않고 Controller 밖까지 전파된 뒤 1곳에서 응답으로 변환됩니다.

| 단계 | 위치 | 처리 |
| --- | --- | --- |
| 1 | `SolveController.get(99)` | `service.get(99)` 호출 |
| 2 | `SolveService.find(99)` | `repository.findByIdOrNull(99)` 결과 null |
| 3 | `SolveService.find(99)` | `?: throw SolveNotFoundException(99)` |
| 4 | `DispatcherServlet` | Controller 밖으로 전파된 예외를 `ExceptionHandlerExceptionResolver`에 전달 |
| 5 | `ApiExceptionHandler.handleNotFound` | 예외 타입이 일치하는 `@ExceptionHandler` 실행, `ProblemDetail` 반환 |
| 6 | Jackson | `ProblemDetail.status` 404로 응답, `application/problem+json` 직렬화 |

## 3. 도메인 예외와 핸들러: Service는 HTTP를 모름

**3-1. 도메인 예외는 HTTP 상태 코드를 포함하지 않습니다.** [`SolveService.kt`](../src/main/kotlin/solvelog/solve/SolveService.kt)의 예외 클래스는 선언 1행으로 작성합니다. Service는 Spring Web 타입에 의존하지 않으므로 [`SolveServiceTest.kt`](../src/test/kotlin/solvelog/solve/SolveServiceTest.kt)는 웹 계층 없이 예외 타입과 메시지만 검증합니다.

```kotlin
class SolveNotFoundException(val id: Long) : RuntimeException("id ${id} 풀이 기록이 없습니다.")

private fun find(id: Long): Solve = repository.findByIdOrNull(id) ?: throw SolveNotFoundException(id)
```

**3-2. 상태 코드와 응답 형식은 [`ApiExceptionHandler.kt`](../src/main/kotlin/solvelog/solve/ApiExceptionHandler.kt)에서 결정합니다.** `@RestControllerAdvice`는 모든 Controller에 적용되는 예외 처리 Bean입니다. `ProblemDetail`을 반환하면 `status` 값이 HTTP 상태 코드가 됩니다.

```kotlin
@RestControllerAdvice
class ApiExceptionHandler : ResponseEntityExceptionHandler() {
    @ExceptionHandler(SolveNotFoundException::class)
    fun handleNotFound(e: SolveNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message).apply {
            title = "풀이 기록 없음"
        }
    ...
}
```

## 4. ResponseEntityExceptionHandler 상속: Spring MVC 예외 6종

**4-1. Spring MVC가 요청 처리 중 발생시키는 예외도 같은 `ProblemDetail` 형식으로 응답합니다.** `ResponseEntityExceptionHandler`는 Spring MVC 표준 예외의 `@ExceptionHandler`를 미리 선언한 클래스입니다. 2026-11-29 테스트와 `bootRun`에서 확인한 응답은 아래와 같습니다.

| 요청 | 예외 | 상태 | `detail` |
| --- | --- | --- | --- |
| `problemId` 누락 본문 | `HttpMessageNotReadableException` | 400 | `Failed to read request` |
| 검증 실패 본문 | `MethodArgumentNotValidException` | 400 | `Invalid request content.` |
| `GET /solves/abc` | `MethodArgumentTypeMismatchException` | 400 | `Failed to convert 'id' with value: 'abc'` |
| `DELETE /stats/lectures` | `HttpRequestMethodNotSupportedException` | 405 | `Method 'DELETE' is not supported.` |
| `Content-Type: text/plain` 본문 | `HttpMediaTypeNotSupportedException` | 415 | `Content-Type 'text/plain;charset=UTF-8' is not supported.` |
| `GET /nothing` | `NoResourceFoundException` | 404 | `No static resource nothing.` |

**4-2. 상속하지 않으면 표의 예외는 Spring Boot 기본 오류 응답으로 처리됩니다.** 2026-11-29에 상속을 제거하고 `bootRun`으로 확인한 결과, 같은 서버의 오류 응답 형식이 2종으로 나뉘었습니다. 클라이언트는 두 형식을 모두 처리해야 합니다.

| 요청 | Content-Type | 본문 |
| --- | --- | --- |
| `GET /solves/abc` | `application/json` | `{"timestamp":"...","status":400,"error":"Bad Request","path":"/solves/abc"}` |
| `GET /solves/99` | `application/problem+json` | `{"detail":"id 99 풀이 기록이 없습니다.","status":404,"title":"풀이 기록 없음"}` |

## 5. 검증 오류 확장: errors 필드

**5-1. 검증 실패 응답에 필드별 메시지를 추가하려면 `handleMethodArgumentNotValid`를 재정의합니다.** 예외 객체의 `body`가 응답 `ProblemDetail`이므로 속성을 추가한 뒤 상위 클래스 처리를 그대로 호출합니다.

```kotlin
override fun handleMethodArgumentNotValid(
    ex: MethodArgumentNotValidException,
    headers: HttpHeaders,
    status: HttpStatusCode,
    request: WebRequest,
): ResponseEntity<Any>? {
    ex.body.setProperty("errors", ex.bindingResult.fieldErrors.associate { it.field to it.defaultMessage })
    return super.handleMethodArgumentNotValid(ex, headers, status, request)
}
```

**5-2. 2026-11-29 `bootRun`에서 필드 5개가 잘못된 요청의 응답은 아래와 같습니다.** `errors`의 필드 순서는 검증기 실행 순서에 따라 달라지므로 테스트는 필드 이름으로 값을 비교합니다.

```text
$ curl -i -X POST localhost:8080/solves -H 'Content-Type: application/json' \
  -d '{"problemId":999,"lecture":"0x20","category":"기본","result":"맞음","minutes":0}'
HTTP/1.1 400
Content-Type: application/problem+json

{"detail":"Invalid request content.","status":400,"title":"Bad Request",
 "errors":{"minutes":"1 이상이어야 합니다","result":"정답, 오답, 시간 초과 중 하나여야 합니다",
 "lecture":"0x00~0x1F, A~E 중 하나여야 합니다","problemId":"1000 이상이어야 합니다",
 "category":"연습, 필수, 권장, 응용 중 하나여야 합니다"}}
```

## 6. Java Spring과 비교: 예외 선언, null 처리

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 예외 클래스 | `class X extends RuntimeException`, 생성자 직접 작성 | `class X(val id: Long) : RuntimeException("...")` 1행 |
| 없는 값 처리 | `findById(id).orElseThrow(() -> new X(id))` | `findByIdOrNull(id) ?: throw X(id)` |
| checked exception | `throws` 선언 필요 | 선언 없음 (롤백 규칙은 [7단계](../../stage-07-spring-boot-deep/README.md) 레슨 01) |
| 응답 객체 수정 | `ProblemDetail pd = ...; pd.setTitle(...)` | `ProblemDetail...apply { title = ... }` |

## 7. 퀴즈

**Q1.** `GET /solves/99`(없는 id) 응답의 `Content-Type`과 `title`은 무엇입니까?

<details><summary>정답</summary>

`application/problem+json`, `풀이 기록 없음`입니다. 상태 코드는 404입니다.

</details>

**Q2.** `GET /solves/abc`의 상태 코드와 `detail`은 무엇입니까?

<details><summary>정답</summary>

400, `Failed to convert 'id' with value: 'abc'`입니다. 경로 변수 `abc`를 `Long`으로 변환하지 못해 `MethodArgumentTypeMismatchException`이 발생하고, 상속한 `ResponseEntityExceptionHandler`가 처리합니다.

</details>

**Q3.** `Content-Type: text/plain`으로 `POST /solves`를 요청하면 상태 코드는 무엇입니까?

<details><summary>정답</summary>

415입니다. `title`은 `Unsupported Media Type`입니다. `@RequestBody`가 변환할 수 있는 형식은 JSON이므로 Controller 함수는 실행되지 않습니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `@ExceptionHandler(Exception::class)` 1개로 모든 예외를 500 처리 | 경로 변수 타입 오류 같은 400 요청도 500 응답 | 구체 예외별 처리, `ResponseEntityExceptionHandler` 상속 |
| 없는 기록에 null 반환 (`SolveResponse?`) | 200, 빈 본문 | 도메인 예외로 404 응답 |
| 상속 후 `@ExceptionHandler(MethodArgumentNotValidException::class)` 추가 선언 | `IllegalStateException`, `Ambiguous @ExceptionHandler method mapped` | `handleMethodArgumentNotValid` 재정의 |

## 9. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| 같은 `problemId`, `lecture`의 정답 기록이 있으면 `DuplicateSolveException` 발생, 핸들러 추가 | 두 번째 POST 409, `title` "중복 풀이 기록" |
| `handleNotFound`에서 `type = URI.create("https://solvelog.example/errors/solve-not-found")` 지정 | 404 응답에 `type` 필드 표시 |
| `handleHttpMessageNotReadable` 재정의로 누락 필드 이름을 `detail`에 포함 | `problemId` 누락 시 `detail`에 `problemId` 포함 |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 4-1절 요청 6개를 curl로 실행, 응답 비교 | 2027-03-27 | 학습자 |
| 연습 과제 3개, `SolveControllerTest`에 테스트 추가 | 2027-03-28 | 학습자 |
| [레슨 05. JPA와 Kotlin 엔티티](05-jpa-entities.md) | 2027-03-31 | 학습자 |
