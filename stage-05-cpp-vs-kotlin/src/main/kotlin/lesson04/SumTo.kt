package lesson04

// 1부터 n까지의 합: 컴파일 결과 비교용 (C++ 대응: lesson04/sum_to.cpp)
fun sumTo(n: Int): Long {
    var sum = 0L
    for (i in 1..n) sum += i
    return sum
}
