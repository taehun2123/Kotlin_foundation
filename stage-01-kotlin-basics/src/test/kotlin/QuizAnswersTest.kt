import judge.runWithStdio
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// 레슨 문서의 퀴즈 정답과 흔한 실수 표 검증
class QuizAnswersTest {
    @Test
    fun `레슨 02 퀴즈`() {
        val a = 2_000_000_000
        assertEquals(-294_967_296, a + a)
        assertEquals(1, (-7).mod(2))
        assertEquals("101", "10" + 1)
    }

    @Test
    fun `레슨 03 퀴즈`() {
        assertNull(" 7 ".toIntOrNull())
        assertEquals(7, " 7 ".trim().toIntOrNull())
        assertEquals(listOf(1, 3), listOf("1", "x", "3").mapNotNull { it.toIntOrNull() })
    }

    @Test
    fun `레슨 04 퀴즈`() {
        val out = runWithStdio("") { for (i in 10 downTo 0 step 3) print(i) }
        assertEquals("10741", out)
        assertTrue((5..1).toList().isEmpty())
        assertEquals(3, (1..10).count { it % 3 == 0 })
    }

    private fun findFirstEven(list: List<Int>): Int {
        list.forEach { if (it % 2 == 0) return it }
        return -1
    }

    @Test
    fun `레슨 05 퀴즈`() {
        assertEquals(14, listOf(1, 2, 3).map { it * it }.sum())
        assertEquals(4, findFirstEven(listOf(1, 4, 6)))
        fun f(x: Int = 1, y: Int = 2) = x * 10 + y
        assertEquals(15, f(y = 5))
    }

    @Test
    fun `레슨 06 퀴즈`() {
        val list = mutableListOf(10, 20, 30)
        assertFalse(list.remove(1))
        assertEquals(listOf(10, 20, 30), list)
        val a: Any = intArrayOf(1, 2)
        val b: Any = intArrayOf(1, 2)
        assertFalse(a == b)
        assertTrue(intArrayOf(1, 2).contentEquals(intArrayOf(1, 2)))
        assertEquals(mapOf('a' to 2, 'b' to 1), "aab".groupingBy { it }.eachCount())
        assertEquals(listOf("1", "", "2"), "1  2".split(" "))
        val cards = intArrayOf(1, 2, 3, 4, 5)
        cards.reverse(1, 4)
        assertEquals(listOf(1, 4, 3, 2, 5), cards.toList())
        val row = IntArray(3)
        val shared = Array(3) { row }
        shared[0][0] = 7
        assertEquals(7, shared[2][0])
    }

    data class P(val x: Int) {
        var memo = 0
    }

    @Test
    fun `레슨 07 퀴즈`() {
        assertEquals(P(1), P(1).apply { memo = 5 })
        assertEquals(lesson07.Direction.RIGHT, lesson07.Direction.DOWN.turnLeft())
    }

    @Test
    fun `레슨 08 퀴즈`() {
        assertFailsWith<NumberFormatException> { "3  4".split(" ").map { it.toInt() } }
        assertEquals("3.14", "%.2f".format(java.util.Locale.ROOT, 3.14159))
        var depth = 0
        fun dive(d: Int) { depth = d; if (d < 100_000) dive(d + 1) }
        Thread(null, { dive(0) }, "solve", 1L shl 26).apply { start(); join() }
        assertEquals(100_000, depth)
    }
}
