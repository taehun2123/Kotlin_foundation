package lab

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.lang.ref.Reference
import kotlin.random.Random
import lab.kt.gridbfs.main as gridBfs
import lab.kt.prefixsum.main as prefixSum
import lab.kt.sortsearch.main as sortSearch

// 레슨 04, 05 측정: ./gradlew :stage-05-cpp-vs-kotlin:benchmark
// - C++: c++ -std=c++17 -O2 컴파일 후 프로세스 실행 (시작부터 종료까지)
// - Kotlin 프로세스: 현재 JVM과 같은 java, 같은 클래스 경로로 새 JVM 실행 (JVM 시작 포함)
// - Kotlin 예열 후: 같은 JVM에서 main 반복 호출, 예열 WARMUP회 제외 RUNS회 중앙값
// - 메모리: /usr/bin/time -l의 maximum resident set size
// shortcut: /usr/bin/time -l은 macOS 형식, Linux 측정 시 -v 출력 파싱으로 교체
private const val PROCESS_RUNS = 10
private const val RSS_RUNS = 3
private const val WARMUP = 10
private const val RUNS = 30
private const val CURVE_ROUNDS = 30
private val SIZES = mapOf("prefixsum" to 1_000_000, "gridbfs" to 2_000, "sortsearch" to 1_000_000)
private val kotlinMains = mapOf<String, () -> Unit>(
    "prefixsum" to { prefixSum() },
    "gridbfs" to { gridBfs() },
    "sortsearch" to { sortSearch() },
)
private val work = File("build/benchmark")
private val java = File(System.getProperty("java.home"), "bin/java").path
private val classpath = System.getProperty("java.class.path")

fun main(args: Array<String>) {
    // 예열 곡선 자식 JVM: 다른 측정의 JIT 결과가 섞이지 않도록 새 JVM에서 실행
    if (args.firstOrNull() == "curve") return curve(File(args[1]), args[2].toInt())
    work.mkdirs()
    println("OS ${System.getProperty("os.name")} ${System.getProperty("os.version")} ${System.getProperty("os.arch")}")
    println("JDK ${System.getProperty("java.vendor")} ${System.getProperty("java.version")}")
    println("C++ ${command(listOf("c++", "--version")).lineSequence().first()}")
    println()
    startup()
    lines()
    val inputs = labNames.associateWith { name ->
        File(work, "$name.in").apply { writeText(generateInput(name, SIZES.getValue(name))) }
    }
    warmupCurve(inputs.getValue("gridbfs"))
    lab(inputs)
    boxing()
}

// 레슨 04: 최소 프로그램의 시작 시간과 최대 RSS
private fun startup() {
    println("## 시작 시간 (hello, 프로세스 ${PROCESS_RUNS}회 중앙값, RSS ${RSS_RUNS}회 중앙값)")
    val cpp = compile("src/main/cpp/lesson04/hello.cpp", "hello")
    report("C++", listOf(cpp.path), null)
    report("Kotlin", listOf(java, "-cp", classpath, "lesson04.HelloKt"), null)
    val stdlib = classpath.split(File.pathSeparator).map(::File).first { it.name.startsWith("kotlin-stdlib") }
    println("파일 크기: hello %,d바이트, HelloKt.class %,d바이트, %s %,d바이트".format(
        cpp.length(), File("build/classes/kotlin/main/lesson04/HelloKt.class").length(), stdlib.name, stdlib.length()))
    println()
}

// 레슨 05: 본문 줄 수 (빈 줄, 주석, #include, using, package, import 제외)
private fun lines() {
    println("## 본문 줄 수")
    val skip = Regex("""^\s*$|^\s*//|^(#include|using namespace|package|import) """)
    for (name in labNames) {
        val cpp = File("src/main/cpp/lab/cpp/$name.cpp").readLines().count { !skip.containsMatchIn(it) }
        val kt = File("src/main/kotlin/lab/kt/$name/Main.kt").readLines().count { !skip.containsMatchIn(it) }
        println("%-10s C++ %d줄, Kotlin %d줄".format(name, cpp, kt))
    }
    println()
}

// 레슨 04: 새 JVM에서 같은 입력으로 main을 반복 호출한 회차별 시간
private fun warmupCurve(input: File) {
    println("## 예열 곡선 (gridbfs ${SIZES["gridbfs"]} × ${SIZES["gridbfs"]}, 새 JVM, 회차별 ms)")
    println("기본 JIT: " + command(listOf(java, "-cp", classpath, "lab.BenchmarkKt", "curve", input.path, "$CURVE_ROUNDS")))
    println("-Xint   : " + command(listOf(java, "-Xint", "-cp", classpath, "lab.BenchmarkKt", "curve", input.path, "5")))
    println()
}

private fun curve(input: File, rounds: Int) {
    val bytes = input.readBytes()
    val times = List(rounds) { timeOf(bytes) { gridBfs() } }
    print(times.joinToString(" ") { "%.1f".format(it / 1e6) })
}

// 레슨 05: 알고리즘 3개의 C++, Kotlin 실행 시간과 최대 RSS
private fun lab(inputs: Map<String, File>) {
    println("## 실습 알고리즘 (프로세스 ${PROCESS_RUNS}회 중앙값, Kotlin 예열 ${WARMUP}회 후 ${RUNS}회 중앙값)")
    for (name in labNames) {
        val input = inputs.getValue(name)
        println("### $name 입력 %,d바이트".format(input.length()))
        report("C++ cin", listOf(compile("src/main/cpp/lab/cpp/$name.cpp", name).path), input)
        report("C++ scanf", listOf(compile("src/main/cpp/lab/scanf/$name.cpp", "$name-scanf").path), input)
        report("Kotlin 프로세스", listOf(java, "-cp", classpath, "lab.kt.$name.MainKt"), input)
        // 최대 힙 제한 시 RSS: 기본 설정의 RSS는 GC 정책에 따른 힙 확장 포함
        report("Kotlin -Xmx64m", listOf(java, "-Xmx64m", "-cp", classpath, "lab.kt.$name.MainKt"), input)
        val bytes = input.readBytes()
        val main = kotlinMains.getValue(name)
        val warm = List(WARMUP + RUNS) { timeOf(bytes, main) }.drop(WARMUP)
        println("%-16s %8.1f ms".format("Kotlin 예열 후", median(warm) / 1e6))
    }
    println()
}

// 레슨 03: IntArray와 MutableList<Int> 정렬 시간, 힙 사용량
private fun boxing() {
    val n = 1_000_000
    println("## 박싱 비용 (정수 %,d개, 예열 3회 후 10회 중앙값)".format(n))
    val random = Random(1)
    val values = IntArray(n) { random.nextInt() }
    val primitive = List(13) { val a = values.copyOf(); nanos { a.sort() } }.drop(3)
    val boxed = List(13) { val l = values.toMutableList(); nanos { l.sort() } }.drop(3)
    println("정렬 IntArray %.1f ms, MutableList<Int> %.1f ms".format(median(primitive) / 1e6, median(boxed) / 1e6))
    val arrayBytes = heapOf { values.copyOf() }
    val listBytes = heapOf { values.toMutableList() }
    println("힙 증가량 IntArray %.1f MB, MutableList<Int> %.1f MB".format(arrayBytes / 1e6, listBytes / 1e6))
}

private fun compile(source: String, name: String): File {
    val binary = File(work, name)
    command(listOf("c++", "-std=c++17", "-O2", "-I", "src/main/cpp", "-I", "../judge/cpp-include", "-o", binary.path, source))
    return binary
}

private fun report(label: String, cmd: List<String>, input: File?) {
    val times = List(PROCESS_RUNS) { nanos { run(cmd, input) } }
    val rss = List(RSS_RUNS) { maxRss(cmd, input) }
    println("%-16s %8.1f ms  RSS %6.1f MB".format(label, median(times) / 1e6, median(rss) / 1e6))
}

private fun run(cmd: List<String>, input: File?) {
    val builder = process(cmd).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD)
    if (input != null) builder.redirectInput(input)
    check(builder.start().waitFor() == 0) { "실행 실패: $cmd" }
}

private fun maxRss(cmd: List<String>, input: File?): Long {
    val builder = process(listOf("/usr/bin/time", "-l") + cmd).redirectOutput(ProcessBuilder.Redirect.DISCARD)
    if (input != null) builder.redirectInput(input)
    val process = builder.start()
    val log = process.errorStream.bufferedReader().readText()
    check(process.waitFor() == 0) { "실행 실패: $cmd\n$log" }
    val line = log.lines().first { it.contains("maximum resident set size") }
    return line.trim().split(Regex("\\s+")).first().toLong()
}

// 자식 JVM은 JAVA_TOOL_OPTIONS 없이 실행: java 명령 직접 실행과 같은 조건
private fun process(cmd: List<String>): ProcessBuilder =
    ProcessBuilder(cmd).apply { environment().remove("JAVA_TOOL_OPTIONS") }

private fun command(cmd: List<String>): String {
    val process = process(cmd).redirectErrorStream(true).start()
    val text = process.inputStream.bufferedReader().readText()
    check(process.waitFor() == 0) { "실행 실패: $cmd\n$text" }
    return text.trim()
}

private fun timeOf(input: ByteArray, main: () -> Unit): Long {
    val console = System.out
    System.setIn(ByteArrayInputStream(input))
    System.setOut(PrintStream(ByteArrayOutputStream()))
    try {
        return nanos(main)
    } finally {
        System.setOut(console)
    }
}

private inline fun nanos(block: () -> Unit): Long {
    val start = System.nanoTime()
    block()
    return System.nanoTime() - start
}

// GC 후 사용 힙 차이, 측정 중 객체 유지
private fun heapOf(create: () -> Any): Long {
    val runtime = Runtime.getRuntime()
    System.gc()
    val before = runtime.totalMemory() - runtime.freeMemory()
    val kept = create()
    System.gc()
    val after = runtime.totalMemory() - runtime.freeMemory()
    Reference.reachabilityFence(kept)
    return after - before
}

private fun median(values: List<Long>): Double = values.sorted()[values.size / 2].toDouble()
