package lesson04

import judge.runWithStdio
import java.io.DataInputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// 레슨 04: Kotlin 컴파일 결과는 JVM 클래스 파일, 실행 시점 결과는 C++과 같음
class RuntimeTest {
    @Test
    fun `클래스 파일 앞 4바이트는 CAFEBABE`() {
        val stream = Class.forName("lesson04.SumToKt").getResourceAsStream("SumToKt.class")!!
        DataInputStream(stream).use { assertEquals(0xCAFEBABE.toInt(), it.readInt()) }
    }

    @Test
    fun `Kotlin 클래스에는 kotlin Metadata 어노테이션 포함`() {
        assertTrue(Class.forName("lesson04.SumToKt").isAnnotationPresent(Metadata::class.java))
    }

    @Test
    fun `sumTo와 hello 출력`() {
        assertEquals(0L, sumTo(0))
        assertEquals(5050L, sumTo(100))
        assertEquals(5_000_050_000, sumTo(100_000))
        assertEquals("hello\n", runWithStdio("") { main() })
    }
}
