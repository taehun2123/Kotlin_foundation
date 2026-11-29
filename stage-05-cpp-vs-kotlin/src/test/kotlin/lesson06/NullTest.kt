package lesson06

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

// 레슨 06: 플랫폼 타입, JSpecify 어노테이션, Java에서 Kotlin으로 전달한 null
class NullTest {
    @Test
    fun `플랫폼 타입을 String 변수에 대입하면 대입 지점에서 예외`() {
        val e = assertFailsWith<NullPointerException> {
            val name: String = LegacyNames.find(99)
            println(name)
        }
        assertEquals("find(...) must not be null", e.message)
        assertEquals("kim", legacyName(1))
        assertFailsWith<NullPointerException> { legacyName(99) }
    }

    @Test
    fun `플랫폼 타입을 추론 변수에 저장하면 사용 지점에서 예외`() {
        val name = LegacyNames.find(99)
        assertFailsWith<NullPointerException> { name.length }
        assertNull(name)
    }

    @Test
    fun `플랫폼 타입을 nullable 타입으로 받으면 null 처리 강제`() {
        assertEquals(3, legacyNameLength(1))
        assertEquals(0, legacyNameLength(99))
    }

    @Test
    fun `JSpecify Nullable은 nullable 타입, NullMarked는 non-null 타입`() {
        assertEquals(3, markedNameLength(2))
        assertEquals(0, markedNameLength(99))
        val name: String = MarkedNames.findOrEmpty(99)
        assertEquals("", name)
    }

    @Test
    fun `Java에서 Kotlin non-null 매개변수에 null 전달`() {
        val e = assertFailsWith<NullPointerException> { NullFromJava.greetNull() }
        assertEquals(
            "Parameter specified as non-null is null: method lesson06.NullBoundaryKt.greet, parameter name",
            e.message,
        )
    }

    @Test
    fun `null 원소가 있는 Java 리스트`() {
        val list = LegacyNames.withNull()
        assertFailsWith<NullPointerException> { list.map { it.length } }
        assertEquals(listOf(3, -1), list.map { it?.length ?: -1 })
    }
}
