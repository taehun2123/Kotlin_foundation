package solvelog.solve

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface SolveRepository : JpaRepository<Solve, Long> {
    fun findAllByLectureOrderById(lecture: String): List<Solve>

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
