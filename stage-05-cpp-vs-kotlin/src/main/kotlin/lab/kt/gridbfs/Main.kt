package lab.kt.gridbfs

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.StringTokenizer

// 격자 최단 거리: (1, 1)에서 BFS, 시작 칸을 1로 센 (N, M)까지의 칸 수, 도달 불가는 -1
// 입력: N M, 길이 M의 문자열 N줄 ('1' 이동 가능, '0' 벽)
fun main() {
    val br = BufferedReader(InputStreamReader(System.`in`))
    val st = StringTokenizer(br.readLine())
    val n = st.nextToken().toInt()
    val m = st.nextToken().toInt()
    val grid = Array(n) { br.readLine() }
    val dist = Array(n) { IntArray(m) }
    val dr = intArrayOf(-1, 1, 0, 0)
    val dc = intArrayOf(0, 0, -1, 1)
    // 칸 번호 r * m + c 저장: Pair 객체 생성 방지
    val queue = ArrayDeque<Int>()
    if (grid[0][0] == '1') {
        dist[0][0] = 1
        queue.addLast(0)
    }
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        val r = cur / m
        val c = cur % m
        for (d in 0 until 4) {
            val nr = r + dr[d]
            val nc = c + dc[d]
            if (nr !in 0 until n || nc !in 0 until m) continue
            if (grid[nr][nc] != '1' || dist[nr][nc] != 0) continue
            dist[nr][nc] = dist[r][c] + 1
            queue.addLast(nr * m + nc)
        }
    }
    println(if (dist[n - 1][m - 1] == 0) -1 else dist[n - 1][m - 1])
}
