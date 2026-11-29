import java.util.PriorityQueue
import lesson06.LegacyNames
import lesson06.Solve
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

// 레슨 01~06 퀴즈 정답과 흔한 실수 표의 Kotlin 동작 검증 (C++ 동작은 quiz_test.cpp)
class QuizAnswersTest {
    @Test
    fun `레슨 01 퀴즈`() {
        assertEquals("ot", "kotlin".substring(1, 3))
        assertFailsWith<NumberFormatException> { "12a".toInt() }
        assertNull("12a".toIntOrNull())
        var base = 1
        val f = { base }
        base = 100
        assertEquals(100, f())
        // 흔한 실수: Int 순환, UInt 순환, 포함 검사
        val a = 2_000_000_000
        assertEquals(-294_967_296, a + a)
        val u = UInt.MAX_VALUE
        assertEquals(0u, u + 1u)
        assertTrue('k' in "kotlin")
    }

    @Test
    fun `레슨 02 퀴즈`() {
        val a = intArrayOf(1, 2, 3)
        val b = a
        b[0] = 9
        assertEquals(9, a[0])
        val c = intArrayOf(1, 2, 3)
        val d = c.copyOf()
        d[0] = 9
        assertEquals(1, c[0])
    }

    @Test
    fun `레슨 03 퀴즈`() {
        assertEquals(1, PriorityQueue(listOf(3, 1, 2)).peek())
        assertEquals(3, PriorityQueue<Int>(reverseOrder()).apply { addAll(listOf(3, 1, 2)) }.peek())
        val m = mutableMapOf<String, Int>()
        assertNull(m["a"])
        assertEquals(0, m.size)
        assertEquals(listOf(1, 2), listOf(1, 1, 2, 1).distinct())
        // 흔한 실수: 배열 범위 밖, merge 개수 증가, sum 순환
        assertFailsWith<ArrayIndexOutOfBoundsException> { IntArray(3)[3] }
        val counts = mutableMapOf<String, Int>()
        for (w in listOf("b", "a", "b")) counts.merge(w, 1, Int::plus)
        assertEquals(mapOf("b" to 2, "a" to 1), counts)
        assertEquals(-294_967_296, listOf(2_000_000_000, 2_000_000_000).sum())
    }

    @Test
    fun `레슨 06 퀴즈`() {
        val e = assertFailsWith<NullPointerException> {
            val name: String = LegacyNames.find(99)
            println(name)
        }
        assertEquals("find(...) must not be null", e.message)
        val solve = Solve::class.java.getDeclaredConstructor().newInstance()
        assertEquals(0, solve.problemId)
        assertNull(solve.memo as String?)
    }
}
