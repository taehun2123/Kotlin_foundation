package lesson08.eof

import java.util.StringTokenizer

// 줄 수가 주어지지 않는 입력: readLine()이 null이면 종료
fun main() {
    val br = System.`in`.bufferedReader()
    val sb = StringBuilder()
    for (line in generateSequence(br::readLine)) {
        if (line.isBlank()) continue
        val st = StringTokenizer(line)
        sb.append(st.nextToken().toInt() + st.nextToken().toInt()).append('\n')
    }
    print(sb)
}
