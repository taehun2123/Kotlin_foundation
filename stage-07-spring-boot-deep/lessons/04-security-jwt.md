# 레슨 04. Spring Security와 JWT

> **요약** (기준일 2026-11-29)
>
> - 필터 체인 2개를 Kotlin DSL로 선언합니다. `/auth/token`은 HTTP Basic 인증 후 JWT를 발급하고, 나머지 경로는 `Authorization: Bearer` 토큰을 검증합니다.
> - 토큰 없는 요청은 401, 권한(scope)이 부족한 요청은 403입니다. 6단계에서 200, 204였던 요청의 응답 코드가 바뀝니다.
> - 서명 키는 저장소에 기록하지 않습니다. 환경 변수 `SOLVELOG_JWT_SECRET`이 없으면 시작할 때 256비트 임의 키를 생성합니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 인증 방식 | JWT HS256, 유효 시간 30분 | 6단계 인증 없음 |
> | 라이브러리 | Spring Security 7.2.0, Nimbus JOSE JWT 10.9.1 | `spring-boot-starter-security-oauth2-resource-server` |
> | 토큰 없는 `GET /solves` | 401 | 6단계 200 |
> | 레슨 테스트 | `SecurityTest` 10개, 퀴즈 검증 2개 | 2026-11-29 통과 |
>
> **다음 작업**: 그림 오른쪽 표의 8개 조건을 `SecurityTest` 테스트 이름과 대조하십시오.

![필터 체인 2개와 인증 실패 응답](../images/04-filter-chain.svg)

## 1. 필터 체인: 경로별 체인 2개

**1-1. [`SecurityConfig.kt`](../src/main/kotlin/solvelog/security/SecurityConfig.kt)는 `SecurityFilterChain` Bean 2개를 등록합니다.** 요청 경로가 `securityMatcher`와 일치하는 첫 체인 1개만 실행됩니다. `@Order` 값이 작은 체인을 먼저 비교합니다.

```kotlin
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
```

**1-2. 체인 2는 `oauth2ResourceServer { jwt { } }`로 Bearer 토큰을 검증합니다.** HTTP Basic을 등록하지 않았으므로 `/solves`에 Basic 인증 헤더를 보내면 401입니다. 경로별 권한 규칙은 아래와 같습니다.

| 경로 | 규칙 |
| --- | --- |
| `/error`, `/actuator/health/**`, `GET /stats/**` | `permitAll` |
| `/actuator/**` | `hasAuthority("SCOPE_ADMIN")` |
| `DELETE /solves/**` | `hasAuthority("SCOPE_ADMIN")` |
| 그 외 | `authenticated` |

**1-3. Kotlin DSL은 `import org.springframework.security.config.annotation.web.invoke`가 있어야 `http { }` 블록을 사용할 수 있습니다.** `invoke`는 `HttpSecurity`의 확장 연산자 함수입니다.

**1-4. CSRF 보호는 비활성화했습니다.** CSRF는 브라우저가 쿠키를 자동 전송하는 세션 인증의 공격입니다. 이 API는 세션을 만들지 않고(`STATELESS`) `Authorization` 헤더로만 인증합니다.

## 2. 토큰 발급: 사용자, 권한, 클레임

**2-1. 사용자는 Spring Boot의 `spring.security.user` 속성 1명입니다.** 이름 `learner`, 역할 `USER`이고 비밀번호를 지정하지 않으면 시작 로그에 생성 값을 출력합니다. 비밀번호는 환경 변수 `SPRING_SECURITY_USER_PASSWORD`로 지정할 수 있습니다.

```text
WARN ... solvelog.security.SecurityConfig : solvelog.jwt.secret 미설정: 임의 서명 키 사용
WARN ... solvelog.security.SecurityConfig : 생성된 비밀번호: 2641e294-01f0-4026-b9e0-32eea7d76b22
```

**2-2. Spring Security 7.2.0의 HTTP Basic 인증 결과 권한은 2개입니다.** 역할 `ROLE_USER`와 인증 수단 권한 `FACTOR_PASSWORD`입니다. [`TokenController.kt`](../src/main/kotlin/solvelog/security/TokenController.kt)의 `scopes()`는 `ROLE_` 접두사 권한만 scope로 변환합니다. 필터가 없으면 2026-11-29 bootRun에서 발급한 토큰의 scope가 `USER FACTOR_PASSWORD`였습니다.

| 클레임 | 값 |
| --- | --- |
| `iss` | `solvelog` |
| `sub` | 사용자 이름 |
| `iat`, `exp` | 발급 시각, 발급 시각 + 30분 (`solvelog.jwt.ttl`) |
| `scope` | `USER` |

```text
$ curl -s -X POST -u learner:$PASSWORD localhost:8080/auth/token
{"accessToken":"eyJraWQiOi...","tokenType":"Bearer","expiresIn":1800}
```

**2-3. 발급 시각은 `Instant.now()`입니다.** 테스트의 고정 시각 Clock(2027-04-05)을 쓰면 실제 시각이 그보다 늦어지는 날부터 발급 토큰이 만료 상태가 됩니다. 검증 측 `JwtTimestampValidator`는 시스템 시각을 사용합니다.

## 3. 토큰 검증: 서명, 시각, 발급자, scope

**3-1. `NimbusJwtDecoder.withSecretKey(key)`의 기본 알고리즘은 HS256입니다.** 검증기는 `JwtValidators.createDefaultWithIssuer("solvelog")`로 교체했습니다. 시각 검증의 허용 오차는 60초이므로 만료 30초 후 토큰은 통과하고 120초 후 토큰은 401입니다.

**3-2. 검증에 성공하면 `scope` 클레임 값이 `SCOPE_` 접두사 권한으로 변환됩니다.** `scope: "USER ADMIN"`은 `SCOPE_USER`, `SCOPE_ADMIN`입니다. 권한 규칙에 `hasRole("ADMIN")`을 쓰면 `ROLE_ADMIN`을 검사하므로 ADMIN 토큰도 403입니다.

**3-3. 인증 실패 응답의 본문은 비어 있고 `WWW-Authenticate` 헤더에 원인이 기록됩니다.** 2026-11-29 bootRun의 응답 헤더는 아래와 같습니다. `resource_metadata`는 Spring Security 7의 RFC 9728 보호 자원 메타데이터 주소입니다.

```text
401 (토큰 없음)  WWW-Authenticate: Bearer resource_metadata="http://localhost:8080/.well-known/oauth-protected-resource"
401 (형식 오류)  WWW-Authenticate: Bearer error="invalid_token", error_description="An error occurred while attempting to decode the Jwt: Malformed token", ...
403 (scope 부족) WWW-Authenticate: Bearer error="insufficient_scope", error_description="The request requires higher privileges than provided by the access token.", ...
401 (Basic 실패) WWW-Authenticate: Basic realm="Realm", charset="UTF-8"
```

## 4. 서명 키 관리: 저장소에 기록하지 않음

**4-1. `solvelog.jwt.secret`은 Base64로 인코딩한 32바이트 키이고 환경 변수 `SOLVELOG_JWT_SECRET`으로 전달합니다.** 미설정 시 `KeyGenerator.getInstance("HmacSHA256")`로 시작마다 새 키를 생성하므로 재시작 전에 발급한 토큰은 401입니다. 서버 2대 이상이면 같은 키를 지정해야 합니다.

```bash
export SOLVELOG_JWT_SECRET=$(openssl rand -base64 32)
./gradlew :stage-07-spring-boot-deep:bootRun
```

**4-2. HS256 키는 256비트 이상이어야 합니다.** 128비트 키로 서명하면 `IllegalArgumentException: ... The secret length must be at least 256 bits`가 발생합니다.

## 5. 테스트 방법: 테스트용 토큰과 발급 토큰

**5-1. MockMvc 테스트는 spring-security-test의 `jwt()` 요청 후처리기로 인증 상태를 만듭니다.** [`TestSupport.kt`](../src/test/kotlin/solvelog/TestSupport.kt)의 `user()`, `admin()`은 `scope` 클레임만 지정하고 서명 검증을 건너뜁니다. 서명, 만료, 발급자 검증은 [`SecurityTest.kt`](../src/test/kotlin/solvelog/security/SecurityTest.kt)에서 앱의 `JwtEncoder`로 만든 실제 토큰으로 확인합니다.

| 방식 | 서명 검증 | 용도 |
| --- | --- | --- |
| `with(user())` | 건너뜀 | 권한 규칙, 일반 API 테스트 |
| 앱 `JwtEncoder`로 만든 토큰 | 실행 | 만료, 발급자, 다른 키 테스트 |
| `/auth/token` 발급 토큰 | 실행 | 전체 흐름 (`SolveApiTest`) |

## 6. 측정 비교: 인증 실패 응답 코드

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| `GET /solves`, 토큰 없음 | 200 | 401 | MockMvc, `SecurityTest` |
| 다른 키로 서명한 토큰 | 해당 없음 | 401 `invalid_token` | 256비트 임의 키 2개 |
| 만료 후 120초, 30초 토큰 | 해당 없음 | 401, 200 | 허용 오차 60초 |
| 발급자 `other` 토큰 | 해당 없음 | 401 | `JwtValidators.createDefaultWithIssuer` |
| `DELETE /solves/{id}`, scope `USER` | 204 | 403 `insufficient_scope` | 6단계는 인증 없음 |
| `DELETE /solves/{id}`, scope `ADMIN` | 204 | 204 | |
| `GET /stats/lectures`, 토큰 없음 | 200 | 200 | `permitAll` |
| `POST /auth/token`, 자격 증명 없음, 잘못된 비밀번호 | API 없음 | 401, 401 | HTTP Basic |

## 7. Java Spring과 비교: 설정 문법

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 체인 설정 | `http.authorizeHttpRequests(a -> a.anyRequest().authenticated())` | `http { authorizeHttpRequests { authorize(anyRequest, authenticated) } }` |
| 필요한 import | 없음 | `org.springframework.security.config.annotation.web.invoke` |
| 역할 배열 전달 | `roles(user.getRoles().toArray(String[]::new))` | `roles(*user.roles.toTypedArray())` |
| 권한 문자열 null 처리 | `getAuthority()` null 검사 | `mapNotNull { it.authority }` |

## 8. 퀴즈

**Q1.** 만료 시각이 30초 지난 토큰으로 `GET /solves`를 요청하면 응답 코드는 무엇입니까?

<details><summary>정답</summary>

200입니다. `JwtTimestampValidator`의 허용 오차가 60초입니다. 120초 지난 토큰은 401입니다.

</details>

**Q2.** Spring Security 7.2.0에서 HTTP Basic 인증에 성공한 `learner`의 권한은 무엇입니까?

<details><summary>정답</summary>

`ROLE_USER`, `FACTOR_PASSWORD` 2개입니다. `scopes()`는 `ROLE_` 권한만 변환하므로 토큰 scope는 `USER`입니다.

</details>

**Q3.** scope `USER` 토큰으로 `DELETE /solves/1`을 요청하면 응답 코드는 무엇입니까?

<details><summary>정답</summary>

403입니다. `DELETE /solves/**`는 `SCOPE_ADMIN` 권한이 필요합니다. 응답 헤더는 `WWW-Authenticate: Bearer error="insufficient_scope"`로 시작합니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| JWT 인증 경로에 `hasRole("ADMIN")` 규칙 | `ROLE_ADMIN` 검사, `SCOPE_ADMIN` 토큰도 거부 | `hasAuthority("SCOPE_ADMIN")` |
| HS256에 128비트 키 사용 | `IllegalArgumentException`, 서명 실패 | 32바이트 이상 키 (`openssl rand -base64 32`) |
| 인증 권한 전체를 scope로 변환 | scope에 `FACTOR_PASSWORD` 포함 | `ROLE_` 접두사 권한만 변환 |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `oauth2ResourceServer`에 `authenticationEntryPoint` 지정, 401 본문을 `ProblemDetail`로 작성 | 토큰 없는 요청 401, `application/problem+json` 본문 |
| `SOLVELOG_JWT_SECRET` 지정 후 토큰 발급, 서버 재시작 후 같은 토큰으로 요청 | 재시작 후 200 (미지정 시 401) |
| `--spring.security.user.roles=USER,ADMIN`으로 실행 후 발급 토큰으로 `DELETE` | scope `USER ADMIN`, 204 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:bootRun` 실행, 2-2절 curl로 토큰 발급 후 API 호출 | 2027-04-10 | 학습자 |
| 연습 과제 3개 | 2027-04-11 | 학습자 |
| [레슨 05. 코루틴과 가상 스레드](05-coroutines-virtual-threads.md) | 2027-04-12 | 학습자 |
