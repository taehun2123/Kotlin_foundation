package solvelog.solve

import org.hibernate.Hibernate
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
import java.lang.reflect.Modifier
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// 엔티티를 data class로 선언한 경우의 비교 대상
data class SolveData(val problemId: Int, var result: String, var id: Long? = null)

// 단계 README 3절 엔티티 설계 기준 검증
@DataJpaTest
class EntityDesignTest(@Autowired private val em: TestEntityManager) {
    private val now = Instant.parse("2027-03-22T00:00:00Z")

    private fun solve() = Solve(1926, "0x09", "필수", "정답", 30, null, "C++17", now)

    @Test
    fun `data class는 저장 전 객체끼리 같다고 판단, 일반 class는 다르다고 판단`() {
        assertEquals(SolveData(1926, "정답"), SolveData(1926, "정답"))
        assertNotEquals(solve(), solve())
    }

    @Test
    fun `data class는 id 할당 후 HashSet 조회 실패, 일반 class는 성공`() {
        val data = SolveData(1926, "정답")
        val dataSet = hashSetOf(data)
        data.id = 1
        assertFalse(data in dataSet)

        val entity = solve()
        val entitySet = hashSetOf(entity)
        em.persistAndFlush(entity)
        assertTrue(entity in entitySet)
    }

    @Test
    fun `plugin_jpa 적용 결과는 open 클래스와 인자 없는 생성자`() {
        assertFalse(Modifier.isFinal(Solve::class.java.modifiers))
        assertFalse(Modifier.isFinal(Solve::class.java.getMethod("getResult").modifiers))

        // noArg 생성자는 프로퍼티 초기화 코드를 실행하지 않으므로 non-null 타입 필드도 null
        val empty = Solve::class.java.getDeclaredConstructor().newInstance()
        assertEquals(0, empty.problemId)
        assertNull(empty.javaClass.getDeclaredField("lecture").apply { isAccessible = true }.get(empty))
    }

    @Test
    fun `getReference는 초기화 전 프록시 하위 클래스 반환`() {
        val id = em.persistAndGetId(solve(), Long::class.javaObjectType)
        em.clear()

        val ref = em.entityManager.getReference(Solve::class.java, id)
        assertEquals("solvelog.solve.Solve\$HibernateProxy", ref.javaClass.name)
        assertFalse(Hibernate.isInitialized(ref))

        assertEquals(1926, ref.problemId)
        assertTrue(Hibernate.isInitialized(ref))
    }

    @Test
    fun `길이 미지정 String 컬럼은 VARCHAR(255), memo는 1000`() {
        val sql = "select character_maximum_length from information_schema.columns where table_name = 'SOLVE' and column_name = ?"
        val length = { column: String ->
            (em.entityManager.createNativeQuery(sql).setParameter(1, column).singleResult as Number).toInt()
        }
        assertEquals(255, length("LANGUAGE"))
        assertEquals(1000, length("MEMO"))
    }
}
