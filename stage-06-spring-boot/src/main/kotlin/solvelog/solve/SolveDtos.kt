package solvelog.solve

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant

const val LECTURE_PATTERN = "0x[01][0-9A-F]|[A-E]"
const val CATEGORY_PATTERN = "연습|필수|권장|응용"
const val RESULT_PATTERN = "정답|오답|시간 초과"

data class SolveCreateRequest(
    @field:Min(1000, message = "1000 이상이어야 합니다")
    val problemId: Int,
    @field:Pattern(regexp = LECTURE_PATTERN, message = "0x00~0x1F, A~E 중 하나여야 합니다")
    val lecture: String,
    @field:Pattern(regexp = CATEGORY_PATTERN, message = "연습, 필수, 권장, 응용 중 하나여야 합니다")
    val category: String,
    @field:Pattern(regexp = RESULT_PATTERN, message = "정답, 오답, 시간 초과 중 하나여야 합니다")
    val result: String,
    @field:Min(1, message = "1 이상이어야 합니다")
    val minutes: Int,
    @field:Size(max = 1000, message = "1000자 이하여야 합니다")
    val memo: String? = null,
    @field:Size(min = 1, max = 20, message = "1~20자여야 합니다")
    val language: String = "C++17",
) {
    fun toEntity(createdAt: Instant) =
        Solve(problemId, lecture, category, result, minutes, memo, language, createdAt)
}

// null 필드는 변경하지 않음
data class SolveUpdateRequest(
    @field:Pattern(regexp = RESULT_PATTERN, message = "정답, 오답, 시간 초과 중 하나여야 합니다")
    val result: String? = null,
    @field:Size(max = 1000, message = "1000자 이하여야 합니다")
    val memo: String? = null,
)

data class SolveResponse(
    val id: Long,
    val problemId: Int,
    val lecture: String,
    val category: String,
    val result: String,
    val minutes: Int,
    val memo: String?,
    val language: String,
    val createdAt: Instant,
)

fun Solve.toResponse() =
    SolveResponse(requireNotNull(id), problemId, lecture, category, result, minutes, memo, language, createdAt)

data class LectureStat(
    val lecture: String,
    val count: Long,
    val avgMinutes: Double,
)
