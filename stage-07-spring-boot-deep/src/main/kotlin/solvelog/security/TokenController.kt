package solvelog.security

import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class TokenResponse(val accessToken: String, val tokenType: String, val expiresIn: Long)

// 토큰 발급 (레슨 04)
// - scope 클레임: 역할 이름(ROLE_ 접두사 제외), 검증 측에서 SCOPE_ 권한으로 변환
// - 발급 시각: 시스템 시각 (테스트 고정 Clock 미사용, 검증기도 시스템 시각 기준)
@RestController
class TokenController(
    private val encoder: JwtEncoder,
    private val properties: JwtProperties,
) {
    @PostMapping("/auth/token")
    fun token(authentication: Authentication): TokenResponse {
        val now = Instant.now()
        val claims = JwtClaimsSet.builder()
            .issuer(properties.issuer)
            .subject(authentication.name)
            .issuedAt(now)
            .expiresAt(now.plus(properties.ttl))
            .claim("scope", scopes(authentication))
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        val token = encoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
        return TokenResponse(token, "Bearer", properties.ttl.seconds)
    }
}

// ROLE_ 권한만 scope로 변환
// - 제외 대상: Spring Security 7 인증 수단 권한 FACTOR_PASSWORD 등
fun scopes(authentication: Authentication): String =
    authentication.authorities.mapNotNull { it.authority }
        .filter { it.startsWith("ROLE_") }
        .joinToString(" ") { it.removePrefix("ROLE_") }
