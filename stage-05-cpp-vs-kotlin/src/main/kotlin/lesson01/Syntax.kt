package lesson01

// 레슨 01: C++ 문법과 대응하는 Kotlin 코드 (C++ 대응: lesson01/syntax.hpp)

// 함수: 반환 타입을 매개변수 뒤에 선언, 식 본문
fun add(a: Int, b: Int): Int = a + b

// 기본값 매개변수: 호출부에서 이름 지정 가능 (repeatText("ab", times = 3))
fun repeatText(text: String, times: Int = 2): String = text.repeat(times)

// if는 식: 결과를 바로 반환
fun grade(score: Int): String = if (score >= 90) "A" else if (score >= 80) "B" else "C"

// when: 분기 실행 후 종료, break 불필요
fun daysIn(month: Int): Int = when (month) {
    2 -> 28
    4, 6, 9, 11 -> 30
    else -> 31
}

// data class: equals, hashCode, toString, copy 자동 생성
data class Point(val x: Int, val y: Int) {
    fun dist2(): Int = x * x + y * y
}

// 제네릭: 상한 T : Comparable<T>로 비교 가능 타입 제한, 실행 시점 타입 인자 제거
fun <T : Comparable<T>> largest(values: List<T>): T {
    require(values.isNotEmpty()) { "empty" }
    var best = values[0]
    for (x in values) if (best < x) best = x
    return best
}

// 람다: 바깥 변수 limit를 캡처 목록 없이 참조
fun countAbove(values: List<Int>, limit: Int): Int = values.count { it > limit }

// 예외: 숫자 아님은 toInt가 NumberFormatException, 0 이하는 직접 throw
fun parsePositive(text: String): Int {
    val value = text.toInt()
    if (value <= 0) throw IllegalArgumentException("not positive: $text")
    return value
}

// 문자열: indexOf 실패 시 -1, substring(시작 위치, 끝 위치)
fun between(s: String, open: Char, close: Char): String {
    val l = s.indexOf(open)
    if (l < 0) return ""
    val r = s.indexOf(close, l + 1)
    if (r < 0) return ""
    return s.substring(l + 1, r)
}
