# 레슨 07. 풀이 기록 API 완성

> **요약** (기준일 2026-11-29)
>
> - 단계 README 2절의 API 6개를 `bootRun`으로 실행하고 curl 응답 확인 (2026-11-29)
> - 2~4단계 풀이 기록은 `accepted.txt` 번호와 `problems.json` 강의 정보로 생성하는 가져오기 기능(`import` 프로파일)으로 입력
> - 7단계는 이 모듈의 `SolveService`, `SolveRepository`, `Solve`를 확장하고 변경 전후 수치를 비교
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | main 소스 | 파일 8개, 334줄 | 패키지 3개 |
> | 모듈 테스트 | 51개 통과 | 레슨 06 표 |
> | 가져오기 예 | 번호 5개 입력, 기록 4건 생성, 문제집에 없는 번호 1개 | `src/test/resources/import/accepted.txt` |
> | 가져오기 소요 시간 값 | 40분 (설정값) | ROADMAP 3-1절 문제당 평균 40분 가정 |
>
> **다음 작업**: 2절 명령으로 서버를 실행하고 3절 curl 6개를 순서대로 실행하십시오.

![풀이 기록 API 구성](../images/07-solvelog-structure.svg)

## 1. 패키지 구성: 패키지 3개, 파일 8개

**1-1. 계층별 파일과 해당 레슨은 아래와 같습니다.**

| 파일 | 내용 | 레슨 |
| --- | --- | --- |
| [`SolvelogApplication.kt`](../src/main/kotlin/solvelog/SolvelogApplication.kt) | 진입점, `ClockConfig` | 01, 02 |
| [`SolveController.kt`](../src/main/kotlin/solvelog/solve/SolveController.kt) | `SolveController`, `StatsController` | 03 |
| [`SolveDtos.kt`](../src/main/kotlin/solvelog/solve/SolveDtos.kt) | 요청, 응답 DTO, `LectureStat` | 03 |
| [`ApiExceptionHandler.kt`](../src/main/kotlin/solvelog/solve/ApiExceptionHandler.kt) | `ProblemDetail` 오류 응답 | 04 |
| [`SolveService.kt`](../src/main/kotlin/solvelog/solve/SolveService.kt) | 트랜잭션, 조회, 변경, `SolveNotFoundException` | 02, 04, 05 |
| [`Solve.kt`](../src/main/kotlin/solvelog/solve/Solve.kt) | 엔티티 | 05 |
| [`SolveRepository.kt`](../src/main/kotlin/solvelog/solve/SolveRepository.kt) | 강의별 조회, 통계 JPQL | 05 |
| [`AcceptedImporter.kt`](../src/main/kotlin/solvelog/importer/AcceptedImporter.kt) | 속성 클래스, 가져오기, `ImportRunner` | 02, 07 |

## 2. 실행: bootRun, 프로파일 2종

**2-1. 저장소 루트에서 아래 명령으로 실행하십시오.** 8080 포트를 사용하고 `Ctrl+C`로 종료합니다. 작업 디렉터리는 `stage-06-spring-boot`이므로 속성 파일의 상대 경로 `../accepted.txt`가 저장소 루트의 파일을 지정합니다.

```bash
./gradlew :stage-06-spring-boot:bootRun
```

```bash
./gradlew :stage-06-spring-boot:bootRun --args='--spring.profiles.active=import'
```

**2-2. 2026-11-29 실행 로그의 주요 줄은 아래와 같습니다.** 저장소의 `accepted.txt`에는 아직 번호가 없으므로 `import` 프로파일 실행 결과는 생성 0건입니다.

```text
Tomcat started on port 8080 (http) with context path '/'
Started SolvelogApplicationKt in 1.755 seconds (process running for 1.871)
accepted.txt 가져오기: 생성 0건, 기존 기록 0건, 문제집에 없는 번호 []
```

## 3. API 6개 curl 예시: 2026-11-29 실행 결과

**3-1. 기본 프로파일로 실행한 서버에 아래 순서로 요청한 결과입니다.** 응답 헤더는 상태 줄과 `Content-Type`만 표시했고, 목록 응답은 일부 필드를 `...`로 생략했습니다. `createdAt`은 실행 시각입니다.

**등록 (POST, 201)**

```text
$ curl -i -X POST localhost:8080/solves -H 'Content-Type: application/json' \
  -d '{"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30}'
HTTP/1.1 201
Content-Type: application/json

{"id":1,"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":null,"language":"C++17","createdAt":"2026-11-29T07:44:57.064771Z"}
```

같은 형식으로 `2178`(0x09, 오답, 45분, 메모 `방문 표시 위치 오류`), `1260`(0x0B, 정답, 20분)을 등록하면 id 2, 3이 할당됩니다.

**강의별 목록 (GET, 200)**

```text
$ curl -i 'localhost:8080/solves?lecture=0x09'
HTTP/1.1 200
Content-Type: application/json

[{"id":1,"problemId":1926,...,"result":"정답","minutes":30,...},{"id":2,"problemId":2178,...,"result":"오답","minutes":45,"memo":"방문 표시 위치 오류",...}]
```

**단건 조회 (GET, 200, 없으면 404)**

```text
$ curl -i localhost:8080/solves/1
HTTP/1.1 200
Content-Type: application/json

{"id":1,"problemId":1926,"lecture":"0x09","category":"필수","result":"정답","minutes":30,"memo":null,"language":"C++17","createdAt":"2026-11-29T07:44:57.064771Z"}

$ curl -i localhost:8080/solves/99
HTTP/1.1 404
Content-Type: application/problem+json

{"detail":"id 99 풀이 기록이 없습니다.","status":404,"title":"풀이 기록 없음"}
```

**결과, 메모 수정 (PATCH, 200)**

```text
$ curl -i -X PATCH localhost:8080/solves/2 -H 'Content-Type: application/json' \
  -d '{"result":"정답","memo":"방문 표시를 큐 삽입 시점으로 이동"}'
HTTP/1.1 200
Content-Type: application/json

{"id":2,"problemId":2178,"lecture":"0x09","category":"필수","result":"정답","minutes":45,"memo":"방문 표시를 큐 삽입 시점으로 이동","language":"C++17","createdAt":"2026-11-29T07:44:57.110752Z"}
```

**강의별 통계 (GET, 200)**

```text
$ curl -i localhost:8080/stats/lectures
HTTP/1.1 200
Content-Type: application/json

[{"lecture":"0x09","count":2,"avgMinutes":37.5},{"lecture":"0x0B","count":1,"avgMinutes":20.0}]
```

**삭제 (DELETE, 204)**

```text
$ curl -i -X DELETE localhost:8080/solves/3
HTTP/1.1 204

$ curl -s -o /dev/null -w '%{http_code}\n' localhost:8080/solves/3
404
```

삭제 후 통계는 `[{"lecture":"0x09","count":2,"avgMinutes":37.5}]`입니다.

## 4. 가져오기 기능: 번호 파일과 문제집 데이터 결합

**4-1. `AcceptedImporter`는 아래 규칙으로 기록을 생성합니다.** 파일 경로와 소요 시간 값은 [레슨 02](02-di-and-beans.md) 4절의 `ImportProperties` 속성입니다.

| 항목 | 규칙 |
| --- | --- |
| `accepted.txt` 해석 | `#` 뒤 주석 제거, 공백 제거 후 정수가 아닌 줄 제외, 중복 번호 1개로 처리 |
| 강의 결정 | `problems.json`의 `problems`에서 같은 번호 전체, 강의마다 1건 생성 |
| `category` | 문제의 `group` 값 (필수, 권장, 응용) |
| `language` | 강의의 `stage`가 1이면 `Kotlin`, 그 외 `C++17` |
| `result`, `minutes`, `memo` | `정답`, `solvelog.import.default-minutes`(40), `accepted.txt 가져오기` |
| 중복 방지 | 같은 번호, 강의의 정답 기록이 있으면 건너뜀 |
| 문제집에 없는 번호 | 기록 미생성, 로그에 번호 목록 표시 |

**4-2. 문제집 484개 항목 중 번호 3개는 강의 2개에 중복 등록되어 있습니다.** 사이트 문제 현황(`ProblemBoard.vue`)은 번호가 같으면 두 강의 모두에 체크를 표시하므로 기록도 강의마다 생성합니다.

| 번호 | 강의 1 | 강의 2 |
| --- | --- | --- |
| 10814 | 0x0E 필수 | 0x0F 권장 |
| 21276 | 0x1A 필수 | E 필수 |
| 1005 | 0x1A 응용 | E 필수 |

**4-3. 테스트 입력 파일로 실행한 결과는 아래와 같습니다.** [`src/test/resources/import/accepted.txt`](../src/test/resources/import/accepted.txt)의 번호는 1000, 1926, 10814, 99999, 1000(중복)입니다.

```bash
./gradlew :stage-06-spring-boot:bootRun \
  --args='--spring.profiles.active=import --solvelog.import.accepted-file=src/test/resources/import/accepted.txt'
```

```text
accepted.txt 가져오기: 생성 4건, 기존 기록 0건, 문제집에 없는 번호 [99999]

$ curl localhost:8080/stats/lectures
[{"lecture":"0x02","count":1,"avgMinutes":40.0},{"lecture":"0x09","count":1,"avgMinutes":40.0},
 {"lecture":"0x0E","count":1,"avgMinutes":40.0},{"lecture":"0x0F","count":1,"avgMinutes":40.0}]
```

## 5. 2~4단계 풀이 기록 입력 절차

**5-1. 알고리즘 단계에서 BOJ 맞은 번호를 `accepted.txt`에 기록했다면 아래 순서로 입력하십시오.**

1. `accepted.txt`에 맞은 번호를 한 행에 1개씩 기록했는지 확인하십시오.
2. 2-1절의 `import` 프로파일 명령으로 서버를 실행하고 로그의 생성 건수를 확인하십시오.
3. 실제 소요 시간이 40분과 다른 문제는 오답 기록이나 메모와 함께 `POST /solves`로 추가 등록하십시오.
4. `GET /stats/lectures` 결과를 저장하십시오. [7단계](../../stage-07-spring-boot-deep/README.md)의 측정 기준값입니다.

**5-2. 기본 실행의 데이터는 H2 인메모리이므로 서버를 종료하면 삭제됩니다.** 재시작 후에는 2단계를 다시 실행하십시오. 영구 저장은 `postgres` 프로파일이며 7단계 레슨 07에서 구성합니다.

## 6. 7단계 확장 지점: 레슨별 변경 위치

**6-1. 7단계 레슨은 이 모듈의 아래 위치를 변경합니다.** 6단계 완료 시점의 상태가 변경 전 기준입니다.

| 7단계 레슨 | 변경 위치 | 6단계 상태 |
| --- | --- | --- |
| 01 트랜잭션과 프록시 | `SolveService` | 클래스 `@Transactional(readOnly = true)`, 쓰기 함수 3개 `@Transactional` |
| 02 영속성 컨텍스트와 N+1 | `Solve`, `SolveRepository` | 엔티티 1개, 연관 관계 없음, `open-in-view=false` |
| 03 동적 쿼리 | `SolveRepository.findAllByLectureOrderById` | 조건 1개(`lecture`) 고정 |
| 04 Spring Security와 JWT | Controller 앞 필터 체인 | 인증 없음, 오류 형식 `ProblemDetail` |
| 06 캐시와 Redis | `SolveService.lectureStats` | 요청마다 GROUP BY 쿼리 1회 |
| 07 Testcontainers | `application-postgres.properties` | 파일만 작성, 테스트 미실행 |

## 7. Java Spring과 비교: 시작 작업, 파일 처리

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 시작 시 1회 실행 | `CommandLineRunner` 구현 클래스, `run(String... args)` | 같은 인터페이스, `run(vararg args: String)` |
| 줄 단위 파일 해석 | 스트림 `filter`, `map`, `collect` | `mapNotNull`, `distinct` |
| 번호별 그룹 | `Collectors.groupingBy` | `groupBy` |
| JSON 파일 변환 대상 | 클래스 또는 record | data class (사용 필드만 선언) |

## 8. 퀴즈

**Q1.** `accepted.txt`에 `10814` 1줄만 있을 때 가져오기로 생성되는 기록은 몇 건입니까?

<details><summary>정답</summary>

2건입니다. 10814는 `problems.json`에서 0x0E(필수), 0x0F(권장) 2개 강의에 있으므로 강의마다 1건을 생성합니다.

</details>

**Q2.** 같은 `accepted.txt`로 가져오기를 2회 실행하면 2회차 결과는 무엇입니까?

<details><summary>정답</summary>

생성 0건, 건너뜀 2건입니다. 같은 번호, 강의의 정답 기록이 이미 있으면 건너뜁니다.

</details>

**Q3.** 메모가 있는 기록에 `PATCH {"memo": null}`을 요청하면 메모는 어떻게 됩니까?

<details><summary>정답</summary>

변경되지 않습니다. `SolveUpdateRequest`의 null 필드는 변경 대상에서 제외합니다. 메모를 비우려면 `{"memo": ""}`를 요청하십시오.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 작업 디렉터리가 다른 위치에서 실행 (IDE 기본 실행 설정 등) | 상대 경로 파일 없음, `NoSuchFileException` | `bootRun` 또는 `--solvelog.import.accepted-file` 인자 지정 |
| `import` 프로파일 없이 실행 후 통계 조회 | 빈 배열 `[]` | `--spring.profiles.active=import` |
| `accepted.txt` 주석을 `//`로 작성 (`1000 // A+B`) | 해당 줄 번호 제외 | `#` 주석 (`1000 # A+B`) |

## 10. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `GET /solves`에 `category` 쿼리 매개변수 추가 | `?category=권장`은 권장 문제 기록만 반환 |
| `LectureStat`에 정답 수 `accepted: Long` 추가 (JPQL `sum(case when s.result = '정답' then 1 else 0 end)`) | 0x09 기록 3건 중 정답 2건이면 `accepted` 2 |
| `accepted.txt`에 실제 맞은 번호 기록 후 5-1절 절차 실행 | 강의별 `count` 합계가 생성 건수와 일치 |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 3절 curl 6개 실행, 응답 비교 | 2027-04-03 | 학습자 |
| 5-1절 절차로 2~4단계 기록 입력, `/stats/lectures` 결과 저장 | 2027-04-04 | 학습자 |
| [7단계 심화](../../stage-07-spring-boot-deep/README.md) 측정 기준값 기록 | 2027-04-04 | 학습자 |
