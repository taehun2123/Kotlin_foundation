package solvelog.solve

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.data.domain.Sort
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

// Spring 컨텍스트 없는 단위 테스트: 생성자에 목 객체 직접 전달
class SolveServiceTest {
    private val repository = mockk<SolveRepository>()
    private val now = Instant.parse("2027-03-22T00:00:00Z")
    private val service = SolveService(repository, Clock.fixed(now, ZoneOffset.UTC))

    private fun solve(id: Long, result: String = "오답", memo: String? = null) =
        Solve(2178, "0x09", "필수", result, 45, memo, "C++17", now, id)

    @Test
    fun `create는 Clock 시각으로 엔티티 생성 후 저장`() {
        val captured = slot<Solve>()
        every { repository.save(capture(captured)) } answers { captured.captured.apply { id = 7 } }

        val response = service.create(SolveCreateRequest(2178, "0x09", "필수", "오답", 45))

        assertEquals(7, response.id)
        assertEquals(now, captured.captured.createdAt)
        assertEquals("C++17", captured.captured.language)
    }

    @Test
    fun `없는 id는 SolveNotFoundException`() {
        every { repository.findById(99) } returns Optional.empty()

        val e = assertFailsWith<SolveNotFoundException> { service.get(99) }
        assertEquals("id 99 풀이 기록이 없습니다.", e.message)
    }

    @Test
    fun `update는 null이 아닌 필드만 변경`() {
        val entity = solve(1, memo = "방문 표시 위치")
        every { repository.findById(1) } returns Optional.of(entity)

        val response = service.update(1, SolveUpdateRequest(result = "정답"))

        assertEquals("정답", response.result)
        assertEquals("방문 표시 위치", response.memo)
        // 변경 감지로 UPDATE 실행, save 호출 없음
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `list는 lecture 유무에 따라 다른 Repository 메서드 호출`() {
        every { repository.findAll(Sort.by("id")) } returns listOf(solve(1), solve(2))
        every { repository.findAllByLectureOrderById("0x09") } returns listOf(solve(1))

        assertEquals(2, service.list(null).size)
        assertEquals(1, service.list("0x09").size)
        assertNull(service.list("0x09").single().memo)
    }
}
