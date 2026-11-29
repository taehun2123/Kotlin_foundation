package lesson03

import java.util.PriorityQueue
import java.util.TreeSet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

// 레슨 03: containers_test.cpp와 같은 항목의 Kotlin 동작
class CollectionsTest {
    @Test
    fun `TreeMap은 키 순서, mutableMapOf는 삽입 순서`() {
        assertEquals(listOf("a" to 1, "b" to 2), wordCounts(listOf("b", "a", "b")))
        val linked = mutableMapOf("b" to 1, "a" to 2)
        assertEquals(listOf("b", "a"), linked.keys.toList())
        assertEquals(listOf("a", "b"), linked.toSortedMap().keys.toList())
    }

    @Test
    fun `map 조회는 삽입 없음, getOrPut은 삽입`() {
        val m = mutableMapOf<String, Int>()
        assertNull(m["x"])
        assertEquals(0, m.size)
        assertEquals(0, m.getOrPut("x") { 0 })
        assertEquals(1, m.size)
    }

    @Test
    fun `TreeSet 이웃 값`() {
        val s = TreeSet(listOf(10, 20, 30))
        assertEquals(20 to 30, neighbors(s, 25))
        assertEquals(null to 10, neighbors(s, 10))
        assertEquals(30 to null, neighbors(s, 31))
    }

    @Test
    fun `PriorityQueue 기본 방향은 최소 힙`() {
        assertEquals(listOf(5, 4), largestK(listOf(3, 1, 4, 1, 5), 2))
        assertEquals(listOf(1, 1), smallestK(listOf(3, 1, 4, 1, 5), 2))
        assertEquals(1, PriorityQueue(listOf(3, 1, 2)).peek())
    }

    @Test
    fun `조건 삭제와 중복 제거`() {
        val list = mutableListOf(1, 2, 1, 3)
        eraseValue(list, 1)
        assertEquals(listOf(2, 3), list)
        assertEquals(listOf(1, 2), listOf(1, 1, 2, 1).distinct())
        assertEquals(listOf(1, 2, 3), sortedDistinct(listOf(3, 1, 3, 2)))
    }

    @Test
    fun `인덱스 범위 검사와 binarySearch 삽입 위치`() {
        val list = listOf(1, 2, 3)
        assertFailsWith<IndexOutOfBoundsException> { list[3] }
        assertNull(list.getOrNull(3))
        assertEquals(-3, listOf(10, 20, 30).binarySearch(25))
        assertEquals(1, listOf(10, 20, 30).binarySearch(20))
    }

    @Test
    fun `List Int 원소는 Integer 객체, IntArray는 int 배열`() {
        assertEquals("int", 1.javaClass.name)
        assertEquals("java.lang.Integer", (listOf(1)[0] as Any).javaClass.name)
        assertEquals("[I", IntArray::class.java.name)
        assertEquals("[Ljava.lang.Integer;", Array<Int>::class.java.name)
    }

    @Test
    fun `컬렉션 함수 결과 타입`() {
        val big = listOf(2_000_000_000, 2_000_000_000)
        assertEquals(-294_967_296, big.sum())
        assertEquals(4_000_000_000L, big.sumOf { it.toLong() })
        assertEquals(5, listOf(5, 1, 4).max())
        assertEquals(2, listOf(5, 1, 4).count { it > 1 })
    }
}
