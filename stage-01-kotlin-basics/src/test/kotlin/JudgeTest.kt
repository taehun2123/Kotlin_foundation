import judge.judgeCases
import org.junit.jupiter.api.TestFactory
import java.io.File

// src/test/resources/judge 아래 케이스 폴더를 모두 채점
class JudgeTest {
    @TestFactory
    fun cases() = judgeCases(File(javaClass.getResource("/judge")!!.toURI()))
}
