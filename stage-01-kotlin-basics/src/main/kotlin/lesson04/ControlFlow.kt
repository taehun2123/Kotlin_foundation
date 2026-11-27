package lesson04

fun season(month: Int): String = when (month) {
    12, 1, 2 -> "겨울"
    in 3..5 -> "봄"
    in 6..8 -> "여름"
    in 9..11 -> "가을"
    else -> throw IllegalArgumentException("월은 1~12: $month")
}

fun fizzBuzz(n: Int): List<String> = (1..n).map {
    when {
        it % 15 == 0 -> "FizzBuzz"
        it % 3 == 0 -> "Fizz"
        it % 5 == 0 -> "Buzz"
        else -> it.toString()
    }
}

// 숫자 계단: 1, 12, 123, ...
fun numberStairs(n: Int): String = (1..n).joinToString("\n") { row ->
    (1..row).joinToString("")
}

// 라벨 break: 바깥 반복문까지 한 번에 종료
fun firstPairWithSum(numbers: IntArray, target: Int): Pair<Int, Int>? {
    var found: Pair<Int, Int>? = null
    outer@ for (i in numbers.indices) {
        for (j in i + 1..<numbers.size) {
            if (numbers[i] + numbers[j] == target) {
                found = i to j
                break@outer
            }
        }
    }
    return found
}
