# 레슨 05. 0x07 덱

> **요약** (기준일 2026-11-29)
>
> - 덱(deque)은 양쪽 끝에서 추가와 추출을 모두 수행하는 자료구조
> - C++ `deque`는 양쪽 연산 O(1)과 인덱스 조회 `dq[i]` O(1)을 지원
> - `queue`, `stack`은 인덱스 조회와 순회를 지원하지 않으므로 원소 위치가 필요하면 `deque` 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 양쪽 추가, 추출 | O(1) | `vector.insert(v.begin(), x)`는 기존 원소 전체 이동 |
> | 인덱스 조회 | `deque` 지원 | `queue`의 `q[i]`는 컴파일 오류 |
> | BOJ 문제 | 필수 2, 응용 2 | 3주차 21문제 중 2문제 |
> | 검증 | 단위 테스트 검사 함수 3개, 예제 채점 케이스 4개 | 퀴즈 검증 `lesson05()` |
>
> **다음 작업**: 그림의 head, tail 위치를 `IntDeque` 코드로 확인한 뒤 BOJ 10866을 제출하십시오.

![IntDeque의 양쪽 삽입과 왼쪽 회전](../images/05-deque.svg)

## 1. 덱의 성질: 양쪽 끝 연산

**1-1. 덱은 스택과 큐의 연산을 모두 제공합니다.** 원문은 [0x07 덱](https://blog.encrypted.gg/935)입니다. 한쪽 끝만 사용하면 스택, 반대쪽 끝에서 추가와 추출을 나누면 큐입니다.

| 연산 | 시간 복잡도 | C++ `deque` |
| --- | --- | --- |
| 앞쪽 추가, 뒤쪽 추가 | O(1) | `push_front(x)`, `push_back(x)` |
| 앞쪽 제거, 뒤쪽 제거 | O(1) | `pop_front()`, `pop_back()` |
| 앞쪽 조회, 뒤쪽 조회 | O(1) | `front()`, `back()` |
| i번째 조회 | O(1) | `dq[i]` |
| 중간 삽입, 삭제 | O(N) | `insert`, `erase` |

**1-2. 배열 기반 덱은 head와 tail을 배열 가운데에서 시작합니다.** 그림은 `IntDeque(4)`의 크기 9 배열에서 head와 tail이 인덱스 4에서 시작하는 상태입니다. 앞쪽 추가는 head를 1 감소, 뒤쪽 추가는 tail을 1 증가시킵니다. 한쪽으로 최대 capacity회 추가할 수 있도록 배열 크기는 `2 * capacity + 1`입니다.

## 2. 회전: 왼쪽 회전과 오른쪽 회전

**2-1. 덱의 회전은 한쪽 끝 원소를 조회, 제거한 뒤 반대쪽 끝에 추가합니다.** 원소를 맨 앞으로 이동하는 문제에서 사용합니다.

| 회전 | 코드 | `1, 2, 3, 4, 5` 1회 결과 |
| --- | --- | --- |
| 왼쪽 | `dq.push_back(dq.front()); dq.pop_front();` | `2, 3, 4, 5, 1` |
| 오른쪽 | `dq.push_front(dq.back()); dq.pop_back();` | `5, 1, 2, 3, 4` |

**2-2. 왼쪽 회전 k회와 오른쪽 회전 k회는 서로 반대 연산입니다.** `1, 2, 3, 4, 5`를 왼쪽으로 2회 회전하면 `3, 4, 5, 1, 2`이고 다시 오른쪽으로 2회 회전하면 원래 순서입니다.

**2-3. 원소의 현재 위치는 `find` 결과에서 `begin()`을 빼서 계산합니다.** 위치 i가 크기의 절반 이하이면 왼쪽 회전 i회, 아니면 오른쪽 회전 (크기 - i)회가 적은 쪽입니다.

```cpp
int idx = find(dq.begin(), dq.end(), x) - dq.begin(); // 0부터 시작하는 위치
```

## 3. C++ STL 사용 기준: deque

**3-1. 이 강의에서 사용하는 `deque` 함수와 주의 사항은 아래와 같습니다.**

| 코드 | 동작 | 주의 |
| --- | --- | --- |
| `deque<int> dq;` | 빈 덱 | |
| `push_front`, `push_back` | 앞쪽, 뒤쪽 추가 | |
| `pop_front`, `pop_back` | 앞쪽, 뒤쪽 제거 | 반환값 없음, 빈 덱은 정의되지 않은 동작 |
| `front()`, `back()` | 앞쪽, 뒤쪽 조회 | 빈 덱은 정의되지 않은 동작 |
| `dq[i]` | i번째 원소 | 범위 검사 없음 |
| `find(dq.begin(), dq.end(), x)` | x의 반복자, 없으면 `end()` | O(N) |
| `for (int x : dq)` | 앞에서부터 순회 | `queue`, `stack`은 순회 불가 |

## 4. 템플릿: int_deque.hpp

**4-1. 템플릿은 [`template/int_deque.hpp`](../src/main/cpp/template/int_deque.hpp)에 있습니다.** 단위 테스트 [`int_deque_test.cpp`](../src/test/cpp/template/int_deque_test.cpp)는 양쪽 삽입과 삭제, 한쪽 방향 capacity회 삽입, 빈 덱 예외를 검사합니다.

```cpp
explicit IntDeque(int capacity) : dat(2 * capacity + 1), head(capacity), tail(capacity) {}

void pushFront(int x) { dat[--head] = x; }
void pushBack(int x) { dat[tail++] = x; }
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `pushFront(x)`, `pushBack(x)` | 앞쪽, 뒤쪽 추가 | O(1) |
| `popFront()`, `popBack()` | 앞쪽, 뒤쪽 추출 후 반환, 빈 덱이면 `std::out_of_range` | O(1) |
| `front()`, `back()` | 앞쪽, 뒤쪽 조회 | O(1) |

## 5. 예제 문제: 양 끝 선택

**5-1. 매 차례 덱의 양 끝을 비교하여 한쪽을 추출합니다.** 직접 작성한 문제입니다. 수열 N개가 덱에 있습니다. K번 동안 양 끝 중 큰 값을 추출하고 두 값이 같으면 왼쪽을 추출합니다. 추출한 값의 합과 추출 방향을 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N K (1 ≤ K ≤ N ≤ 100,000), 둘째 줄 정수 N개 (1 이상 10^9 이하) |
| 출력 | 첫 줄 합, 둘째 줄 길이 K 문자열 (`L` 왼쪽, `R` 오른쪽) |
| 풀이 | [`example/deque/ends.cpp`](../src/main/cpp/example/deque/ends.cpp) |
| 케이스 | `src/test/resources/judge/example.deque.ends/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | N = K = 1 | `7`, `L` | 최소 크기, 원소 1개는 왼쪽 |
| 2 | `3 1 2 3`, K = 4 | `9`, `LRRL` | 양 끝 같은 값, 덱 전체 추출 |
| 3 | `1 5 2 9 5`, K = 3 | `16`, `RRR` | 오른쪽 연속 추출 |
| 4 | N = K = 10,000 무작위 | `4978976070875`, 방향 문자열 | 큰 입력, `int` 범위 초과 합 |

**5-2. 합의 최댓값은 10^5 × 10^9 = 10^14이므로 `long long`을 사용합니다.** `int` 최댓값은 2,147,483,647이므로 케이스 4의 합은 `int`로 저장할 수 없습니다.

```cpp
if (dq.front() >= dq.back()) {
    sum += dq.front();
    dq.pop_front();
    sides += 'L';
} else {
    sum += dq.back();
    dq.pop_back();
    sides += 'R';
}
```

## 6. Kotlin 비교: ArrayDeque 덱

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 덱 생성 | `val dq = ArrayDeque<Int>()` | `deque<int> dq;` |
| 앞쪽 추가 | `dq.addFirst(x)` | `dq.push_front(x)` |
| 뒤쪽 추출 | `val x = dq.removeLast()` | `int x = dq.back(); dq.pop_back();` |
| 왼쪽 회전 | `dq.addLast(dq.removeFirst())` | `dq.push_back(dq.front()); dq.pop_front();` |
| i번째 조회 | `dq[i]` | `dq[i]` |
| 위치 검색 | `dq.indexOf(x)` | `find(dq.begin(), dq.end(), x) - dq.begin()` |

## 7. 퀴즈

**Q1.** 빈 `deque<int>`에 `push_front(1)`, `push_back(2)`, `push_front(3)`, `pop_back()`을 실행한 뒤 내용은 무엇입니까?

<details><summary>정답</summary>

`3, 1`입니다. 세 번째 연산 후 `3, 1, 2`이고 `pop_back()`이 2를 제거합니다.

</details>

**Q2.** `1, 2, 3, 4, 5`에 `dq.push_back(dq.front()); dq.pop_front();`를 2회 실행한 결과는 무엇입니까?

<details><summary>정답</summary>

`3, 4, 5, 1, 2`입니다. 왼쪽 회전 2회입니다.

</details>

**Q3.** `deque<int> dq = {1, 2, 3, 4};`에서 `dq[2]`의 값은 무엇입니까? 같은 원소를 넣은 `queue<int> q`에서 `q[2]`를 작성하면 어떻게 됩니까?

<details><summary>정답</summary>

3입니다. `queue`는 `operator[]`가 없으므로 `q[2]`는 컴파일 오류입니다(clang 메시지 `type 'std::queue<int>' does not provide a subscript operator`). 인덱스 조회가 필요하면 `deque`를 사용하십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 회전 방향 혼동 | 원소 위치 반대 | 왼쪽 `push_back(front())`, 오른쪽 `push_front(back())` |
| `pop_front()` 전에 `front()` 저장 누락 | 제거한 값 조회 불가 | `front()` 저장 후 제거 |
| 빈 덱에서 `front()`, `back()` | 정의되지 않은 동작 | `empty()` 검사 |
| `queue`로 선언 후 `q[i]` 사용 | 컴파일 오류 | `deque` |
| `find` 반복자를 위치로 출력 | 반복자는 정수가 아님, 컴파일 오류 | `- dq.begin()`으로 위치 계산 |

## 9. BOJ 문제: 필수 2, 응용 2

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x07 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [10866](https://www.acmicpc.net/problem/10866) | 덱 | 필수 | `deque<int>`, `empty()` 검사 |
| [1021](https://www.acmicpc.net/problem/1021) | 회전하는 큐 | 필수 | `deque<int>`, `find` 위치, 회전 코드 |

**9-2. 응용 문제는 2단계 기본 120문제에 포함하지 않습니다.** [20주 계획](../../ROADMAP.md)의 16~20주차에 주 3문제씩 선택하여 풀이하십시오.

| 문제 | 제목 |
| --- | --- |
| [5430](https://www.acmicpc.net/problem/5430) | AC |
| [11003](https://www.acmicpc.net/problem/11003) | 최솟값 찾기 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 10866 | | | |
| 1021 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 필수 2문제 제출 | 2026-12-20 | 학습자 |
| [레슨 06. 0x08 스택의 활용](06-0x08-stack-application.md) | 2026-12-20 | 학습자 |
