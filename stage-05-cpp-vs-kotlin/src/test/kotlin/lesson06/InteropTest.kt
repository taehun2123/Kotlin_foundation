package lesson06

import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// 레슨 06: Kotlin에서 JDK 클래스와 Java 코드 호출
class InteropTest {
    @Test
    fun `JDK 클래스 getter는 프로퍼티, TreeMap은 인덱스 연산자`() {
        assertEquals("MONDAY", weekdayOf(2027, 3, 15))
        assertEquals(20, firstKeyAtLeast(listOf(30, 10, 20), 15))
        assertEquals(null, firstKeyAtLeast(listOf(30, 10, 20), 31))
    }

    @Test
    fun `Java getter, setter는 프로퍼티 문법`() {
        assertEquals("kim true", memberSummary())
    }

    @Test
    fun `Java 함수형 인터페이스에 람다 전달`() {
        assertEquals(2, countLong(listOf("ab", "abc", "kotlin")))
    }

    @Test
    fun `Java checked exception은 Kotlin 호출부에서 처리 선택`() {
        val file = Files.createTempFile("lesson06-", ".txt")
        Files.writeString(file, "first\nsecond")
        assertEquals("first", firstLine(file))
        Files.delete(file)
        assertFailsWith<NoSuchFileException> { firstLine(Path.of("missing-lesson06.txt")) }
    }
}
