# 레슨 03. 0x18 그래프

> **요약** (기준일 2026-11-29)
>
> - 그래프는 인접 리스트 `vector<vector<int>> adj(n + 1)`로 저장하고 정점 번호 1..n 사용
> - BFS는 큐에 넣을 때 방문 표시, 연결 요소 수는 방문하지 않은 정점마다 BFS 1회
> - 2단계 격자 BFS와 같은 코드 구조이고 이웃 계산만 `dx`, `dy` 대신 `adj[cur]` 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 인접 리스트 메모리 | O(V + E) | 인접 행렬 O(V^2) |
> | BFS, 연결 요소 시간 | O(V + E) | 인접 행렬 사용 시 O(V^2) |
> | 템플릿 단위 테스트 | `graph_test.cpp` 통과, 검사 함수 3개 | 그림 03의 인접 리스트, 거리 검증 |
> | 예제 채점 케이스 | 3개 (`example.graph.reach`) | 최소 1, 경계 1, 무작위 1 |
> | BOJ 문제 | 필수 6, 권장 3 | 응용 4문제는 선택 |
>
> **다음 작업**: 그림 03 그래프에서 시작 정점을 4로 바꾸어 `dist[1..6]`을 계산하십시오.

![인접 리스트와 BFS 거리](../images/03-graph.svg)

## 1. 그래프 표현: 인접 행렬과 인접 리스트

**1-1. 그래프는 정점과 간선의 집합이고 간선 방향과 가중치 여부로 종류를 구분합니다.** 원문은 [0x18 그래프](https://blog.encrypted.gg/1016)입니다. 무방향 간선 1개는 인접 리스트에 원소 2개(u의 목록에 v, v의 목록에 u)로 저장합니다.

| 용어 | 정의 |
| --- | --- |
| 차수 | 정점에 연결된 간선 수 |
| 연결 그래프 | 모든 정점 쌍 사이에 경로가 있는 그래프 |
| 연결 요소 | 서로 경로가 있는 정점의 최대 집합 |
| 사이클 | 시작 정점과 끝 정점이 같은 경로 |
| 자기 간선, 중복 간선 | 같은 정점을 잇는 간선, 같은 정점 쌍을 잇는 간선 2개 이상 |

**1-2. 정점 수가 많으면 인접 리스트를 사용합니다.** 인접 행렬은 두 정점의 연결 여부를 O(1)에 확인하지만 메모리가 V^2에 비례합니다. 정점 100,000개의 `int` 인접 행렬은 원소 10^10개, 40,000,000,000바이트입니다.

| 표현 | 메모리 | 연결 여부 확인 | 인접 정점 순회 |
| --- | --- | --- | --- |
| 인접 행렬 `vector<vector<int>> m(n + 1, vector<int>(n + 1))` | O(V^2) | O(1) | O(V) |
| 인접 리스트 `vector<vector<int>> adj(n + 1)` | O(V + E) | O(차수) | O(차수) |

## 2. 그래프 BFS와 DFS: 방문 표시 시점

**2-1. 그래프 BFS는 2단계 격자 BFS와 같은 순서로 동작합니다.** 시작 정점을 큐에 넣고 방문 표시한 뒤, 큐에서 추출한 정점의 인접 정점 중 방문하지 않은 정점을 큐에 넣습니다. 큐에 넣을 때 방문 표시하면 각 정점의 큐 삽입은 1회입니다.

**2-2. 스택 DFS의 방문 순서는 재귀 DFS와 다를 수 있습니다.** 그림 03 그래프에서 1번 정점부터 재귀 DFS는 1, 2, 4, 3, 5 순서로 방문합니다. 스택에 넣을 때 방문 표시하는 스택 DFS는 1, 3, 4, 5, 2 순서로 추출합니다. 두 순서는 `quiz_test.cpp`에서 확인했습니다. 문제가 방문 순서 출력을 요구하면 재귀 DFS를 사용하십시오. 재귀 깊이는 경로 길이와 같고 허용 깊이는 실행 환경의 스택 크기에 따라 다릅니다.

## 3. C++ STL 사용 기준: vector, queue, stack

**3-1. 이 강의에서 사용하는 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `vector<vector<int>> adj(n + 1);` | 정점 0..n의 빈 목록 생성 |
| `adj[u].push_back(v);` | 간선 추가, 무방향이면 `adj[v].push_back(u)` 추가 |
| `vector<int> dist(n + 1, -1);` | 거리 배열, 미방문 -1 |
| `vector<bool> visited(n + 1);` | 방문 배열, 초깃값 false |
| `queue<int> q; q.push(x); q.front(); q.pop();` | BFS 큐 |
| `vector<int> st; st.push_back(x); st.back(); st.pop_back();` | DFS 스택 |
| `sort(adj[i].begin(), adj[i].end());` | 방문 순서를 정점 번호 순으로 고정 |
| `for (int nxt : adj[cur])` | 인접 정점 순회 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `adj(n)` 생성 후 `adj[n]` 접근 | 범위 밖 접근, 정의되지 않은 동작 | `adj(n + 1)` |
| `adj.at(n)` 범위 밖 접근 | `std::out_of_range` 예외 | 디버깅에만 사용 |
| `for (auto list : adj)` | 목록마다 `vector` 복사 | `for (auto& list : adj)` |
| 정점 수만큼 전역 배열 `vector<int> adj[100005]` | 테스트 케이스마다 초기화 필요 | 케이스마다 지역 `vector` 생성 |

## 4. 템플릿: 인접 리스트, BFS 거리, 연결 요소

**4-1. 템플릿은 [`template/graph.hpp`](../src/main/cpp/template/graph.hpp)에 있습니다.** 테스트 [`graph_test.cpp`](../src/test/cpp/template/graph_test.cpp)는 그림 03의 인접 리스트, 거리 배열, 연결 요소 수, 간선 없는 그래프, 가중치 그래프 원소 형식을 검사합니다.

```cpp
inline std::vector<int> bfsDistance(const Graph& adj, int start) {
    std::vector<int> dist(adj.size(), -1);
    std::queue<int> q;
    dist[start] = 0;
    q.push(start);
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        for (int nxt : adj[cur]) {
            if (dist[nxt] != -1) continue;
            dist[nxt] = dist[cur] + 1;
            q.push(nxt);
        }
    }
    return dist;
}
```

| 이름 | 반환 | 시간 복잡도 |
| --- | --- | --- |
| `undirectedGraph(n, edges)` | 무방향 인접 리스트 `Graph`, 크기 n + 1 | O(V + E) |
| `bfsDistance(adj, start)` | 간선 수 거리, 도달 불가 -1 | O(V + E) |
| `countComponents(adj)` | 연결 요소 수 | O(V + E) |
| `weightedDirectedGraph(n, edges)` | 원소 `{도착 정점, 비용}` 인접 리스트 `WGraph`, 레슨 09에서 사용 | O(V + E) |
| `INF` | `LLONG_MAX / 4`, 레슨 08, 09의 무한대 | 해당 없음 |

**4-2. `for (auto [u, v] : edges)`는 C++17 구조적 바인딩입니다.** `pair`, `tuple`, 구조체의 원소에 이름을 붙이므로 `e.first`, `get<0>(e)`보다 읽기 쉽습니다.

## 5. 예제 문제: 연결 요소와 BFS 거리

**5-1. 문제는 직접 작성한 예제입니다.** 무방향 그래프의 연결 요소 수와 시작 정점 S에서 각 정점까지의 최소 간선 수를 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 정점 수 N, 간선 수 M, 시작 정점 S (1 ≤ N ≤ 100,000, 0 ≤ M ≤ 200,000) |
| 입력 M줄 | 간선 u v, 자기 간선과 중복 간선 포함 가능 |
| 출력 1줄 | 연결 요소 수 |
| 출력 2줄 | 정점 1..N의 거리, 공백 구분, 도달 불가 -1 |

**5-2. 풀이는 [`example/graph/reach.cpp`](../src/main/cpp/example/graph/reach.cpp)에 있습니다.** 연결 요소 BFS와 거리 BFS를 별도 배열로 실행합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.graph.reach/1.in) | 최소 크기 | N = 1, M = 0 |
| [`2.in`](../src/test/resources/judge/example.graph.reach/2.in) | 경계값 | 자기 간선 2개, 중복 간선, 고립 정점, 시작 정점 3 |
| [`3.in`](../src/test/resources/judge/example.graph.reach/3.in) | 무작위 | N = 2,000, M = 2,500, 연결 요소 196개 |

## 6. Kotlin 비교: 리스트 배열과 큐

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 인접 리스트 | `Array(n + 1) { mutableListOf<Int>() }` | `vector<vector<int>> adj(n + 1);` |
| 간선 추가 | `adj[u].add(v)` | `adj[u].push_back(v);` |
| 큐 | `ArrayDeque<Int>()`, `addLast`, `removeFirst()` | `queue<int>`, `push`, `front()` 후 `pop()` |
| 방문 배열 | `BooleanArray(n + 1)` | `vector<bool> visited(n + 1);` |
| 거리 배열 | `IntArray(n + 1) { -1 }` | `vector<int> dist(n + 1, -1);` |
| 간선 분해 | `for ((u, v) in edges)` | `for (auto [u, v] : edges)` |
| 범위 밖 접근 | `ArrayIndexOutOfBoundsException` | 정의되지 않은 동작, `at()`만 예외 |

## 7. 퀴즈

**Q1.** 정점 6개, 무방향 간선 5개 그래프를 `undirectedGraph`로 만들면 인접 리스트 원소 수의 합은 몇 개입니까?

<details><summary>정답</summary>

10개입니다. 무방향 간선 1개는 양쪽 정점의 목록에 1개씩 저장됩니다. 그림 03의 "원소 수 합 10"과 같습니다.

</details>

**Q2.** 정점 100,000개의 인접 행렬을 `int`로 만들면 데이터 크기는 몇 바이트입니까?

<details><summary>정답</summary>

40,000,000,000바이트입니다. 원소 10^10개 × 4바이트이고 계산식은 `100'000LL * 100'000 * sizeof(int)`입니다. `100000 * 100000`을 `int`로 계산하면 범위를 초과하여 정의되지 않은 동작입니다. 이 크기는 메모리에 저장할 수 없으므로 인접 리스트를 사용합니다.

</details>

**Q3.** 정점 4개가 모두 서로 연결된 그래프에서 1번 정점부터 BFS를 실행합니다. 방문 표시를 큐에 넣을 때 하는 경우와 큐에서 추출할 때 하는 경우의 큐 삽입 횟수는 각각 몇 회입니까?

<details><summary>정답</summary>

4회와 7회입니다. 추출할 때 표시하면 아직 추출되지 않은 정점이 다른 정점의 이웃으로 다시 삽입됩니다. 간선이 많은 그래프에서는 삽입 횟수가 간선 수에 비례하여 증가합니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 무방향 간선을 한 방향만 추가 | 반대 방향 정점 도달 불가, 거리 -1 | `adj[u].push_back(v)`, `adj[v].push_back(u)` |
| `adj(n)` 생성 후 정점 n 사용 | 정의되지 않은 동작, `at()` 사용 시 `out_of_range` | `adj(n + 1)` |
| 큐에서 추출할 때 방문 표시 | 같은 정점 중복 삽입, K4에서 7회 | 큐에 넣을 때 표시 |
| 스택 DFS 순서를 재귀 DFS 순서로 가정 | 그림 03에서 1, 3, 4, 5, 2 출력 (재귀 1, 2, 4, 3, 5) | 순서 출력 문제는 재귀 DFS |

## 9. BOJ 연습 문제: 필수 6, 권장 3

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x18.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [11724](https://www.acmicpc.net/problem/11724) | 연결 요소의 개수 | 필수 | `countComponents` 템플릿 |
| [1260](https://www.acmicpc.net/problem/1260) | DFS와 BFS | 필수 | `sort(adj[i])`, 재귀 함수, `queue<int>` |
| [2606](https://www.acmicpc.net/problem/2606) | 바이러스 | 필수 | `bfsDistance`, `count_if` |
| [5567](https://www.acmicpc.net/problem/5567) | 결혼식 | 필수 | `bfsDistance`, `count_if` |
| [11403](https://www.acmicpc.net/problem/11403) | 경로 찾기 | 필수 | 인접 행렬 `vector<vector<int>>`, 정점마다 BFS |
| [2660](https://www.acmicpc.net/problem/2660) | 회장뽑기 | 필수 | 정점마다 `bfsDistance`, `max_element` |
| [1389](https://www.acmicpc.net/problem/1389) | 케빈 베이컨의 6단계 법칙 | 권장 | 정점마다 `bfsDistance`, `accumulate` |
| [1325](https://www.acmicpc.net/problem/1325) | 효율적인 해킹 | 권장 | 방향 인접 리스트, `vector<bool>` 재사용, `'\n'` 출력 |
| [6118](https://www.acmicpc.net/problem/6118) | 숨바꼭질 | 권장 | `bfsDistance`, `max_element`, `count` |

| 응용 문제 | 제목 |
| --- | --- |
| [1707](https://www.acmicpc.net/problem/1707) | 이분 그래프 |
| [2617](https://www.acmicpc.net/problem/2617) | 구슬 찾기 |
| [1043](https://www.acmicpc.net/problem/1043) | 거짓말 |
| [5214](https://www.acmicpc.net/problem/5214) | 환승 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 6문제, 권장 3문제 저장소 채점, BOJ 제출 | 2027-02-28 | 학습자 |
| [레슨 04. 0x19 트리](04-0x19-tree.md) | 2027-02-28 | 학습자 |
