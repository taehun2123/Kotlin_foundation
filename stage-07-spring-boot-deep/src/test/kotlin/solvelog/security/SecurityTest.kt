package solvelog.security

import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.security.autoconfigure.SecurityProperties
import org.springframework.http.HttpHeaders
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import solvelog.ApiTestSupport
import solvelog.admin
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveService
import solvelog.user
import java.time.Duration
import java.time.Instant
import javax.crypto.KeyGenerator
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// 레슨 04: 필터 체인 2개, JWT 발급과 검증, 인증 실패 응답 코드
class SecurityTest : ApiTestSupport() {
    @Autowired
    lateinit var encoder: JwtEncoder

    @Autowired
    lateinit var decoder: JwtDecoder

    @Autowired
    lateinit var security: SecurityProperties

    @Autowired
    lateinit var service: SolveService

    // 만료 시각 기준 토큰 생성, 다른 서명 키, 다른 발급자 지정 가능
    private fun token(
        expiresIn: Duration = Duration.ofMinutes(30),
        issuer: String = "solvelog",
        scope: String = "USER",
        signer: JwtEncoder = encoder,
    ): String {
        val now = Instant.now()
        val claims = JwtClaimsSet.builder().issuer(issuer).subject("learner").issuedAt(now.minus(Duration.ofHours(1)))
            .expiresAt(now.plus(expiresIn)).claim("scope", scope).build()
        return signer.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).tokenValue
    }

    private fun getSolves(token: String?) = mockMvc.get("/solves") {
        token?.let { header(HttpHeaders.AUTHORIZATION, "Bearer $it") }
    }

    @Test
    fun `토큰 없는 요청은 401과 Bearer 인증 요구 헤더`() {
        getSolves(null).andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, "Bearer resource_metadata=\"http://localhost/.well-known/oauth-protected-resource\"") }
        }
    }

    @Test
    fun `서명 키가 다르면 401 invalid_token`() {
        val otherKey = KeyGenerator.getInstance("HmacSHA256").apply { init(256) }.generateKey()
        getSolves(token(signer = NimbusJwtEncoder.withSecretKey(otherKey).build())).andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer error=\"invalid_token\"")) }
        }
    }

    @Test
    fun `만료 후 2분은 401, 만료 후 30초는 허용 오차 60초 안이므로 200`() {
        getSolves(token(expiresIn = Duration.ofSeconds(-120))).andExpect { status { isUnauthorized() } }
        getSolves(token(expiresIn = Duration.ofSeconds(-30))).andExpect { status { isOk() } }
    }

    @Test
    fun `발급자가 다르면 401`() {
        getSolves(token(issuer = "other")).andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `DELETE는 ADMIN scope 필요, USER는 403`() {
        val id = service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", 30)).id
        mockMvc.delete("/solves/$id") { with(user()) }.andExpect {
            status { isForbidden() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer error=\"insufficient_scope\"")) }
        }
        mockMvc.delete("/solves/$id") { with(admin()) }.andExpect { status { isNoContent() } }
    }

    @Test
    fun `통계 GET과 상태 확인은 토큰 없이 200`() {
        mockMvc.get("/stats/lectures").andExpect { status { isOk() } }
        mockMvc.get("/actuator/health").andExpect { status { isOk() } }
    }

    @Test
    fun `토큰 발급은 HTTP Basic 인증, 실패 시 401 Basic 인증 요구 헤더`() {
        mockMvc.post("/auth/token").andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Realm\", charset=\"UTF-8\"") }
        }
        mockMvc.post("/auth/token") { with(httpBasic("learner", "wrong")) }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `발급 토큰으로 API 호출, scope는 USER만 포함`() {
        val body = mockMvc.post("/auth/token") { with(httpBasic(security.user.name, security.user.password)) }
            .andExpect { status { isOk() }; jsonPath("$.tokenType") { value("Bearer") }; jsonPath("$.expiresIn") { value(1800) } }
            .andReturn().response.contentAsString
        val accessToken = jsonMapper.readTree(body)["accessToken"].asString()

        val jwt = decoder.decode(accessToken)
        assertEquals("learner", jwt.subject)
        assertEquals("USER", jwt.getClaimAsString("scope"))
        assertEquals(Duration.ofMinutes(30), Duration.between(jwt.issuedAt, jwt.expiresAt))

        getSolves(accessToken).andExpect { status { isOk() } }
    }

    @Test
    fun `API 경로는 HTTP Basic 미지원, 401`() {
        mockMvc.get("/solves") { with(httpBasic(security.user.name, security.user.password)) }
            .andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `비밀번호 미지정 시 생성 값 사용`() {
        assertTrue(security.user.isPasswordGenerated)
        assertEquals(listOf("USER"), security.user.roles)
    }
}
