package lesson01

import judge.runWithStdio
import kotlin.test.Test
import kotlin.test.assertEquals

class HelloTest {
    @Test
    fun `문자열 템플릿으로 인사말 생성`() {
        assertEquals("Hello, Kotlin!", greeting("Kotlin"))
    }

    @Test
    fun `raw string은 백슬래시를 그대로 유지`() {
        val lines = asciiCat().lines()
        assertEquals(3, lines.size)
        assertEquals("/\\_/\\", lines[0].trim())
    }

    @Test
    fun `main 실행 결과`() {
        val output = runWithStdio("") { main() }
        assertEquals("Hello, Kotlin!", output.lines().first())
    }
}
