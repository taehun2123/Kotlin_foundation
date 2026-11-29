package solvelog

import io.micrometer.core.instrument.MeterRegistry
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertContains

// 레슨 08: Actuator 상태 확인, 지표, 노출 범위
class ObservabilityTest : ApiTestSupport() {
    @Autowired
    lateinit var meterRegistry: MeterRegistry

    private fun create(lecture: String) = mockMvc.post("/solves") {
        with(user())
        contentType = MediaType.APPLICATION_JSON
        content = """{"problemId":1926,"lecture":"$lecture","category":"필수","result":"정답","minutes":30}"""
    }.andExpect { status { isCreated() } }

    @Test
    fun `상태 확인은 인증 없이 UP, 세부 항목 미노출`() {
        mockMvc.get("/actuator/health").andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
            jsonPath("$.components") { doesNotExist() }
        }
        mockMvc.get("/actuator/health/liveness").andExpect { status { isOk() }; jsonPath("$.status") { value("UP") } }
        mockMvc.get("/actuator/health/readiness").andExpect { status { isOk() } }
    }

    @Test
    fun `지표 엔드포인트는 ADMIN scope 필요`() {
        mockMvc.get("/actuator/prometheus").andExpect { status { isUnauthorized() } }
        mockMvc.get("/actuator/prometheus") { with(user()) }.andExpect { status { isForbidden() } }
        mockMvc.get("/actuator/prometheus") { with(admin()) }.andExpect { status { isOk() } }
    }

    @Test
    fun `강의별 등록 수와 응답 시간 백분위 지표`() {
        // 지표 값은 컨텍스트를 공유하는 테스트 전체의 누적값이므로 실행 전 값과 비교
        val before = meterRegistry.find("solvelog.solves.registered").tag("lecture", "0x1E").counter()?.count() ?: 0.0
        repeat(2) { create("0x1E") }
        mockMvc.get("/actuator/metrics/solvelog.solves.registered?tag=lecture:0x1E") { with(admin()) }.andExpect {
            jsonPath("$.measurements[0].statistic") { value("COUNT") }
            jsonPath("$.measurements[0].value") { value(before + 2) }
        }

        val body = mockMvc.get("/actuator/prometheus") { with(admin()) }.andReturn().response.contentAsString
        assertContains(body, "solvelog_solves_registered_total{lecture=\"0x1E\"} ${before + 2}")
        assertContains(body, """http_server_requests_seconds{error="none",exception="none",method="POST",outcome="SUCCESS",status="201",uri="/solves",quantile="0.95"}""")
    }

    @Test
    fun `노출 목록에 없는 엔드포인트는 404`() {
        mockMvc.get("/actuator/env").andExpect { status { isUnauthorized() } }
        mockMvc.get("/actuator/env") { with(user()) }.andExpect { status { isForbidden() } }
        mockMvc.get("/actuator/env") { with(admin()) }.andExpect { status { isNotFound() } }
        mockMvc.get("/actuator/beans") { with(admin()) }.andExpect { status { isNotFound() } }
    }
}
