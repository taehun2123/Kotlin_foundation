package lesson04

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ControlFlowTest {
    @Test
    fun `when으로 범위 분기`() {
        assertEquals("겨울", season(1))
        assertEquals("여름", season(7))
        assertFailsWith<IllegalArgumentException> { season(13) }
    }

    @Test
    fun `if는 값을 반환하는 식`() {
        val a = 3
        val b = 5
        val max = if (a > b) a else b
        assertEquals(5, max)
    }

    @Test
    fun `범위 표현식`() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), (0..5).toList())
        assertEquals(listOf(0, 1, 2, 3, 4), (0..<5).toList())
        assertEquals((0..<5).toList(), (0 until 5).toList())
        assertEquals(listOf(5, 4, 3, 2, 1), (5 downTo 1).toList())
        assertEquals(listOf(0, 3, 6, 9), (0..10 step 3).toList())
    }

    @Test
    fun `fizzBuzz 마지막 값`() {
        assertEquals("FizzBuzz", fizzBuzz(15).last())
        assertEquals(listOf("1", "2", "Fizz"), fizzBuzz(3))
    }

    @Test
    fun `숫자 계단`() {
        assertEquals("1\n12\n123", numberStairs(3))
    }

    @Test
    fun `라벨 break로 첫 쌍 반환`() {
        assertEquals(1 to 3, firstPairWithSum(intArrayOf(5, 1, 9, 6), 7))
        assertNull(firstPairWithSum(intArrayOf(1, 2), 10))
    }
}
