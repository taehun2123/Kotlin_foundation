# 레슨 01. 실행 환경과 첫 프로그램

> **요약** (기준일 2026-11-27)
>
> - Kotlin 코드는 JVM 바이트코드로 컴파일되어 Java와 같은 런타임에서 실행
> - 진입점은 최상위 함수 `fun main()`이고 클래스 선언이 필요 없음
> - raw string(`"""`)은 백슬래시와 줄바꿈을 입력한 그대로 유지
>
> | 항목 | Kotlin | 비교 기준: Java |
> | --- | --- | --- |
> | Hello World 줄 수 | 3줄 | 5줄 |
> | 세미콜론 | 생략 | 필수 |
> | 진입점 | 최상위 `fun main()` | 클래스 안 `public static void main(String[] args)` |
>
> **다음 작업**: 4절의 테스트 명령을 실행하고 5절 퀴즈를 확인하십시오.

![Kotlin과 Java의 실행 경로](../images/01-build-flow.svg)

## 1. Kotlin 개요: JVM 언어

**1-1. Kotlin은 JetBrains가 만든 JVM 언어입니다.** 2011년에 공개했고 2016년 2월에 1.0을 출시했습니다. 2017년 Google I/O에서 Android 공식 언어로 발표되었고, Spring Framework는 5.0(2017년)부터 Kotlin을 공식 지원합니다.

**1-2. Kotlin 컴파일러는 `.kt` 파일을 `.class` 바이트코드로 변환합니다.** Java 컴파일러의 결과물과 형식이 같습니다. 따라서 Kotlin 코드에서 `java.util.PriorityQueue`, `java.io.BufferedReader` 같은 Java 라이브러리를 import만 하고 그대로 사용할 수 있습니다. 2단계 알고리즘 풀이에서도 Java 표준 라이브러리를 사용합니다.

## 2. 실행 환경 준비: JDK, IntelliJ IDEA, Gradle

**2-1. 아래 순서로 환경을 준비하십시오.**

| 순서 | 작업 | 확인 방법 |
| --- | --- | --- |
| 1 | JDK 17 이상 설치 | `java -version` 출력의 버전 17 이상 |
| 2 | IntelliJ IDEA 설치 | 설치 후 실행 |
| 3 | 저장소 폴더를 IntelliJ IDEA로 열기 | Gradle 동기화 완료 표시 |
| 4 | 테스트 실행 | `./gradlew :stage-01-kotlin-basics:test` 결과 `BUILD SUCCESSFUL` |

**2-2. Gradle은 저장소에 포함된 Wrapper(`./gradlew`)로 실행합니다.** 첫 실행 시 Gradle 9.9.2와 Kotlin 컴파일러를 내려받으므로 1~3분이 걸립니다.

## 3. 첫 프로그램 구조: main, println, 문자열

**3-1. Kotlin 프로그램은 `fun main()`에서 시작합니다.**

```kotlin
fun main() {
    println("Hello, World!")
}
```

| 요소 | 의미 |
| --- | --- |
| `fun` | 함수 선언 키워드 |
| `main()` | 프로그램 진입점, 매개변수 생략 가능 |
| `println` | 출력 후 줄바꿈 (`print`는 줄바꿈 없음) |
| 세미콜론 | 줄 끝에서 생략 |

**3-2. 같은 프로그램을 Java로 작성하면 클래스 선언이 필요합니다.**

```java
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

Kotlin 컴파일러는 `Main.kt`의 최상위 함수를 `MainKt` 클래스의 static 메서드로 생성합니다. 파일 이름이 `Hello.kt`이면 클래스 이름은 `HelloKt`입니다.

**3-3. 문자열 안에 값을 넣을 때는 문자열 템플릿을 사용합니다.**

```kotlin
val name = "Kotlin"
println("Hello, $name!")           // Hello, Kotlin!
println("길이: ${name.length}")    // 길이: 6
```

변수 하나는 `$이름`, 식은 `${식}`으로 작성합니다. Java의 `"Hello, " + name + "!"`보다 짧고 따옴표 누락 오류가 줄어듭니다.

**3-4. 여러 줄 문자열과 특수 문자는 raw string으로 작성합니다.** `"""`로 감싼 문자열은 `\n`, `\\` 같은 이스케이프를 처리하지 않습니다. 백슬래시가 많은 그림 출력 문제에서 유용합니다.

```kotlin
val cat = """
    /\_/\
   ( o.o )
    > ^ <
""".trimIndent()
```

| 함수 | 동작 |
| --- | --- |
| `trimIndent()` | 모든 줄의 공통 들여쓰기 제거, 첫 줄과 마지막 빈 줄 제거 |
| `trimMargin()` | 각 줄의 `|` 앞 공백과 `|` 제거 |

## 4. 예제 코드: Hello.kt

**4-1. 예제는 [`lesson01/Hello.kt`](../src/main/kotlin/lesson01/Hello.kt)에 있습니다.** `greeting` 함수는 문자열 템플릿, `asciiCat` 함수는 raw string을 사용합니다. 테스트 [`HelloTest.kt`](../src/test/kotlin/lesson01/HelloTest.kt)는 두 함수의 반환값과 `main()`의 출력을 검사합니다.

```bash
./gradlew :stage-01-kotlin-basics:test --tests "lesson01.*"
```

**4-2. 직접 수정해 보십시오.** `greeting`의 반환 문자열을 바꾸면 테스트가 실패합니다. 실패 메시지의 `expected`와 `actual` 값을 비교한 뒤 원래대로 되돌리십시오.

## 5. 퀴즈

**Q1.** `Solution.kt` 파일의 최상위 함수 `fun main()`은 JVM에서 어느 클래스에 포함됩니까?

<details><summary>정답</summary>

`SolutionKt` 클래스입니다. 파일 이름 뒤에 `Kt`가 붙습니다.

</details>

**Q2.** 아래 코드의 출력은 무엇입니까?

```kotlin
println("""a\nb""")
```

<details><summary>정답</summary>

`a\nb`가 한 줄로 출력됩니다. raw string은 `\n`을 줄바꿈으로 처리하지 않습니다.

</details>

**Q3.** `val price = 1500`일 때 `"가격: $price원"`과 `"가격: ${price * 2}원"`의 결과는 무엇입니까?

<details><summary>정답</summary>

첫 번째는 컴파일 오류, 두 번째는 `가격: 3000원`입니다. Kotlin 식별자에는 한글을 쓸 수 있으므로 템플릿은 `$price원` 전체를 변수 `price원`으로 해석합니다. 해당 변수가 없으므로 `Unresolved reference` 오류가 발생합니다. 템플릿 뒤에 문자가 바로 붙으면 `${price}원`으로 작성하십시오.

</details>

## 6. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `$price원`처럼 템플릿 뒤에 한글을 바로 붙임 | 변수 이름 인식 오류 | `${price}원` |
| raw string 안에서 `$` 출력 시도 | 템플릿으로 해석 | `${'$'}` |
| 일반 문자열에 백슬래시 1개 작성 | 이스케이프 문자로 해석 | `\\` 또는 raw string |
| `print`와 `println` 혼동 | 줄바꿈 누락 | 출력 형식 확인 후 선택 |

## 7. BOJ 연습 문제: 0x02 문제집 3문제

| 문제 | 제목 | 사용할 문법 |
| --- | --- | --- |
| [2557](https://www.acmicpc.net/problem/2557) | Hello World | `println` |
| [10171](https://www.acmicpc.net/problem/10171) | 고양이 | raw string, `trimIndent()` |
| [1000](https://www.acmicpc.net/problem/1000) | A+B | `readln()`, 구조 분해 |

1000번 입력 처리는 아래 형식을 사용합니다. 각 문법은 레슨 02, 06에서 설명합니다.

```kotlin
val (a, b) = readln().split(" ").map { it.toInt() }
```

## 8. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 3문제 제출 | 1주차 | 학습자 |
| [레슨 02. 변수와 기본 타입](02-variables-and-types.md) | 1주차 | 학습자 |
