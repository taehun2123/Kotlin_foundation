package solvelog.solve

import io.mockk.clearMocks
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import java.time.Instant

// @WebMvcTest 컨텍스트의 SolveService 대체 Bean
// - springmockk 없이 MockK 목을 Bean으로 등록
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
    private val saved = SolveResponse(1, 1926, "0x09", "필수", "정답", 30, null, "C++17", Instant.parse("2027-03-22T00:00:00Z"))

    // 컨텍스트 캐시로 목 객체가 테스트 간 공유되므로 매 테스트 초기화
    @BeforeEach
    fun resetMock() = clearMocks(service)

    @Test
    fun `POST 정상 요청은 201과 생성된 기록 반환`() {
        every { service.create(any()) } returns saved

        mockMvc.post("/solves") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.id") { value(1) }
            jsonPath("$.createdAt") { value("2027-03-22T00:00:00Z") }
        }
        // memo, language 생략 시 data class 기본값 적용
        verify { service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", 30, memo = null, language = "C++17")) }
    }

    @Test
    fun `검증 실패는 400 ProblemDetail과 필드별 오류`() {
        mockMvc.post("/solves") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"problemId":999,"lecture":"0x20","category":"기본","result":"맞음","minutes":0,"language":""}"""
        }.andExpect {
            status { isBadRequest() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
            jsonPath("$.title") { value("Bad Request") }
            jsonPath("$.detail") { value("Invalid request content.") }
            jsonPath("$.errors.problemId") { value("1000 이상이어야 합니다") }
            jsonPath("$.errors.lecture") { value("0x00~0x1F, A~E 중 하나여야 합니다") }
            jsonPath("$.errors.category") { value("연습, 필수, 권장, 응용 중 하나여야 합니다") }
            jsonPath("$.errors.result") { value("정답, 오답, 시간 초과 중 하나여야 합니다") }
            jsonPath("$.errors.minutes") { value("1 이상이어야 합니다") }
            jsonPath("$.errors.language") { value("1~20자여야 합니다") }
        }
        verify(exactly = 0) { service.create(any()) }
    }

    @Test
    fun `memo 1001자는 400, 1000자는 통과`() {
        every { service.create(any()) } returns saved
        val body = { memo: String ->
            """{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":"$memo"}"""
        }

        mockMvc.post("/solves") { contentType = MediaType.APPLICATION_JSON; content = body("a".repeat(1001)) }
            .andExpect { status { isBadRequest() }; jsonPath("$.errors.memo") { value("1000자 이하여야 합니다") } }
        mockMvc.post("/solves") { contentType = MediaType.APPLICATION_JSON; content = body("a".repeat(1000)) }
            .andExpect { status { isCreated() } }
    }

    @Test
    fun `non-null 필드 누락은 검증 전 JSON 변환 단계에서 400`() {
        mockMvc.post("/solves") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"lecture":"0x09","category":"필수","result":"정답","minutes":30}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Failed to read request") }
            jsonPath("$.errors") { doesNotExist() }
        }
    }

    @Test
    fun `없는 id 조회는 404 ProblemDetail`() {
        every { service.get(99) } throws SolveNotFoundException(99)

        mockMvc.get("/solves/99").andExpect {
            status { isNotFound() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
            jsonPath("$.status") { value(404) }
            jsonPath("$.title") { value("풀이 기록 없음") }
            jsonPath("$.detail") { value("id 99 풀이 기록이 없습니다.") }
        }
    }

    @Test
    fun `숫자가 아닌 id는 400 ProblemDetail`() {
        mockMvc.get("/solves/abc").andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Failed to convert 'id' with value: 'abc'") }
        }
    }

    @Test
    fun `lecture 매개변수 생략 시 null 전달`() {
        every { service.list(any()) } returns listOf(saved)

        mockMvc.get("/solves").andExpect { status { isOk() }; jsonPath("$.length()") { value(1) } }
        mockMvc.get("/solves?lecture=0x09").andExpect { status { isOk() } }

        verify { service.list(null) }
        verify { service.list("0x09") }
    }

    @Test
    fun `PATCH 결과 검증 실패는 400, DELETE는 204`() {
        justRun { service.delete(1) }

        mockMvc.patch("/solves/1") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"result":"통과"}"""
        }.andExpect { status { isBadRequest() } }
        mockMvc.delete("/solves/1").andExpect { status { isNoContent() } }

        verify(exactly = 0) { service.update(any(), any()) }
        verify { service.delete(1) }
    }

    @Test
    fun `통계 경로에 DELETE 요청은 405`() {
        mockMvc.delete("/stats/lectures").andExpect {
            status { isMethodNotAllowed() }
            jsonPath("$.title") { value("Method Not Allowed") }
        }
    }
}
