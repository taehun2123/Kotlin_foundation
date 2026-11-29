package solvelog

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Import
import solvelog.importer.ImportProperties
import solvelog.importer.ImportRunner
import solvelog.solve.SolveCreateRequest
import solvelog.solve.SolveService
import java.time.Clock
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

// SolveApiTest, QuizAnswersTest와 같은 설정으로 컨텍스트 캐시 재사용
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig::class)
class DiTest(@Autowired private val context: ApplicationContext) {
    @Test
    fun `생성자 매개변수 타입으로 의존성 주입`() {
        val constructor = SolveService::class.java.constructors.single()
        assertEquals(listOf("SolveRepository", "Clock"), constructor.parameterTypes.map { it.simpleName })
        assertSame(context.getBean(SolveService::class.java), context.getBean("solveService"))
    }

    @Test
    fun `Clock Bean 2개 중 @Primary Bean 주입`() {
        assertEquals(setOf("clock", "fixedClock"), context.getBeansOfType(Clock::class.java).keys)
        val created = context.getBean(SolveService::class.java)
            .create(SolveCreateRequest(1926, "0x09", "필수", "정답", 30))
        assertEquals(FIXED_NOW, created.createdAt)
    }

    @Test
    fun `ConfigurationProperties data class 바인딩`() {
        val properties = context.getBean(ImportProperties::class.java)
        assertEquals("../accepted.txt", properties.acceptedFile)
        assertEquals(40, properties.defaultMinutes)
    }

    @Test
    fun `기본 프로파일에는 import 프로파일 Bean 미등록`() {
        assertTrue(context.getBeansOfType(ImportRunner::class.java).isEmpty())
        assertTrue(context.environment.activeProfiles.isEmpty())
    }

    @Test
    fun `Configuration 클래스는 CGLIB 하위 클래스로 등록`() {
        val config = context.getBean(ClockConfig::class.java)
        assertTrue(config.javaClass.name.startsWith("solvelog.ClockConfig\$\$SpringCGLIB\$\$"))
        assertEquals<Class<*>>(ClockConfig::class.java, config.javaClass.superclass)
    }
}
