package judge

import kotlin.test.Test
import kotlin.test.assertEquals

class JudgeTest {
    @Test
    fun `표준 입력을 읽고 표준 출력을 반환`() {
        val output = runWithStdio("3 4\n") {
            val (a, b) = readln().split(" ").map { it.toInt() }
            println(a + b)
        }
        assertEquals("7\n", output)
    }

    @Test
    fun `연속 실행 시 이전 입력과 분리`() {
        assertEquals("first\n", runWithStdio("first\n") { println(readln()) })
        assertEquals("second\n", runWithStdio("second\n") { println(readln()) })
    }

    @Test
    fun `줄 끝 공백과 마지막 빈 줄 무시`() {
        assertEquals("1 2\n3", normalize("1 2  \r\n3\n\n"))
    }
}
