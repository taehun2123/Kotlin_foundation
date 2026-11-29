package solvelog.solve

import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import solvelog.FIXED_NOW
import java.time.Clock
import java.time.ZoneOffset
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

// 레슨 03: Kotlin JDSL 동적 쿼리, 조건 4개 조합 16가지
@ExtendWith(OutputCaptureExtension::class)
class SolveSearchTest : JpaTestSupport() {
    @Autowired
    lateinit var reviewRepository: ReviewRepository

    private lateinit var service: SolveService
    private lateinit var all: List<Solve>

    @BeforeEach
    fun setUp() {
        all = seed()
        // 프록시 없는 Service 객체: @DataJpaTest 트랜잭션 안에서 실행
        service = SolveService(repository, reviewRepository, Clock.fixed(FIXED_NOW, ZoneOffset.UTC), SimpleMeterRegistry())
    }

    companion object {
        // 조건 4개의 포함 여부 조합: 비트 0 lecture, 1 category, 2 result, 3 maxMinutes
        @JvmStatic
        fun combinations() = (0 until 16).map { bits ->
            SolveSearchCondition(
                lecture = "0x09".takeIf { bits and 1 != 0 },
                category = "필수".takeIf { bits and 2 != 0 },
                result = "정답".takeIf { bits and 4 != 0 },
                maxMinutes = 40.takeIf { bits and 8 != 0 },
            )
        }
    }

    private fun Solve.matches(c: SolveSearchCondition) =
        (c.lecture == null || lecture == c.lecture) &&
            (c.category == null || category == c.category) &&
            (c.result == null || result == c.result) &&
            (c.maxMinutes == null || minutes <= c.maxMinutes)

    @ParameterizedTest
    @MethodSource("combinations")
    fun `조건 조합 결과는 메모리 필터 결과와 같음`(condition: SolveSearchCondition) {
        val expected = all.filter { it.matches(condition) }.map { it.problemId to it.lecture }
        val page = service.search(condition, 0, 400)
        assertEquals(expected, page.content.map { it.problemId to it.lecture })
        assertEquals(expected.size.toLong(), page.totalElements)
    }

    @Test
    fun `조건이 모두 null이면 whereAnd는 항상 참 조건 1=1`(output: CapturedOutput) {
        assertEquals(352, service.search(SolveSearchCondition(), 0, 20).totalElements)
        assertContains(output.out, "select count(1) from solve s1_0 where 1=1")
    }

    @Test
    fun `첫 페이지는 내용, 개수, 복습 배치 조회 3회`() {
        val (page, count) = queries { service.search(SolveSearchCondition(category = "필수"), 0, 20) }
        assertEquals(20, page.content.size)
        assertEquals(243, page.totalElements)
        assertEquals(13, page.totalPages)
        assertEquals(3, count)
    }

    @Test
    fun `첫 페이지 결과가 페이지 크기보다 적으면 개수 쿼리 생략`() {
        val (page, count) = queries { service.search(SolveSearchCondition(lecture = "0x09"), 0, 20) }
        assertEquals(page.content.size.toLong(), page.totalElements)
        // 내용 1회, 복습 배치 조회 1회
        assertEquals(2, count)
    }

    @Test
    fun `page는 0부터 시작`() {
        val first = service.search(SolveSearchCondition(), 0, 10).content.map { it.id }
        val second = service.search(SolveSearchCondition(), 1, 10).content.map { it.id }
        assertEquals(all.sortedBy { it.id }.drop(10).take(10).map { it.id }, second)
        assertFalse(first.any { it in second })
    }
}
