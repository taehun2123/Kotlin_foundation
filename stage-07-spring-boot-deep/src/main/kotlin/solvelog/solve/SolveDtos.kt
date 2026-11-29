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
    val reviews: List<ReviewResponse>,
)

// reviews 접근: 지연 로딩 컬렉션 초기화 (트랜잭션 안에서 호출)
fun Solve.toResponse() =
    SolveResponse(
        requireNotNull(id), problemId, lecture, category, result, minutes, memo, language, createdAt,
        reviews.map { it.toResponse() },
    )

data class LectureStat(
    val lecture: String,
    val count: Long,
    val avgMinutes: Double,
)

// 레슨 02: 복습 기록
data class ReviewCreateRequest(
    @field:Pattern(regexp = RESULT_PATTERN, message = "정답, 오답, 시간 초과 중 하나여야 합니다")
    val result: String,
    @field:Min(1, message = "1 이상이어야 합니다")
    val minutes: Int,
)

data class ReviewResponse(val id: Long, val result: String, val minutes: Int, val reviewedAt: Instant)

fun Review.toResponse() = ReviewResponse(requireNotNull(id), result, minutes, reviewedAt)

// 레슨 03: 검색 조건 4개, null 조건은 WHERE 절에서 제외
data class SolveSearchCondition(
    @field:Pattern(regexp = LECTURE_PATTERN, message = "0x00~0x1F, A~E 중 하나여야 합니다")
    val lecture: String? = null,
    @field:Pattern(regexp = CATEGORY_PATTERN, message = "연습, 필수, 권장, 응용 중 하나여야 합니다")
    val category: String? = null,
    @field:Pattern(regexp = RESULT_PATTERN, message = "정답, 오답, 시간 초과 중 하나여야 합니다")
    val result: String? = null,
    @field:Min(1, message = "1 이상이어야 합니다")
    val maxMinutes: Int? = null,
)

data class SolvePage(
    val content: List<SolveResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
)

// 레슨 01: CSV 일괄 등록 결과
data class CsvImportResponse(val created: Int)

// 레슨 05: 최근 기록과 문제 제목
data class RecentSolve(val id: Long, val problemId: Int, val title: String, val result: String)
