package solvelog.solve

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.time.Instant

// 풀이 기록 엔티티
// - data class 미사용: equals, hashCode가 id와 변경 가능한 값에 의존
// - open 처리, 인자 없는 생성자: plugin.jpa (지연 로딩 프록시 생성 조건)
@Entity
class Solve(
    val problemId: Int,
    val lecture: String,
    val category: String,
    var result: String,
    val minutes: Int,
    @Column(length = 1000)
    var memo: String?,
    val language: String,
    val createdAt: Instant,
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
)
