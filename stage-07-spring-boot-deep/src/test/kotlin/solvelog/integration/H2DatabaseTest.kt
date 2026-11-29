package solvelog.integration

import org.junit.jupiter.api.Test
import org.springframework.dao.DataIntegrityViolationException
import solvelog.solve.JpaTestSupport
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// 레슨 07: H2 결과 (PostgresIntegrationTest와 같은 시나리오)
class H2DatabaseTest : JpaTestSupport() {
    @Test
    fun `오름차순 정렬에서 null이 처음`() {
        assertEquals(listOf(null, "a", "b"), memoOrder(em.entityManager))
    }

    @Test
    fun `대문자가 소문자보다 앞 (문자 코드 순서)`() {
        assertEquals(listOf("Java", "Kotlin", "java", "kotlin"), languageOrder(em.entityManager))
    }

    @Test
    fun `round(avg(minutes), 1)은 23_3`() {
        assertEquals(23.3, roundedAverage(em.entityManager))
    }

    @Test
    fun `varchar(255) 초과는 DataIntegrityViolationException, H2 오류 메시지`() {
        val e = assertFailsWith<DataIntegrityViolationException> { repository.saveAndFlush(solve(language = "a".repeat(256))) }
        assertContains(e.mostSpecificCause.message!!, "Value too long for column \"LANGUAGE CHARACTER VARYING(255)\"")
    }
}
