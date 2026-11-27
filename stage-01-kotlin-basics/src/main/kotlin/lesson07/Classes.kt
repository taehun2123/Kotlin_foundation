package lesson07

data class Point(val r: Int, val c: Int) {
    operator fun plus(other: Point) = Point(r + other.r, c + other.c)
}

// 시뮬레이션 문제의 방향 전환에 사용
enum class Direction(val dr: Int, val dc: Int) {
    UP(-1, 0), RIGHT(0, 1), DOWN(1, 0), LEFT(0, -1);

    fun turnRight(): Direction = entries[(ordinal + 1) % entries.size]
    fun turnLeft(): Direction = entries[(ordinal + 3) % entries.size]
    fun move(p: Point): Point = p + Point(dr, dc)
}

sealed interface ParseResult {
    data class Ok(val value: Int) : ParseResult
    data class Error(val message: String) : ParseResult
}

fun parse(text: String): ParseResult =
    text.toIntOrNull()?.let { ParseResult.Ok(it) } ?: ParseResult.Error("숫자 아님: $text")

// sealed 타입은 when에서 else 없이 모든 경우 검사
fun describe(result: ParseResult): String = when (result) {
    is ParseResult.Ok -> "값 ${result.value}"
    is ParseResult.Error -> result.message
}

class Counter {
    var count = 0
        private set

    fun increase() {
        count++
    }
}

class Temperature private constructor(val celsius: Double) {
    companion object {
        const val ABSOLUTE_ZERO = -273.15

        fun ofCelsius(value: Double): Temperature {
            require(value >= ABSOLUTE_ZERO) { "절대영도 미만: $value" }
            return Temperature(value)
        }

        fun ofFahrenheit(value: Double) = ofCelsius((value - 32) * 5 / 9)
    }
}

// 클래스는 기본 final이므로 상속하려면 open 필요
open class Shape(val name: String) {
    open fun area(): Double = 0.0
}

class Rectangle(private val width: Double, private val height: Double) : Shape("사각형") {
    override fun area() = width * height
}
