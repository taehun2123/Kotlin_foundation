package lesson08.sum

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.StringTokenizer

// 정수 N개의 합: 합은 Int 범위를 넘을 수 있으므로 Long 사용
fun main() {
    val br = BufferedReader(InputStreamReader(System.`in`))
    val n = br.readLine().trim().toInt()
    val st = StringTokenizer(br.readLine())
    var sum = 0L
    repeat(n) { sum += st.nextToken().toInt() }
    println(sum)
}
