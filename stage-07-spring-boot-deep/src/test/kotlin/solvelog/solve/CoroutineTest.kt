package solvelog.solve

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import solvelog.ApiTestSupport
import solvelog.SuspendTransactional
import solvelog.user
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

// 레슨 05: suspend Controller, async 동시 호출, suspend 함수와 @Transactional
class CoroutineTest : ApiTestSupport() {
    @Autowired
    lateinit var service: SolveService

    @Autowired
    lateinit var recentService: RecentSolveService

    @Autowired
    lateinit var suspendTransactional: SuspendTransactional

    private fun create(problemId: Int) = service.create(SolveCreateRequest(problemId, "0x09", "필수", "정답", 30))

    @Test
    fun `suspend Controller는 비동기 처리, asyncDispatch 후 응답 본문`() {
        listOf(1926, 2178, 7576).forEach { create(it) }

        val started = mockMvc.get("/solves/recent?limit=2") { with(user()) }
            .andExpect { request { asyncStarted() } }
            .andReturn()
        // asyncDispatch 전 응답 본문은 빈 문자열
        assertEquals("", started.response.contentAsString)

        mockMvc.perform(asyncDispatch(started))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].problemId").value(7576))
            .andExpect(jsonPath("$[0].title").value("토마토"))
            .andExpect(jsonPath("$[1].title").value("미로 탐색"))
    }

    @Test
    fun `async 결과 순서는 요청 순서와 같음`() = runBlocking {
        val ids = listOf(1000, 1926, 2178, 7576, 1260).map { create(it).problemId }
        assertEquals(ids.reversed(), recentService.recent(5).map { it.problemId })
    }

    @Test
    fun `JPA 트랜잭션 관리자에서 suspend 함수 본문은 트랜잭션 밖에서 실행`() {
        assertFalse(runBlocking { suspendTransactional.transactionActive() })

        assertFailsWith<IllegalStateException> { runBlocking { suspendTransactional.saveTwoThenFail() } }
        assertEquals(2, repository.count())

        repository.deleteAllInBatch()
        assertFailsWith<IllegalStateException> { suspendTransactional.saveTwoThenFailBlocking() }
        assertEquals(0, repository.count())
    }
}
