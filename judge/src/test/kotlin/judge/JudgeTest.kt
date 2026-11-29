package judge

import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicNode
import org.junit.jupiter.api.DynamicTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class JudgeTest {
    private val resources = File("src/test/resources")
    private val include = listOf(File("cpp-include"))

    // 동적 테스트 트리를 펼쳐 실행 블록 목록으로 변환
    private fun executables(nodes: List<DynamicNode>): List<Pair<String, () -> Unit>> = nodes.flatMap { node ->
        when (node) {
            is DynamicContainer -> executables(node.children.toList())
            is DynamicTest -> listOf(node.displayName to { node.executable.execute() })
            else -> emptyList()
        }
    }

    @Test
    fun `표준 입력을 읽고 표준 출력을 반환`() {
        val output = runWithStdio("3 4\n") {
            val (a, b) = readln().split(" ").map { it.toInt() }
            println(a + b)
        }
        assertEquals("7\n", output)
    }

    @Test
    fun `연속 실행 시 이전 입력과 분리`() {
        assertEquals("first\n", runWithStdio("first\n") { println(readln()) })
        assertEquals("second\n", runWithStdio("second\n") { println(readln()) })
    }

    @Test
    fun `줄 끝 공백과 마지막 빈 줄 무시`() {
        assertEquals("1 2\n3", normalize("1 2  \r\n3\n\n"))
    }

    @Test
    fun `C++ 풀이 컴파일 후 채점 통과`() {
        val tests = executables(judgeCases(File(resources, "cases"), File(resources, "cpp"), include))
        assertEquals(listOf("sample.sum/1.in"), tests.map { it.first })
        tests.forEach { it.second() }
    }

    @Test
    fun `C++ 오답 풀이는 채점 실패`() {
        val tests = executables(judgeCases(File(resources, "cases-fail"), File(resources, "cpp"), include))
        assertEquals(1, tests.size)
        assertFails { tests.single().second() }
    }

    @Test
    fun `C++ 단위 테스트는 assert 실패 시 실패`() {
        val tests = executables(cppTests(File(resources, "cpp/unit"), include)).toMap()
        assertEquals(setOf("fail_test.cpp", "pass_test.cpp"), tests.keys)
        tests.getValue("pass_test.cpp")()
        assertFails { tests.getValue("fail_test.cpp")() }
    }

    @Test
    fun `없는 테스트 폴더는 빈 목록`() {
        assertEquals(0, cppTests(File(resources, "none"), include).size)
    }
}
