package solvelog.measure

import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import solvelog.FIXED_NOW
import solvelog.TestConfig
import solvelog.fixtureSolves
import solvelog.solve.Review
import solvelog.solve.ReviewRepository
import solvelog.solve.SolveRepository
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.Instant
import kotlin.math.ceil

// 측정 공통 설정 (./gradlew :stage-07-spring-boot-deep:measure)
// - 실제 Tomcat 포트에 HTTP 요청, 단정문 없이 결과 출력
// - 출력 형식: MEASURE 이름 n=요청 수 p50=ms p95=ms
@Tag("measure")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestConfig::class)
abstract class MeasureSupport {
    @LocalServerPort
    var port: Int = 0

    @Autowired
    lateinit var repository: SolveRepository

    @Autowired
    lateinit var reviewRepository: ReviewRepository

    @Autowired
    private lateinit var encoder: JwtEncoder

    val client: HttpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()

    val token: String by lazy {
        val now = Instant.now()
        val claims = JwtClaimsSet.builder().issuer("solvelog").subject("measure").issuedAt(now)
            .expiresAt(now.plus(Duration.ofHours(1))).claim("scope", "USER ADMIN").build()
        encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).tokenValue
    }

    // 기록 352건, 기록마다 복습 1건
    fun seed352() {
        reviewRepository.deleteAllInBatch()
        repository.deleteAllInBatch()
        val solves = repository.saveAll(fixtureSolves())
        reviewRepository.saveAll(solves.map { Review(it, "정답", 15, FIXED_NOW) })
    }

    // auth = false: 토큰 없는 요청 (permitAll 경로, 6단계 기준값과 같은 조건)
    fun get(path: String, auth: Boolean = true): HttpResponse<String> {
        val request = HttpRequest.newBuilder(URI.create("http://localhost:$port$path"))
        if (auth) request.header("Authorization", "Bearer $token")
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString())
    }

    // 예열 요청 후 순차 요청 n회의 응답 시간 (6단계 기준값 측정과 같은 횟수)
    fun sequential(path: String, warmup: Int = 200, n: Int = 1000, auth: Boolean = true): List<Double> {
        repeat(warmup) { get(path, auth) }
        return (1..n).map { timed { get(path, auth) } }.sorted()
    }
}

fun timed(block: () -> Unit): Double {
    val start = System.nanoTime()
    block()
    return (System.nanoTime() - start) / 1e6
}

fun List<Double>.percentile(q: Double): Double = this[(ceil(q * size).toInt() - 1).coerceIn(indices)]

fun report(name: String, sortedMs: List<Double>) =
    println("MEASURE $name n=${sortedMs.size} p50=${"%.3f".format(sortedMs.percentile(0.5))} p95=${"%.3f".format(sortedMs.percentile(0.95))}")
