package solvelog.importer

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.test.context.ActiveProfiles
import solvelog.solve.SolveRepository
import kotlin.test.assertEquals

class ParseAcceptedTest {
    @Test
    fun `주석, 빈 줄, 중복 번호 제외`() {
        val lines = listOf("# 주석", "1000", "", "  1926  # 0x09", "abc", "1000")
        assertEquals(listOf(1000, 1926), parseAccepted(lines))
    }
}

// import 프로파일: 컨텍스트 시작 시 ImportRunner 실행
@SpringBootTest(properties = ["solvelog.import.accepted-file=src/test/resources/import/accepted.txt"])
@ActiveProfiles("import")
class AcceptedImportTest(
    @Autowired private val context: ApplicationContext,
    @Autowired private val repository: SolveRepository,
    @Autowired private val importer: AcceptedImporter,
) {
    @Test
    fun `시작 시 가져오기 실행 결과와 재실행 시 중복 방지`() {
        assertEquals(1, context.getBeansOfType(ImportRunner::class.java).size)

        val records = repository.findAll().sortedBy { it.id }
        assertEquals(
            listOf("1000 0x02 필수 Kotlin", "1926 0x09 필수 C++17", "10814 0x0E 필수 C++17", "10814 0x0F 권장 C++17"),
            records.map { "${it.problemId} ${it.lecture} ${it.category} ${it.language}" },
        )
        assertEquals(setOf("정답"), records.map { it.result }.toSet())
        assertEquals(setOf(40), records.map { it.minutes }.toSet())

        assertEquals(ImportResult(created = 0, skipped = 4, unknown = listOf(99999)), importer.importAccepted())
        assertEquals(4, repository.count())
    }
}
