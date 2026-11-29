package lab.kt.sortsearch

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.StringTokenizer

// 정렬 후 탐색: 질의 값 x의 개수 = lowerBound(x + 1) - lowerBound(x), 질의마다 O(log N)
// 입력: N, 정수 N개, M, 질의 정수 M개 (절댓값 10,000,000 이하)
fun main() {
    val br = BufferedReader(InputStreamReader(System.`in`))
    val n = br.readLine().trim().toInt()
    val st = StringTokenizer(br.readLine())
    val a = IntArray(n) { st.nextToken().toInt() }
    a.sort()
    val m = br.readLine().trim().toInt()
    val qt = StringTokenizer(br.readLine())
    val sb = StringBuilder()
    repeat(m) {
        val x = qt.nextToken().toInt()
        sb.append(lowerBound(a, x + 1) - lowerBound(a, x)).append(' ')
    }
    println(sb.trimEnd())
}

// x 이상인 첫 위치, 없으면 a.size (C++ lower_bound와 같은 결과)
private fun lowerBound(a: IntArray, x: Int): Int {
    var lo = 0
    var hi = a.size
    while (lo < hi) {
        val mid = (lo + hi) ushr 1
        if (a[mid] < x) lo = mid + 1 else hi = mid
    }
    return lo
}
