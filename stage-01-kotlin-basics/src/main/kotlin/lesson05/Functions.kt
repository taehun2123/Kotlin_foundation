package lesson05

// 기본값과 단일 식 함수
fun power(base: Long, exp: Int = 2): Long {
    var result = 1L
    repeat(exp) { result *= base }
    return result
}

// 확장 함수: Int에 isEven 멤버가 있는 것처럼 호출
fun Int.isEven(): Boolean = this % 2 == 0

// 고차 함수: 함수를 인자로 전달
fun applyTwice(x: Int, f: (Int) -> Int): Int = f(f(x))

// 매개변수는 val이므로 재할당 불가, 배열 내용은 변경 가능
fun setFirst(arr: IntArray, value: Int) {
    arr[0] = value
}

fun countVowels(text: String): Int = text.count { it in "aeiou" }

// tailrec: 꼬리 재귀를 반복문으로 컴파일
tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)

// 지역 함수: 바깥 변수(visited)를 그대로 사용
fun countReachable(graph: Map<Int, List<Int>>, start: Int): Int {
    val visited = mutableSetOf<Int>()
    fun visit(node: Int) {
        if (!visited.add(node)) return
        graph[node].orEmpty().forEach(::visit)
    }
    visit(start)
    return visited.size
}

// 스코프 함수 apply, also
data class Report(var title: String = "", val lines: MutableList<String> = mutableListOf())

fun buildReport(scores: List<Int>): Report = Report().apply {
    title = "점수 ${scores.size}개"
    lines += "합계 ${scores.sum()}"
    lines += "최고 ${scores.max()}"
}.also { check(it.lines.size == 2) }
