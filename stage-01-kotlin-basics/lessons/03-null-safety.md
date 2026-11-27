# 레슨 03. null 안정성

> **요약** (기준일 2026-11-27)
>
> - `String`과 `String?`은 다른 타입이고 null 가능 타입은 검사 없이 멤버 호출 불가
> - `?.`(안전 호출)과 `?:`(엘비스)를 조합하여 null을 기본값으로 대체
> - 입력 끝(EOF) 처리는 `readlnOrNull()`이 null을 반환하는 시점으로 판단
>
> | 항목 | Kotlin | 비교 기준: Java |
> | --- | --- | --- |
> | null 대입 가능 여부 | 타입에 `?`가 있을 때만 | 모든 참조 타입 |
> | null 접근 검출 시점 | 컴파일 시점 | 실행 시점 (NullPointerException) |
> | 기본값 대체 | `name ?: "익명"` | `name != null ? name : "익명"` |
>
> **다음 작업**: 2절 그림의 두 경로를 따라 `nameLength(null)`과 `nameLength("Kotlin")`의 결과를 계산하십시오.

## 1. 문제 정의: 실행 중 NullPointerException

**1-1. Java는 모든 참조 변수에 null을 허용합니다.** `String name = null; name.length();`는 컴파일되고 실행 중에 NullPointerException이 발생합니다. 오류 위치가 실행 시점에 드러나므로 테스트하지 않은 경로에서 장애가 발생합니다.

**1-2. Kotlin은 null 가능 여부를 타입에 포함합니다.**

```kotlin
val a: String = "kotlin"
val b: String? = null

a.length      // 허용
b.length      // 컴파일 오류: null 가능 타입은 검사 후 사용
```

## 2. null 처리 연산자 3종: 안전 호출, 엘비스, non-null assertion

![name?.length ?: 0 계산 순서](../images/03-null-safety.svg)

**2-1. 세 연산자는 아래와 같이 동작합니다.**

| 연산자 | 이름 | null일 때 | null이 아닐 때 |
| --- | --- | --- | --- |
| `a?.b` | 안전 호출 | 호출 생략, 결과 null | `a.b` 결과 |
| `a ?: b` | 엘비스 | `b` 반환 | `a` 반환 |
| `a!!` | non-null assertion | NullPointerException | `a` 반환 |

**2-2. 안전 호출과 엘비스를 연결하면 기본값 처리가 1줄로 끝납니다.**

```kotlin
fun nameLength(name: String?): Int = name?.length ?: 0

nameLength(null)       // 0
nameLength("Kotlin")   // 6
```

**2-3. `!!`는 null이 아님을 개발자가 보장할 때만 사용합니다.** null이 들어오면 Java와 같은 예외가 발생하므로 null 안정성을 포기하는 연산자입니다. 코딩 테스트에서 입력 형식이 보장된 경우를 제외하고 사용하지 마십시오.

## 3. 스마트 캐스트: 검사 후 자동 변환

**3-1. `if (x == null) return` 이후 코드에서 `x`는 null이 아닌 타입으로 취급됩니다.**

```kotlin
fun shout(text: String?): String {
    if (text == null) return "(없음)"
    return text.uppercase()   // text는 String으로 취급
}
```

**3-2. `let`은 null이 아닐 때만 블록을 실행합니다.**

```kotlin
val input: String? = readlnOrNull()
input?.let { println("입력 길이: ${it.length}") }
```

## 4. 입력과 컬렉션의 null: OrNull 함수

**4-1. 값이 없을 수 있는 함수는 `OrNull` 이름으로 null을 반환합니다.** 예외 대신 null을 반환하므로 엘비스와 함께 사용합니다.

| 함수 | null 반환 조건 | 예외 버전 |
| --- | --- | --- |
| `readlnOrNull()` | 입력 끝(EOF) | `readln()` |
| `"12a".toIntOrNull()` | 숫자 형식 아님 | `toInt()` |
| `list.firstOrNull()` | 빈 리스트 | `first()` |
| `list.maxOrNull()` | 빈 리스트 | `max()` |
| `list.getOrNull(i)` | 인덱스 범위 밖 | `list[i]` |
| `map[key]` | 키 없음 | `map.getValue(key)` |

**4-2. 줄 수가 주어지지 않는 입력은 null이 나올 때까지 읽습니다.** `generateSequence`는 함수가 null을 반환하면 종료합니다.

```kotlin
fun readAllLines(): List<String> = generateSequence(::readlnOrNull).toList()
```

**4-3. null을 제거하는 컬렉션 함수를 사용합니다.** `listOf("1", "x", "3").mapNotNull { it.toIntOrNull() }`의 결과는 `[1, 3]`입니다.

## 5. 예제 코드: NullSafety.kt

**5-1. 예제는 [`lesson03/NullSafety.kt`](../src/main/kotlin/lesson03/NullSafety.kt)에 있습니다.** 테스트 [`NullSafetyTest.kt`](../src/test/kotlin/lesson03/NullSafetyTest.kt)는 `!!`의 예외 발생과 EOF 읽기를 검사합니다. EOF 테스트는 `judge.runWithStdio`로 표준 입력을 교체합니다.

## 6. Java 비교: Optional, 어노테이션, 플랫폼 타입

| 항목 | Java | Kotlin |
| --- | --- | --- |
| null 가능 표시 | `@Nullable` 어노테이션, `Optional<T>` | `T?` 타입 |
| 기본값 | `Optional.ofNullable(x).orElse(d)` | `x ?: d` |
| 체이닝 | `Optional.map(...)` | `?.` |
| Java 메서드 반환값 | 해당 없음 | 플랫폼 타입 `String!`, 5단계에서 설명 |

## 7. 퀴즈

**Q1.** `val s: String? = "abc"; println(s.length)`는 컴파일됩니까?

<details><summary>정답</summary>

컴파일되지 않습니다. `s`의 선언 타입이 `String?`이므로 `s?.length` 또는 null 검사가 필요합니다. `val s = "abc"`로 선언하면 타입이 `String`이 되어 컴파일됩니다.

</details>

**Q2.** `val n = " 7 ".toIntOrNull() ?: -1`의 값은 무엇입니까?

<details><summary>정답</summary>

-1입니다. `toIntOrNull()`은 앞뒤 공백을 허용하지 않습니다. `" 7 ".trim().toIntOrNull()`은 7입니다.

</details>

**Q3.** `map[key]!! + 1`이 실패하는 조건은 무엇입니까?

<details><summary>정답</summary>

`map`에 `key`가 없을 때입니다. 개수 세기에서는 `map.getOrDefault(key, 0) + 1`을 사용하십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| null 가능 값마다 `!!` 사용 | NullPointerException 재발 | `?.`, `?:`, 조기 return |
| `readLine()!!` 사용 | Kotlin 2.4에서 deprecated 경고 | `readln()` |
| EOF 입력에 `readln()` 사용 | 입력 끝에서 예외 | `readlnOrNull()` |
| `toIntOrNull()` 전에 공백 미제거 | null 반환 | `trim()` 후 변환 |

## 9. BOJ 연습 문제: 선택 1문제

0x02 문제집에는 이 레슨에 해당하는 문제가 없습니다. EOF 처리 연습이 필요하면 아래 문제를 선택하여 제출하십시오. 20주 계획의 문제 수에는 포함하지 않습니다.

| 문제 | 제목 | 확인할 내용 |
| --- | --- | --- |
| [10951](https://www.acmicpc.net/problem/10951) | A+B - 4 | 줄 수가 없는 입력, `readlnOrNull()` |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| [레슨 04. 조건문, 반복문, 범위](04-control-flow.md) | 1주차 | 학습자 |
