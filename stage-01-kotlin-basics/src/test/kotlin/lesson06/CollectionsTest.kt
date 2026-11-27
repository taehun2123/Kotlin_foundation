package lesson06

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CollectionsTest {
    @Test
    fun `컬렉션 파이프라인`() {
        val source = listOf(5, 3, 8, 1, 6)
        assertEquals(listOf(30, 50), pipeline(source))
        assertEquals(listOf(5, 3, 8, 1, 6), source)
    }

    @Test
    fun `읽기 전용 List와 MutableList`() {
        val numbers = mutableListOf(3, 1, 2)
        val sorted = numbers.sorted()
        numbers.sort()
        assertEquals(listOf(1, 2, 3), sorted)
        assertEquals(listOf(1, 2, 3), numbers)
    }

    @Test
    fun `단어 빈도`() {
        assertEquals(mapOf("a" to 2, "b" to 1), wordFrequency("a  b a"))
    }

    @Test
    fun `여러 기준 정렬`() {
        val students = listOf(Student("lee", 80), Student("kim", 90), Student("ahn", 80))
        assertEquals(listOf("kim", "ahn", "lee"), ranking(students))
    }

    @Test
    fun `2차원 배열`() {
        val board = grid(2, 3)
        board[1][2] = 7
        assertEquals(listOf(0, 0, 7), board[1].toList())
        assertEquals(0, board[0][2])
    }

    @Test
    fun `자주 쓰는 집계 함수`() {
        val numbers = listOf(4, 7, 1, 9)
        assertEquals(21, numbers.sum())
        assertEquals(9, numbers.max())
        assertEquals(3, numbers.indexOf(9))
        assertNull(emptyList<Int>().maxOrNull())
        assertEquals(listOf(listOf(4, 7), listOf(1, 9)), numbers.chunked(2))
        assertEquals(mapOf('a' to 2, 'b' to 1), countByFirstChar(listOf("apple", "avocado", "banana")))
    }
}
