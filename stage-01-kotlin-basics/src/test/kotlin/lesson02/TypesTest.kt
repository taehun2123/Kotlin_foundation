package lesson02

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TypesTest {
    @Test
    fun `Int 오버플로는 예외 없이 값이 순환`() {
        val max = Int.MAX_VALUE
        assertEquals(Int.MIN_VALUE, max + 1)
        assertEquals(2_147_483_648L, sumAsLong(max, 1))
        assertFailsWith<ArithmeticException> { Math.addExact(max, 1) }
    }

    @Test
    fun `Int 범위를 넘는 정수 리터럴은 Long으로 추론`() {
        val big = 3_000_000_000
        assertEquals("Long", big::class.simpleName)
    }

    @Test
    fun `정수 나눗셈과 나머지`() {
        assertEquals(3, 7 / 2)
        assertEquals(-3, -7 / 2)
        assertEquals(-1, -7 % 2)
        assertEquals(1, Math.floorMod(-7, 2))
    }

    @Test
    fun `실수는 오차가 있으므로 허용 오차로 비교`() {
        assertFalse(0.1 + 0.2 == 0.3)
        assertTrue(nearlyEqual(0.1 + 0.2, 0.3))
        assertEquals(0.0, 1 / 2 * 2.0)
    }

    @Test
    fun `Char 연산`() {
        assertEquals('C', 'A' + 2)
        assertEquals(7, '7' - '0')
        assertEquals(10, digitSum("1234"))
    }

    @Test
    fun `문자열 템플릿 안의 식`() {
        assertEquals("kim: 75점 (통과)", describe("kim", 75))
    }
}
