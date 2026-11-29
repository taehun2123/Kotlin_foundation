package lab

import kotlin.random.Random

// 레슨 05 실습 알고리즘 이름: 채점 케이스 폴더 lab.cpp.<이름>, lab.kt.<이름>
val labNames = listOf("prefixsum", "gridbfs", "sortsearch")

// 측정, 비교 테스트용 입력 생성: 같은 seed는 같은 입력
// - prefixsum: N = M = size, 값 0~1000
// - gridbfs: size × size 격자, 칸의 70%가 이동 가능
// - sortsearch: N = M = size, 값 범위가 좁아 중복 포함
fun generateInput(name: String, size: Int, seed: Long = 1): String {
    val random = Random(seed)
    val sb = StringBuilder()
    when (name) {
        "prefixsum" -> {
            sb.append(size).append(' ').append(size).append('\n')
            repeat(size) { sb.append(random.nextInt(0, 1001)).append(' ') }
            sb.append('\n')
            repeat(size) {
                val i = random.nextInt(1, size + 1)
                sb.append(i).append(' ').append(random.nextInt(i, size + 1)).append('\n')
            }
        }
        "gridbfs" -> {
            sb.append(size).append(' ').append(size).append('\n')
            for (r in 0 until size) {
                for (c in 0 until size) {
                    val end = (r == 0 && c == 0) || (r == size - 1 && c == size - 1)
                    sb.append(if (end || random.nextInt(10) < 7) '1' else '0')
                }
                sb.append('\n')
            }
        }
        "sortsearch" -> {
            sb.append(size).append('\n')
            repeat(size) { sb.append(random.nextInt(-1000, 1001)).append(' ') }
            sb.append('\n').append(size).append('\n')
            repeat(size) { sb.append(random.nextInt(-1200, 1201)).append(' ') }
            sb.append('\n')
        }
        else -> throw IllegalArgumentException("알 수 없는 실습 이름: $name")
    }
    return sb.toString()
}
