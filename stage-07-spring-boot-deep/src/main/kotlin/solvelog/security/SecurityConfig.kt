package solvelog.security

import org.slf4j.LoggerFactory
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.security.autoconfigure.SecurityProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import java.time.Duration
import java.util.Base64
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

// JWT 설정 (레슨 04)
// - secret: Base64 256비트 키, 환경 변수 SOLVELOG_JWT_SECRET, 저장소에 값 미기록
@ConfigurationProperties("solvelog.jwt")
data class JwtProperties(
    val secret: String? = null,
    val ttl: Duration = Duration.ofMinutes(30),
    val issuer: String = "solvelog",
)

@Configuration
class SecurityConfig(private val properties: JwtProperties) {
    private val log = LoggerFactory.getLogger(SecurityConfig::class.java)

    // HS256 서명 키
    // - secret 미설정: 시작 시 임의 키 생성, 재시작하면 이전 토큰 검증 실패
    @Bean
    fun jwtKey(): SecretKey {
        val secret = properties.secret
        if (!secret.isNullOrBlank()) return SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256")
        log.warn("solvelog.jwt.secret 미설정: 임의 서명 키 사용")
        return KeyGenerator.getInstance("HmacSHA256").apply { init(256) }.generateKey()
    }

    @Bean
    fun jwtEncoder(key: SecretKey): JwtEncoder = NimbusJwtEncoder.withSecretKey(key).build()

    // 검증 항목: 서명, exp, nbf(허용 오차 60초), iss
    @Bean
    fun jwtDecoder(key: SecretKey): JwtDecoder =
        NimbusJwtDecoder.withSecretKey(key).build().apply {
            setJwtValidator(JwtValidators.createDefaultWithIssuer(properties.issuer))
        }

    // 학습용 메모리 사용자 1명 (spring.security.user 속성)
    // - 비밀번호 미지정: 시작 시 생성 값을 로그에 출력
    // - 제한: 평문 비교({noop}), 운영 환경은 DB 사용자와 BCrypt 사용
    @Bean
    fun users(security: SecurityProperties): UserDetailsService {
        val user = security.user
        if (user.isPasswordGenerated) log.warn("생성된 비밀번호: {}", user.password)
        return InMemoryUserDetailsManager(
            User.withUsername(user.name).password("{noop}${user.password}").roles(*user.roles.toTypedArray()).build(),
        )
    }

    // 필터 체인 1: 토큰 발급 경로, HTTP Basic 인증
    @Bean
    @Order(1)
    fun tokenChain(http: HttpSecurity): SecurityFilterChain {
        http {
            securityMatcher("/auth/token")
            csrf { disable() }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests { authorize(anyRequest, authenticated) }
            httpBasic { }
        }
        return http.build()
    }

    // 필터 체인 2: 나머지 경로, Bearer 토큰 인증
    // - csrf 비활성화: 쿠키 세션 미사용, Authorization 헤더 인증
    @Bean
    @Order(2)
    fun apiChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                authorize("/error", permitAll)
                authorize("/actuator/health/**", permitAll)
                authorize("/actuator/**", hasAuthority("SCOPE_ADMIN"))
                authorize(HttpMethod.GET, "/stats/**", permitAll)
                authorize(HttpMethod.DELETE, "/solves/**", hasAuthority("SCOPE_ADMIN"))
                authorize(anyRequest, authenticated)
            }
            oauth2ResourceServer { jwt { } }
        }
        return http.build()
    }
}
