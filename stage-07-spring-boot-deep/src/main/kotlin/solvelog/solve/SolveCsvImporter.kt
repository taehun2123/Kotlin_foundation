package solvelog.solve

import jakarta.validation.Validator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.BufferedReader

class CsvLineException(val line: Int, reason: String) : RuntimeException("${line}행: $reason")

// CSV 일괄 등록 (레슨 01)
// - 형식: problemId,lecture,category,result,minutes (머리글 없음, 한 줄에 1건, 빈 줄 제외)
// - rollbackFor: 본문 읽기 중 IOException(checked exception) 발생 시에도 전체 롤백
@Service
class SolveCsvImporter(
    private val service: SolveService,
    private val validator: Validator,
) {
    @Transactional(rollbackFor = [Exception::class])
    fun importCsv(reader: BufferedReader): Int {
        var line = 0
        var created = 0
        while (true) {
            val text = reader.readLine() ?: return created
            line++
            if (text.isBlank()) continue
            // 전파 속성 REQUIRED: SolveService.create가 이 트랜잭션에 참여
            service.create(parse(line, text))
            created++
        }
    }

    private fun parse(line: Int, text: String): SolveCreateRequest {
        val cols = text.split(',').map { it.trim() }
        val minutes = cols.getOrNull(4)?.toIntOrNull()
        val problemId = cols[0].toIntOrNull()
        if (cols.size != 5 || problemId == null || minutes == null) throw CsvLineException(line, "열 5개, 숫자 2개 형식 필요")
        val request = SolveCreateRequest(problemId, cols[1], cols[2], cols[3], minutes)
        validator.validate(request).firstOrNull()?.let { throw CsvLineException(line, "${it.propertyPath} ${it.message}") }
        return request
    }
}
