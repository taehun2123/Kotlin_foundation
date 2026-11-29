package solvelog.integration

import jakarta.persistence.EntityManager
import solvelog.FIXED_NOW
import solvelog.solve.Solve

// 레슨 07: H2와 PostgreSQL에서 같은 JPQL 실행, 결과 차이 비교
// - 호출 측: H2DatabaseTest (로컬), PostgresIntegrationTest (Docker)

fun solve(language: String = "C++17", memo: String? = null, minutes: Int = 30) =
    Solve(1926, "0x09", "필수", "정답", minutes, memo, language, FIXED_NOW)

// null 정렬 위치: 오름차순 정렬의 null 순서
fun memoOrder(em: EntityManager): List<String?> {
    listOf("b", null, "a").forEach { em.persist(solve(memo = it)) }
    em.flush()
    return em.createQuery("select s.memo from Solve s order by s.memo", String::class.java).resultList
}

// 대소문자 정렬: 문자열 비교 규칙
fun languageOrder(em: EntityManager): List<String> {
    listOf("kotlin", "Java", "Kotlin", "java").forEach { em.persist(solve(language = it)) }
    em.flush()
    return em.createQuery("select s.language from Solve s order by s.language", String::class.java).resultList
}

// 평균 반올림: 10, 20, 40분 평균 23.333...
fun roundedAverage(em: EntityManager): Double {
    listOf(10, 20, 40).forEach { em.persist(solve(minutes = it)) }
    em.flush()
    return em.createQuery("select round(avg(s.minutes), 1) from Solve s", Double::class.javaObjectType).singleResult
}
