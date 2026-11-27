package lesson07

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame

class ClassesTest {
    @Test
    fun `data class가 생성하는 기능`() {
        val p = Point(1, 2)
        assertEquals(Point(1, 2), p)
        assertEquals("Point(r=1, c=2)", p.toString())
        assertEquals(Point(3, 2), p.copy(r = 3))
        val (r, c) = p
        assertEquals(1 to 2, r to c)
        assertEquals(1, setOf(Point(1, 2), Point(1, 2)).size)
    }

    @Test
    fun `연산자 오버로딩`() {
        assertEquals(Point(0, 3), Point(1, 2) + Point(-1, 1))
    }

    @Test
    fun `enum 방향 전환`() {
        assertEquals(Direction.RIGHT, Direction.UP.turnRight())
        assertEquals(Direction.UP, Direction.LEFT.turnRight())
        assertEquals(Direction.LEFT, Direction.UP.turnLeft())
        assertEquals(Point(2, 1), Direction.DOWN.move(Point(1, 1)))
    }

    @Test
    fun `sealed interface 분기`() {
        assertEquals("값 12", describe(parse("12")))
        assertEquals("숫자 아님: x", describe(parse("x")))
    }

    @Test
    fun `private set 프로퍼티`() {
        val counter = Counter()
        repeat(3) { counter.increase() }
        assertEquals(3, counter.count)
    }

    @Test
    fun `companion object 팩토리`() {
        assertEquals(100.0, Temperature.ofFahrenheit(212.0).celsius, 1e-9)
        assertFailsWith<IllegalArgumentException> { Temperature.ofCelsius(-300.0) }
        assertNotSame(Temperature.ofCelsius(1.0), Temperature.ofCelsius(1.0))
    }

    @Test
    fun `open 클래스 상속`() {
        val shape: Shape = Rectangle(2.0, 3.0)
        assertEquals("사각형", shape.name)
        assertEquals(6.0, shape.area())
    }
}
