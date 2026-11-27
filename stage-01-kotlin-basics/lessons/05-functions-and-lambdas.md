# 레슨 05. 함수와 람다 식

> **요약** (기준일 2026-11-27)
>
> - 기본값과 명명 인자로 Java의 메서드 오버로딩 여러 개를 함수 1개로 대체
> - 람다 식은 마지막 식이 반환값이고, 매개변수가 1개이면 `it`으로 생략
> - 매개변수는 재할당 불가(`val`)이고 배열 인자는 같은 객체를 참조
>
> | 항목 | Kotlin | 비교 기준: Java |
> | --- | --- | --- |
> | 기본값 매개변수 | `fun power(base: Long, exp: Int = 2)` | 오버로딩 메서드 2개 |
> | 함수 타입 | `(Int) -> Int` | `Function<Integer, Integer>` |
> | 함수 밖 선언 | 최상위 함수 허용 | static 메서드를 담을 클래스 필요 |
>
> **다음 작업**: 6절 스코프 함수 표를 보고 `buildReport` 예제가 `apply`를 쓰는 이유를 확인하십시오.

![함수와 람다의 구성 요소](../images/05-function-anatomy.svg)

## 1. 함수 선언: 블록 본문과 단일 식 본문

**1-1. 함수는 `fun 이름(매개변수: 타입): 반환 타입`으로 선언합니다.** 본문이 식 1개이면 `=` 뒤에 작성하고 반환 타입을 생략할 수 있습니다.

```kotlin
fun add(a: Int, b: Int): Int {
    return a + b
}

fun add2(a: Int, b: Int) = a + b
```

**1-2. 반환값이 없는 함수의 반환 타입은 `Unit`이고 생략합니다.** Java의 `void`에 해당합니다.

## 2. 기본값과 명명 인자: 오버로딩 대체

**2-1. 매개변수에 기본값을 지정하면 호출 시 생략할 수 있습니다.**

```kotlin
fun power(base: Long, exp: Int = 2): Long { ... }

power(3)                  // 9, exp = 2
power(2, 10)              // 1024
power(exp = 10, base = 2) // 1024, 이름으로 지정하면 순서 무관
```

Java에서 같은 기능을 만들려면 `power(long base)`와 `power(long base, int exp)` 2개를 선언해야 합니다.

## 3. 매개변수 전달: 값 복사와 참조 공유

**3-1. 매개변수는 `val`이므로 함수 안에서 재할당할 수 없습니다.** `fun f(x: Int) { x = 3 }`은 컴파일 오류입니다.

**3-2. 배열과 리스트는 같은 객체를 참조하므로 내용 변경이 호출한 쪽에 반영됩니다.** 강좌 0x02의 "함수 인자" 내용과 같은 동작입니다. JVM은 객체의 참조값을 복사하여 전달합니다.

```kotlin
fun setFirst(arr: IntArray, value: Int) {
    arr[0] = value
}

val arr = intArrayOf(1, 2, 3)
setFirst(arr, 9)
println(arr[0])   // 9
```

## 4. 확장 함수와 지역 함수

**4-1. 확장 함수는 기존 타입에 멤버처럼 호출하는 함수를 추가합니다.** 타입의 소스 코드를 수정하지 않습니다.

```kotlin
fun Int.isEven(): Boolean = this % 2 == 0

4.isEven()   // true
```

**4-2. 지역 함수는 함수 안에 선언한 함수입니다.** 바깥 함수의 변수를 그대로 사용하므로 DFS처럼 방문 배열을 공유하는 재귀에 적합합니다. 예제 `countReachable`은 지역 함수 `visit`으로 그래프를 탐색합니다.

**4-3. `tailrec`은 꼬리 재귀 함수를 반복문으로 컴파일합니다.** 재귀 호출이 함수의 마지막 연산일 때만 적용됩니다. 예제 `gcd`가 해당합니다.

## 5. 람다 식과 고차 함수

**5-1. 람다 식은 이름 없는 함수 값입니다.** 함수를 인자로 받거나 반환하는 함수를 고차 함수라고 합니다.

```kotlin
fun applyTwice(x: Int, f: (Int) -> Int): Int = f(f(x))

applyTwice(3) { it * 2 }   // 12
applyTwice(3, Int::inc)    // 5, 함수 참조
```

| 문법 | 의미 |
| --- | --- |
| `{ x: Int -> x * 2 }` | 매개변수 x를 받아 x * 2 반환 |
| `{ it * 2 }` | 매개변수 1개를 `it`으로 생략 |
| `f(3) { ... }` | 마지막 인자가 람다이면 괄호 밖에 작성 |
| `::isPrime`, `Int::inc` | 이미 선언한 함수를 값으로 전달 |

## 6. 스코프 함수: let, run, with, apply, also

**6-1. 스코프 함수 5개는 객체 참조 방식과 반환값으로 구분합니다.**

| 함수 | 객체 참조 | 반환값 | 주 용도 |
| --- | --- | --- | --- |
| `let` | `it` | 람다 결과 | null 아닐 때만 실행 (`x?.let { }`) |
| `run` | `this` | 람다 결과 | 객체로 값 계산 |
| `with(x)` | `this` | 람다 결과 | 같은 객체 멤버 여러 번 호출 |
| `apply` | `this` | 객체 자신 | 생성 직후 프로퍼티 설정 |
| `also` | `it` | 객체 자신 | 로그, 검증 같은 부가 작업 |

**6-2. 예제 `buildReport`는 `apply`로 객체를 설정하고 `also`로 결과를 검증합니다.** `apply` 블록 안에서는 `this.title` 대신 `title`로 프로퍼티에 접근합니다.

## 7. 예제 코드: Functions.kt

**7-1. 예제는 [`lesson05/Functions.kt`](../src/main/kotlin/lesson05/Functions.kt)에 있습니다.** 테스트 [`FunctionsTest.kt`](../src/test/kotlin/lesson05/FunctionsTest.kt)는 함수 7개의 결과를 검사합니다.

## 8. Java 비교: 오버로딩, 함수형 인터페이스, static

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 기본값 | 오버로딩 메서드 | 기본값 매개변수 |
| 람다 타입 | `Function`, `Predicate` 등 인터페이스 | `(Int) -> Boolean` 함수 타입 |
| 유틸리티 함수 | `static` 메서드와 유틸 클래스 | 최상위 함수, 확장 함수 |
| 꼬리 재귀 최적화 | 미지원 | `tailrec` |

## 9. 퀴즈

**Q1.** `listOf(1, 2, 3).map { it * it }.sum()`의 값은 무엇입니까?

<details><summary>정답</summary>

14입니다. 1 + 4 + 9입니다.

</details>

**Q2.** 아래 함수의 반환값은 무엇입니까?

```kotlin
fun findFirstEven(list: List<Int>): Int {
    list.forEach { if (it % 2 == 0) return it }
    return -1
}
findFirstEven(listOf(1, 4, 6))
```

<details><summary>정답</summary>

4입니다. `forEach`는 inline 함수이므로 람다 안의 `return`은 `findFirstEven` 함수 전체를 종료합니다. 람다만 종료하려면 `return@forEach`를 사용합니다.

</details>

**Q3.** `fun f(x: Int = 1, y: Int = 2) = x * 10 + y`에서 `f(y = 5)`의 값은 무엇입니까?

<details><summary>정답</summary>

15입니다. x는 기본값 1을 사용합니다.

</details>

## 10. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `forEach` 안에서 `return`으로 다음 원소 진행 시도 | 바깥 함수 종료 | `return@forEach` 또는 `for` 문 |
| 스코프 함수 3단계 이상 중첩 | `it`, `this` 대상 혼동 | 지역 변수로 분리 |
| 매개변수 재할당 시도 | 컴파일 오류 | 지역 `var` 선언 |
| 깊은 재귀에 일반 재귀 사용 | StackOverflowError | `tailrec` 또는 반복문, 레슨 08 5절 |

## 11. 연습 과제: 직접 작성 3개

0x02 문제집에는 이 레슨에 해당하는 문제가 없습니다. 아래 함수를 `Functions.kt`에 추가하고 테스트를 작성하십시오.

| 함수 | 입력 | 기대 결과 |
| --- | --- | --- |
| `fun isPrime(n: Int): Boolean` | 1, 2, 9, 97 | false, true, false, true |
| `fun Int.reverseDigits(): Int` | 1230 | 321 |
| `fun <T> List<T>.secondOrNull(): T?` | `listOf(5)`, `listOf(5, 7)` | null, 7 |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 3개 작성 | 2주차 | 학습자 |
| [레슨 06. 컬렉션](06-collections.md) | 2주차 | 학습자 |
