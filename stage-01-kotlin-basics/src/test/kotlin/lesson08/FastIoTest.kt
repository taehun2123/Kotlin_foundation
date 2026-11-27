package lesson08

import judge.runWithStdio
import kotlin.test.Test
import kotlin.test.assertEquals

class FastIoTest {
    @Test
    fun `입력 100만 개 합산`() {
        val n = 1_000_000
        val input = buildString {
            append(n).append('\n')
            repeat(n) { append(1_000_000_000).append(' ') }
        }
        val output = runWithStdio(input) { lesson08.sum.main() }
        assertEquals("1000000000000000", output.trim())
    }
}
