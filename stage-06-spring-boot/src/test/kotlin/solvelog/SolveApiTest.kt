package solvelog

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import solvelog.solve.SolveRepository
import tools.jackson.databind.json.JsonMapper

// 레슨 07: 실제 Bean과 H2로 API 6개 연속 호출
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig::class)
class SolveApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val repository: SolveRepository,
    @Autowired private val jsonMapper: JsonMapper,
) {
    @BeforeEach
    fun clean() = repository.deleteAll()

    private fun create(problemId: Int, lecture: String, result: String, minutes: Int): Long {
        val body = mockMvc.post("/solves") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"problemId":$problemId,"lecture":"$lecture","category":"필수","result":"$result","minutes":$minutes}"""
        }.andExpect { status { isCreated() } }.andReturn().response.contentAsString
        return jsonMapper.readTree(body)["id"].asLong()
    }

    @Test
    fun `등록, 목록, 단건, 수정, 통계, 삭제 순서 호출`() {
        val bfs1 = create(1926, "0x09", "정답", 30)
        val bfs2 = create(2178, "0x09", "오답", 45)
        create(1260, "0x0B", "정답", 20)

        mockMvc.get("/solves?lecture=0x09").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
            jsonPath("$[0].problemId") { value(1926) }
            jsonPath("$[1].problemId") { value(2178) }
        }
        mockMvc.get("/solves/$bfs1").andExpect {
            jsonPath("$.language") { value("C++17") }
            jsonPath("$.createdAt") { value("2027-03-22T00:00:00Z") }
        }
        mockMvc.patch("/solves/$bfs2") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"result":"정답","memo":"방문 표시를 큐 삽입 시점으로 이동"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.result") { value("정답") }
            jsonPath("$.minutes") { value(45) }
        }
        mockMvc.get("/stats/lectures").andExpect {
            jsonPath("$[0].lecture") { value("0x09") }
            jsonPath("$[0].count") { value(2) }
            jsonPath("$[0].avgMinutes") { value(37.5) }
            jsonPath("$[1].lecture") { value("0x0B") }
        }
        mockMvc.delete("/solves/$bfs1").andExpect { status { isNoContent() } }
        mockMvc.get("/solves/$bfs1").andExpect { status { isNotFound() } }
        mockMvc.delete("/solves/$bfs1").andExpect { status { isNotFound() } }
    }

    @Test
    fun `기록이 없으면 통계는 빈 배열`() {
        mockMvc.get("/stats/lectures").andExpect { content { json("[]") } }
    }
}
