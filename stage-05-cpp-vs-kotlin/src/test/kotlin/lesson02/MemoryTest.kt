package lesson02

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame

// 레슨 02: memory_test.cpp와 같은 항목의 Kotlin 동작
class MemoryTest {
    @Test
    fun `대입과 함수 인자는 같은 객체 참조`() {
        val a = intArrayOf(1, 2, 3)
        val b = a
        b[0] = 9
        assertSame(a, b)
        assertEquals(9, a[0])
        setFirst(a, 7)
        assertEquals(7, a[0])
    }

    @Test
    fun `원본 유지는 명시적 복사`() {
        val a = intArrayOf(1, 2, 3)
        val b = withFirst(a, 7)
        assertEquals(listOf(1, 2, 3), a.toList())
        assertEquals(listOf(7, 2, 3), b.toList())
        val c = Counter(1)
        val alias = c
        val copied = c.copy()
        alias.value = 5
        assertEquals(5, c.value)
        assertEquals(1, copied.value)
        assertNotSame(c, copied)
    }

    @Test
    fun `use 블록은 예외 발생 시에도 close 호출`() {
        val log = mutableListOf<String>()
        Resource(log, "a").use { Resource(log, "b").use { } }
        assertEquals(listOf("open a", "open b", "close b", "close a"), log)
        log.clear()
        try {
            Resource(log, "c").use { error("fail") }
        } catch (e: IllegalStateException) {
            log += "catch"
        }
        assertEquals(listOf("open c", "close c", "catch"), log)
    }

    @Test
    fun `순회 중 원소 삭제는 ConcurrentModificationException`() {
        val list = mutableListOf(1, 2, 3)
        assertFailsWith<ConcurrentModificationException> {
            for (x in list) if (x == 1) list.remove(x)
        }
        list.removeAll { it == 2 }
        assertEquals(listOf(3), list)
    }

    @Test
    fun `null 가능 반환과 엘비스`() {
        assertEquals(1, findIndex(listOf(4, 5, 6), 5))
        assertNull(findIndex(listOf(4, 5, 6), 9))
        assertEquals(-1, findIndex(listOf(4, 5, 6), 9) ?: -1)
    }
}
