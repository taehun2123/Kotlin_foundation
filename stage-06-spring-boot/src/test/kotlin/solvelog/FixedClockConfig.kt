package solvelog

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

val FIXED_NOW: Instant = Instant.parse("2027-03-22T00:00:00Z")

// 고정 시각 Clock
// - @Primary: ClockConfig의 Clock Bean보다 우선 주입
@TestConfiguration
class FixedClockConfig {
    @Bean
    @Primary
    fun fixedClock(): Clock = Clock.fixed(FIXED_NOW, ZoneOffset.UTC)
}
