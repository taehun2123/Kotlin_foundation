package solvelog.solve

import com.linecorp.kotlinjdsl.support.spring.data.jpa.repository.KotlinJdslJpqlExecutor
import org.springframework.data.domain.Limit
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

// KotlinJdslJpqlExecutor: 레슨 03 동적 쿼리 실행 함수 findPage, findAll 추가
interface SolveRepository : JpaRepository<Solve, Long>, KotlinJdslJpqlExecutor {
    // 레슨 02: JPQL fetch join, reviews를 같은 SELECT에서 조회
    @Query("select s from Solve s left join fetch s.reviews order by s.id")
    fun findAllWithReviews(): List<Solve>

    // 레슨 02: @EntityGraph, 메서드 이름 쿼리에 left join 추가
    @EntityGraph(attributePaths = ["reviews"])
    fun findAllByLectureOrderById(lecture: String): List<Solve>

    // 레슨 05: 최근 기록, reviews는 배치 조회
    fun findByOrderByIdDesc(limit: Limit): List<Solve>

    @Query(
        """
        select new solvelog.solve.LectureStat(s.lecture, count(s), round(avg(s.minutes), 1))
        from Solve s
        group by s.lecture
        order by s.lecture
        """,
    )
    fun lectureStats(): List<LectureStat>
}
