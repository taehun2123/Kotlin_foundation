package solvelog.solve

import jakarta.validation.Valid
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

@RestController
@RequestMapping("/solves")
class SolveController(private val service: SolveService) {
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
}

@RestController
class StatsController(private val service: SolveService) {
    @GetMapping("/stats/lectures")
    fun lectures(): List<LectureStat> = service.lectureStats()
}
