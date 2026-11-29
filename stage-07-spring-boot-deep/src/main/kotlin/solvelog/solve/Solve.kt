package solvelog.solve

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderBy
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
) {
    // 복습 기록 (레슨 02)
    // - 기본 지연 로딩: 첫 접근 시 SELECT, 목록 조회의 N+1 발생 지점
    // - cascade REMOVE: 풀이 기록 삭제 시 복습 기록 함께 삭제
    @OneToMany(mappedBy = "solve", cascade = [CascadeType.REMOVE])
    @OrderBy("id")
    val reviews: MutableList<Review> = mutableListOf()
}
