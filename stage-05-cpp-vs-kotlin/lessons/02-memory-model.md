# 레슨 02. 메모리 모델과 객체 수명

> **요약** (기준일 2026-11-29)
>
> - C++ 지역 객체는 스택 프레임에 값으로 저장되고, 스코프 종료 시 생성 역순으로 소멸자가 실행됨
> - Kotlin(JVM) 객체는 힙에 생성되고 변수에는 참조가 저장되며, 메모리 해제 시점은 GC가 결정
> - 같은 모양의 코드 `b = a; b[0] = 9` 실행 후 `a[0]`은 C++ `vector` 1, Kotlin `IntArray` 9
>
> | 항목 | C++17 | Kotlin (JVM) | 비교 기준 |
> | --- | --- | --- | --- |
> | 지역 객체 저장 위치 | 스택 프레임 (값) | 스택에는 참조, 객체는 힙 | `Point p`, `val p = Point(...)` |
> | 대입 `b = a` | 원소 전체 복사 | 참조 복사, 같은 객체 | 실행 후 `a[0]` 1, 9 |
> | 값 전달 복사 횟수 | `sizeByValue(t)` 1회, `sizeByRef(t)` 0회 | 항상 0회 (참조 전달) | `Tracker` 복사 생성자 호출 수 |
> | 해제 시점 | 스코프 종료, 소멸자 | GC 실행 시점, 자원은 `use` 블록 종료 | 해제 순서 기록 |
> | 테스트 | `memory_test.cpp` (검사 함수 7개) | `MemoryTest` 5개 | 같은 항목 검사 |
>
> **다음 작업**: 그림 왼쪽의 `auto b = a;` 실행 후 힙 버퍼 수를 세고, 오른쪽 Kotlin 코드의 힙 객체 수와 비교하십시오.

![C++과 Kotlin의 스택, 힙 배치와 객체 해제 시점](../images/02-memory-model.svg)

## 1. 스택과 힙: C++ 지역 객체는 스택, Kotlin 객체는 힙

**1-1. C++ 지역 변수는 객체 자체를 스택 프레임에 저장합니다.** `Point p{3, 4};`는 스택에 `int` 2개(8바이트)를 저장합니다. `std::vector<int>`는 스택에 관리 정보(버퍼 주소, 크기, 용량)를 두고 원소 버퍼를 힙에 할당합니다. `new`, `std::make_unique`, `std::make_shared`로 만든 객체도 힙에 있습니다.

**1-2. Kotlin 지역 변수는 `Int`, `Long` 같은 기본 타입 값 또는 객체 참조를 저장합니다.** `IntArray`, `String`, `Point` 같은 객체는 힙에 생성됩니다. 변수 2개가 같은 객체를 참조할 수 있고, 객체 내용을 바꾸면 두 변수에서 모두 바뀐 값이 보입니다.

| 코드 | C++17 저장 위치 | Kotlin 저장 위치 |
| --- | --- | --- |
| `int n = 5;`, `val n = 5` | 스택 | 스택 (기본 타입 값) |
| `Point p{3, 4};`, `val p = Point(3, 4)` | 스택 (8바이트) | 참조는 스택, 객체는 힙 |
| `vector<int> v(3);`, `val v = IntArray(3)` | 관리 정보는 스택, 원소 버퍼는 힙 | 참조는 스택, 배열 객체는 힙 |
| `auto p = make_unique<Point>(3, 4);` | 포인터는 스택, 객체는 힙 | 해당 없음 |
| 포인터 크기 | `sizeof(int*)` 8 (64비트) | 참조 크기는 JVM 구현 정보, 코드에서 조회 불가 |

## 2. 값 의미론과 참조 의미론: 대입과 인자 전달 결과

**2-1. C++ 대입과 값 전달은 객체 복사이고, Kotlin 대입과 인자 전달은 참조 복사입니다.** [`memory_test.cpp`](../src/test/cpp/lesson02/memory_test.cpp)의 `valueSemantics()`와 [`MemoryTest.kt`](../src/test/kotlin/lesson02/MemoryTest.kt)의 첫 2개 테스트로 확인합니다.

| 동작 | C++17 | 결과 | Kotlin | 결과 |
| --- | --- | --- | --- | --- |
| 대입 후 변경 | `auto b = a; b[0] = 9;` | `a[0]` 1 | `val b = a; b[0] = 9` | `a[0]` 9 |
| 값 매개변수 수정 | `setFirstCopy(a, 7)` | `a[0]` 변경 없음 | 해당 없음 | 해당 없음 |
| 참조 매개변수 수정 | `setFirstRef(a, 7)` | `a[0]` 7 | `setFirst(a, 7)` | `a[0]` 7 |
| 원본 유지 복사 | `auto b = a;` | 원소 복사 | `a.copyOf()` | 원소 복사 |
| 객체 복사 | 복사 생성자 | 멤버 복사 | `data class`의 `copy()` | 새 객체 |
| 같은 객체 여부 | `&a == &b` | 주소 비교 | `a === b` | 참조 비교 |

**2-2. 2~4단계 C++ 코드의 `const vector<int>&` 매개변수는 Kotlin의 기본 전달 방식과 같은 비용입니다.** C++ 재귀 함수에 `vector<vector<int>> adj`를 값으로 전달하면 호출마다 전체 원소를 복사합니다. 호출 1회의 비용은 원소 수 N에 비례하므로 재귀 호출 V회에서 O(V × N) 복사가 추가됩니다.

## 3. 복사와 이동: 값 전달 비용과 std::move

**3-1. 복사 생성자와 이동 생성자의 호출 횟수는 전달 방식에 따라 0회 또는 1회입니다.** [`memory.hpp`](../src/main/cpp/lesson02/memory.hpp)의 `Tracker`는 복사, 이동, 소멸 횟수를 기록합니다. 아래 결과는 `copyAndMove()`에서 확인했습니다.

| 호출 | 복사 | 이동 | 설명 |
| --- | --- | --- | --- |
| `sizeByValue(t)` | 1 | 0 | 매개변수 `t`를 복사 생성 |
| `sizeByRef(t)` | 0 | 0 | `const Tracker&` 참조 |
| `sizeByValue(Tracker(5))` | 0 | 0 | C++17 임시 객체 복사 생략 보장 |
| `sizeByValue(std::move(t))` | 0 | 1 | 이동 생성, 호출 후 `t.data`는 빈 `vector` |

**3-2. 이동은 원본의 힙 버퍼 소유권을 새 객체로 넘기는 연산입니다.** `vector` 이동 생성자는 원소를 복사하지 않고 버퍼 주소를 넘깁니다. 표준은 이동 생성 후 원본 `vector`가 비어 있음을 보장합니다. 그 밖의 표준 라이브러리 타입은 이동 후 상태를 "유효하지만 지정되지 않은 상태"로 규정하므로 원본을 다시 사용하기 전에 새 값을 대입하십시오.

**3-3. Kotlin에는 복사 생성자와 이동 연산이 없습니다.** 인자 전달은 항상 참조 복사이고, 내용 복사는 `copyOf()`, `toMutableList()`, `copy()`를 명시적으로 호출할 때만 실행됩니다.

## 4. RAII와 GC: 해제 시점 지정 여부

**4-1. C++ 소멸자는 스코프 종료 시 생성 역순으로 실행되고, 예외로 스코프를 벗어날 때도 실행됩니다.** 이 규칙으로 자원 획득과 해제를 객체 수명에 묶는 방식을 RAII(Resource Acquisition Is Initialization)라고 합니다. `raii()` 테스트의 기록 순서는 `open a`, `open b`, `close b`, `close a`이고, 예외 경로에서는 `open c`, `close c`, `catch` 순서입니다.

**4-2. 스마트 포인터는 힙 객체의 해제 시점을 소유자 수로 결정합니다.** `smartPointers()` 테스트에서 확인한 동작입니다.

| 타입 | 소유자 | 해제 시점 | 복사 |
| --- | --- | --- | --- |
| `std::unique_ptr<T>` | 1개 | 소유자 스코프 종료 | 불가, `std::move`로 소유권 이전 |
| `std::shared_ptr<T>` | 여러 개, `use_count()` | 마지막 소유자 해제 | 가능, 참조 수 증가 |
| `new`로 만든 원시 포인터 | 지정 없음 | `delete` 호출 | 가능, 해제 누락 시 메모리 누수 |

**4-3. Kotlin 객체의 메모리는 참조가 없어진 뒤 GC가 회수하고 회수 시점은 코드에서 지정할 수 없습니다.** 파일, 소켓, DB 연결처럼 즉시 해제해야 하는 자원은 `AutoCloseable`을 구현하고 `use` 블록으로 사용합니다. `use`는 블록 종료 시와 예외 발생 시 모두 `close()`를 호출합니다. `MemoryTest`의 `use` 테스트 기록 순서는 C++ `raii()`와 같습니다.

| 항목 | C++17 | Kotlin (JVM) |
| --- | --- | --- |
| 메모리 해제 | 소멸자, `delete`, 스마트 포인터 | GC |
| 해제 시점 | 스코프 종료, 결정적 | GC 실행 시점, 비결정적 |
| 자원 해제 | 소멸자 | `use { }`, `try`-`finally` |
| 해제 누락 결과 | 메모리 누수 | 메모리는 GC 회수, 파일과 연결은 열린 상태 유지 |

## 5. 포인터, 참조, null: nullptr과 Kotlin null 안정성

**5-1. C++ 참조는 변수의 별칭이고 포인터는 주소 값입니다.** `int& r = x; r = 5;`는 `x`를 바꾸고, `int* p = &x; *p = 7;`도 `x`를 바꿉니다. Kotlin에는 포인터와 주소 연산이 없고, 모든 객체 변수가 참조입니다.

**5-2. C++ `nullptr` 역참조는 정의되지 않은 동작이고, Kotlin null 접근은 컴파일 오류 또는 NullPointerException입니다.** 정의되지 않은 동작은 표준이 결과를 규정하지 않는 동작이므로 테스트 단정문 대상이 아닙니다. 값이 없을 수 있는 반환은 C++ `std::optional<int>`, Kotlin `Int?`로 표현합니다.

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 없음 표시 | `nullptr`, `std::nullopt` | `null` |
| null 가능 여부 표시 | 포인터 타입 전체가 null 가능 | 타입에 `?` (`String?`) |
| 검사 없이 접근 | 컴파일 성공, `nullptr` 역참조는 정의되지 않은 동작 | `String?` 멤버 호출은 컴파일 오류 |
| 강제 접근 | 해당 없음 | `!!`, null이면 NullPointerException |
| 기본값 대체 | `findIndex(v, 9).value_or(-1)` | `findIndex(list, 9) ?: -1` |

## 6. C++ 전용 오류: 댕글링 참조와 반복자 무효화

**6-1. 스코프가 끝난 객체를 가리키는 참조와 포인터를 댕글링 참조라고 합니다.** 지역 변수의 참조를 반환하면 함수 종료와 함께 객체가 소멸하므로 호출부의 참조 사용은 정의되지 않은 동작입니다. clang 21.0.0은 아래 코드에 경고를 출력하고 컴파일을 완료합니다.

```cpp
const int& bad() {
    int x = 1;
    return x;
}
```

```text
warning: reference to stack memory associated with local variable 'x' returned [-Wreturn-stack-address]
```

**6-2. `vector`의 원소 참조와 반복자는 재할당이 발생하면 무효화됩니다.** `int& first = v[0];` 이후 `push_back`이 용량을 초과하면 원소 버퍼를 새로 할당하므로 `first` 사용은 정의되지 않은 동작입니다. `reserve(n)` 후 크기가 n 이하인 동안에는 재할당이 없고 원소 주소가 유지됩니다(`reserveKeepsAddress()` 테스트).

**6-3. Kotlin은 같은 상황을 객체 수명 대신 예외로 처리합니다.** 함수가 반환한 객체는 참조가 있는 동안 GC 회수 대상이 아니므로 댕글링 참조가 없습니다. 순회 중 리스트 구조를 바꾸면 다음 원소 조회 시점에 ConcurrentModificationException이 발생합니다.

| 상황 | C++17 | Kotlin |
| --- | --- | --- |
| 지역 객체 참조 반환 | 정의되지 않은 동작, clang 경고 | 해당 없음 (객체 유지) |
| 재할당 후 기존 원소 참조 사용 | 정의되지 않은 동작 | 해당 없음 |
| 순회 중 원소 삭제 | `erase` 반환 반복자 사용 필요 | ConcurrentModificationException, `removeAll { }` 사용 |
| 이동 후 원본 사용 | `vector`는 빈 상태, 그 밖의 타입은 지정되지 않은 상태 | 해당 없음 |

## 7. C++과 Kotlin 코드 비교: 자원 해제 블록

**7-1. 두 코드는 같은 기록 `open a`, `open b`, `close b`, `close a`를 남깁니다.** C++은 [`memory.hpp`](../src/main/cpp/lesson02/memory.hpp)의 `Guard`(복사 금지 선언 2줄 생략), Kotlin은 [`Memory.kt`](../src/main/kotlin/lesson02/Memory.kt)의 `Resource`입니다.

```cpp
struct Guard {
    std::vector<std::string>& log;
    std::string name;
    Guard(std::vector<std::string>& log, std::string name) : log(log), name(std::move(name)) {
        log.push_back("open " + this->name);
    }
    ~Guard() { log.push_back("close " + name); }
};

{
    Guard a(log, "a");
    Guard b(log, "b");
}
```

```kotlin
class Resource(private val log: MutableList<String>, private val name: String) : AutoCloseable {
    init {
        log += "open $name"
    }

    override fun close() {
        log += "close $name"
    }
}

Resource(log, "a").use { Resource(log, "b").use { } }
```

| 항목 | C++17 | Kotlin |
| --- | --- | --- |
| 획득 | 생성자 | `init` 블록 |
| 해제 | 소멸자 `~Guard()` | `close()` |
| 해제 호출 | 스코프 종료 시 자동 | `use` 블록 종료 시 |
| `use` 또는 스코프 누락 | 해당 없음 (소멸자 항상 실행) | `close()` 미호출 |

## 8. 예제 코드와 테스트

| 파일 | 내용 |
| --- | --- |
| [`lesson02/memory.hpp`](../src/main/cpp/lesson02/memory.hpp) | `Tracker` 복사, 이동 기록, `Guard` RAII, `std::optional` 반환 |
| [`lesson02/Memory.kt`](../src/main/kotlin/lesson02/Memory.kt) | 참조 전달, `copyOf`, `AutoCloseable` 자원, `Int?` 반환 |
| [`lesson02/memory_test.cpp`](../src/test/cpp/lesson02/memory_test.cpp) | C++ 검사 함수 7개 |
| [`lesson02/MemoryTest.kt`](../src/test/kotlin/lesson02/MemoryTest.kt) | Kotlin 테스트 5개 |

```bash
./gradlew :stage-05-cpp-vs-kotlin:test --tests "lesson02.MemoryTest"
```

## 9. 퀴즈

**Q1.** 아래 두 코드 실행 후 `a[0]`의 값은 무엇입니까?

```cpp
std::vector<int> a{1, 2, 3};
auto b = a;
b[0] = 9;
```

```kotlin
val a = intArrayOf(1, 2, 3)
val b = a
b[0] = 9
```

<details><summary>정답</summary>

C++은 1, Kotlin은 9입니다. C++ `auto b = a;`는 원소 버퍼를 복사하고, Kotlin `val b = a`는 같은 배열 객체의 참조를 복사합니다. Kotlin에서 원본을 유지하려면 `val b = a.copyOf()`를 사용하십시오.

</details>

**Q2.** `Tracker t(3);` 이후 `sizeByValue(t)`, `sizeByRef(t)`, `sizeByValue(Tracker(5))`를 각각 호출할 때 복사 생성자 호출 횟수는 몇 회입니까?

<details><summary>정답</summary>

1회, 0회, 0회입니다. `sizeByValue(Tracker(5))`는 C++17 임시 객체 복사 생략 규칙으로 매개변수를 직접 생성하므로 복사와 이동이 모두 0회입니다.

</details>

**Q3.** 6-1절의 `bad()`가 반환한 참조를 읽으면 결과는 무엇입니까?

<details><summary>정답</summary>

정의되지 않은 동작입니다. `x`는 `bad()` 종료 시점에 소멸하므로 반환된 참조는 소멸한 객체를 가리킵니다. 실행 결과가 1로 보여도 결과가 보장되지 않습니다. 값을 반환하려면 반환 타입을 `int`로 선언하십시오.

</details>

## 10. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| C++ 재귀 함수에 `vector` 값 매개변수 사용 | 호출마다 원소 전체 복사 | `const vector<int>&` |
| Kotlin에서 배열 대입을 복사로 간주 | 원본 배열 변경 (`a[0]` 9) | `copyOf()` |
| `std::move(v)` 이후 `v` 원소 사용 | 빈 `vector` 또는 지정되지 않은 상태 | 이동 후 새 값 대입 |
| `vector` 원소 참조 보관 중 `push_back` | 재할당 시 정의되지 않은 동작 | 인덱스 보관 또는 `reserve` |
| Kotlin 순회 중 `list.remove(x)` | ConcurrentModificationException | `list.removeAll { ... }` |
| `AutoCloseable` 객체를 `use` 없이 사용 | `close()` 미호출 | `use { }` |
| `new`로 생성 후 `delete` 누락 | 메모리 누수 | `std::make_unique` |

## 11. 연습 과제

| 과제 | 조건 | 입력 | 기대 결과 |
| --- | --- | --- | --- |
| `Tracker` 대입 연산자 2종 추가 | 복사 대입, 이동 대입 횟수 기록 | `Tracker a(1), b(2); a = b; a = std::move(b);` | 복사 대입 1회, 이동 대입 1회 |
| Kotlin `Resource` 3중 `use` 기록 | 가장 안쪽 블록에서 예외 발생 | `a`, `b`, `c` 순서로 열기 | `close c`, `close b`, `close a` 순서 |
| `findIndex`를 C++ 포인터 반환으로 변경 | 찾지 못하면 `nullptr` | `{4, 5, 6}`, 9 | `nullptr`, 호출부 검사 후 -1 |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 과제 3개 작성, `memory_test.cpp`, `MemoryTest.kt`에 테스트 추가 | 2027-03-16 | 학습자 |
| [레슨 03. STL과 Kotlin 컬렉션](03-stl-vs-collections.md) | 2027-03-17 | 학습자 |
