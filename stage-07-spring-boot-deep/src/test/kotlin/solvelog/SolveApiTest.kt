package solvelog

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.security.autoconfigure.SecurityProperties
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import solvelog.solve.Review
import kotlin.test.assertEquals

// 6단계 API 6개와 7단계 추가 API를 발급 토큰으로 연속 호출, 요청 1건당 쿼리 수
class SolveApiTest : ApiTestSupport() {
    @Autowired
    lateinit var security: SecurityProperties

    private fun issueToken(): String {
        val body = mockMvc.post("/auth/token") { with(httpBasic(security.user.name, security.user.password)) }
            .andReturn().response.contentAsString
        return jsonMapper.readTree(body)["accessToken"].asString()
    }

    @Test
    fun `등록, 복습, 목록, 검색, 수정, 통계, 삭제 순서 호출`() {
        val bearer = "Bearer ${issueToken()}"
        val create = { problemId: Int, lecture: String, result: String, minutes: Int ->
            val body = mockMvc.post("/solves") {
                header(HttpHeaders.AUTHORIZATION, bearer)
                contentType = MediaType.APPLICATION_JSON
                content = """{"problemId":$problemId,"lecture":"$lecture","category":"필수","result":"$result","minutes":$minutes}"""
            }.andExpect { status { isCreated() }; jsonPath("$.reviews.length()") { value(0) } }.andReturn().response.contentAsString
            jsonMapper.readTree(body)["id"].asLong()
        }
        val bfs1 = create(1926, "0x09", "정답", 30)
        val bfs2 = create(2178, "0x09", "오답", 45)
        create(1260, "0x0B", "정답", 20)

        mockMvc.post("/solves/$bfs2/reviews") {
            header(HttpHeaders.AUTHORIZATION, bearer)
            contentType = MediaType.APPLICATION_JSON
            content = """{"result":"정답","minutes":25}"""
        }.andExpect { status { isCreated() }; jsonPath("$.reviewedAt") { value("2027-04-05T00:00:00Z") } }

        mockMvc.get("/solves?lecture=0x09") { header(HttpHeaders.AUTHORIZATION, bearer) }.andExpect {
            jsonPath("$.length()") { value(2) }
            jsonPath("$[1].reviews[0].minutes") { value(25) }
        }
        mockMvc.get("/solves/search?result=정답&maxMinutes=30") { header(HttpHeaders.AUTHORIZATION, bearer) }.andExpect {
            jsonPath("$.totalElements") { value(2) }
            jsonPath("$.content[0].problemId") { value(1926) }
        }
        mockMvc.get("/solves/search?lecture=0x99&size=500") { header(HttpHeaders.AUTHORIZATION, bearer) }.andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Validation failure") }
            jsonPath("$.errors.lecture") { value("0x00~0x1F, A~E 중 하나여야 합니다") }
            jsonPath("$.errors.size") { value("100 이하여야 합니다") }
        }
        mockMvc.patch("/solves/$bfs2") {
            header(HttpHeaders.AUTHORIZATION, bearer)
            contentType = MediaType.APPLICATION_JSON
            content = """{"result":"정답"}"""
        }.andExpect { jsonPath("$.result") { value("정답") } }
        mockMvc.get("/stats/lectures").andExpect {
            jsonPath("$[0].count") { value(2) }
            jsonPath("$[0].avgMinutes") { value(37.5) }
        }
        // learner 토큰 scope USER: 삭제 403, ADMIN 권한 사용자로 삭제
        mockMvc.delete("/solves/$bfs1") { header(HttpHeaders.AUTHORIZATION, bearer) }.andExpect { status { isForbidden() } }
        mockMvc.delete("/solves/$bfs2") { with(admin()) }.andExpect { status { isNoContent() } }
        assertEquals(0, reviewRepository.count())
        mockMvc.get("/solves/$bfs2") { header(HttpHeaders.AUTHORIZATION, bearer) }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `기록 352건 기준 요청 1건당 쿼리 수`() {
        val solves = repository.saveAll(fixtureSolves())
        reviewRepository.saveAll(solves.map { Review(it, "정답", 15, FIXED_NOW) })

        val count = { path: String -> queries { mockMvc.get(path) { with(user()) }.andExpect { status { isOk() } } }.second }
        assertEquals(1, count("/solves"))
        assertEquals(1, count("/solves?lecture=0x09"))
        assertEquals(3, count("/solves/search?category=필수"))
        assertEquals(1, count("/stats/lectures"))
        assertEquals(0, count("/stats/lectures"))
        // 단건: SELECT 1회, 복습 지연 로딩 1회, 2회차는 캐시 적중
        assertEquals(2, count("/solves/${solves.first().id}"))
        assertEquals(0, count("/solves/${solves.first().id}"))
    }
}
