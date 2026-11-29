package solvelog.solve

import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

// 복습 기록 엔티티 (레슨 02)
// - solve: 다대일 지연 로딩, 외래 키 solve_id
@Entity
class Review(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    val solve: Solve,
    val result: String,
    val minutes: Int,
    val reviewedAt: Instant,
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
)

interface ReviewRepository : JpaRepository<Review, Long>
