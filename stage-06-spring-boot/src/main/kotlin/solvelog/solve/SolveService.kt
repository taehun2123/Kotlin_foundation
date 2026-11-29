package solvelog.solve

import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

class SolveNotFoundException(val id: Long) : RuntimeException("id ${id} 풀이 기록이 없습니다.")

@Service
@Transactional(readOnly = true)
class SolveService(
    private val repository: SolveRepository,
    private val clock: Clock,
) {
    @Transactional
    fun create(request: SolveCreateRequest): SolveResponse =
        repository.save(request.toEntity(clock.instant())).toResponse()

    fun list(lecture: String?): List<SolveResponse> {
        val solves = if (lecture == null) {
            repository.findAll(Sort.by("id"))
        } else {
            repository.findAllByLectureOrderById(lecture)
        }
        return solves.map { it.toResponse() }
    }

    fun get(id: Long): SolveResponse = find(id).toResponse()

    // 변경 감지: 커밋 시 UPDATE 실행, save 호출 불필요
    @Transactional
    fun update(id: Long, request: SolveUpdateRequest): SolveResponse {
        val solve = find(id)
        request.result?.let { solve.result = it }
        request.memo?.let { solve.memo = it }
        return solve.toResponse()
    }

    @Transactional
    fun delete(id: Long) = repository.delete(find(id))

    fun lectureStats(): List<LectureStat> = repository.lectureStats()

    private fun find(id: Long): Solve = repository.findByIdOrNull(id) ?: throw SolveNotFoundException(id)
}
