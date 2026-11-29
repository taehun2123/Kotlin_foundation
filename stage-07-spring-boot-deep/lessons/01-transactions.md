# 레슨 01. 트랜잭션과 프록시

> **요약** (기준일 2026-11-29)
>
> - Spring의 기본 롤백 대상은 RuntimeException과 Error입니다. Kotlin에서 선언 없이 던진 `IOException`은 커밋되므로 `rollbackFor = [Exception::class]`를 지정합니다.
> - `@Transactional`은 프록시를 거친 호출에만 적용됩니다. 같은 클래스 안의 `this.함수()` 호출은 트랜잭션 없이 실행됩니다.
> - 참여 트랜잭션(REQUIRED)에서 발생한 예외를 catch하고 계속 진행하면 커밋 시점에 `UnexpectedRollbackException`이 발생합니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 추가 API | `POST /solves/import` (text/csv, 1행 1건) | 6단계 `POST /solves` 1건 등록 |
> | IOException 발생 시 남은 기록 | 0건 (`rollbackFor` 지정) | 변경 전 2건 (기본 규칙) |
> | 레슨 테스트 | `TransactionTest` 6개, 퀴즈 검증 2개 | 2026-11-29 통과 |
>
> **다음 작업**: 그림 아래쪽 표의 3행을 `TransactionTest` 테스트 이름과 대조하십시오.

![트랜잭션 프록시 호출 경로와 롤백 규칙](../images/01-transaction-proxy.svg)

## 1. 트랜잭션 프록시: CGLIB 하위 클래스 경유 호출

**1-1. `@Transactional` 메서드가 있는 Bean은 CGLIB 하위 클래스(`$$SpringCGLIB`)로 등록됩니다.** 다른 Bean은 실제 객체 대신 이 하위 클래스 객체를 주입받습니다. 하위 클래스는 메서드 호출 전에 트랜잭션을 시작하고, 반환 또는 예외 발생 시 커밋 여부를 판정합니다.

| 단계 | 실행 위치 | 동작 |
| --- | --- | --- |
| 1 | 프록시 `importCsv` | `TransactionInterceptor`가 트랜잭션 시작 |
| 2 | 대상 객체 `importCsv` | 요청 본문을 1행씩 읽고 `service.create` 호출 |
| 3 | `SolveService` 프록시 `create` | 전파 속성 REQUIRED: 새 트랜잭션 대신 1단계 트랜잭션에 참여 |
| 4 | 프록시 `importCsv` 반환 | 정상 반환은 커밋, 예외는 롤백 규칙으로 판정 |

**1-2. Kotlin 클래스는 기본 final이므로 프록시 조건을 `plugin.spring`이 충족합니다.** `@Service`, `@Component`, `@Transactional`이 클래스에 있으면 클래스와 멤버가 open으로 컴파일됩니다. 메서드에만 `@Transactional`을 붙인 클래스를 `@Bean`으로 등록하면 final 클래스이므로 컨텍스트 시작이 실패합니다(`Could not generate CGLIB subclass of class FinalService`, `QuizAnswersTest` 레슨 01 흔한 실수).

## 2. 롤백 규칙: RuntimeException, Error만 기본 롤백

**2-1. 예외 종류별 기본 처리는 아래와 같습니다.** Java는 checked exception을 `throws`로 선언해야 컴파일되지만 Kotlin은 선언 없이 던질 수 있습니다. 컴파일러가 롤백 누락을 알려 주지 않으므로 `rollbackFor`를 직접 지정해야 합니다.

| 예외 | 기본 규칙 | `rollbackFor = [Exception::class]` |
| --- | --- | --- |
| `RuntimeException` 하위 (`CsvLineException`, `SolveNotFoundException`) | 롤백 | 롤백 |
| `Error` 하위 | 롤백 | 롤백 |
| checked exception (`IOException`, `MalformedInputException`) | 커밋 | 롤백 |

**2-2. `@Throws(IOException::class)`는 Java 호출 측 컴파일용 선언이고 롤백 규칙에 영향이 없습니다.** `AnnotationTransactionAttributeSource`로 읽은 규칙의 `rollbackOn(IOException())` 결과는 `@Throws` 유무와 관계없이 false입니다(`QuizAnswersTest` 레슨 01 퀴즈).

## 3. 코드: CSV 일괄 등록, 전체 1개 트랜잭션

**3-1. [`SolveCsvImporter.kt`](../src/main/kotlin/solvelog/solve/SolveCsvImporter.kt)는 요청 본문을 1행씩 읽으며 등록합니다.** 형식은 머리글 없는 `problemId,lecture,category,result,minutes`입니다. 업로드 중 연결이 끊기면 `readLine()`이 `IOException`을 던지므로 `rollbackFor`를 지정했습니다.

```kotlin
@Transactional(rollbackFor = [Exception::class])
fun importCsv(reader: BufferedReader): Int {
    var line = 0
    var created = 0
    while (true) {
        val text = reader.readLine() ?: return created
        line++
        if (text.isBlank()) continue
        service.create(parse(line, text))
        created++
    }
}
```

**3-2. 행 형식 오류는 `CsvLineException`(RuntimeException)이고 응답은 400 `ProblemDetail`입니다.** [`ApiExceptionHandler.kt`](../src/main/kotlin/solvelog/solve/ApiExceptionHandler.kt)가 `title` "CSV 형식 오류"와 `line` 속성을 추가합니다. 검증 규칙은 `SolveCreateRequest`의 Bean Validation 어노테이션을 `Validator`로 재사용합니다.

```text
$ printf '1260,0x0B,필수,정답,20\n2178,0x09,필수,오답,45\n' | curl -s -X POST localhost:8080/solves/import \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: text/csv' --data-binary @-
{"created":2}
```

**3-3. 변경 전 코드는 테스트의 비교 대상 클래스로 유지합니다.** [`LessonExamples.kt`](../src/test/kotlin/solvelog/LessonExamples.kt)의 `DefaultRuleImporter`는 `rollbackFor` 없는 `@Transactional`, `SelfCallImporter`는 같은 클래스 안의 `importCsv` 호출, `MissingIdReader`는 참여 트랜잭션의 예외를 catch하는 코드입니다.

## 4. 내부 호출과 참여 트랜잭션: 프록시를 거치지 않는 경로

**4-1. 같은 클래스 안의 호출은 `this` 참조이므로 프록시를 거치지 않습니다.** `SelfCallImporter.importText()`는 트랜잭션 속성이 없고, 안에서 호출한 `importCsv()`의 `@Transactional`도 적용되지 않습니다. `service.create`는 호출마다 별도 트랜잭션으로 커밋되므로 3행 오류 전 2건이 남습니다.

| 해결 방법 | 내용 |
| --- | --- |
| 호출 측 분리 | `@Transactional` 함수를 다른 Bean에 두고 주입받아 호출 (이 레슨의 `SolveController` → `SolveCsvImporter`) |
| 진입 함수에 지정 | 외부에서 호출하는 함수에 `@Transactional` 지정 |
| 자기 주입 | 프록시 객체를 주입받아 호출, 순환 참조 구조이므로 마지막 선택지 |

**4-2. 참여 트랜잭션에서 예외가 프록시 밖으로 나오면 전체 트랜잭션이 rollback-only로 표시됩니다.** `MissingIdReader.readAll()`은 `service.get(id)`의 `SolveNotFoundException`을 `runCatching`으로 catch하고 계속 진행합니다. 함수는 정상 반환하지만 커밋 시점에 `UnexpectedRollbackException: Transaction silently rolled back because it has been marked as rollback-only`가 발생합니다.

| 전파 속성 | 바깥 트랜잭션이 있을 때 | 주 용도 |
| --- | --- | --- |
| REQUIRED (기본값) | 참여, 예외 시 전체 rollback-only | 일반 Service 함수 |
| REQUIRES_NEW | 바깥 트랜잭션 일시 중지, 새 트랜잭션 | 실패와 관계없이 남겨야 하는 감사 기록 |
| SUPPORTS | 있으면 참여, 없으면 트랜잭션 없이 실행 | 조회 함수 |
| MANDATORY | 참여, 없으면 예외 | 호출 측 트랜잭션 필수 함수 |

## 5. 측정 비교: 롤백 여부 테스트

**5-1. [`TransactionTest.kt`](../src/test/kotlin/solvelog/solve/TransactionTest.kt)의 결과입니다.** `brokenReader`는 2행을 전달한 뒤 다음 읽기에서 `IOException("연결 끊김")`을 던지는 테스트용 Reader입니다.

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| IOException 발생 시 남은 기록 | 2건 (커밋) | 0건 (롤백) | 2행 처리 후 IOException, `rollbackFor` 미지정과 `[Exception::class]` 비교 |
| 3행 형식 오류 시 남은 기록 | 0건 | 0건 | `CsvLineException`, 두 설정 모두 롤백 |
| 내부 호출 경로, 3행 형식 오류 | 2건 | 0건 | `SelfCallImporter.importText`와 `SolveController` 경유 호출 비교 |
| 참여 트랜잭션 예외를 catch한 함수 | `UnexpectedRollbackException` | 해당 없음 | `MissingIdReader.readAll(listOf(id, id + 1))` |
| CSV 3행 정상 요청 | API 없음 | 201, `{"created":3}` | MockMvc, `text/csv` |

## 6. Java Spring과 비교: 예외 선언, 프록시 조건

| 항목 | Java | Kotlin |
| --- | --- | --- |
| checked exception | `throws` 선언 필수, 롤백 누락이 코드에 드러남 | 선언 없이 전파, `rollbackFor` 직접 지정 |
| 프록시 대상 클래스 | final 미선언이면 충족 | `plugin.spring` 대상 어노테이션 필요 |
| 롤백 규칙 지정 | `rollbackFor = Exception.class` | `rollbackFor = [Exception::class]` |
| 내부 호출 | 같은 제약 | 같은 제약 |

## 7. 퀴즈

**Q1.** `rollbackFor` 없는 `@Transactional` 함수가 CSV 2행을 등록한 뒤 `IOException`을 던지면 몇 건이 남습니까?

<details><summary>정답</summary>

2건입니다. `IOException`은 checked exception이므로 기본 규칙에서 커밋됩니다.

</details>

**Q2.** `SelfCallImporter.importText()`에 3행이 형식 오류인 CSV를 전달하면 몇 건이 남습니까?

<details><summary>정답</summary>

2건입니다. `importText`가 `this.importCsv`를 호출하므로 프록시를 거치지 않고, `service.create`가 행마다 별도 트랜잭션으로 커밋됩니다.

</details>

**Q3.** `@Transactional` 함수에 `@Throws(IOException::class)`를 추가하면 `IOException` 발생 시 롤백됩니까?

<details><summary>정답</summary>

롤백되지 않습니다. `@Throws`는 Java 호출 측의 컴파일 정보이고 트랜잭션 롤백 규칙과 무관합니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 파일, 네트워크 입력 처리 함수에 `rollbackFor` 미지정 | IOException 전 처리분 커밋 | `rollbackFor = [Exception::class]` |
| 같은 클래스의 `@Transactional` 함수를 내부 호출 | 트랜잭션 미적용, 행마다 커밋 | 다른 Bean으로 분리 |
| 참여 트랜잭션의 예외를 `runCatching`으로 무시 | `UnexpectedRollbackException`, 전체 롤백 | 존재 여부를 먼저 조회 또는 `noRollbackFor` 지정 |
| 클래스 어노테이션 없는 Kotlin 클래스를 `@Bean`으로 등록하고 메서드에 `@Transactional` | final 클래스, 컨텍스트 시작 실패 | `open class` 선언 또는 `@Service` 등록 |

## 9. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `SolveCsvImporter`의 `rollbackFor`를 제거하고 `TransactionTest` 실행 | `변경 후 - rollbackFor Exception이면 IOException도 전체 롤백` 테스트 실패 (2건 남음), 확인 후 원복 |
| 가져오기 결과를 별도 테이블에 기록하는 `ImportLogService.record()`를 `REQUIRES_NEW`로 작성 | CSV 롤백 후에도 실패 기록 1건 유지 |
| `MissingIdReader`에 `repository.existsById` 선확인을 추가 | `UnexpectedRollbackException` 없이 존재하는 기록만 반환 |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `./gradlew :stage-07-spring-boot-deep:test --tests "solvelog.solve.TransactionTest"` 실행 | 2027-04-05 | 학습자 |
| 연습 과제 3개 | 2027-04-06 | 학습자 |
| [레슨 02. 영속성 컨텍스트와 N+1](02-persistence-context-n-plus-1.md) | 2027-04-06 | 학습자 |
