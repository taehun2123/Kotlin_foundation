package solvelog.solve

import com.linecorp.kotlinjdsl.support.spring.data.jpa.autoconfigure.KotlinJdslAutoConfiguration
import jakarta.persistence.EntityManagerFactory
import org.hibernate.LazyInitializationException
import org.hibernate.SessionFactory
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import solvelog.FIXED_NOW
import solvelog.fixtureSolves
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame

// @DataJpaTest 공통 설정
// - KotlinJdslAutoConfiguration: 슬라이스 테스트 자동 구성 목록에 없으므로 직접 추가
@DataJpaTest
@ImportAutoConfiguration(KotlinJdslAutoConfiguration::class)
abstract class JpaTestSupport {
    @Autowired
    lateinit var em: TestEntityManager

    @Autowired
    lateinit var repository: SolveRepository

    @Autowired
    private lateinit var emf: EntityManagerFactory

    // 기록 352건, 기록마다 복습 1건, flush 후 1차 캐시 비움
    fun seed(): List<Solve> {
        val solves = fixtureSolves().onEach { em.persist(it) }
        solves.forEach { em.persist(Review(it, "정답", 15, FIXED_NOW)) }
        em.flush()
        em.clear()
        return solves
    }

    fun <T> queries(block: () -> T): Pair<T, Long> {
        val statistics = emf.unwrap(SessionFactory::class.java).statistics
        statistics.clear()
        val result = block()
        return result to statistics.prepareStatementCount
    }
}

// 레슨 02: 요청 1건 처리 경로의 쿼리 수, 1차 캐시, 변경 감지, 지연 로딩
@ExtendWith(OutputCaptureExtension::class)
class PersistenceContextTest : JpaTestSupport() {
    @BeforeEach
    fun seedData() {
        seed()
    }

    @Test
    fun `fetch join은 쿼리 1회, 중복 행 제거`() {
        val (list, count) = queries { repository.findAllWithReviews().map { it.toResponse() } }
        assertEquals(352, list.size)
        assertEquals(1, count)
    }

    @Test
    fun `EntityGraph는 쿼리 1회`() {
        val (list, count) = queries { repository.findAllByLectureOrderById("0x09").map { it.toResponse() } }
        assertEquals(setOf(1), list.map { it.reviews.size }.toSet())
        assertEquals(1, count)
    }

    @Test
    fun `배치 조회 크기 100은 1+4 쿼리`() {
        val (list, count) = queries { repository.findAll(Sort.by("id")).map { it.toResponse() } }
        assertEquals(352, list.size)
        assertEquals(5, count)
    }

    @Test
    fun `같은 트랜잭션의 같은 id 조회는 1차 캐시 사용, SELECT 1회`() {
        val id = repository.findAll(Sort.by("id")).first().id!!
        em.clear()
        val (pair, count) = queries { repository.findByIdOrNull(id) to repository.findByIdOrNull(id) }
        assertSame(pair.first, pair.second)
        assertEquals(1, count)
    }

    @Test
    fun `변경 감지 UPDATE는 flush 시점 1회`() {
        val id = repository.findAll(Sort.by("id")).first().id!!
        em.clear()
        val (_, count) = queries {
            val solve = repository.findByIdOrNull(id)!!
            solve.result = "오답"
            solve.memo = "다시 풀기"
            em.flush()
        }
        // SELECT 1회, UPDATE 1회 (필드 2개 변경)
        assertEquals(2, count)
    }

    @Test
    fun `Hibernate 7 컬렉션 fetch join과 maxResults는 루트 엔티티 하위 쿼리로 페이지 처리`(output: CapturedOutput) {
        val (page, count) = queries {
            em.entityManager.createQuery("select s from Solve s left join fetch s.reviews order by s.id", Solve::class.java)
                .setMaxResults(5)
                .resultList
        }
        assertEquals(5, page.size)
        assertEquals(1, count)
        assertContains(output.out, "from solve s1_0 order by s1_0.id offset ? rows fetch first ? rows only) s")
        // Hibernate 6 메모리 페이지 처리 경고 미출력
        assertFalse(output.out.contains("HHH90003004"))
    }
}

// 변경 전: 배치 조회 비활성화 (default_batch_fetch_size=1)
@DataJpaTest(properties = ["spring.jpa.properties.hibernate.default_batch_fetch_size=1"])
class NPlusOneTest : JpaTestSupport() {
    @Test
    fun `지연 로딩 목록은 1+N 쿼리`() {
        seed()
        val (list, count) = queries { repository.findAll(Sort.by("id")).map { it.toResponse() } }
        assertEquals(352, list.size)
        assertEquals(353, count)
    }

    @Test
    fun `fetch join은 배치 설정과 관계없이 쿼리 1회`() {
        seed()
        assertEquals(1, queries { repository.findAllWithReviews().map { it.toResponse() } }.second)
    }
}

// 트랜잭션 밖 지연 로딩 (open-in-view=false 기준)
class LazyLoadingOutsideTransactionTest : JpaTestSupport() {
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun `트랜잭션 종료 후 지연 로딩 컬렉션 접근은 LazyInitializationException`() {
        val saved = repository.save(Solve(1926, "0x09", "필수", "정답", 30, null, "C++17", FIXED_NOW))
        try {
            val detached = repository.findByIdOrNull(saved.id!!)!!
            assertFailsWith<LazyInitializationException> { detached.reviews.size }
        } finally {
            repository.deleteAll()
        }
    }
}
