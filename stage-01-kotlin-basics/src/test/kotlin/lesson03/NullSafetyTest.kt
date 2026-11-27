package lesson03

import judge.runWithStdio
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NullSafetyTest {
    @Test
    fun `안전 호출과 엘비스 연산자`() {
        assertEquals(0, nameLength(null))
        assertEquals(6, nameLength("Kotlin"))
    }

    @Test
    fun `숫자가 아니면 기본값`() {
        assertEquals(42, parseOrDefault(" 42 ", -1))
        assertEquals(-1, parseOrDefault("12a", -1))
        assertEquals(-1, parseOrDefault(null, -1))
    }

    @Test
    fun `null 검사 후 스마트 캐스트`() {
        assertEquals("(없음)", shout(null))
        assertEquals("HI", shout("hi"))
    }

    @Test
    fun `not-null 단언은 null에서 NullPointerException`() {
        val text: String? = null
        assertFailsWith<NullPointerException> { text!!.length }
    }

    @Test
    fun `EOF까지 모든 줄 읽기`() {
        var lines = emptyList<String>()
        runWithStdio("1 2\n3 4\n") { lines = readAllLines() }
        assertEquals(listOf("1 2", "3 4"), lines)
    }
}
