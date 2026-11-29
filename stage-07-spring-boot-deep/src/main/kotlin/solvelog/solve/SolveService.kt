package solvelog.solve

import io.micrometer.core.instrument.MeterRegistry
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.annotation.Caching
import org.springframework.data.domain.Limit
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

class SolveNotFoundException(val id: Long) : RuntimeException("id ${id} 풀이 기록이 없습니다.")

// 캐시 이름 (레슨 06)
const val LECTURE_STATS = "lectureStats"
const val SOLVE = "solve"

@Service
@Transactional(readOnly = true)
class SolveService(
    private val repository: SolveRepository,
    private val reviewRepository: ReviewRepository,
    private val clock: Clock,
    private val meterRegistry: MeterRegistry,
) {
    // 통계 캐시 무효화: 풀이 수와 평균 소요 시간 변경
    @Transactional
    @CacheEvict(LECTURE_STATS, allEntries = true)
    fun create(request: SolveCreateRequest): SolveResponse {
        val saved = repository.save(request.toEntity(clock.instant())).toResponse()
        // 레슨 08: 강의별 등록 수 지표 solvelog.solves.registered (INSERT 성공 후 증가, 롤백 미반영)
        meterRegistry.counter("solvelog.solves.registered", "lecture", request.lecture).increment()
        return saved
    }

    // 레슨 02: 전체 목록 fetch join, 강의별 목록 @EntityGraph (쿼리 1회)
    fun list(lecture: String?): List<SolveResponse> {
        val solves = if (lecture == null) {
            repository.findAllWithReviews()
        } else {
            repository.findAllByLectureOrderById(lecture)
        }
        return solves.map { it.toResponse() }
    }

    @Cacheable(SOLVE, key = "#id")
    fun get(id: Long): SolveResponse = find(id).toResponse()

    // 변경 감지: 커밋 시 UPDATE 실행, save 호출 불필요
    // - 통계 무효화 제외: result, memo는 통계 계산에 미사용
    @Transactional
    @CacheEvict(SOLVE, key = "#id")
    fun update(id: Long, request: SolveUpdateRequest): SolveResponse {
        val solve = find(id)
        request.result?.let { solve.result = it }
        request.memo?.let { solve.memo = it }
        return solve.toResponse()
    }

    @Transactional
    @Caching(evict = [CacheEvict(SOLVE, key = "#id"), CacheEvict(LECTURE_STATS, allEntries = true)])
    fun delete(id: Long) = repository.delete(find(id))

    @Transactional
    @CacheEvict(SOLVE, key = "#solveId")
    fun addReview(solveId: Long, request: ReviewCreateRequest): ReviewResponse =
        reviewRepository.save(Review(find(solveId), request.result, request.minutes, clock.instant())).toResponse()

    // 레슨 03: 조건 4개 동적 조합, id 순서 페이지 조회
    // - reviews: 배치 조회 (default_batch_fetch_size), 페이지 조회에 컬렉션 fetch join 미사용
    fun search(condition: SolveSearchCondition, page: Int, size: Int): SolvePage {
        val result = repository.findPage(PageRequest.of(page, size)) {
            select(entity(Solve::class))
                .from(entity(Solve::class))
                .whereAnd(
                    condition.lecture?.let { path(Solve::lecture).eq(it) },
                    condition.category?.let { path(Solve::category).eq(it) },
                    condition.result?.let { path(Solve::result).eq(it) },
                    condition.maxMinutes?.let { path(Solve::minutes).le(it) },
                )
                .orderBy(path(Solve::id).asc())
        }
        return SolvePage(result.content.map { it.toResponse() }, page, size, result.totalElements, result.totalPages)
    }

    @Cacheable(LECTURE_STATS)
    fun lectureStats(): List<LectureStat> = repository.lectureStats()

    fun recent(limit: Int): List<SolveResponse> =
        repository.findByOrderByIdDesc(Limit.of(limit)).map { it.toResponse() }

    private fun find(id: Long): Solve = repository.findByIdOrNull(id) ?: throw SolveNotFoundException(id)
}
