package solvelog.solve

import org.junit.jupiter.api.Test
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.post
import org.springframework.transaction.UnexpectedRollbackException
import solvelog.ApiTestSupport
import solvelog.DefaultRuleImporter
import solvelog.MissingIdReader
import solvelog.SelfCallImporter
import solvelog.user
import java.io.BufferedReader
import java.io.IOException
import java.io.Reader
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val THREE_LINES = "1926,0x09,필수,정답,30\n2178,0x09,필수,오답,45\n7576,0x09,필수,정답,50\n"
private const val THIRD_INVALID = "1926,0x09,필수,정답,30\n2178,0x09,필수,오답,45\n7576,0x99,필수,정답,50\n"

// text 전달 후 다음 read 호출에서 IOException (업로드 중 연결 끊김 재현)
fun brokenReader(text: String): BufferedReader = object : Reader() {
    private var sent = false

    override fun read(cbuf: CharArray, off: Int, len: Int): Int {
        if (sent) throw IOException("연결 끊김")
        sent = true
        text.toCharArray().copyInto(cbuf, off)
        return text.length
    }

    override fun close() {}
}.buffered()

// 레슨 01: 롤백 규칙, 프록시 내부 호출, 참여 트랜잭션
class TransactionTest : ApiTestSupport() {
    @Autowired
    lateinit var importer: SolveCsvImporter

    @Autowired
    @Qualifier("defaultRuleImporter")
    lateinit var defaultRule: DefaultRuleImporter

    @Autowired
    @Qualifier("selfCallImporter")
    lateinit var selfCall: SelfCallImporter

    @Autowired
    lateinit var missingIdReader: MissingIdReader

    @Autowired
    lateinit var service: SolveService

    private val twoLines = "1926,0x09,필수,정답,30\n2178,0x09,필수,오답,45\n"

    @Test
    fun `변경 전 - rollbackFor 미지정이면 IOException 발생 전 2건 커밋`() {
        assertFailsWith<IOException> { defaultRule.importCsv(brokenReader(twoLines)) }
        assertEquals(2, repository.count())
    }

    @Test
    fun `변경 후 - rollbackFor Exception이면 IOException도 전체 롤백`() {
        assertFailsWith<IOException> { importer.importCsv(brokenReader(twoLines)) }
        assertEquals(0, repository.count())
    }

    @Test
    fun `RuntimeException은 기본 규칙으로 전체 롤백`() {
        val e = assertFailsWith<CsvLineException> { defaultRule.importCsv(THIRD_INVALID.reader().buffered()) }
        assertEquals(3, e.line)
        assertEquals(0, repository.count())
    }

    @Test
    fun `같은 클래스 내부 호출은 프록시 미경유, 예외 전 2건 커밋`() {
        assertTrue(AopUtils.isCglibProxy(selfCall))
        assertFailsWith<CsvLineException> { selfCall.importText(THIRD_INVALID) }
        assertEquals(2, repository.count())
    }

    @Test
    fun `참여 트랜잭션의 예외를 catch하고 계속하면 커밋 시점에 UnexpectedRollbackException`() {
        val id = service.create(SolveCreateRequest(1926, "0x09", "필수", "정답", 30)).id
        assertFailsWith<UnexpectedRollbackException> { missingIdReader.readAll(listOf(id, id + 1)) }
        // 예외 없는 목록은 정상 커밋
        assertEquals(1, missingIdReader.readAll(listOf(id)).size)
    }

    @Test
    fun `CSV 일괄 등록 API는 201, 형식 오류는 400과 0건`() {
        val post = { body: String ->
            mockMvc.post("/solves/import") { with(user()); contentType = MediaType("text", "csv"); content = body }
        }
        post(THREE_LINES).andExpect { status { isCreated() }; jsonPath("$.created") { value(3) } }
        assertEquals(3, repository.count())

        post(THIRD_INVALID).andExpect {
            status { isBadRequest() }
            jsonPath("$.title") { value("CSV 형식 오류") }
            jsonPath("$.line") { value(3) }
            jsonPath("$.detail") { value("3행: lecture 0x00~0x1F, A~E 중 하나여야 합니다") }
        }
        assertEquals(3, repository.count())
    }
}
