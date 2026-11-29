# 레슨 04. 0x06 큐

> **요약** (기준일 2026-11-29)
>
> - 큐는 뒤에서 추가하고 앞에서 추출하는 FIFO(선입선출) 자료구조
> - C++ `queue`는 `push`, `front`, `pop` 조합으로 사용하고 `pop()`은 반환값 없음
> - 레슨 07 BFS의 기본 자료구조, 단계별 처리는 반복 시작 전 `size()`를 변수에 저장
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | push, pop, front, back | O(1) | `vector.erase(v.begin())`은 뒤 원소 전체 이동 |
> | BOJ 문제 | 필수 3 | 3주차 21문제 중 3문제 |
> | 검증 | 단위 테스트 검사 함수 2개, 예제 채점 케이스 4개 | 퀴즈 검증 `lesson04()` |
>
> **다음 작업**: 그림의 head, tail 변화를 `IntQueue` 코드로 확인한 뒤 BOJ 10845를 제출하십시오.

![IntQueue의 head, tail 변화](../images/04-queue.svg)

## 1. 큐의 성질: 먼저 넣은 원소를 먼저 추출

**1-1. 큐는 뒤쪽에서 추가하고 앞쪽에서 추출합니다.** 원문은 [0x06 큐](https://blog.encrypted.gg/934)입니다. 1, 2, 3 순서로 추가하면 추출 순서도 1, 2, 3입니다.

| 연산 | 시간 복잡도 | C++ `queue` |
| --- | --- | --- |
| push | O(1) | `q.push(x)` |
| pop | O(1) | `q.pop()`, 반환값 없음 |
| front | O(1) | `q.front()` |
| back | O(1) | `q.back()` |

**1-2. 배열 기반 큐는 head, tail 인덱스 2개를 사용합니다.** head는 맨 앞 원소, tail은 다음 원소를 넣을 위치입니다. 그림의 회색 칸처럼 추출한 칸은 재사용하지 않으므로 배열 크기는 전체 push 횟수 이상이어야 합니다. 원형 큐는 인덱스를 배열 크기로 나눈 나머지로 계산하여 칸을 재사용합니다.

## 2. 큐 순회 패턴: 회전과 단계별 처리

**2-1. `q.push(q.front()); q.pop();`은 맨 앞 원소를 맨 뒤로 이동합니다.** 1~5가 든 큐에서 이 연산을 2회 실행하면 맨 앞 원소는 3입니다. 카드 순환, 순서 대기열 문제에서 사용합니다.

**2-2. 단계별 처리는 반복 시작 전에 크기를 변수에 저장합니다.** 반복 조건에 `q.size()`를 직접 쓰면 반복 중 추가한 원소가 조건에 포함됩니다. 레슨 07 BFS에서 거리 단위로 처리할 때 사용합니다.

```cpp
queue<int> q;
q.push(1);
q.push(2);
int sz = q.size(); // 2로 고정
for (int i = 0; i < sz; i++) {
    int x = q.front();
    q.pop();
    q.push(x * 10);
    q.push(x * 10 + 1);
}
// q = 10, 11, 20, 21
```

## 3. C++ STL 사용 기준: queue

**3-1. 이 강의에서 사용하는 `queue` 함수와 주의 사항은 아래와 같습니다.**

| 코드 | 동작 | 주의 |
| --- | --- | --- |
| `queue<int> q;` | 빈 큐 | 순회, 인덱스 조회 없음 |
| `q.push(x)` | 뒤쪽 추가 | |
| `q.front()`, `q.back()` | 앞쪽, 뒤쪽 조회 | 빈 큐는 정의되지 않은 동작 |
| `q.pop()` | 앞쪽 제거 | 반환값 없음, 빈 큐는 정의되지 않은 동작 |
| `q.empty()`, `q.size()` | 비었는지, 원소 수 | |
| `queue<pair<int, int>> q;` | 좌표 큐 | 레슨 07, `q.push({r, c})` |
| `q[i]` | 없음 | 컴파일 오류, 인덱스가 필요하면 `deque` |

## 4. 템플릿: int_queue.hpp

**4-1. 템플릿은 [`template/int_queue.hpp`](../src/main/cpp/template/int_queue.hpp)에 있습니다.** 단위 테스트 [`int_queue_test.cpp`](../src/test/cpp/template/int_queue_test.cpp)는 선입선출 순서와 빈 큐 예외를 검사합니다.

```cpp
void push(int x) { dat[tail++] = x; }

int pop() {
    if (empty()) throw std::out_of_range("빈 큐");
    return dat[head++];
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `push(x)` | 뒤쪽 추가 | O(1) |
| `pop()` | 앞쪽 추출 후 반환, 빈 큐이면 `std::out_of_range` | O(1) |
| `front()`, `back()` | 앞쪽, 뒤쪽 조회 | O(1) |
| `size()` | `tail - head` | O(1) |

## 5. 예제 문제: 순환 처리

**5-1. 처리가 끝나지 않은 작업을 큐의 맨 뒤로 이동하며 완료 순서를 계산합니다.** 직접 작성한 문제입니다. 작업 N개가 번호 순서로 대기열에 있고 작업 i는 t_i 단위의 처리가 필요합니다. 매 단계 맨 앞 작업을 1단위 처리합니다. 남은 처리량이 있으면 맨 뒤로 이동하고 없으면 완료합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 100,000), 둘째 줄 t_1~t_N (1 ≤ t_i ≤ 10) |
| 출력 | 완료된 작업 번호를 완료 순서대로 공백으로 구분하여 1줄 |
| 연산 횟수 | t_i 합계, 최대 1,000,000회 |
| 풀이 | [`example/queue/roundrobin.cpp`](../src/main/cpp/example/queue/roundrobin.cpp) |
| 케이스 | `src/test/resources/judge/example.queue.roundrobin/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | N = 1, t = 5 | `1` | 최소 크기, 같은 작업 반복 |
| 2 | t = 2, 1, 3 | `2 1 3` | 순환 순서 |
| 3 | t = 1, 1, 1, 1 | `1 2 3 4` | 순환 없는 경계값 |
| 4 | N = 10,000 무작위 | 작업 번호 10,000개 | 큰 입력 |

**5-2. 케이스 2의 처리 순서는 아래와 같습니다.**

| 단계 | 큐 (작업:남은 양) | 처리 결과 |
| --- | --- | --- |
| 1 | 1:2, 2:1, 3:3 | 작업 1 남은 양 1, 맨 뒤로 이동 |
| 2 | 2:1, 3:3, 1:1 | 작업 2 완료 |
| 3 | 3:3, 1:1 | 작업 3 남은 양 2, 맨 뒤로 이동 |
| 4 | 1:1, 3:2 | 작업 1 완료 |
| 5, 6 | 3:2 | 작업 3 완료 |

## 6. Kotlin 비교: ArrayDeque 큐

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 큐 생성 | `val q = ArrayDeque<Int>()` | `queue<int> q;` |
| 추가 | `q.addLast(x)` | `q.push(x)` |
| 추출 | `val x = q.removeFirst()` | `int x = q.front(); q.pop();` |
| 빈 큐 추출 | NoSuchElementException | 정의되지 않은 동작 |
| 단계별 처리 | `repeat(q.size) { ... }` (인자 1회 계산) | `int sz = q.size();` 후 `for` |
| 좌표 저장 | `ArrayDeque<Int>()`에 `r * m + c` | `queue<pair<int, int>>` |

## 7. 퀴즈

**Q1.** `queue<int>`에 `push(1)`, `push(2)`, `push(3)`, `pop()`, `push(4)`를 실행한 뒤 `front()`, `back()`, `size()`는 무엇입니까?

<details><summary>정답</summary>

`front()`는 2, `back()`은 4, `size()`는 3입니다. `pop()`은 가장 먼저 추가한 1을 제거합니다.

</details>

**Q2.** 1~5가 순서대로 든 큐에서 `q.push(q.front()); q.pop();`을 2회 실행한 뒤 `front()`는 무엇입니까?

<details><summary>정답</summary>

3입니다. 2회 회전 후 큐는 앞에서부터 3, 4, 5, 1, 2입니다.

</details>

**Q3.** 2절 코드에서 `int sz = q.size();` 대신 반복 조건을 `i < q.size()`로 작성하면 반복 횟수는 어떻게 됩니까?

<details><summary>정답</summary>

반복이 종료되지 않습니다. 반복마다 원소 1개를 제거하고 2개를 추가하므로 `q.size()`가 i와 같은 속도로 증가합니다. 퀴즈 검증은 100회 상한에 도달하는 것으로 확인합니다. 크기를 변수에 저장하면 2회 반복 후 큐는 10, 11, 20, 21입니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `vector.erase(v.begin())`으로 추출 | 추출마다 뒤 원소 전체 이동 | `queue` |
| `int x = q.pop();` | 컴파일 오류 (`rvalue of type 'void'`) | `front()` 조회 후 `pop()` |
| 빈 큐에서 `front()` | 정의되지 않은 동작 | `empty()` 검사 |
| 반복 조건에 `q.size()` 직접 사용 | 반복 중 추가한 원소까지 처리 | 반복 전 크기를 변수에 저장 |
| `q[i]`로 원소 조회 | 컴파일 오류 (`does not provide a subscript operator`) | `deque` |

## 9. BOJ 문제: 필수 3

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x06 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [10845](https://www.acmicpc.net/problem/10845) | 큐 | 필수 | `queue<int>`, `empty()` 검사 후 `front()`, `back()` |
| [18258](https://www.acmicpc.net/problem/18258) | 큐 2 | 필수 | 빠른 입출력, `'\n'` |
| [2164](https://www.acmicpc.net/problem/2164) | 카드2 | 필수 | `queue<int>` 회전 `push(front())`, `pop()` |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 10845 | | | |
| 18258 | | | |
| 2164 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 필수 3문제 제출 | 2026-12-20 | 학습자 |
| [레슨 05. 0x07 덱](05-0x07-deque.md) | 2026-12-20 | 학습자 |
