import judge.cppTests
import judge.judgeCases
import org.junit.jupiter.api.TestFactory
import java.io.File

// C++ 풀이 채점과 C++ 단위 테스트 (클래스 이름 JudgeTest는 사이트 문제 현황 집계 기준)
class JudgeTest {
    private val include = listOf(File("src/main/cpp"), File("../judge/cpp-include"))

    @TestFactory
    fun cases() = judgeCases(File("src/test/resources/judge"), File("src/main/cpp"), include)

    @TestFactory
    fun units() = cppTests(File("src/test/cpp"), include)
}
