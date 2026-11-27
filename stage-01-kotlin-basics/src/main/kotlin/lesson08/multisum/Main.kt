package lesson08.multisum

import java.util.StringTokenizer

// T줄의 A+B: 결과를 StringBuilder에 모아 한 번에 출력
fun main() {
    val br = System.`in`.bufferedReader()
    val t = br.readLine().trim().toInt()
    val sb = StringBuilder()
    repeat(t) {
        val st = StringTokenizer(br.readLine())
        val a = st.nextToken().toInt()
        val b = st.nextToken().toInt()
        sb.append(a + b).append('\n')
    }
    print(sb)
}
