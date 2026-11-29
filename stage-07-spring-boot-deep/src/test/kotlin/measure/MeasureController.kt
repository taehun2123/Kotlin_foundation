package measure

import kotlinx.coroutines.delay
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

// 레슨 05 처리량 측정 전용 Controller
// - 패키지 measure: solvelog 컴포넌트 스캔 대상 제외, 측정 테스트에서만 @Import
// - blocking: 블로킹 I/O 100ms 대체 (요청 스레드 점유)
// - suspend: 비블로킹 대기 100ms (요청 스레드 반환)
@RestController
class MeasureController {
    @GetMapping("/measure/blocking")
    fun blocking(): String {
        Thread.sleep(100)
        return Thread.currentThread().toString()
    }

    @GetMapping("/measure/suspend")
    suspend fun suspending(): String {
        delay(100)
        return Thread.currentThread().toString()
    }
}
