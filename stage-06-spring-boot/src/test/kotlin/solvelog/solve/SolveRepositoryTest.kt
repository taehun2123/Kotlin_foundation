package solvelog.solve

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
import org.springframework.data.repository.findByIdOrNull
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame

// @DataJpaTest: JPA 관련 Bean만 생성, 테스트마다 롤백
@DataJpaTest
class SolveRepositoryTest(
    @Autowired private val repository: SolveRepository,
    @Autowired private val em: TestEntityManager,
) {
    private fun solve(problemId: Int, lecture: String, minutes: Int, result: String = "정답") =
        Solve(problemId, lecture, "필수", result, minutes, null, "C++17", Instant.parse("2027-03-22T00:00:00Z"))

    @Test
    fun `저장 시 id 할당, clear 후 조회는 새 객체`() {
        val saved = repository.save(solve(1926, "0x09", 30))
        assertNotNull(saved.id)

        // 같은 영속성 컨텍스트 안의 조회는 같은 객체
        assertSame(saved, repository.findByIdOrNull(saved.id!!))

        em.flush()
        em.clear()
        val loaded = repository.findByIdOrNull(saved.id!!)!!
        assertNotSame(saved, loaded)
        assertEquals(1926, loaded.problemId)
        assertNull(loaded.memo)
    }

    @Test
    fun `강의별 조회는 id 순서`() {
        repository.saveAll(listOf(solve(1926, "0x09", 30), solve(1260, "0x0B", 20), solve(2178, "0x09", 45)))

        assertEquals(listOf(1926, 2178), repository.findAllByLectureOrderById("0x09").map { it.problemId })
        assertEquals(emptyList(), repository.findAllByLectureOrderById("0x1F"))
    }

    @Test
    fun `강의별 통계는 풀이 수와 소수 첫째 자리 평균`() {
        repository.saveAll(
            listOf(
                solve(1926, "0x09", 10),
                solve(2178, "0x09", 20, result = "오답"),
                solve(7576, "0x09", 40),
                solve(1260, "0x0B", 25),
            ),
        )

        assertEquals(
            listOf(LectureStat("0x09", 3, 23.3), LectureStat("0x0B", 1, 25.0)),
            repository.lectureStats(),
        )
    }

    @Test
    fun `트랜잭션 안의 변경은 save 호출 없이 flush 시 UPDATE`() {
        val id = repository.save(solve(2178, "0x09", 45, result = "오답")).id!!
        em.flush()
        em.clear()

        repository.findByIdOrNull(id)!!.result = "정답"
        em.flush()
        em.clear()

        assertEquals("정답", repository.findByIdOrNull(id)!!.result)
    }
}
