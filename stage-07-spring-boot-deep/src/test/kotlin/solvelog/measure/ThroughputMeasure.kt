package solvelog.measure

import measure.MeasureController
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

// 레슨 05: 동시 요청 처리량
// - 조건: 동시 클라이언트 400개, 요청 4000건, 처리 시간 100ms 엔드포인트, Tomcat 기본 최대 스레드 200
// - JDK 21 미만: spring.threads.virtual.enabled 효과 없음, 측정 건너뜀
@Import(MeasureController::class)
abstract class ThroughputMeasureSupport : MeasureSupport() {
    fun throughput(name: String, path: String, total: Int = 4000, concurrency: Int = 400) {
        assumeTrue(Runtime.version().feature() >= 21, "JDK 21 이상 필요")
        repeat(2) { round -> run("$name warmup$round", path, concurrency, concurrency, print = false) }
        run(name, path, total, concurrency, print = true)
    }

    private fun run(name: String, path: String, total: Int, concurrency: Int, print: Boolean) {
        val next = AtomicInteger()
        val latencies = Collections.synchronizedList(mutableListOf<Double>())
        val threadNames = Collections.synchronizedSet(mutableSetOf<String>())
        val pool = Executors.newFixedThreadPool(concurrency)
        val start = System.nanoTime()
        repeat(concurrency) {
            pool.execute {
                while (next.getAndIncrement() < total) {
                    latencies += timed { threadNames += get(path).body().substringBefore('@').substringBefore(',') }
                }
            }
        }
        pool.shutdown()
        pool.awaitTermination(5, TimeUnit.MINUTES)
        val seconds = (System.nanoTime() - start) / 1e9
        if (print) {
            println("MEASURE $name throughput=${"%.0f".format(total / seconds)} req/s elapsed=${"%.2f".format(seconds)}s server-threads=${threadNames.size}")
            report(name, latencies.sorted())
        }
    }
}

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["spring.threads.virtual.enabled=false"])
class PlatformThreadMeasure : ThroughputMeasureSupport() {
    @Test
    fun `플랫폼 스레드`() {
        throughput("platform blocking", "/measure/blocking")
        throughput("platform suspend", "/measure/suspend")
    }
}

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["spring.threads.virtual.enabled=true"])
class VirtualThreadMeasure : ThroughputMeasureSupport() {
    @Test
    fun `가상 스레드`() {
        throughput("virtual blocking", "/measure/blocking")
        throughput("virtual suspend", "/measure/suspend")
    }
}
