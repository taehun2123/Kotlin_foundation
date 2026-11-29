package solvelog.solve

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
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

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        ex.body.setProperty("errors", ex.bindingResult.fieldErrors.associate { it.field to it.defaultMessage })
        return super.handleMethodArgumentNotValid(ex, headers, status, request)
    }
}
