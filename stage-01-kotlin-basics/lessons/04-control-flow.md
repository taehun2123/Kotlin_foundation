# 레슨 04. 조건문, 반복문, 범위

> **요약** (기준일 2026-11-27)
>
> - `if`와 `when`은 값을 반환하는 식이므로 삼항 연산자가 필요 없음
> - 반복 범위는 `0..n`(n 포함)과 `0..<n`(n 제외)을 구분하여 작성
> - 중첩 반복문은 라벨(`outer@`)로 바깥 반복문까지 한 번에 종료
>
> | 범위 식 | 값 | 개수 |
> | --- | --- | --- |
> | `0..5` | 0, 1, 2, 3, 4, 5 | 6 |
> | `0..<5` | 0, 1, 2, 3, 4 | 5 |
> | `5 downTo 1` | 5, 4, 3, 2, 1 | 5 |
> | `0..10 step 3` | 0, 3, 6, 9 | 4 |
>
> **다음 작업**: BOJ 15문제 중 별 찍기 9문제는 3절 `repeat` 문자열 함수로 작성하십시오.

![범위 표현식이 만드는 값](../images/04-ranges.svg)

## 1. if와 when: 값을 반환하는 식

**1-1. `if`는 마지막 식의 값을 반환합니다.** Java의 `a > b ? a : b`는 Kotlin에서 `if (a > b) a else b`입니다.

```kotlin
val max = if (a > b) a else b
```

**1-2. `when`은 여러 조건 분기를 한 블록으로 작성합니다.** 값 목록, 범위, 타입 검사를 조건으로 사용할 수 있습니다.

```kotlin
fun season(month: Int): String = when (month) {
    12, 1, 2 -> "겨울"
    in 3..5 -> "봄"
    in 6..8 -> "여름"
    in 9..11 -> "가을"
    else -> throw IllegalArgumentException("월은 1~12: $month")
}
```

**1-3. 대상 없이 쓰는 `when`은 if-else 연쇄를 대체합니다.**

```kotlin
val label = when {
    n % 15 == 0 -> "FizzBuzz"
    n % 3 == 0 -> "Fizz"
    n % 5 == 0 -> "Buzz"
    else -> n.toString()
}
```

**1-4. `when`을 값으로 사용하면 모든 경우를 처리해야 합니다.** Int 대상 `when`에서 `else`를 빠뜨리면 컴파일 오류입니다. enum과 sealed 타입은 모든 값을 나열하면 `else`가 필요 없습니다. 이 규칙은 레슨 07에서 다시 사용합니다.

## 2. 범위와 반복문: for, while, repeat

**2-1. `for`는 범위나 컬렉션을 순회합니다.**

| 목적 | 코드 |
| --- | --- |
| 0부터 n-1까지 | `for (i in 0..<n)` 또는 `for (i in 0 until n)` |
| 1부터 n까지 | `for (i in 1..n)` |
| 역순 | `for (i in n downTo 1)` |
| 2씩 증가 | `for (i in 0..<n step 2)` |
| 배열 인덱스 | `for (i in arr.indices)` |
| 인덱스와 값 | `for ((i, v) in arr.withIndex())` |
| 횟수만 필요 | `repeat(n) { ... }` |

**2-2. 범위 포함 여부는 `in`으로 검사합니다.** `if (x in 0..<n && y in 0..<m)`은 2단계 BFS에서 격자 범위를 검사하는 코드입니다.

**2-3. `while`과 `do-while`은 Java와 같습니다.** 종료 조건이 반복 횟수가 아닌 상태로 정해질 때 사용합니다.

## 3. 반복 문자열: repeat, joinToString, buildString

**3-1. 같은 문자를 반복할 때는 `repeat`를 사용합니다.** 별 찍기 문제는 줄마다 공백과 별의 개수를 계산한 뒤 문자열을 만듭니다.

```kotlin
val n = 3
for (i in 1..n) {
    println(" ".repeat(n - i) + "#".repeat(i))
}
//   #
//  ##
// ###
```

**3-2. 여러 값을 구분자로 연결할 때는 `joinToString`을 사용합니다.**

```kotlin
(1..3).joinToString(" ")         // "1 2 3"
(1..3).joinToString("") { "$it" } // "123"
```

예제 함수 `numberStairs(3)`은 `"1\n12\n123"`을 반환합니다.

## 4. 라벨 break: 중첩 반복문 종료

**4-1. `break`는 가장 안쪽 반복문만 종료합니다.** 바깥 반복문까지 종료하려면 라벨을 붙입니다.

```kotlin
outer@ for (i in numbers.indices) {
    for (j in i + 1..<numbers.size) {
        if (numbers[i] + numbers[j] == target) {
            found = i to j
            break@outer
        }
    }
}
```

Java도 라벨 break를 지원하지만 문법이 `outer: for (...)`, `break outer;`로 다릅니다.

## 5. 예제 코드: ControlFlow.kt

**5-1. 예제는 [`lesson04/ControlFlow.kt`](../src/main/kotlin/lesson04/ControlFlow.kt)에 있습니다.** 테스트 [`ControlFlowTest.kt`](../src/test/kotlin/lesson04/ControlFlowTest.kt)는 그림의 범위 4개를 `toList()`로 변환하여 값을 검사합니다.

## 6. Java 비교: switch, for, 삼항 연산자

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 삼항 연산자 | `a > b ? a : b` | `if (a > b) a else b` |
| 다중 분기 | `switch`, `case`, `break` | `when`, `->` |
| 범위 분기 | `case`에 범위 직접 작성 불가, Java 21은 `when` 가드로 대체 | `in 90..100 ->` |
| 인덱스 반복 | `for (int i = 0; i < n; i++)` | `for (i in 0..<n)` |
| 역순 반복 | `for (int i = n; i >= 1; i--)` | `for (i in n downTo 1)` |

## 7. 퀴즈

**Q1.** `for (i in 10 downTo 0 step 3) print(i)`의 출력은 무엇입니까?

<details><summary>정답</summary>

`10741`입니다. 10, 7, 4, 1 순서로 출력합니다.

</details>

**Q2.** `for (i in 5..1) print(i)`의 출력은 무엇입니까?

<details><summary>정답</summary>

출력이 없습니다. `5..1`은 빈 범위입니다. 역순은 `5 downTo 1`로 작성합니다.

</details>

**Q3.** `(1..10).count { it % 3 == 0 }`의 값은 무엇입니까?

<details><summary>정답</summary>

3입니다. 3, 6, 9가 조건을 만족합니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 배열 순회에 `0..n` 사용 | 마지막 반복에서 인덱스 범위 예외 | `0..<n` 또는 `indices` |
| 역순에 `n..1` 사용 | 반복 0회 | `n downTo 1` |
| 값으로 쓰는 `when`에 `else` 누락 | 컴파일 오류 | `else` 추가 |
| 별 찍기에서 줄 끝 공백 출력 | 출력 형식 오류 판정 가능 | 오른쪽 공백 미출력 |

## 9. BOJ 연습 문제: 0x02 문제집 15문제

| 문제 | 제목 | 사용할 문법 |
| --- | --- | --- |
| [10871](https://www.acmicpc.net/problem/10871) | X보다 작은 수 | `filter`, `joinToString(" ")` |
| [9498](https://www.acmicpc.net/problem/9498) | 시험 성적 | `when`과 범위 |
| [2753](https://www.acmicpc.net/problem/2753) | 윤년 | `%`, `&&`, `\|\|` |
| [2480](https://www.acmicpc.net/problem/2480) | 주사위 세개 | `when` 3분기, `maxOf(a, b, c)` |
| [2490](https://www.acmicpc.net/problem/2490) | 윷놀이 | `count { it == 0 }`, `when` |
| [1267](https://www.acmicpc.net/problem/1267) | 핸드폰 요금 | 정수 나눗셈 몫, `if` 식 |
| [2438](https://www.acmicpc.net/problem/2438) | 별 찍기 - 1 | `"*".repeat(i)` |
| [2439](https://www.acmicpc.net/problem/2439) | 별 찍기 - 2 | 왼쪽 공백 + 별 |
| [2440](https://www.acmicpc.net/problem/2440) | 별 찍기 - 3 | `downTo` |
| [2441](https://www.acmicpc.net/problem/2441) | 별 찍기 - 4 | `downTo`, 왼쪽 공백 |
| [2442](https://www.acmicpc.net/problem/2442) | 별 찍기 - 5 | 홀수 개 별, 줄 끝 공백 없음 |
| [2443](https://www.acmicpc.net/problem/2443) | 별 찍기 - 6 | 2442 역순 |
| [2444](https://www.acmicpc.net/problem/2444) | 별 찍기 - 7 | 두 반복문 연결 |
| [2445](https://www.acmicpc.net/problem/2445) | 별 찍기 - 8 | 좌우 대칭 |
| [2446](https://www.acmicpc.net/problem/2446) | 별 찍기 - 9 | 2444 위아래 반전 |

별 찍기는 출력 줄이 많으므로 `StringBuilder`에 모아 1회 출력하는 방식을 함께 연습하십시오. 방식은 레슨 08에서 설명합니다.

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 15문제 제출 | 1주차 | 학습자 |
| [레슨 05. 함수와 람다 식](05-functions-and-lambdas.md) | 2주차 | 학습자 |
