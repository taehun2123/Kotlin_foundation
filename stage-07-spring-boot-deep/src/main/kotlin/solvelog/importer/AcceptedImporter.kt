package solvelog.importer

import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveService
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Files
import java.nio.file.Path

// 경로 타입 String
// - 이유: Path 타입은 내장 Tomcat 실행 시 상대 경로를 ServletContext 리소스로 해석하여 바인딩 실패
@ConfigurationProperties("solvelog.import")
data class ImportProperties(
    val acceptedFile: String,
    val problemsFile: String,
    val defaultMinutes: Int,
)

// problems.json에서 사용하는 필드만 선언
data class ProblemData(val lectures: List<LectureEntry>, val problems: List<ProblemEntry>)

data class LectureEntry(val id: String, val stage: Int)

data class ProblemEntry(val id: Int, val title: String, val lecture: String, val group: String)

data class ImportResult(val created: Int, val skipped: Int, val unknown: List<Int>)

// accepted.txt 형식: 한 줄에 번호 1개, # 뒤는 주석
fun parseAccepted(lines: List<String>): List<Int> =
    lines.mapNotNull { it.substringBefore('#').trim().toIntOrNull() }.distinct()

@Component
class AcceptedImporter(
    private val properties: ImportProperties,
    private val service: SolveService,
    private val jsonMapper: JsonMapper,
) {
    // 같은 번호가 여러 강의에 있으면 강의마다 1건 생성, 이미 정답 기록이 있는 (번호, 강의)는 건너뜀
    fun importAccepted(): ImportResult {
        val accepted = parseAccepted(Files.readAllLines(Path.of(properties.acceptedFile)))
        val data = jsonMapper.readValue(Path.of(properties.problemsFile).toFile(), ProblemData::class.java)
        val stageOf = data.lectures.associate { it.id to it.stage }
        val problemsById = data.problems.groupBy { it.id }
        val done = service.list(null).filter { it.result == "정답" }.map { it.problemId to it.lecture }.toSet()

        var created = 0
        var skipped = 0
        for (problem in accepted.flatMap { problemsById[it].orEmpty() }) {
            if (problem.id to problem.lecture in done) {
                skipped++
                continue
            }
            service.create(
                SolveCreateRequest(
                    problemId = problem.id,
                    lecture = problem.lecture,
                    category = problem.group,
                    result = "정답",
                    minutes = properties.defaultMinutes,
                    memo = "accepted.txt 가져오기",
                    language = if (stageOf[problem.lecture] == 1) "Kotlin" else "C++17",
                ),
            )
            created++
        }
        return ImportResult(created, skipped, accepted.filter { it !in problemsById })
    }
}

@Component
@Profile("import")
class ImportRunner(private val importer: AcceptedImporter) : CommandLineRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(vararg args: String) {
        val result = importer.importAccepted()
        log.info("accepted.txt 가져오기: 생성 {}건, 기존 기록 {}건, 문제집에 없는 번호 {}", result.created, result.skipped, result.unknown)
    }
}
