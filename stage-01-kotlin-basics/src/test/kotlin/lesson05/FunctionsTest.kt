package lesson05

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FunctionsTest {
    @Test
    fun `기본값과 명명 인자`() {
        assertEquals(9L, power(3))
        assertEquals(1024L, power(base = 2, exp = 10))
    }

    @Test
    fun `확장 함수`() {
        assertTrue(4.isEven())
        assertFalse(7.isEven())
    }

    @Test
    fun `람다와 함수 참조`() {
        assertEquals(12, applyTwice(3) { it * 2 })
        assertEquals(5, applyTwice(3, Int::inc))
        assertEquals(listOf(2, 4), listOf(1, 2, 3, 4).filter(Int::isEven))
    }

    @Test
    fun `배열 인자는 같은 객체를 참조`() {
        val arr = intArrayOf(1, 2, 3)
        setFirst(arr, 9)
        assertEquals(9, arr[0])
    }

    @Test
    fun `모음 개수와 최대공약수`() {
        assertEquals(4, countVowels("kotlin is fun"))
        assertEquals(6L, gcd(48, 18))
        assertEquals(1L, gcd(1_000_000_007, 998_244_353))
    }

    @Test
    fun `지역 함수로 도달 가능한 노드 수`() {
        val graph = mapOf(1 to listOf(2, 3), 2 to listOf(4), 3 to listOf(1), 5 to listOf(1))
        assertEquals(4, countReachable(graph, 1))
    }

    @Test
    fun `apply로 객체 설정`() {
        val report = buildReport(listOf(70, 90, 80))
        assertEquals("점수 3개", report.title)
        assertEquals(listOf("합계 240", "최고 90"), report.lines)
    }
}
