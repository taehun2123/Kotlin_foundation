package lesson02

// Int끼리 더하면 Int 범위에서 계산되므로 먼저 Long으로 변환
fun sumAsLong(a: Int, b: Int): Long = a.toLong() + b

fun nearlyEqual(a: Double, b: Double, eps: Double = 1e-9): Boolean = kotlin.math.abs(a - b) < eps

fun digitSum(number: String): Int = number.sumOf { it.digitToInt() }

fun describe(name: String, score: Int): String = "$name: ${score}점 (${if (score >= 60) "통과" else "재시험"})"
