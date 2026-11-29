package solvelog

import jakarta.validation.Validator
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.cache.annotation.Cacheable
import org.springframework.context.annotation.Bean
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager
import solvelog.solve.LectureStat
import solvelog.solve.Solve
import solvelog.solve.SolveCsvImporter
import solvelog.solve.SolveRepository
import solvelog.solve.SolveResponse
import solvelog.solve.SolveService
import java.io.BufferedReader

// 레슨 문서의 변경 전 코드, 흔한 실수 코드
// - open class: plugin.spring 대상 어노테이션이 클래스에 없으므로 직접 선언 (CGLIB 프록시 조건)

// 레슨 01: rollbackFor 미지정, Spring 기본 롤백 규칙 (RuntimeException, Error만 롤백)
open class DefaultRuleImporter(service: SolveService, validator: Validator) : SolveCsvImporter(service, validator) {
    @Transactional
    override fun importCsv(reader: BufferedReader): Int = super.importCsv(reader)
}

// 레슨 01: 같은 클래스 안에서 @Transactional 함수 호출
open class SelfCallImporter(service: SolveService, validator: Validator) : SolveCsvImporter(service, validator) {
    // this.importCsv 호출: 프록시 미경유, 트랜잭션 없음
    open fun importText(text: String): Int = importCsv(text.reader().buffered())
}

// 레슨 01: 참여 트랜잭션에서 발생한 예외를 catch하고 계속 진행
open class MissingIdReader(private val service: SolveService) {
    @Transactional
    open fun readAll(ids: List<Long>): List<SolveResponse> = ids.mapNotNull { runCatching { service.get(it) }.getOrNull() }
}

// 레슨 05: suspend 함수에 @Transactional (JPA 트랜잭션 관리자)
open class SuspendTransactional(private val repository: SolveRepository) {
    @Transactional
    open suspend fun transactionActive(): Boolean = TransactionSynchronizationManager.isActualTransactionActive()

    // 2건 저장 후 RuntimeException
    @Transactional
    open suspend fun saveTwoThenFail() {
        repeat(2) { repository.save(Solve(1926 + it, "0x09", "필수", "정답", 30, null, "C++17", FIXED_NOW)) }
        throw IllegalStateException("롤백 대상 예외")
    }

    @Transactional
    open fun saveTwoThenFailBlocking() {
        repeat(2) { repository.save(Solve(1926 + it, "0x09", "필수", "정답", 30, null, "C++17", FIXED_NOW)) }
        throw IllegalStateException("롤백 대상 예외")
    }
}

// 레슨 06: 같은 클래스 안에서 @Cacheable 함수 호출
open class SelfCallStats(private val repository: SolveRepository) {
    @Cacheable("selfCallStats")
    open fun stats(): List<LectureStat> = repository.lectureStats()

    open fun statsInternal(): List<LectureStat> = stats()
}

// defaultCandidate = false: SolveController의 SolveCsvImporter 타입 주입 대상에서 제외
@TestConfiguration
class LessonExamples {
    @Bean(defaultCandidate = false)
    fun defaultRuleImporter(service: SolveService, validator: Validator) = DefaultRuleImporter(service, validator)

    @Bean(defaultCandidate = false)
    fun selfCallImporter(service: SolveService, validator: Validator) = SelfCallImporter(service, validator)

    @Bean
    fun missingIdReader(service: SolveService) = MissingIdReader(service)

    @Bean
    fun suspendTransactional(repository: SolveRepository) = SuspendTransactional(repository)

    @Bean
    fun selfCallStats(repository: SolveRepository) = SelfCallStats(repository)
}
