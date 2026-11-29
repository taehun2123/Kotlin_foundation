package lesson06

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// 레슨 06: allOpen, noArg 플러그인 적용 전후 비교
class SpringPluginTest {
    // Spring이 실행 시점에 만드는 프록시와 같은 구조: 대상 클래스를 상속하고 메서드 재정의
    private class LoggingProxy : OpenedService() {
        override fun work(): String = "proxy " + super.work()
    }

    @Test
    fun `어노테이션 없는 Kotlin 클래스와 메서드는 final`() {
        assertTrue(Modifier.isFinal(PlainService::class.java.modifiers))
        assertTrue(Modifier.isFinal(PlainService::class.java.getMethod("work").modifiers))
    }

    @Test
    fun `allOpen 대상은 open 키워드 없이 open`() {
        assertFalse(Modifier.isFinal(OpenedService::class.java.modifiers))
        assertFalse(Modifier.isFinal(OpenedService::class.java.getMethod("work").modifiers))
        val service: OpenedService = LoggingProxy()
        assertEquals("proxy opened", service.work())
    }

    @Test
    fun `allOpen 대상 어노테이션을 메타 어노테이션으로 가진 클래스도 open`() {
        assertFalse(Modifier.isFinal(MetaOpenedService::class.java.modifiers))
        assertFalse(Modifier.isFinal(MetaOpenedService::class.java.getMethod("work").modifiers))
    }

    @Test
    fun `noArg 대상만 인자 없는 생성자 보유`() {
        assertFailsWith<NoSuchMethodException> { PlainSolve::class.java.getDeclaredConstructor() }
        val solve = Solve::class.java.getDeclaredConstructor().newInstance()
        assertEquals(0, solve.problemId)
        // String 타입 프로퍼티에 null 저장, 초기값 "없음" 미적용
        assertNull(solve.memo as String?)
        assertEquals("없음", Solve(1000, 30).memo)
    }

    @Test
    fun `data class에는 인자 없는 생성자와 매개변수 이름 정보 없음`() {
        assertFailsWith<NoSuchMethodException> { SolveDto::class.java.getDeclaredConstructor() }
        val constructor = SolveDto::class.java.getConstructor(Int::class.java, Int::class.java)
        assertFalse(constructor.parameters[0].isNamePresent)
        assertEquals("arg0", constructor.parameters[0].name)
    }
}
