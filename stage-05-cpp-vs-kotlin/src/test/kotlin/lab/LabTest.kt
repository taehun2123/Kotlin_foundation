package lab

import judge.compileCpp
import judge.normalize
import judge.runBinary
import judge.runWithStdio
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import java.io.File
import java.time.Duration
import kotlin.test.assertEquals

// 레슨 05: 생성 입력에서 C++ cin, C++ scanf, Kotlin 풀이의 출력 일치 (seed 5개, 알고리즘 3개)
class LabTest {
    private val include = listOf(File("src/main/cpp"), File("../judge/cpp-include"))
    private val sizes = mapOf("prefixsum" to 2_000, "gridbfs" to 60, "sortsearch" to 2_000)
    private val kotlinMains = mapOf<String, () -> Unit>(
        "prefixsum" to { lab.kt.prefixsum.main() },
        "gridbfs" to { lab.kt.gridbfs.main() },
        "sortsearch" to { lab.kt.sortsearch.main() },
    )

    @TestFactory
    fun sameOutput() = labNames.map { name ->
        DynamicTest.dynamicTest(name) {
            val cin = compileCpp(File("src/main/cpp/lab/cpp/$name.cpp"), include)
            val scanf = compileCpp(File("src/main/cpp/lab/scanf/$name.cpp"), include)
            for (seed in 1L..5L) {
                val text = generateInput(name, sizes.getValue(name), seed)
                val input = File.createTempFile("lab-", ".in").apply { deleteOnExit(); writeText(text) }
                val kotlin = normalize(runWithStdio(text, kotlinMains.getValue(name)))
                val timeout = Duration.ofSeconds(10)
                assertEquals(kotlin, normalize(runBinary(cin, input, timeout, mergeStderr = false)), "$name seed $seed cin")
                assertEquals(kotlin, normalize(runBinary(scanf, input, timeout, mergeStderr = false)), "$name seed $seed scanf")
            }
        }
    }
}
