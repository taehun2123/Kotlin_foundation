package solvelog.solve

import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.io.Reader

@RestController
@RequestMapping("/solves")
class SolveController(
    private val service: SolveService,
    private val importer: SolveCsvImporter,
    private val recentService: RecentSolveService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: SolveCreateRequest): SolveResponse = service.create(request)

    // String? 매개변수는 required = false로 처리
    @GetMapping
    fun list(@RequestParam lecture: String?): List<SolveResponse> = service.list(lecture)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): SolveResponse = service.get(id)

    @PatchMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: SolveUpdateRequest): SolveResponse =
        service.update(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = service.delete(id)

    // 레슨 01: 요청 본문을 줄 단위로 읽으며 등록, 전체 1개 트랜잭션
    @PostMapping("/import", consumes = ["text/csv"])
    @ResponseStatus(HttpStatus.CREATED)
    fun importCsv(reader: Reader): CsvImportResponse = CsvImportResponse(importer.importCsv(reader.buffered()))

    // 레슨 02: 복습 기록 추가
    @PostMapping("/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    fun addReview(@PathVariable id: Long, @Valid @RequestBody request: ReviewCreateRequest): ReviewResponse =
        service.addReview(id, request)

    // 레슨 03: 조건 생략 가능, page는 0부터 시작
    @GetMapping("/search")
    fun search(
        @Valid condition: SolveSearchCondition,
        @RequestParam(defaultValue = "0") @Min(0, message = "0 이상이어야 합니다") page: Int,
        @RequestParam(defaultValue = "20") @Min(1, message = "1 이상이어야 합니다") @Max(100, message = "100 이하여야 합니다") size: Int,
    ): SolvePage = service.search(condition, page, size)

    // 레슨 05: suspend 함수, 요청 스레드 반환 후 코루틴으로 처리
    @GetMapping("/recent")
    suspend fun recent(
        @RequestParam(defaultValue = "5") @Min(1, message = "1 이상이어야 합니다") @Max(20, message = "20 이하여야 합니다") limit: Int,
    ): List<RecentSolve> = recentService.recent(limit)
}

@RestController
class StatsController(private val service: SolveService) {
    @GetMapping("/stats/lectures")
    fun lectures(): List<LectureStat> = service.lectureStats()
}
