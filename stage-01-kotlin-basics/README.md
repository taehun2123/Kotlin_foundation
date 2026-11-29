# 1단계 Kotlin 기초

> **요약** (기준일 2026-11-27)
>
> - 학습 범위: 실행 환경, 타입, null 안정성, 제어문, 함수, 컬렉션, 클래스, 코딩 테스트 입출력
> - 강좌 연결: 실전 알고리즘 0x00~0x02의 C++ 기초 내용을 Kotlin 문법으로 대응
> - 완료 조건: 테스트 58개 통과, BOJ 0x02 문제집 27문제 제출
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 1~2주차 (2026-11-30 ~ 12-13) | 전체 20주 중 2주 |
> | 학습 시간 | 40시간 | 레슨 8개 평균 5시간 |
> | 테스트 | 58개 (judge 3, 레슨 48, 퀴즈 검증 7) | 레슨당 3~7개 |
> | BOJ 문제 | 27문제 | 0x02 문제집 전체 |
>
> **다음 작업**: [레슨 01](lessons/01-hello-kotlin.md)을 읽고 `./gradlew :stage-01-kotlin-basics:test`를 실행하십시오.

## 1. 레슨 목록: 8개, 40시간

**1-1. 레슨 번호 순서대로 진행합니다.** 각 레슨은 그림, 설명, Java 비교, 예제 코드, 퀴즈, 흔한 실수, BOJ 문제로 구성합니다.

| 번호 | 레슨 | 강좌 연결 | 시간 | 예제 코드 | BOJ |
| --- | --- | --- | --- | --- | --- |
| 01 | [실행 환경과 첫 프로그램](lessons/01-hello-kotlin.md) | 0x00 | 3시간 | `lesson01/Hello.kt` | 3 |
| 02 | [변수와 기본 타입](lessons/02-variables-and-types.md) | 0x01 | 5시간 | `lesson02/Types.kt` | 2 |
| 03 | [null 안정성](lessons/03-null-safety.md) | 없음 | 4시간 | `lesson03/NullSafety.kt` | 0 |
| 04 | [조건문, 반복문, 범위](lessons/04-control-flow.md) | 0x02 | 6시간 | `lesson04/ControlFlow.kt` | 15 |
| 05 | [함수와 람다 식](lessons/05-functions-and-lambdas.md) | 0x02 | 5시간 | `lesson05/Functions.kt` | 0 |
| 06 | [컬렉션](lessons/06-collections.md) | 0x02 | 7시간 | `lesson06/Collections.kt` | 6 |
| 07 | [클래스와 객체](lessons/07-classes-and-objects.md) | 없음 | 5시간 | `lesson07/Classes.kt` | 0 |
| 08 | [코딩 테스트 입출력과 시간 복잡도](lessons/08-coding-test-io.md) | 0x01, 0x02 | 5시간 | `lesson08/*/Main.kt` | 1 |

## 2. 실행 방법: 테스트와 IDE 실행

**2-1. 레슨 예제는 테스트로 검증합니다.** 예제 코드를 수정한 뒤 아래 명령으로 결과를 확인하십시오.

```bash
./gradlew :stage-01-kotlin-basics:test
```

**2-2. 개별 예제는 IntelliJ IDEA에서 실행합니다.** `fun main()` 왼쪽의 실행 아이콘을 누르면 콘솔에 출력이 표시됩니다. 입력이 필요한 예제는 콘솔에 값을 입력한 뒤 `Cmd+D`(macOS) 또는 `Ctrl+D`로 입력 종료를 전달하십시오.

## 3. 테스트 구성: 단위 테스트와 입출력 채점

| 종류 | 위치 | 대상 |
| --- | --- | --- |
| 단위 테스트 | `src/test/kotlin/lesson0N/*Test.kt` | 레슨 함수의 반환값, 예외 |
| 입출력 채점 | `src/test/resources/judge/<패키지>/N.in, N.out` | `Main.kt`의 표준 입출력 |
| 채점 실행기 | `src/test/kotlin/JudgeTest.kt` | judge 폴더 전체 자동 채점 |
| 퀴즈 검증 | `src/test/kotlin/QuizAnswersTest.kt` | 레슨 문서의 퀴즈 정답, 흔한 실수 표 |

**3-1. 입출력 채점은 폴더 이름으로 풀이를 찾습니다.** `judge/lesson08.sum/1.in`은 `lesson08/sum/Main.kt`의 `main()`에 입력됩니다. 출력 비교에서 줄 끝 공백과 마지막 빈 줄은 무시합니다.

## 4. 완료 조건

- [ ] `./gradlew :stage-01-kotlin-basics:test` 통과
- [ ] 레슨 8개의 퀴즈 정답 확인
- [ ] BOJ 27문제 제출 (레슨 01: 3, 02: 2, 04: 15, 06: 6, 08: 1), 맞은 문제 번호는 `accepted.txt`에 기록
- [ ] 레슨 08의 입출력 템플릿을 보지 않고 작성

## 5. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~04, BOJ 20문제 | 2026-12-06 | 학습자 |
| 레슨 05~08, BOJ 7문제 | 2026-12-13 | 학습자 |
| [2단계](../stage-02-algorithm-basics/README.md) C++ 채점 환경 확인 | 2026-12-14 | 학습자 |
