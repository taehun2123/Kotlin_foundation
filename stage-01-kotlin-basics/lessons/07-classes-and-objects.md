# 레슨 07. 클래스와 객체

> **요약** (기준일 2026-11-27)
>
> - 주 생성자에 `val`, `var`를 붙이면 프로퍼티 선언과 초기화가 1줄로 끝남
> - `data class`는 equals, hashCode, toString, copy, componentN을 자동 생성
> - Kotlin 클래스는 기본 final이므로 상속하려면 `open` 필요 (6단계 Spring 설정과 연결)
>
> | 선언 | 용도 | 비교 기준: Java |
> | --- | --- | --- |
> | `data class` | 값 객체, 좌표, DTO | 클래스 30줄 또는 record |
> | `object` | 싱글턴 | static 필드와 private 생성자 |
> | `enum class` | 방향, 상태 | enum |
> | `sealed interface` | 결과 타입 분기 | Java 17 sealed interface |
>
> **다음 작업**: 그림의 `Direction` 회전 순서는 2단계 C++ 시뮬레이션의 방향 배열에서도 같습니다.

![클래스 선언과 컴파일러가 생성하는 기능](../images/07-class-kinds.svg)

## 1. 클래스 선언: 주 생성자와 프로퍼티

**1-1. 주 생성자의 매개변수에 `val`, `var`를 붙이면 프로퍼티가 됩니다.**

```kotlin
class Student(val name: String, var score: Int)

val s = Student("kim", 80)
s.score = 90      // var는 변경 가능
println(s.name)   // getter 자동 생성
```

Java에서 같은 클래스는 필드 2개, 생성자 1개, getter 2개, setter 1개가 필요합니다.

**1-2. setter만 숨기려면 `private set`을 사용합니다.** 예제 `Counter`는 외부에서 `count`를 읽을 수 있고, 값 변경은 `increase()`로만 가능합니다.

```kotlin
class Counter {
    var count = 0
        private set

    fun increase() { count++ }
}
```

**1-3. 생성 시 검증은 `init` 블록이나 `require`로 작성합니다.** `require(조건) { 메시지 }`는 조건이 false이면 IllegalArgumentException을 발생시킵니다.

## 2. data class: 값 비교와 복사

**2-1. `data class`는 주 생성자의 프로퍼티로 5종류의 멤버를 생성합니다.** 그림 왼쪽 패널의 멤버입니다.

| 멤버 | 동작 | 사용처 |
| --- | --- | --- |
| `equals` | 프로퍼티 값 비교 | `Point(1, 2) == Point(1, 2)` |
| `hashCode` | 프로퍼티 값 기반 해시 | `HashSet`, `HashMap` 키 |
| `toString` | `Point(r=1, c=2)` 형식 | 디버깅 출력 |
| `copy` | 일부 값만 바꾼 새 객체 | 불변 객체 수정 |
| `componentN` | 구조 분해 | `val (r, c) = p` |

**2-2. 알고리즘 풀이의 좌표는 `data class Point(val r: Int, val c: Int)`로 표현합니다.** 방문 집합 `HashSet<Point>`에서 같은 좌표를 같은 원소로 처리합니다. 실행 속도가 중요한 문제는 2단계에서 `IntArray` 2개 또는 `r * m + c` 정수 인코딩을 사용합니다.

## 3. object와 companion object: 싱글턴과 팩토리

**3-1. `object`는 인스턴스가 1개인 클래스를 선언합니다.** 별도 생성 코드 없이 `IdGenerator.next()`처럼 이름으로 접근합니다.

**3-2. `companion object`는 클래스에 속한 멤버를 선언합니다.** Java의 static 멤버와 같은 위치에서 사용합니다. 예제 `Temperature`는 생성자를 private으로 막고 `ofCelsius`, `ofFahrenheit` 팩토리 함수로만 객체를 만듭니다.

```kotlin
Temperature.ofFahrenheit(212.0).celsius   // 100.0
Temperature.ofCelsius(-300.0)             // IllegalArgumentException
```

**3-3. 컴파일 시점 상수는 `const val`로 선언합니다.** `const val ABSOLUTE_ZERO = -273.15`는 기본형과 String에만 사용할 수 있습니다.

## 4. enum class: 방향 회전

**4-1. enum 상수에 값과 함수를 추가할 수 있습니다.** 시뮬레이션 문제의 방향 전환은 `ordinal`과 나머지 연산으로 작성합니다.

```kotlin
enum class Direction(val dr: Int, val dc: Int) {
    UP(-1, 0), RIGHT(0, 1), DOWN(1, 0), LEFT(0, -1);

    fun turnRight(): Direction = entries[(ordinal + 1) % entries.size]
    fun turnLeft(): Direction = entries[(ordinal + 3) % entries.size]
}
```

| 호출 | 결과 |
| --- | --- |
| `Direction.UP.turnRight()` | RIGHT |
| `Direction.LEFT.turnRight()` | UP |
| `Direction.UP.turnLeft()` | LEFT |
| `Direction.entries.size` | 4 |

**4-2. 상수 목록은 `entries`로 조회합니다.** Kotlin 1.9부터 `values()` 대신 `entries`를 권장합니다. `values()`는 호출마다 새 배열을 생성합니다.

## 5. sealed interface: 모든 경우 검사

**5-1. sealed 타입은 하위 타입이 같은 모듈 안에 고정됩니다.** `when`에서 모든 하위 타입을 처리하면 `else`가 필요 없고, 하위 타입을 추가하면 처리하지 않은 `when`이 컴파일 오류가 됩니다.

```kotlin
sealed interface ParseResult {
    data class Ok(val value: Int) : ParseResult
    data class Error(val message: String) : ParseResult
}

fun describe(result: ParseResult): String = when (result) {
    is ParseResult.Ok -> "값 ${result.value}"
    is ParseResult.Error -> result.message
}
```

`is` 검사 후 `result.value`에 바로 접근하는 동작은 레슨 03의 스마트 캐스트입니다.

## 6. 상속: open과 override

**6-1. Kotlin 클래스와 함수는 기본 final입니다.** 상속을 허용하려면 클래스와 함수에 `open`을 붙이고, 재정의하는 쪽은 `override`를 붙입니다.

```kotlin
open class Shape(val name: String) {
    open fun area(): Double = 0.0
}

class Rectangle(private val w: Double, private val h: Double) : Shape("사각형") {
    override fun area() = w * h
}
```

**6-2. Spring은 상속으로 프록시 객체를 만듭니다.** final 클래스에는 프록시를 만들 수 없으므로 6단계에서 `kotlin("plugin.spring")`을 적용합니다. 이 플러그인은 Spring 어노테이션이 붙은 클래스를 자동으로 `open` 처리합니다.

## 7. 연산자 오버로딩과 가시성

**7-1. `operator fun plus`를 선언하면 `+` 연산자를 사용할 수 있습니다.** 예제 `Point(1, 2) + Point(-1, 1)`의 결과는 `Point(0, 3)`입니다.

**7-2. 가시성 수정자 4개는 아래와 같습니다.**

| 수정자 | 접근 범위 | 기본값 여부 |
| --- | --- | --- |
| `public` | 모든 곳 | 기본값 |
| `internal` | 같은 모듈 (Gradle 모듈) | |
| `protected` | 같은 클래스와 하위 클래스 | |
| `private` | 같은 클래스, 최상위 선언은 같은 파일 | |

## 8. 예제 코드: Classes.kt

**8-1. 예제는 [`lesson07/Classes.kt`](../src/main/kotlin/lesson07/Classes.kt)에 있습니다.** 테스트 [`ClassesTest.kt`](../src/test/kotlin/lesson07/ClassesTest.kt)는 data class 멤버 5종, 방향 회전, sealed 분기를 검사합니다.

## 9. Java 비교: 클래스 선언 비용

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 기본 상속 가능 여부 | 상속 가능 (final 명시 시 불가) | 상속 불가 (open 명시 시 가능) |
| 기본 가시성 | package-private | public |
| static 멤버 | `static` | `companion object`, 최상위 선언 |
| 싱글턴 | private 생성자 + static 인스턴스 | `object` |
| 값 객체 | 클래스 직접 작성 또는 record | `data class` |

## 10. 퀴즈

**Q1.** `data class P(val x: Int) { var memo = 0 }`에서 `P(1).apply { memo = 5 } == P(1)`의 값은 무엇입니까?

<details><summary>정답</summary>

true입니다. data class의 equals는 주 생성자의 프로퍼티(x)만 비교합니다. 본문에 선언한 `memo`는 비교에서 제외됩니다.

</details>

**Q2.** `Direction.DOWN.turnLeft()`의 결과는 무엇입니까?

<details><summary>정답</summary>

RIGHT입니다. DOWN의 ordinal 2에 3을 더해 4로 나눈 나머지 1이 RIGHT입니다.

</details>

**Q3.** `class A`를 `class B : A()`로 상속하면 어떤 결과가 나옵니까?

<details><summary>정답</summary>

컴파일 오류입니다. A가 final이므로 `open class A`로 선언해야 합니다.

</details>

## 11. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `var` 프로퍼티 data class를 HashSet에 넣은 뒤 값 변경 | 해시 위치 불일치, `contains` 실패 | 키로 쓰는 data class는 `val`만 사용 |
| 상속할 클래스에 `open` 누락 | 컴파일 오류 | `open class` |
| enum 상수 순회에 `values()` 반복 호출 | 호출마다 배열 생성 | `entries` |
| sealed 분기에 `else` 추가 | 새 하위 타입 누락을 컴파일러가 검출 불가 | `else` 없이 모든 타입 나열 |

## 12. 연습 과제: 직접 작성 2개

| 과제 | 조건 | 검증 |
| --- | --- | --- |
| `data class Fraction(val num: Int, val den: Int)` | `plus` 연산자, `companion object`의 `of(num, den)`에서 기약분수로 변환 | `Fraction.of(1, 2) + Fraction.of(1, 3) == Fraction.of(5, 6)` |
| `Direction.opposite()` | 반대 방향 반환 | `UP.opposite() == DOWN` |

## 13. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 2개 작성 | 2주차 | 학습자 |
| [레슨 08. 코딩 테스트 입출력과 시간 복잡도](08-coding-test-io.md) | 2주차 | 학습자 |
