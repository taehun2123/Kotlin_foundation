package solvelog.solve

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.validation.method.ParameterErrors
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

// 오류 응답 형식: RFC 9457 ProblemDetail
// - 상속 이유: 요청 본문 파싱 실패, 경로 변수 타입 오류 등 Spring MVC 예외도 같은 형식으로 응답
@RestControllerAdvice
class ApiExceptionHandler : ResponseEntityExceptionHandler() {
    @ExceptionHandler(SolveNotFoundException::class)
    fun handleNotFound(e: SolveNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message).apply {
            title = "풀이 기록 없음"
        }

    @ExceptionHandler(CsvLineException::class)
    fun handleCsvLine(e: CsvLineException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message).apply {
            title = "CSV 형식 오류"
            setProperty("line", e.line)
        }

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        ex.body.setProperty("errors", ex.bindingResult.fieldErrors.associate { it.field to it.defaultMessage })
        return super.handleMethodArgumentNotValid(ex, headers, status, request)
    }

    // 레슨 03: 매개변수에 @Min, @Max가 있으면 Spring MVC 메서드 검증 실행
    // - 예외 종류: MethodArgumentNotValidException 대신 HandlerMethodValidationException
    // - errors 키: @Valid 객체는 필드 이름, 단순 매개변수는 매개변수 이름
    override fun handleHandlerMethodValidationException(
        ex: HandlerMethodValidationException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val errors = ex.parameterValidationResults.flatMap { result ->
            if (result is ParameterErrors) {
                result.fieldErrors.map { it.field to it.defaultMessage }
            } else {
                result.resolvableErrors.map { result.methodParameter.parameterName to it.defaultMessage }
            }
        }
        ex.body.setProperty("errors", errors.toMap())
        return super.handleHandlerMethodValidationException(ex, headers, status, request)
    }
}
