package judge

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicNode
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.assertTimeoutPreemptively
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.time.Duration

/**
 * 표준 입출력 교체 실행
 * - 입력: [input] 문자열을 System.in으로 설정
 * - 출력: System.out에 쓴 내용을 문자열로 반환
 */
fun runWithStdio(input: String, main: () -> Unit): String {
    val originalIn = System.`in`
    val originalOut = System.out
    val buffer = ByteArrayOutputStream()
    System.setIn(ByteArrayInputStream(input.toByteArray(Charsets.UTF_8)))
    System.setOut(PrintStream(buffer, true, Charsets.UTF_8))
    try {
        main()
    } finally {
        System.out.flush()
        System.setIn(originalIn)
        System.setOut(originalOut)
    }
    return buffer.toString(Charsets.UTF_8)
}

/**
 * 출력 비교용 정규화
 * - 줄 끝 공백 제거
 * - 마지막 빈 줄 제거
 */
fun normalize(output: String): String =
    output.replace("\r\n", "\n")
        .lines()
        .map { it.trimEnd() }
        .dropLastWhile { it.isEmpty() }
        .joinToString("\n")

/**
 * 케이스 폴더 기반 동적 테스트 생성
 * - 폴더 이름: 풀이 패키지 이름 (예: boj.p1000 → boj/p1000/Main.kt)
 * - 폴더 내용: 1.in, 1.out 형식의 입력과 기대 출력 쌍
 * - 시간 제한: [timeout] 초과 시 실패
 */
fun judgeCases(casesDir: File, timeout: Duration = Duration.ofSeconds(10)): List<DynamicNode> =
    casesDir.listFiles { file -> file.isDirectory }.orEmpty().sortedBy { it.name }.map { dir ->
        val main = Class.forName("${dir.name}.MainKt").getMethod("main", Array<String>::class.java)
        val tests = dir.listFiles { file -> file.extension == "in" }.orEmpty().sortedBy { it.name }.map { inFile ->
            val outFile = File(dir, "${inFile.nameWithoutExtension}.out")
            // 이름 형식 "패키지/N.in": 사이트 빌드에서 테스트 결과 XML로 문제별 통과 여부 집계
            DynamicTest.dynamicTest("${dir.name}/${inFile.name}") {
                val actual = assertTimeoutPreemptively(timeout) {
                    runWithStdio(inFile.readText()) { main.invoke(null, arrayOf<String>()) }
                }
                assertEquals(normalize(outFile.readText()), normalize(actual), "${dir.name}/${inFile.name}")
            }
        }
        DynamicContainer.dynamicContainer(dir.name, tests)
    }
