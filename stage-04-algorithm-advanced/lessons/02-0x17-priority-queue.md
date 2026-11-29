# 레슨 02. 0x17 우선순위 큐

> **요약** (기준일 2026-11-29)
>
> - C++ `priority_queue`의 기본 순서는 최대 힙이고 최소 힙은 세 번째 템플릿 인자 `greater<int>`로 선언
> - 비교자 `cmp(a, b)`가 true이면 a를 b보다 나중에 추출하므로 같은 비교자의 `sort` 결과와 추출 순서가 반대
> - 반복자가 없으므로 정렬 순서 출력은 `top()`과 `pop()` 반복으로 처리
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | `push`, `pop` | O(log N) | 정렬 `vector` 삽입 O(N) |
> | `top` | O(1) | `*max_element` O(N) |
> | 템플릿 단위 테스트 | `priority_queues_test.cpp` 통과, 검사 함수 3개 | 그림 02의 내부 배열 5단계 검증 |
> | 예제 채점 케이스 | 3개 (`example.pq.emergency`) | 최소 1, 경계 1, 무작위 2만 줄 1 |
> | BOJ 문제 | 필수 4, 권장 2 | 응용 2문제는 선택 |
>
> **다음 작업**: 그림 02의 최종 힙에서 `pop()`을 1회 실행한 뒤의 내부 배열을 계산하십시오.

![최소 힙 push 과정](../images/02-priority-queue.svg)

## 1. 힙: 완전 이진 트리와 배열 표현

**1-1. 최소 힙은 모든 노드의 값이 자식 노드의 값 이하인 완전 이진 트리입니다.** 원문은 [0x17 우선순위 큐](https://blog.encrypted.gg/1015)입니다. 루트가 최솟값이므로 조회는 O(1)입니다. 형제 노드 사이의 순서는 정하지 않습니다.

**1-2. 완전 이진 트리는 배열 1개로 저장합니다.** 0 기준 인덱스 i의 부모는 (i - 1) / 2, 자식은 2i + 1과 2i + 2입니다. `priority_queue`의 내부 컨테이너는 `vector`이고 원소는 이 배열 규칙으로 저장됩니다. 삽입과 제거는 `push_heap`, `pop_heap`으로 처리됩니다. 그림 02의 배열 상태 5단계는 테스트에서 protected 멤버 `c`를 읽어 확인했습니다.

| 연산 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `push(x)` | 배열 끝에 추가 후 부모보다 우선이면 교환 반복 | O(log N) |
| `pop()` | 루트 제거, 마지막 원소를 루트로 이동 후 우선인 자식과 교환 반복 | O(log N) |
| `top()` | 루트 반환 | O(1) |
| 임의 원소 삭제 | 지원 없음 | 해당 없음 |

**1-3. 임의 원소 삭제가 필요하면 레슨 01의 `multiset`을 사용합니다.** `multiset`은 최솟값 `begin()`, 최댓값 `prev(end())`, 임의 원소 `erase(find(x))`를 모두 지원합니다. 최솟값과 최댓값만 반복 추출하면 `priority_queue`가 구현이 짧습니다.

## 2. 비교자 규칙: true이면 나중에 추출

**2-1. `priority_queue`의 `top()`은 비교자 기준으로 "가장 큰" 원소입니다.** 기본 비교자 `less<int>`에서 가장 큰 원소는 최댓값이고, `greater<int>`에서 가장 큰 원소는 최솟값입니다. 비교자 `cmp(a, b)`가 true이면 a의 우선순위가 b보다 낮습니다.

| 비교자 | `sort` 결과 | `priority_queue` 추출 순서 |
| --- | --- | --- |
| `less<int>` (기본) | 오름차순 | 큰 값부터 |
| `greater<int>` | 내림차순 | 작은 값부터 |
| `a.first < b.first` 구조체 | `first` 오름차순 | `first` 큰 값부터 |

**2-2. 다중 기준 비교자는 첫 기준이 다를 때 첫 기준만 비교하고, 같을 때 둘째 기준을 비교합니다.** 4절 템플릿 `TaskOrder`는 우선순위가 큰 원소를 먼저, 우선순위가 같으면 도착 순서가 작은 원소를 먼저 추출합니다. 비교자는 strict weak ordering을 만족해야 하고 `<=`를 사용하면 정의되지 않은 동작입니다.

## 3. C++ STL 사용 기준: priority_queue, greater, 비교 구조체

**3-1. 이 강의에서 사용하는 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `priority_queue<int> pq;` | 최대 힙 |
| `priority_queue<int, vector<int>, greater<int>> pq;` | 최소 힙 |
| `priority_queue<pair<int, int>> pq;` | `first` 큰 값 우선, 같으면 `second` 큰 값 우선 |
| `priority_queue<T, vector<T>, Cmp> pq;` | 구조체 `Cmp`의 `operator()` 기준 |
| `pq.push(x);`, `pq.top()`, `pq.pop();` | 삽입, 조회, 제거 |
| `pq.empty()`, `pq.size()` | 빈 큐 검사, 원소 수 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `int x = pq.pop();` | 컴파일 오류, `pop()` 반환형 `void` | `int x = pq.top(); pq.pop();` |
| `for (int x : pq)` | 컴파일 오류, `begin()` 없음 | `top()`, `pop()` 반복 |
| 빈 큐에 `top()`, `pop()` | 정의되지 않은 동작 | `empty()` 검사 |
| 비교자에 `<=` 사용 | strict weak ordering 위반, 정의되지 않은 동작 | `<` 또는 `>` |

## 4. 템플릿: 최소 힙, 최대 힙, 다중 기준

**4-1. 템플릿은 [`template/priority_queues.hpp`](../src/main/cpp/template/priority_queues.hpp)에 있습니다.** 테스트 [`priority_queues_test.cpp`](../src/test/cpp/template/priority_queues_test.cpp)는 그림 02의 내부 배열 5단계, 최대 힙 추출 순서, 다중 기준 추출 순서를 검사합니다.

```cpp
using MaxHeap = std::priority_queue<int>;
using MinHeap = std::priority_queue<int, std::vector<int>, std::greater<int>>;

// {우선순위, 도착 순서}: 우선순위 큰 값 우선, 같으면 도착 순서 작은 값 우선
struct TaskOrder {
    bool operator()(const std::pair<int, int>& a, const std::pair<int, int>& b) const {
        if (a.first != b.first) return a.first < b.first;
        return a.second > b.second;
    }
};
```

| 이름 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `MaxHeap`, `MinHeap` | 최대 힙, 최소 힙 타입 별칭 | `push`, `pop` O(log N) |
| `TaskHeap` | `TaskOrder` 비교자를 사용한 `pair<int, int>` 큐 | `push`, `pop` O(log N) |
| `drain(pq)` | 복사본을 비우며 추출 순서 반환 | O(N log N) |

**4-2. 원소가 값 2개이면 `pair`의 기본 비교를 먼저 검토합니다.** 두 기준이 모두 큰 값 우선이면 `priority_queue<pair<int, int>>`로 충분합니다. 기준별 방향이 다르면 비교 구조체를 작성하거나 한 기준에 음수를 저장합니다. 음수 저장은 값이 `INT_MIN`이면 부호 반전이 범위를 초과하므로 값 범위를 확인하십시오.

## 5. 예제 문제: 응급실 대기열

**5-1. 문제는 직접 작성한 예제입니다.** 환자가 도착하면 대기열에 추가하고, 진료 명령마다 위험도가 가장 높은 환자를 진료합니다. 위험도가 같으면 먼저 도착한 환자를 진료합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 명령 수 Q (1 ≤ Q ≤ 100,000) |
| 입력 Q줄 | `1 s`: 위험도 s 환자 도착 (1 ≤ s ≤ 10^9), `2`: 진료 |
| 환자 번호 | 도착 순서, 1부터 시작 |
| 출력 | `2`마다 진료한 환자 번호 1줄, 대기 환자가 없으면 0 |

**5-2. 풀이는 [`example/pq/emergency.cpp`](../src/main/cpp/example/pq/emergency.cpp)에 있습니다.** 원소는 `{위험도, 환자 번호}`이고 비교 구조체는 템플릿 `TaskOrder`와 같은 규칙입니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.pq.emergency/1.in) | 최소 크기 | Q = 1, 빈 대기열 진료, 0 출력 |
| [`2.in`](../src/test/resources/judge/example.pq.emergency/2.in) | 경계값 | 위험도 10^9 동점, 위험도 1 동점의 도착 순서, 빈 대기열 |
| [`3.in`](../src/test/resources/judge/example.pq.emergency/3.in) | 무작위 | Q = 20,000, 위험도 1~5로 동점 다수 |

## 6. Kotlin 비교: 기본 순서가 반대

| 동작 | Kotlin (`java.util.PriorityQueue`) | C++ (`priority_queue`) |
| --- | --- | --- |
| 기본 생성 | `PriorityQueue<Int>()`, 최소 힙 | `priority_queue<int>`, 최대 힙 |
| 최소 힙 | `PriorityQueue<Int>()` | `priority_queue<int, vector<int>, greater<int>>` |
| 최대 힙 | `PriorityQueue<Int>(compareByDescending { it })` | `priority_queue<int>` |
| 추출 | `pq.poll()`, 빈 큐면 null | `pq.top()` 후 `pq.pop()`, 빈 큐면 정의되지 않은 동작 |
| 다중 기준 | `compareByDescending<IntArray> { it[0] }.thenBy { it[1] }` | 비교 구조체 `TaskOrder` |
| 내부 순서 순회 | `for (x in pq)` 가능, 정렬 순서 아님 | 반복자 없음, 컴파일 오류 |

## 7. 퀴즈

**Q1.** `priority_queue<int>`와 `priority_queue<int, vector<int>, greater<int>>`에 각각 3, 1, 2를 넣은 뒤 `top()`의 결과는 무엇입니까?

<details><summary>정답</summary>

3과 1입니다. 기본 비교자 `less<int>`는 최대 힙입니다. Kotlin `PriorityQueue<Int>()`의 `peek()`은 1이므로 언어를 바꿀 때 기본 순서를 확인하십시오.

</details>

**Q2.** 최소 힙에 5, 1, 4, 2, 3을 순서대로 `push`한 뒤 내부 배열 `c`의 순서는 무엇입니까?

<details><summary>정답</summary>

`{1, 2, 4, 5, 3}`입니다. 그림 02의 배열 상태이고 정렬 순서가 아닙니다. 정렬 순서 1, 2, 3, 4, 5는 `top()`, `pop()`을 반복하여 얻습니다.

</details>

**Q3.** 비교 구조체 `Greater`가 `a > b`를 반환합니다. `{3, 1, 2}`에 `sort(v.begin(), v.end(), Greater())`를 실행한 결과와, 같은 비교자의 `priority_queue`에 3, 1, 2를 넣은 뒤 `top()`의 결과는 무엇입니까?

<details><summary>정답</summary>

`sort` 결과는 `{3, 2, 1}`이고 `top()`은 1입니다. `sort`는 비교자가 true인 a를 앞에 두고, `priority_queue`는 비교자가 true인 a를 나중에 추출합니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 기본 `priority_queue`를 최소 힙으로 사용 | 큰 값부터 추출 | `greater<int>` |
| `int x = pq.pop();` | 컴파일 오류 | `top()` 후 `pop()` |
| `for (int x : pq)`로 출력 | 컴파일 오류 | `top()`, `pop()` 반복 |
| 빈 큐에 `top()` 호출 | 정의되지 않은 동작 | `empty()` 검사 |
| `sort` 비교자를 그대로 `priority_queue`에 사용 | 추출 순서가 `sort` 결과의 역순 | 2-1 표 기준으로 방향 확인 |

## 9. BOJ 연습 문제: 필수 4, 권장 2

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x17.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [11286](https://www.acmicpc.net/problem/11286) | 절댓값 힙 | 필수 | `pair<int, int>`, `greater<>`, `abs` |
| [1715](https://www.acmicpc.net/problem/1715) | 카드 정렬하기 | 필수 | `priority_queue<long long, vector<long long>, greater<>>` |
| [1927](https://www.acmicpc.net/problem/1927) | 최소 힙 | 필수 | `MinHeap`, `'\n'` 출력, `cin.tie(nullptr)` |
| [2075](https://www.acmicpc.net/problem/2075) | N번째 큰 수 | 필수 | `MinHeap`, `pq.size()`, 입력 N^2개 빠른 입력 |
| [11279](https://www.acmicpc.net/problem/11279) | 최대 힙 | 권장 | 기본 `priority_queue<int>` |
| [13975](https://www.acmicpc.net/problem/13975) | 파일 합치기 3 | 권장 | `long long` 최소 힙, 테스트 케이스마다 새 큐 |

| 응용 문제 | 제목 |
| --- | --- |
| [1655](https://www.acmicpc.net/problem/1655) | 가운데를 말해요 |
| [1781](https://www.acmicpc.net/problem/1781) | 컵라면 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 4문제, 권장 2문제 저장소 채점, BOJ 제출 | 2027-02-28 | 학습자 |
| [레슨 03. 0x18 그래프](03-0x18-graph.md) | 2027-02-28 | 학습자 |
