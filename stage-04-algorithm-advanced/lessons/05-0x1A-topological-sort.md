# 레슨 05. 0x1A 위상 정렬

> **요약** (기준일 2026-11-29)
>
> - 위상 정렬은 진입 차수 0인 정점을 큐에서 추출하고 나가는 간선을 제거하는 반복
> - 처리한 정점 수가 n보다 작으면 사이클이 있고 템플릿은 `std::nullopt` 반환
> - 위상 정렬 순서로 값을 갱신하면 DAG 위의 DP(부록 E 위상 정렬 DP)로 확장
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 시간 복잡도 | O(V + E) | 정점마다 진입 차수 전체 검사 시 O(V^2) |
> | 템플릿 단위 테스트 | `topological_sort_test.cpp` 통과, 검사 함수 3개 | 그림 05의 순서, 사이클 2건 검증 |
> | 예제 채점 케이스 | 4개 (`example.topo.semester`) | 최소 1, 사이클 1, 경계 1, 무작위 DAG 1 |
> | BOJ 문제 | 필수 3, 권장 0 | 응용 4문제는 선택 |
>
> **다음 작업**: 그림 05 DAG에 간선 6 → 2를 추가한 뒤 진입 차수 표를 다시 작성하십시오.

![위상 정렬 진입 차수 감소 순서](../images/05-topological-sort.svg)

## 1. 위상 정렬: 간선 방향을 지키는 정점 순서

**1-1. 위상 정렬은 모든 간선 u → v에 대해 u가 v보다 앞에 오도록 정점을 나열한 순서입니다.** 원문은 [0x1A 위상 정렬](https://blog.encrypted.gg/1020)입니다. 선수 과목, 작업 의존 관계, 빌드 순서처럼 선행 조건이 있는 문제에 사용합니다.

**1-2. 사이클이 있는 방향 그래프는 위상 정렬 순서가 없습니다.** 사이클 a → b → a에서 a는 b보다 앞이어야 하고 동시에 뒤여야 합니다. 사이클이 없는 방향 그래프를 DAG(Directed Acyclic Graph)라고 합니다.

**1-3. 위상 정렬 순서는 여러 개일 수 있습니다.** 진입 차수 0인 정점이 동시에 2개 이상이면 추출 순서에 따라 결과가 달라집니다. 그림 05 DAG에서 1, 6, 2, 3, 4, 5와 6, 1, 2, 3, 4, 5는 모두 유효한 순서입니다.

## 2. 진입 차수 방식: 큐와 사이클 판정

**2-1. 진입 차수는 정점으로 들어오는 간선 수입니다.** 진입 차수 0인 정점은 선행 조건이 없으므로 먼저 처리합니다. 처리한 정점의 나가는 간선을 제거하면 다음 정점의 진입 차수가 감소합니다.

| 순서 | 작업 |
| --- | --- |
| 1 | 간선 입력 시 `indegree[v]++` |
| 2 | 진입 차수 0인 정점 전체를 큐에 삽입 |
| 3 | 큐에서 정점을 추출하여 결과에 추가 |
| 4 | 추출한 정점의 인접 정점마다 진입 차수 1 감소, 0이 되면 큐에 삽입 |
| 5 | 큐가 빌 때까지 3~4 반복, 결과 크기가 n보다 작으면 사이클 |

**2-2. 사이클 안의 정점은 진입 차수가 0이 되지 않습니다.** 그림 05 DAG에 간선 5 → 2를 추가하면 처리 정점은 1, 6, 3의 3개이고 2, 4, 5는 큐에 들어가지 않습니다.

## 3. C++ STL 사용 기준: queue, optional, 최소 힙

**3-1. 이 강의에서 사용하는 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `vector<vector<int>> adj(n + 1); vector<int> indegree(n + 1);` | 인접 리스트, 진입 차수 |
| `adj[u].push_back(v); indegree[v]++;` | 방향 간선 1개 |
| `if (--indegree[nxt] == 0) q.push(nxt);` | 전위 감소 후 0이면 큐 삽입 |
| `optional<vector<int>>` | 순서 또는 "순서 없음"(`nullopt`) 반환 |
| `if (auto order = topologicalSort(n, edges))` | 값이 있을 때만 블록 실행, `*order`로 사용 |
| `priority_queue<int, vector<int>, greater<int>>` | 진입 차수 0인 정점 중 번호가 작은 정점 우선 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `nullopt`인 `optional`에 `*opt` | 정의되지 않은 동작 | `has_value()` 검사 |
| `nullopt`인 `optional`에 `opt.value()` | `std::bad_optional_access` 예외 | `has_value()` 검사 |
| 번호 순서 규칙 문제에 `queue` 사용 | 그림 05에서 1, 6, 2, 3, 4, 5 출력 | 최소 힙, 결과 1, 2, 3, 4, 6, 5 |

## 4. 템플릿: 위상 정렬과 사이클 판정

**4-1. 템플릿은 [`template/topological_sort.hpp`](../src/main/cpp/template/topological_sort.hpp)에 있습니다.** 테스트 [`topological_sort_test.cpp`](../src/test/cpp/template/topological_sort_test.cpp)는 그림 05의 순서, 사이클 2건(간선 5 → 2 추가, 자기 간선), 간선 없는 그래프를 검사합니다.

```cpp
inline std::optional<std::vector<int>> topologicalSort(int n, const std::vector<std::pair<int, int>>& edges) {
    std::vector<std::vector<int>> adj(n + 1);
    std::vector<int> indegree(n + 1);
    for (auto [u, v] : edges) {
        adj[u].push_back(v);
        indegree[v]++;
    }
    std::queue<int> q;
    for (int v = 1; v <= n; v++)
        if (indegree[v] == 0) q.push(v);
    std::vector<int> order;
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        order.push_back(cur);
        for (int nxt : adj[cur])
            if (--indegree[nxt] == 0) q.push(nxt);
    }
    if ((int)order.size() != n) return std::nullopt;
    return order;
}
```

| 항목 | 값 |
| --- | --- |
| 입력 | 정점 수 n, 간선 `{u, v}` 목록 (u가 v보다 앞) |
| 반환 | 위상 정렬 순서, 사이클이 있으면 `std::nullopt` |
| 시간 복잡도 | O(V + E), 정점마다 큐 삽입 1회, 간선마다 감소 1회 |

## 5. 예제 문제: 최소 학기

**5-1. 문제는 직접 작성한 예제입니다.** 과목 N개와 선수 관계 M개가 주어집니다. 한 학기에는 선수 과목을 모두 이수한 과목을 개수 제한 없이 수강합니다. 각 과목을 이수하는 최소 학기를 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 과목 수 N, 선수 관계 수 M (1 ≤ N ≤ 100,000, 0 ≤ M ≤ 200,000) |
| 입력 M줄 | a b: a는 b의 선수 과목, 같은 관계 중복 가능 |
| 출력 | 과목 1..N의 최소 학기, 공백 구분. 선수 관계에 사이클이 있으면 -1 |

**5-2. 풀이는 [`example/topo/semester.cpp`](../src/main/cpp/example/topo/semester.cpp)에 있습니다.** 위상 정렬 순서를 구한 뒤 순서대로 `term[v] = max(term[v], term[u] + 1)`을 갱신합니다. 위상 정렬 순서에서 u는 항상 v보다 먼저 확정되므로 갱신 1회로 충분합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.topo.semester/1.in) | 최소 크기 | N = 1, M = 0 |
| [`2.in`](../src/test/resources/judge/example.topo.semester/2.in) | 사이클 | 2 → 3 → 2 사이클, -1 출력 |
| [`3.in`](../src/test/resources/judge/example.topo.semester/3.in) | 경계값 | 중복 관계 1 → 3, 시작 과목 3개 |
| [`4.in`](../src/test/resources/judge/example.topo.semester/4.in) | 무작위 | N = 2,000, M = 6,000 DAG, 시작 과목 325개 |

## 6. Kotlin 비교: null 반환과 optional

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 진입 차수 배열 | `IntArray(n + 1)` | `vector<int> indegree(n + 1);` |
| 전위 감소 | `if (--indegree[nxt] == 0)` | `if (--indegree[nxt] == 0)` |
| 사이클 결과 표현 | 반환 타입 `List<Int>?`, null | 반환 타입 `optional<vector<int>>`, `nullopt` |
| 결과 사용 | `order ?: return`, null 검사 강제 | `if (order)` 후 `*order`, 검사 누락 시 정의되지 않은 동작 |
| 번호 순서 규칙 | `PriorityQueue<Int>()` | `priority_queue<int, vector<int>, greater<int>>` |
| 결과 출력 | `order.joinToString(" ")` | 반복문과 `' '` 출력 |

## 7. 퀴즈

**Q1.** 그림 05 DAG에 템플릿을 실행한 결과 순서는 무엇입니까?

<details><summary>정답</summary>

1, 6, 2, 3, 4, 5입니다. 시작 시 진입 차수 0인 정점은 1과 6이고 번호 순서로 큐에 들어갑니다.

</details>

**Q2.** 그림 05 DAG에 간선 5 → 2를 추가하면 큐에서 추출되는 정점은 몇 개이고 템플릿의 반환값은 무엇입니까?

<details><summary>정답</summary>

3개(1, 6, 3)이고 반환값은 `std::nullopt`입니다. 정점 2는 간선 1 → 2와 5 → 2로 진입 차수가 2이고, 1을 처리해도 1이 남습니다. 2, 4, 5는 사이클 2 → 4 → 5 → 2 위에 있어 진입 차수가 0이 되지 않습니다.

</details>

**Q3.** 그림 05 DAG에서 1, 3, 2, 4, 6, 5는 유효한 위상 정렬 순서입니까?

<details><summary>정답</summary>

유효합니다. 6개 간선 모두 시작 정점이 끝 정점보다 앞에 있습니다. 위상 정렬 순서는 1개로 정해지지 않으므로 문제에 출력 순서 규칙이 있는지 확인하십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 사이클 판정 없이 결과 출력 | 사이클 정점이 빠진 순서 출력 (Q2에서 1, 6, 3) | `order.size() != n`이면 사이클 |
| 진입 차수를 나가는 간선 수로 계산 | 그림 05에서 시작 정점을 5로 오판 | 간선 입력 시 `indegree[v]++` |
| 번호 순서 규칙 문제에 `queue` 사용 | 1, 6, 2, 3, 4, 5 출력 (규칙상 1, 2, 3, 4, 6, 5) | `priority_queue<int, vector<int>, greater<int>>` |
| `nullopt` 검사 없이 `value()` 호출 | `bad_optional_access` 예외 | `if (order)` 검사 |

## 9. BOJ 연습 문제: 필수 3, 권장 0

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x1A.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [2252](https://www.acmicpc.net/problem/2252) | 줄 세우기 | 필수 | `topologicalSort` 템플릿 |
| [2623](https://www.acmicpc.net/problem/2623) | 음악프로그램 | 필수 | `topologicalSort`의 `nullopt` 결과, 인접한 두 원소 간선 |
| [21276](https://www.acmicpc.net/problem/21276) | 계보 복원가 호석 | 필수 | `map<string, int>` 이름 번호, `sort` |

| 응용 문제 | 제목 |
| --- | --- |
| [1766](https://www.acmicpc.net/problem/1766) | 문제집 |
| [2056](https://www.acmicpc.net/problem/2056) | 작업 |
| [1005](https://www.acmicpc.net/problem/1005) | ACM Craft |
| [2637](https://www.acmicpc.net/problem/2637) | 장난감 조립 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 3문제 저장소 채점, BOJ 제출 | 2027-03-07 | 학습자 |
| [레슨 06. 부록 D Union-Find](06-appendix-d-union-find.md) | 2027-03-07 | 학습자 |
