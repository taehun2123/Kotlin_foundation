package solvelog.solve

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import solvelog.importer.ImportProperties
import solvelog.importer.ProblemData
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration

// 외부 문제 정보 API 대체 구현 (레슨 05)
// - 데이터: problems.json 제목, 파일이 없으면 빈 제목
// - latency: 외부 API 응답 대기 시간 모의값, delay로 스레드 점유 없이 대기
@Component
class ProblemCatalog(
    properties: ImportProperties,
    jsonMapper: JsonMapper,
    @Value("\${solvelog.catalog.latency}") private val latency: Duration,
) {
    private val titles: Map<Int, String> = Path.of(properties.problemsFile).let { file ->
        if (Files.exists(file)) {
            jsonMapper.readValue(file.toFile(), ProblemData::class.java).problems.associate { it.id to it.title }
        } else {
            LoggerFactory.getLogger(javaClass).warn("문제집 파일 없음: {}, 제목 빈 값 반환", file.toAbsolutePath())
            emptyMap()
        }
    }

    suspend fun title(problemId: Int): String {
        delay(latency.toMillis())
        return titles[problemId].orEmpty()
    }
}

// 최근 기록과 문제 제목 (레슨 05)
// - DB 조회: 블로킹 JPA 호출이므로 Dispatchers.IO에서 실행
// - 제목 조회: async로 동시 요청, 전체 대기 시간은 가장 느린 요청 1건 기준
@Service
class RecentSolveService(
    private val service: SolveService,
    private val catalog: ProblemCatalog,
) {
    suspend fun recent(limit: Int): List<RecentSolve> = coroutineScope {
        val solves = withContext(Dispatchers.IO) { service.recent(limit) }
        solves.map { async { RecentSolve(it.id, it.problemId, catalog.title(it.problemId), it.result) } }.awaitAll()
    }
}
