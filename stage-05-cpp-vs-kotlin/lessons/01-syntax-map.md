# 레슨 01. C++과 Kotlin 문법 대응표

> **요약** (기준일 2026-11-29)
>
> - 2~4단계에서 사용한 C++17 문법(변수, 함수, 클래스, 제어문, 람다, 예외, 템플릿, 문자열)은 모두 Kotlin 대응 문법이 있음
> - 같은 모양의 코드가 다른 결과를 내는 항목은 부분 문자열, 문자열 정수 변환, 람다 캡처, `char` 산술, 정수 범위 초과의 5종
> - 정수 나눗셈과 나머지는 두 언어 모두 0 방향 버림(-7 / 2 = -3, -7 % 2 = -1)이고, Kotlin `mod`는 0 이상 나머지(1) 반환
>
> | 항목 | C++17 | Kotlin | 비교 기준 |
> | --- | --- | --- | --- |
> | `"kotlin"`, 1, 3 부분 문자열 | `substr(1, 3)` → `"otl"` | `substring(1, 3)` → `"ot"` | 두 번째 인자: 길이, 끝 위치 |
> | `"12a"` 정수 변환 | `stoi` → 12 | `toInt()` → NumberFormatException | 앞쪽 숫자만 해석 여부 |
> | `'a' + 1` | `int` 98 | `Char` `'b'` | 결과 타입 |
> | `2147483647 + 1` | 정의되지 않은 동작 | -2147483648 | 부호 있는 정수 범위 초과 |
> | 테스트 | `syntax_test.cpp` (검사 함수 7개) | `SyntaxTest` 7개 | 같은 항목 검사 |
>
> **다음 작업**: 그림의 C++ 코드 9줄을 가리고 Kotlin 코드를 먼저 작성한 뒤 그림 오른쪽과 비교하십시오.

![C++과 Kotlin 문법 대응, 결과가 다른 항목 표시](../images/01-syntax-map.svg)

## 1. 변수와 기본 타입: val과 const, 0 방향 버림 나눗셈

**1-1. Kotlin `val`은 C++ `const` 지역 변수, `var`는 일반 지역 변수에 대응합니다.** 타입 추론은 C++ `auto`와 Kotlin 타입 생략이 대응합니다. Kotlin은 초기화하지 않은 지역 변수를 읽으면 컴파일 오류이고, C++은 컴파일되지만 초기화하지 않은 값을 읽는 동작이 정의되지 않은 동작입니다.

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 변경 불가 변수 | `const int n = 5;` | `val n = 5` |
| 변경 가능 변수 | `int n = 5;` | `var n = 5` |
| 타입 추론 | `auto x = 1LL;` | `val x = 1L` |
| 32비트 정수 | `int` | `Int` |
| 64비트 정수 | `long long` | `Long` |
| 실수 | `double` | `Double` |
| 문자 | `char` 1바이트 | `Char` 2바이트 (UTF-16 코드 단위) |
| 문자열 | `std::string` 변경 가능 | `String` 변경 불가, 변경은 `StringBuilder` |
| 초기화 없는 지역 변수 읽기 | 컴파일 성공, 정의되지 않은 동작 | `Variable 'x' must be initialized.` 컴파일 오류 |

**1-2. 정수 연산 결과는 나눗셈과 나머지가 같고 범위 초과와 `char` 산술이 다릅니다.** [`syntax_test.cpp`](../src/test/cpp/lesson01/syntax_test.cpp)의 `types()`와 [`SyntaxTest.kt`](../src/test/kotlin/lesson01/SyntaxTest.kt)의 마지막 테스트로 확인합니다.

| 식 | C++17 | Kotlin |
| --- | --- | --- |
| `-7 / 2` | -3 | -3 |
| `-7 % 2` | -1 | -1 |
| 0 이상 나머지 | `((x % m) + m) % m` | `(-7).mod(2)` → 1 |
| `'a' + 1` | `int` 98 | `Char` `'b'`, 코드 값은 `('a' + 1).code` 98 |
| `int`, `Int` 최댓값 + 1 | 정의되지 않은 동작 | `Int.MIN_VALUE` (-2147483648) |
| `unsigned` 최댓값 + 1 | 0 (순환 보장) | `UInt` 사용 시 0 |
| 20억 + 20억 | `int` 정의되지 않은 동작, `long long` 4000000000 | `Int` -294967296, `Long` 4000000000 |

## 2. 함수와 제어문: Kotlin if와 when은 값 반환

**2-1. Kotlin 함수는 반환 타입을 매개변수 뒤에 선언하고, 본문이 식 1개이면 `=`로 작성합니다.** 기본값 매개변수는 두 언어 모두 지원합니다. 이름 지정 인자 `repeatText(times = 3, text = "ab")`는 Kotlin에만 있습니다.

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 함수 선언 | `int add(int a, int b) { return a + b; }` | `fun add(a: Int, b: Int): Int = a + b` |
| 기본값 | `int times = 2` | `times: Int = 2` |
| 반환값 없음 | `void` | `Unit` (생략 가능) |
| 조건 값 | `score >= 90 ? "A" : "B"` | `if (score >= 90) "A" else "B"` |
| 다중 분기 | `switch`, case마다 `break` 또는 `return` | `when`, 분기 실행 후 종료 |
| 0부터 n - 1 | `for (int i = 0; i < n; i++)` | `for (i in 0 until n)` |
| 역순 | `for (int i = n - 1; i >= 0; i--)` | `for (i in n - 1 downTo 0)` |
| 원소 순회 | `for (auto& x : v)` | `for (x in list)` |

**2-2. C++ `switch`는 `break`가 없으면 다음 case를 이어서 실행합니다.** [`syntax.hpp`](../src/main/cpp/lesson01/syntax.hpp)의 `daysIn`은 case마다 `return`으로 종료합니다. Kotlin `when`은 `4, 6, 9, 11 ->`처럼 여러 값을 한 분기에 나열합니다. `break`를 빠뜨린 `switch`의 결과는 9절 흔한 실수 표와 `quiz_test.cpp`에서 확인합니다.

## 3. 클래스: struct와 data class

**3-1. 값 객체는 C++ `struct`와 Kotlin `data class`가 대응합니다.** C++17은 `==` 연산자를 직접 정의해야 합니다. Kotlin `data class`는 `equals`, `hashCode`, `toString`, `copy`를 자동 생성합니다.

| 기능 | C++17 `struct Point` | Kotlin `data class Point` |
| --- | --- | --- |
| 멤버 기본 공개 범위 | public (`class`는 private) | public |
| 생성자 | `Point(int x, int y) : x(x), y(y) {}` | 주 생성자 `(val x: Int, val y: Int)` |
| 같음 비교 | `operator==` 직접 정의 | 자동 생성, `Point(3, 4) == Point(3, 4)`는 true |
| 문자열 표현 | `operator<<` 직접 정의 | `"Point(x=3, y=4)"` 자동 생성 |
| 일부 값 변경 복사 | 복사 후 멤버 대입 | `p.copy(y = 0)` |
| 상속 허용 | 기본 허용 | 기본 금지 (`open` 필요, 레슨 06) |

## 4. 람다와 템플릿: 캡처 방식, 실행 시점 타입 정보

**4-1. C++ 람다는 캡처 목록으로 복사와 참조를 지정하고 Kotlin 람다는 바깥 변수를 참조합니다.** `[base]`는 람다 생성 시점의 값을 복사합니다. Kotlin 람다는 `var base`를 캡처한 뒤 값이 바뀌면 바뀐 값을 읽습니다.

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 람다 식 | `[limit](int x) { return x > limit; }` | `{ x: Int -> x > limit }` |
| 매개변수 1개 | 이름 필수 | `it` |
| 값 캡처 | `[base]`, 생성 시점 값 | 없음 |
| 참조 캡처 | `[&base]`, 원본 변수 | 기본 동작 |
| 함수 인자 전달 | `count_if(v.begin(), v.end(), f)` | `list.count { it > limit }` |

**4-2. C++ 템플릿은 호출한 타입마다 컴파일 시점에 함수를 생성하고, Kotlin 제네릭은 실행 시점에 타입 인자를 제거합니다.** `largest<int>`와 `largest<std::string>`은 별도 함수입니다. Kotlin `ArrayList<Int>`와 `ArrayList<String>`의 실행 시점 클래스는 같은 `java.util.ArrayList`입니다.

| 항목 | C++17 템플릿 | Kotlin 제네릭 |
| --- | --- | --- |
| 선언 | `template <class T> T largest(const std::vector<T>&)` | `fun <T : Comparable<T>> largest(values: List<T>): T` |
| 타입 조건 | 선언 없음, 본문의 `<` 사용 가능 여부로 판단 | 상한 `T : Comparable<T>` 선언 |
| 조건 위반 시점 | 호출한 타입으로 함수를 생성하는 시점의 컴파일 오류 | 호출부 컴파일 오류 |
| 실행 시점 타입 정보 | 타입별 함수 존재 | 제거, `ArrayList<Int>`와 `ArrayList<String>`의 클래스 같음 |
| 기본 타입 원소 | `vector<int>` 값 저장 | `List<Int>` 원소는 `Integer` 객체 (레슨 03) |

**4-3. 타입 조건 위반의 오류 위치가 다릅니다.** `<` 연산자가 없는 타입 `NoLess`로 `largest`를 호출하면 clang 21.0.0은 템플릿 본문 [`syntax.hpp`](../src/main/cpp/lesson01/syntax.hpp)의 비교 줄을 오류 위치로 표시합니다. Kotlin은 `Comparable`을 구현하지 않은 `NoCompare`로 호출한 줄을 오류 위치로 표시합니다. 두 메시지는 임시 파일을 컴파일하여 확인했습니다.

```text
syntax.hpp:56:18: error: invalid operands to binary expression ('NoLess' and 'const NoLess')
```

```text
Argument type mismatch: actual type is 'List<NoCompare>', but 'List<uninferred T (of fun <T : Comparable<T>> largest)>' was expected.
```

## 5. 예외와 문자열: stoi와 toInt, substr과 substring

**5-1. 문자열 정수 변환 함수는 잘못된 입력의 처리 방식이 다릅니다.** C++ `stoi`는 앞쪽 숫자를 해석한 뒤 나머지 문자를 무시하고, 숫자로 시작하지 않으면 `std::invalid_argument`를 던집니다. Kotlin `toInt()`는 문자열 전체가 숫자가 아니면 NumberFormatException을 던집니다.

| 입력 | C++ `std::stoi` | Kotlin `toInt()` | Kotlin `toIntOrNull()` |
| --- | --- | --- | --- |
| `"42"` | 42 | 42 | 42 |
| `"12a"` | 12 | NumberFormatException | null |
| `"abc"` | `std::invalid_argument` | NumberFormatException | null |

**5-2. 예외 문법은 같은 구조이고 예외 클래스 이름이 다릅니다.** 두 언어 모두 호출부의 예외 처리 강제(checked exception)가 없습니다.

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 던지기 | `throw std::out_of_range("msg");` | `throw IllegalArgumentException("msg")` |
| 받기 | `catch (const std::out_of_range& e)` | `catch (e: IllegalArgumentException)` |
| 메시지 | `e.what()` | `e.message` |
| 인자 오류 | `std::invalid_argument` | `IllegalArgumentException`, `require(...)` |
| 범위 밖 인덱스 | `v.at(i)`의 `std::out_of_range` | `IndexOutOfBoundsException` |

**5-3. 부분 문자열 함수의 두 번째 인자가 다릅니다.** C++ `substr(pos, len)`은 길이, Kotlin `substring(start, end)`는 끝 위치(미포함)입니다.

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 부분 문자열 | `s.substr(1, 3)` → `"otl"` | `s.substring(1, 3)` → `"ot"` |
| 검색 실패 | `std::string::npos` | -1 |
| 정수를 문자열로 | `std::to_string(12)` | `12.toString()`, `"$x"` |
| 길이 | `s.size()` | `s.length` |
| 문자 비교 | `s[i] == 'a'` | `s[i] == 'a'` |
| 수정 | `s[0] = 'K';` | 불가, `StringBuilder(s)` 사용 |

## 6. C++과 Kotlin 코드 비교: 괄호 안 문자열 추출

**6-1. 아래 두 코드는 `"f(ab)c"`에서 `"ab"`를 반환합니다.** C++ 코드는 [`syntax.hpp`](../src/main/cpp/lesson01/syntax.hpp), Kotlin 코드는 [`Syntax.kt`](../src/main/kotlin/lesson01/Syntax.kt)의 `between`입니다.

```cpp
inline std::string between(const std::string& s, char open, char close) {
    auto l = s.find(open);
    if (l == std::string::npos) return "";
    auto r = s.find(close, l + 1);
    if (r == std::string::npos) return "";
    return s.substr(l + 1, r - l - 1);
}
```

```kotlin
fun between(s: String, open: Char, close: Char): String {
    val l = s.indexOf(open)
    if (l < 0) return ""
    val r = s.indexOf(close, l + 1)
    if (r < 0) return ""
    return s.substring(l + 1, r)
}
```

| 줄 | C++17 | Kotlin | 차이 |
| --- | --- | --- | --- |
| 1 | `inline std::string between(...)` | `fun between(...): String` | 반환 타입 위치 |
| 2 | `auto l = s.find(open);` | `val l = s.indexOf(open)` | 함수 이름 |
| 3 | `l == std::string::npos` | `l < 0` | 검색 실패 값 |
| 6 | `s.substr(l + 1, r - l - 1)` | `s.substring(l + 1, r)` | 길이 계산, 끝 위치 |

## 7. 예제 코드와 테스트

**7-1. 같은 함수 9개를 두 언어로 작성했습니다.** 함수 이름은 `add`, `repeatText`, `grade`, `daysIn`, `Point`, `largest`, `countAbove`, `parsePositive`, `between`입니다.

| 파일 | 내용 |
| --- | --- |
| [`lesson01/syntax.hpp`](../src/main/cpp/lesson01/syntax.hpp) | C++ 함수, `struct`, 템플릿, 람다, 예외, 문자열 |
| [`lesson01/Syntax.kt`](../src/main/kotlin/lesson01/Syntax.kt) | Kotlin 함수, `data class`, 제네릭, 람다, 예외, 문자열 |
| [`lesson01/syntax_test.cpp`](../src/test/cpp/lesson01/syntax_test.cpp) | C++ 검사 함수 7개 |
| [`lesson01/SyntaxTest.kt`](../src/test/kotlin/lesson01/SyntaxTest.kt) | Kotlin 테스트 7개 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "lesson01.SyntaxTest"
```

## 8. 퀴즈

**Q1.** `std::string s = "kotlin";`의 `s.substr(1, 3)`과 Kotlin `"kotlin".substring(1, 3)`의 결과는 무엇입니까?

<details><summary>정답</summary>

C++은 `"otl"`, Kotlin은 `"ot"`입니다. C++의 두 번째 인자는 길이 3이고, Kotlin의 두 번째 인자는 끝 위치 3(미포함)입니다.

</details>

**Q2.** C++ `std::stoi("12a")`와 Kotlin `"12a".toInt()`의 결과는 무엇입니까?

<details><summary>정답</summary>

C++은 12를 반환하고, Kotlin은 NumberFormatException을 던집니다. 예외 없이 처리하려면 Kotlin `"12a".toIntOrNull()`을 사용하십시오. 결과는 null입니다.

</details>

**Q3.** 아래 두 코드의 출력은 무엇입니까?

```cpp
int base = 1;
auto f = [base] { return base; };
base = 100;
std::cout << f();
```

```kotlin
var base = 1
val f = { base }
base = 100
print(f())
```

<details><summary>정답</summary>

C++은 1, Kotlin은 100입니다. C++ `[base]`는 람다 생성 시점의 값을 복사합니다. Kotlin 람다는 변수 `base`를 참조합니다. C++에서 100을 출력하려면 `[&base]`로 참조 캡처하십시오.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| Kotlin `substring`에 C++ `substr`의 길이 인자 전달 | `"kotlin".substring(1, 3)` → `"ot"`, 1글자 부족 | 끝 위치 `start + len` 전달 |
| `switch`의 `break` 누락 | 다음 case 실행, `quiz_test.cpp`의 `daysWithoutBreak(4)` → 31 | case마다 `break` 또는 `return` |
| `if (s.find('k'))`로 포함 여부 검사 | 위치 0에서 찾으면 false | `s.find('k') != std::string::npos` |
| Kotlin에서 `if (s.indexOf('k'))` 작성 | 컴파일 오류 `Condition type mismatch: inferred type is 'Int' but 'Boolean' was expected.` | `s.indexOf('k') >= 0`, `'k' in s` |
| `std::cout << 'a' + 1` | `98` 출력 | `static_cast<char>('a' + 1)` |
| `Int` 합계 변수로 20억 + 20억 계산 | Kotlin -294967296, 예외 없음 | `Long` 변수, `toLong()` |

## 10. 연습 과제

| 과제 | 조건 | 입력 | 기대 결과 |
| --- | --- | --- | --- |
| `between`을 마지막 닫는 괄호 기준으로 변경 | C++ `rfind`, Kotlin `lastIndexOf` 사용 | `"f(a)b)c"`, `'('`, `')'` | `"a)b"` |
| `parsePositive`의 C++ 버전을 Kotlin `toInt()`와 같은 규칙으로 변경 | `stoi`의 두 번째 인자 `pos`로 남은 문자 검사 | `"12a"` | `std::invalid_argument` |
| `grade`에 `when` 범위 조건 사용 | Kotlin `in 90..100 ->` 분기 | 100, 89, -1 | `"A"`, `"B"`, `"C"` |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 3개 작성, `syntax_test.cpp`, `SyntaxTest.kt`에 테스트 추가 | 2027-03-15 | 학습자 |
| [레슨 02. 메모리 모델과 객체 수명](02-memory-model.md) | 2027-03-16 | 학습자 |
