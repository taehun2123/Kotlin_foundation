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
import java.util.concurrent.TimeUnit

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
 * - 폴더 이름: 풀이 이름 (예: boj.p1000)
 * - C++ 풀이: [cppRoot]/boj/p1000.cpp가 있으면 컴파일 후 실행
 * - Kotlin 풀이: C++ 파일이 없으면 boj/p1000/Main.kt의 main 실행
 * - 폴더 내용: 1.in, 1.out 형식의 입력과 기대 출력 쌍
 * - 시간 제한: [timeout] 초과 시 실패
 */
fun judgeCases(
    casesDir: File,
    cppRoot: File? = null,
    includeDirs: List<File> = emptyList(),
    timeout: Duration = Duration.ofSeconds(10),
): List<DynamicNode> =
    casesDir.listFiles { file -> file.isDirectory }.orEmpty().sortedBy { it.name }.map { dir ->
        val cppFile = cppRoot?.let { File(it, dir.name.replace('.', '/') + ".cpp") }?.takeIf { it.exists() }
        val run: (File) -> String
        if (cppFile != null) {
            // 문제당 1회 컴파일, 실패 시 해당 문제의 케이스 전부 실패 처리
            val binary = lazy { runCatching { compileCpp(cppFile, includeDirs) } }
            run = { inFile -> runBinary(binary.value.getOrThrow(), inFile, timeout, mergeStderr = false) }
        } else {
            val main = Class.forName("${dir.name}.MainKt").getMethod("main", Array<String>::class.java)
            run = { inFile ->
                assertTimeoutPreemptively(timeout) { runWithStdio(inFile.readText()) { main.invoke(null, arrayOf<String>()) } }
            }
        }
        val tests = dir.listFiles { file -> file.extension == "in" }.orEmpty().sortedBy { it.name }.map { inFile ->
            val outFile = File(dir, "${inFile.nameWithoutExtension}.out")
            // 이름 형식 "패키지/N.in": 사이트 빌드에서 테스트 결과 XML로 문제별 통과 여부 집계
            DynamicTest.dynamicTest("${dir.name}/${inFile.name}") {
                assertEquals(normalize(outFile.readText()), normalize(run(inFile)), "${dir.name}/${inFile.name}")
            }
        }
        DynamicContainer.dynamicContainer(dir.name, tests)
    }

/**
 * C++ 소스 컴파일
 * - 컴파일러: 환경 변수 CXX, 없으면 c++ (macOS clang, Linux g++)
 * - 옵션: -std=c++17 -O2, [includeDirs]는 -I로 전달
 */
fun compileCpp(source: File, includeDirs: List<File> = emptyList()): File {
    val binary = File.createTempFile("judge-", ".bin").apply { deleteOnExit() }
    val command = listOf(System.getenv("CXX") ?: "c++", "-std=c++17", "-O2") +
        includeDirs.map { "-I${it.absolutePath}" } +
        listOf("-o", binary.absolutePath, source.absolutePath)
    val process = ProcessBuilder(command).redirectErrorStream(true).start()
    val log = process.inputStream.bufferedReader().readText()
    check(process.waitFor() == 0) { "컴파일 실패: ${source.path}\n$log" }
    return binary
}

/**
 * 실행 파일 실행
 * - 입력: [input] 파일을 표준 입력으로 연결
 * - 출력: 표준 출력 문자열, [mergeStderr]가 true이면 표준 오류 포함
 * - 실패: 시간 초과 또는 종료 코드 0 이외
 */
fun runBinary(binary: File, input: File, timeout: Duration, mergeStderr: Boolean): String {
    val output = File.createTempFile("judge-", ".out").apply { deleteOnExit() }
    val builder = ProcessBuilder(binary.absolutePath).redirectInput(input).redirectOutput(output)
    if (mergeStderr) builder.redirectErrorStream(true) else builder.redirectError(ProcessBuilder.Redirect.DISCARD)
    val process = builder.start()
    if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
        process.destroyForcibly()
        error("시간 초과: ${timeout.toMillis()}ms")
    }
    val text = output.readText()
    check(process.exitValue() == 0) { "비정상 종료 코드 ${process.exitValue()}\n$text" }
    return text
}

/**
 * C++ 단위 테스트 동적 생성
 * - 대상: [testRoot] 아래 *_test.cpp
 * - 판정: 종료 코드 0이면 통과, assert 실패는 비정상 종료로 실패
 */
fun cppTests(testRoot: File, includeDirs: List<File>, timeout: Duration = Duration.ofSeconds(10)): List<DynamicNode> {
    if (!testRoot.isDirectory) return emptyList()
    val empty = File.createTempFile("judge-", ".in").apply { deleteOnExit() }
    return testRoot.walkTopDown().filter { it.name.endsWith("_test.cpp") }.sortedBy { it.path }.map { file ->
        DynamicTest.dynamicTest(file.relativeTo(testRoot).path) {
            runBinary(compileCpp(file, includeDirs), empty, timeout, mergeStderr = true)
        }
    }.toList()
}
