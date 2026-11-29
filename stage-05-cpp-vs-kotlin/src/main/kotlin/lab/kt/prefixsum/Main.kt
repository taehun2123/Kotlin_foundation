package lab.kt.prefixsum

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.StringTokenizer

// 구간 합: prefix[i] = a[1] + ... + a[i], 질의마다 prefix[j] - prefix[i - 1]
// 입력: N M, 정수 N개(0~1000), 질의 M줄 (1 <= i <= j <= N)
fun main() {
    val br = BufferedReader(InputStreamReader(System.`in`))
    var st = StringTokenizer(br.readLine())
    val n = st.nextToken().toInt()
    val m = st.nextToken().toInt()
    val prefix = LongArray(n + 1)
    st = StringTokenizer(br.readLine())
    for (i in 1..n) prefix[i] = prefix[i - 1] + st.nextToken().toInt()
    val sb = StringBuilder()
    repeat(m) {
        st = StringTokenizer(br.readLine())
        val i = st.nextToken().toInt()
        val j = st.nextToken().toInt()
        sb.append(prefix[j] - prefix[i - 1]).append('\n')
    }
    print(sb)
}
