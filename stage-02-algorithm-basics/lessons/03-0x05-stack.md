# 레슨 03. 0x05 스택

> **요약** (기준일 2026-11-29)
>
> - 스택은 한쪽 끝에서만 추가, 추출, 조회하는 LIFO(후입선출) 자료구조
> - C++ `stack`의 `pop()`은 반환값이 없으므로 `top()`으로 조회한 뒤 `pop()` 호출
> - 빈 `stack`의 `top()`, `pop()`은 정의되지 않은 동작이므로 `empty()`를 먼저 검사
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | push, pop, top | O(1) | 중간 원소 조회는 스택 연산에 없음 |
> | BOJ 문제 | 필수 2, 응용 6 | 3주차 21문제 중 2문제 |
> | 검증 | 단위 테스트 검사 함수 2개, 예제 채점 케이스 3개 | 퀴즈 검증 `lesson03()` |
>
> **다음 작업**: 그림의 5단계를 `stack<int>` 코드로 작성하여 `top()` 값을 확인한 뒤 BOJ 10828을 제출하십시오.

![std::stack의 push, pop 상태 변화](../images/03-stack.svg)

## 1. 스택의 성질: 마지막에 넣은 원소를 먼저 추출

**1-1. 스택은 맨 위 원소만 추가, 추출, 조회합니다.** 원문은 [0x05 스택](https://blog.encrypted.gg/933)입니다. 그림에서 1, 2, 3 순서로 추가하면 추출 순서는 3, 2, 1입니다.

| 연산 | 시간 복잡도 | C++ `stack` |
| --- | --- | --- |
| push | O(1) | `s.push(x)` |
| pop | O(1) | `s.pop()`, 반환값 없음 |
| top | O(1) | `s.top()` |
| size, empty | O(1) | `s.size()`, `s.empty()` |

**1-2. 배열 기반 스택은 배열 1개와 원소 수 `pos`로 구현합니다.** push는 `dat[pos++] = x`, pop은 `dat[--pos]`입니다. `pos`는 원소 수이면서 다음 원소를 넣을 인덱스입니다.

## 2. 조회와 제거의 분리: top 후 pop

**2-1. C++ `stack`은 조회 `top()`과 제거 `pop()`을 별도 함수로 제공합니다.** Kotlin `ArrayDeque.removeLast()`는 추출한 값을 반환하지만 C++ `pop()`의 반환 타입은 `void`입니다. `int x = s.pop();`은 컴파일 오류입니다.

```cpp
stack<int> s;
s.push(1);
s.push(2);
int x = s.top(); // 2 조회
s.pop();         // 2 제거
```

**2-2. 빈 스택의 `top()`, `pop()`은 예외를 발생시키지 않고 정의되지 않은 동작입니다.** 프로그램이 즉시 종료하지 않고 잘못된 값으로 계속 실행될 수 있으므로 `empty()` 검사를 먼저 작성하십시오. 템플릿 `IntStack`은 빈 스택에서 `std::out_of_range` 예외를 발생시킵니다.

## 3. C++ STL 사용 기준: stack

**3-1. 이 강의에서 사용하는 `stack` 함수와 주의 사항은 아래와 같습니다.**

| 코드 | 동작 | 주의 |
| --- | --- | --- |
| `stack<int> s;` | 빈 스택 | 내부 컨테이너 기본값 `deque` |
| `s.push(x)` | 맨 위 추가 | |
| `s.top()` | 맨 위 조회, 참조 반환 | 빈 스택은 정의되지 않은 동작 |
| `s.pop()` | 맨 위 제거 | 반환값 없음, 빈 스택은 정의되지 않은 동작 |
| `s.empty()`, `s.size()` | 비었는지, 원소 수 | `size()`는 `size_t` |
| `s = stack<int>();` | 전체 삭제 | `s.clear()` 없음, 컴파일 오류 |
| `vector<int>` 스택 | `push_back`, `back`, `pop_back` | 순회와 인덱스 조회가 필요하면 사용 |

## 4. 템플릿: int_stack.hpp

**4-1. 템플릿은 [`template/int_stack.hpp`](../src/main/cpp/template/int_stack.hpp)에 있습니다.** 단위 테스트 [`int_stack_test.cpp`](../src/test/cpp/template/int_stack_test.cpp)는 후입선출 순서와 빈 스택 예외를 검사합니다.

```cpp
void push(int x) { dat[pos++] = x; }

int pop() {
    if (pos == 0) throw std::out_of_range("빈 스택");
    return dat[--pos];
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `push(x)` | 맨 위에 추가 | O(1) |
| `pop()` | 맨 위 추출 후 반환, 빈 스택이면 `std::out_of_range` | O(1) |
| `top()` | 맨 위 조회 | O(1) |

## 5. 예제 문제: 브라우저 방문 기록

**5-1. 뒤로 가기 기록과 앞으로 가기 기록을 스택 2개로 관리합니다.** 직접 작성한 문제입니다. 브라우저는 `home` 페이지에서 시작합니다. 명령마다 처리 후 현재 페이지를 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 명령 `VISIT p` | 현재 페이지를 뒤로 가기 기록에 추가, 앞으로 가기 기록 삭제, p로 이동 |
| 명령 `BACK` | 뒤로 가기 기록이 있으면 현재 페이지를 앞으로 가기 기록에 추가하고 뒤로 가기 기록의 마지막 페이지로 이동 |
| 명령 `FORWARD` | 앞으로 가기 기록이 있으면 `BACK`의 반대 동작 |
| 기록이 없을 때 | 현재 페이지 유지 |
| 입력 | 첫 줄 Q (1 ≤ Q ≤ 100,000), 다음 Q줄 명령, p는 소문자 1~10자 |
| 출력 | 명령마다 현재 페이지 1줄 |
| 풀이 | [`example/stack/browser.cpp`](../src/main/cpp/example/stack/browser.cpp) |
| 케이스 | `src/test/resources/judge/example.stack.browser/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | `BACK` 1개 | `home` | 최소 크기, 빈 스택 추출 방지 |
| 2 | `VISIT a`, `VISIT b`, `BACK` 3회, `FORWARD`, `VISIT c`, `FORWARD` | `a`, `b`, `a`, `home`, `home`, `a`, `c`, `c` | 새 방문 시 앞으로 가기 기록 삭제 |
| 3 | Q = 10,000 무작위 | 페이지 10,000줄 | 큰 입력 |

**5-2. 빈 스택 추출은 `empty()` 검사로 방지하고 기록 삭제는 빈 스택 대입으로 처리합니다.** 케이스 1은 검사가 없으면 빈 스택의 `top()`을 호출합니다.

```cpp
if (cmd == "VISIT") {
    back.push(cur);
    forward = stack<string>(); // std::stack에는 clear()가 없음
    cin >> cur;
} else if (cmd == "BACK") {
    if (!back.empty()) { // 빈 스택의 top()은 정의되지 않은 동작
        forward.push(cur);
        cur = back.top();
        back.pop();
    }
}
```

## 6. Kotlin 비교: ArrayDeque 스택

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 스택 생성 | `val s = ArrayDeque<Int>()` | `stack<int> s;` |
| 추가 | `s.addLast(x)` | `s.push(x)` |
| 추출 | `val x = s.removeLast()` | `int x = s.top(); s.pop();` |
| 맨 위 조회 | `s.last()` | `s.top()` |
| 빈 스택 추출 | NoSuchElementException | 정의되지 않은 동작 |
| 안전한 추출 | `s.removeLastOrNull() ?: -1` | `s.empty() ? -1 : s.top()` |
| 전체 삭제 | `s.clear()` | `s = stack<int>();` |

## 7. 퀴즈

**Q1.** `stack<int>`에 `push(1)`, `push(2)`, `push(3)`, `pop()`, `push(4)`를 실행한 뒤 `top()`과 `size()`는 무엇입니까?

<details><summary>정답</summary>

`top()`은 4, `size()`는 3입니다. `pop()`은 마지막에 추가한 3을 제거합니다.

</details>

**Q2.** `int x = s.pop();`을 컴파일하면 어떻게 됩니까?

<details><summary>정답</summary>

컴파일 오류입니다. `pop()`의 반환 타입이 `void`이므로 `int` 변수를 초기화할 수 없습니다(clang 메시지 `cannot initialize a variable of type 'int' with an rvalue of type 'void'`). `int x = s.top(); s.pop();`으로 작성하십시오.

</details>

**Q3.** 빈 `stack<int>`에서 `top()`을 호출하면 어떻게 됩니까? 템플릿 `IntStack`의 `pop()`은 어떻게 됩니까?

<details><summary>정답</summary>

`stack::top()`은 정의되지 않은 동작입니다. 예외가 발생하지 않으므로 오류 위치를 찾기 어렵습니다. 템플릿 `IntStack::pop()`은 `std::out_of_range` 예외를 발생시킵니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 빈 스택에서 `top()`, `pop()` | 정의되지 않은 동작 | `empty()` 검사 후 호출 |
| `int x = s.pop();` | 컴파일 오류 | `top()` 조회 후 `pop()` |
| `s.clear()` | 컴파일 오류 (`no member named 'clear'`) | `s = stack<int>();` |
| `top()` 없이 `pop()`만 호출 | 제거한 값 조회 불가 | `pop()` 전에 `top()` 저장 |
| 출력 줄마다 `endl` | 줄마다 flush 발생 | `'\n'` |

## 9. BOJ 문제: 필수 2, 응용 6

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x05 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [10828](https://www.acmicpc.net/problem/10828) | 스택 | 필수 | `stack<int>`, `empty()` 검사, 명령 문자열 비교 |
| [10773](https://www.acmicpc.net/problem/10773) | 제로 | 필수 | `stack<int>`, 합은 `long long` 검토 |

**9-2. 응용 문제는 2단계 기본 120문제에 포함하지 않습니다.** [20주 계획](../../ROADMAP.md)의 16~20주차에 주 3문제씩 선택하여 풀이하십시오.

| 문제 | 제목 |
| --- | --- |
| [1874](https://www.acmicpc.net/problem/1874) | 스택 수열 |
| [2493](https://www.acmicpc.net/problem/2493) | 탑 |
| [6198](https://www.acmicpc.net/problem/6198) | 옥상 정원 꾸미기 |
| [17298](https://www.acmicpc.net/problem/17298) | 오큰수 |
| [3015](https://www.acmicpc.net/problem/3015) | 오아시스 재결합 |
| [6549](https://www.acmicpc.net/problem/6549) | 히스토그램에서 가장 큰 직사각형 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 10828 | | | |
| 10773 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 필수 2문제 제출 | 2026-12-20 | 학습자 |
| [레슨 04. 0x06 큐](04-0x06-queue.md) | 2026-12-20 | 학습자 |
