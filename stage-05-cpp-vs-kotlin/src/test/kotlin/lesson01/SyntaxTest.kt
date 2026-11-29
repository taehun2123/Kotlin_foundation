package lesson01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

// 레슨 01: syntax_test.cpp와 같은 항목의 Kotlin 동작
class SyntaxTest {
    @Test
    fun `함수, 기본값, 이름 지정 인자, 제어문`() {
        assertEquals(5, add(2, 3))
        assertEquals("abab", repeatText("ab"))
        assertEquals("ababab", repeatText(times = 3, text = "ab"))
        assertEquals(listOf("A", "B", "C"), listOf(95, 85, 10).map(::grade))
        assertEquals(listOf(28, 30, 31), listOf(2, 9, 12).map(::daysIn))
    }

    @Test
    fun `data class 자동 생성 equals, toString, copy`() {
        val p = Point(3, 4)
        assertEquals(25, p.dist2())
        assertEquals(Point(3, 4), p)
        assertNotEquals(Point(4, 3), p)
        assertEquals("Point(x=3, y=4)", p.toString())
        assertEquals(Point(3, 0), p.copy(y = 0))
    }

    @Test
    fun `제네릭은 실행 시점에 타입 인자 제거`() {
        assertEquals(9, largest(listOf(3, 9, 2)))
        assertEquals("kotlin", largest(listOf("kotlin", "cpp")))
        val ints: Any = ArrayList<Int>()
        val strings: Any = ArrayList<String>()
        assertEquals(ints.javaClass, strings.javaClass)
        assertFailsWith<IllegalArgumentException> { largest(emptyList<Int>()) }
    }

    @Test
    fun `람다는 바깥 var의 현재 값 참조`() {
        assertEquals(2, countAbove(listOf(1, 5, 7, 10), 5))
        var base = 1
        val read = { base }
        base = 100
        assertEquals(100, read())
    }

    @Test
    fun `toInt는 문자열 전체가 숫자일 때만 성공`() {
        assertEquals(42, parsePositive("42"))
        assertFailsWith<NumberFormatException> { parsePositive("12a") }
        assertFailsWith<NumberFormatException> { parsePositive("abc") }
        val e = assertFailsWith<IllegalArgumentException> { parsePositive("-3") }
        assertEquals("not positive: -3", e.message)
        assertNull("12a".toIntOrNull())
    }

    @Test
    fun `substring은 끝 위치, indexOf 실패는 -1`() {
        assertEquals("ab", between("f(ab)c", '(', ')'))
        assertEquals("", between("no paren", '(', ')'))
        assertEquals("ot", "kotlin".substring(1, 3))
        assertEquals(-1, "kotlin".indexOf('z'))
        assertEquals("123", 12.toString() + "3")
    }

    @Test
    fun `기본 타입 나눗셈, Char 산술, Int 순환`() {
        assertEquals(-3, -7 / 2)
        assertEquals(-1, -7 % 2)
        assertEquals(1, (-7).mod(2))
        assertEquals('b', 'a' + 1)
        assertEquals(98, ('a' + 1).code)
        val max = Int.MAX_VALUE
        assertEquals(Int.MIN_VALUE, max + 1)
        val a = 2_000_000_000
        assertEquals(-294_967_296, a + a)
        assertEquals(4_000_000_000L, a.toLong() + a)
    }
}
