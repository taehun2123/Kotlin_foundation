# 레슨 08. 코딩 테스트 입출력과 시간 복잡도

> **요약** (기준일 2026-11-27)
>
> - 입력이 많은 문제는 `BufferedReader`와 `StringTokenizer`, 출력이 많은 문제는 `StringBuilder` 1회 출력 사용
> - 입력 크기 N으로 허용 시간 복잡도를 먼저 정한 뒤 알고리즘 선택
> - 예제 3개는 `judge` 폴더의 입출력 케이스 7개로 자동 채점
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 입력 100만 개 합산 테스트 | 통과 (`FastIoTest`) | 10초 시간 제한 |
> | 채점 케이스 | 7개 (sum 3, multisum 2, eof 2) | 예제 1개당 2~3개 |
> | 출력 호출 횟수 | 1회 | 기본 방식 N회 |
>
> **다음 작업**: 4절 템플릿을 보지 않고 작성한 뒤 BOJ 15552를 제출하십시오.

![코딩 테스트 입출력 경로](../images/08-fast-io.svg)

## 1. 시간 복잡도: 입력 크기로 알고리즘 선택

**1-1. 시간 복잡도는 입력 크기 N에 대한 연산 횟수의 증가율입니다.** 강좌 0x01의 핵심 내용입니다. 코드를 작성하기 전에 N의 최댓값을 확인하고 아래 표로 사용할 수 있는 복잡도를 정하십시오.

**1-2. 표의 기준은 1초에 단순 연산 약 1억~3억 회입니다.** 실제 시간은 연산 종류, 메모리 접근 패턴, 언어에 따라 달라지므로 경계 근처에서는 시간 여유를 확보하십시오.

| N 최댓값 | 허용 복잡도 | 대표 알고리즘 |
| --- | --- | --- |
| 11 | O(N!) | 순열 전체 탐색 |
| 20~25 | O(2^N) | 부분집합 전체 탐색, 비트마스킹 |
| 100 | O(N^3) | 플로이드 알고리즘 |
| 1,000~5,000 | O(N^2) | 이중 반복문, 2차원 DP |
| 100,000~1,000,000 | O(N log N) | 정렬, 이분탐색, 우선순위 큐 |
| 10,000,000 | O(N) | 누적 합, 투 포인터 |
| 그 이상 | O(log N), O(1) | 수학 공식, 이분탐색 |

**1-3. JVM 언어는 프로그램 시작에 시간이 추가로 듭니다.** BOJ는 언어별 추가 시간을 적용합니다. 정확한 값은 BOJ 도움말의 언어 정보 페이지에서 확인하십시오.

## 2. 입력 방식 비교: readln, BufferedReader, StringTokenizer

**2-1. 입력 줄 수가 적으면 `readln()`, 많으면 `BufferedReader`를 사용합니다.**

| 방식 | 코드 | 적합한 입력 | 주의 |
| --- | --- | --- | --- |
| `readln()` + `split` | `readln().split(" ").map { it.toInt() }` | 수십 줄 이하 | 줄마다 List 2개 생성 |
| `BufferedReader` + `StringTokenizer` | 4절 템플릿 | 10만 줄 이상 | 공백 여러 개도 처리 |
| `StreamTokenizer` | `st.nextToken(); st.nval.toInt()` | 숫자만 있는 대량 입력 | 값을 Double로 읽으므로 2^53 초과 Long은 오차 |

**2-2. `split(" ")`은 공백이 2개 이상이면 빈 문자열을 원소로 만듭니다.** `"1  2".split(" ")`의 결과는 `["1", "", "2"]`입니다. `StringTokenizer`는 연속 공백을 구분자 1개로 처리합니다.

## 3. 출력 방식 비교: println과 StringBuilder

**3-1. 출력 줄이 많으면 `StringBuilder`에 모은 뒤 1회 출력합니다.** `println`을 N회 호출하면 출력 스트림 호출도 N회 발생합니다.

```kotlin
val sb = StringBuilder()
repeat(t) { sb.append(answer).append('\n') }
print(sb)
```

**3-2. 실수 출력 자릿수는 `String.format`으로 지정합니다.** `"%.2f".format(3.14159)`의 결과는 `"3.14"`입니다.

## 4. 빠른 입출력 템플릿

**4-1. Kotlin으로 코딩 테스트를 볼 때 아래 템플릿에서 시작합니다.** 2~4단계 알고리즘은 C++로 진행하며, C++ 입출력 방식은 2단계 레슨에서 설명합니다. 예제 [`lesson08/sum/Main.kt`](../src/main/kotlin/lesson08/sum/Main.kt)와 같은 구조입니다.

```kotlin
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.StringTokenizer

fun main() {
    val br = BufferedReader(InputStreamReader(System.`in`))
    val n = br.readLine().trim().toInt()
    val st = StringTokenizer(br.readLine())
    var sum = 0L
    repeat(n) { sum += st.nextToken().toInt() }
    println(sum)
}
```

| 줄 | 역할 |
| --- | --- |
| `BufferedReader(InputStreamReader(System.in))` | 표준 입력을 버퍼 단위로 읽음, `System.in.bufferedReader()`와 같음 |
| ``System.`in` `` | Kotlin 키워드 `in`과 구분하기 위한 백틱 |
| `br.readLine()` | 1줄 읽기, 입력 끝이면 null |
| `StringTokenizer(line)` | 공백 기준 토큰 분리 |
| `var sum = 0L` | 합이 Int 범위를 초과할 수 있으므로 Long |

**4-2. 입력 객체는 `main()` 안에서 생성합니다.** 파일 최상위에 `val br = ...`로 선언하면 클래스 초기화 시점에 1회만 생성됩니다. 저장소 채점기는 같은 JVM에서 케이스를 연속 실행하므로 두 번째 케이스부터 입력을 읽지 못합니다.

## 5. EOF 입력과 재귀 깊이

**5-1. 줄 수가 주어지지 않으면 `readLine()`이 null을 반환할 때까지 읽습니다.** 예제 [`lesson08/eof/Main.kt`](../src/main/kotlin/lesson08/eof/Main.kt)는 `generateSequence(br::readLine)`을 사용합니다.

**5-2. 깊은 재귀는 스택 크기를 지정한 스레드에서 실행합니다.** JVM의 기본 스레드 스택은 수천~수만 단계 재귀에서 StackOverflowError를 발생시킵니다. 강좌 0x0B 재귀와 0x0A DFS에서 아래 형식을 사용합니다.

```kotlin
fun main() {
    Thread(null, ::solve, "solve", 1L shl 26).apply { start(); join() }
}

fun solve() {
    // 풀이 코드
}
```

## 6. 예제와 채점 케이스: 3문제, 7케이스

**6-1. 직접 만든 문제 3개를 저장소 채점기로 검사합니다.**

| 패키지 | 문제 | 입력 형식 | 확인 내용 |
| --- | --- | --- | --- |
| `lesson08.sum` | 정수 N개의 합 | 첫 줄 N, 둘째 줄 정수 N개 | Long 합, 음수 |
| `lesson08.multisum` | T줄의 A+B | 첫 줄 T, 다음 T줄에 A B | StringBuilder 출력 |
| `lesson08.eof` | 줄 수 없는 A+B | 입력 끝까지 A B | EOF, 빈 줄 |

**6-2. 채점 케이스는 `src/test/resources/judge/<패키지>/`에 있습니다.** 예를 들어 `lesson08.sum/2.in`은 10억 3개를 입력하고 `2.out`은 30억을 기대합니다. Int로 합산하면 이 케이스가 실패합니다.

**6-3. 케이스를 추가하려면 `3.in`, `3.out` 파일을 만들고 테스트를 실행하십시오.**

```bash
./gradlew :stage-01-kotlin-basics:test --tests "JudgeTest"
```

## 7. 퀴즈

**Q1.** N = 200,000일 때 O(N^2) 알고리즘의 연산 횟수는 약 몇 회입니까?

<details><summary>정답</summary>

4 × 10^10회입니다. 1초 기준 1억~3억 회를 크게 초과하므로 O(N log N) 이하 알고리즘이 필요합니다.

</details>

**Q2.** `"3  4".split(" ").map { it.toInt() }`의 결과는 무엇입니까?

<details><summary>정답</summary>

NumberFormatException이 발생합니다. 공백 2개 사이의 빈 문자열 `""`을 정수로 변환할 수 없습니다.

</details>

**Q3.** 아래 코드를 채점기로 2회 연속 실행하면 두 번째 실행 결과는 어떻게 됩니까?

```kotlin
val br = System.`in`.bufferedReader()

fun main() {
    println(br.readLine())
}
```

<details><summary>정답</summary>

첫 번째 실행의 입력 스트림을 계속 참조하므로 두 번째 입력을 읽지 못하고 null을 출력합니다. `br`을 `main()` 안으로 옮기십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 입력 10만 줄 이상에 `readln()` 반복 | 시간 초과 가능 | `BufferedReader` |
| 출력 10만 줄 이상에 `println` 반복 | 시간 초과 가능 | `StringBuilder` 1회 출력 |
| `split(" ")`로 연속 공백 입력 처리 | 빈 문자열 변환 예외 | `StringTokenizer` 또는 `trim().split(Regex("\\s+"))` |
| 입력 객체를 최상위 프로퍼티로 선언 | 저장소 채점 연속 실행 실패 | `main()` 안에서 생성 |
| `exitProcess` 호출 | 채점기 JVM 종료 | `return`으로 `main()` 종료 |

## 9. BOJ 연습 문제: 0x02 문제집 1문제

| 문제 | 제목 | 사용할 문법 |
| --- | --- | --- |
| [15552](https://www.acmicpc.net/problem/15552) | 빠른 A+B | 4절 템플릿, `StringBuilder` |

**9-1. BOJ 제출 시 `package` 줄을 삭제하십시오.** 저장소 풀이는 패키지로 구분하고, BOJ는 파일 1개만 컴파일합니다.

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 15552 제출 | 2주차 | 학습자 |
| 1단계 완료 조건 확인 ([README 4절](../README.md#4-완료-조건)) | 2주차 | 학습자 |
| [2단계 알고리즘 I](../../stage-02-algorithm-basics/README.md) 시작 | 3주차 | 학습자 |
