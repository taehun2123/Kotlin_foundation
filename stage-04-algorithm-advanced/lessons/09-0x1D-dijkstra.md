# 레슨 09. 0x1D 다익스트라 알고리즘

> **요약** (기준일 2026-11-29)
>
> - 다익스트라는 음수 간선이 없는 그래프에서 시작 정점 1개 기준 최단 거리를 O(E log E)에 계산
> - 우선순위 큐 원소는 `pair<long long, int>` `{거리, 정점}`, 비교자는 `greater<>`, 추출한 거리가 `dist`와 다르면 처리 생략
> - 거리 벡터는 `long long`, 경로는 `pre` 벡터를 도착점에서 역추적한 뒤 `reverse`
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 시간 복잡도 | O(E log E) | 플로이드 O(V^3) |
> | 그림 09 큐 추출 횟수 | 8회 (처리 5, 생략 3) | 생략 검사 제거 시 8회 모두 처리 |
> | 템플릿 단위 테스트 | `dijkstra_test.cpp` 통과, 검사 함수 3개 | 거리 999,000,000,000 포함 |
> | 예제 채점 케이스 | 3개 (`example.dijkstra.delivery`) | 최소 1, 경계 1, 무작위 1 |
> | BOJ 문제 | 필수 4, 권장 1 | 응용 9문제는 선택 |
>
> **다음 작업**: 그림 09 그래프에서 간선 1 → 3의 비용을 2로 바꾸어 추출 순서 표를 다시 작성하십시오.

![다익스트라 추출 순서와 거리 갱신](../images/09-dijkstra.svg)

## 1. 다익스트라 알고리즘: 가장 가까운 정점부터 확정

**1-1. 다익스트라 알고리즘은 아직 확정하지 않은 정점 중 거리가 가장 짧은 정점을 확정하고 그 정점의 간선으로 거리를 갱신하는 반복입니다.** 원문은 [0x1D 다익스트라 알고리즘](https://blog.encrypted.gg/1037)입니다. 간선 비용이 0 이상이면 확정된 정점의 거리는 이후에 감소하지 않습니다.

**1-2. 음수 간선이 있으면 1-1의 전제가 성립하지 않습니다.** 확정한 정점보다 나중에 처리한 경로가 음수 간선으로 더 짧아질 수 있습니다. 음수 간선 그래프에는 플로이드 알고리즘(레슨 08) 또는 벨만-포드 알고리즘(이 저장소 범위 밖)을 사용합니다.

## 2. 우선순위 큐 구현: 이전 거리 항목 생략

**2-1. 거리를 갱신할 때마다 `{새 거리, 정점}`을 큐에 추가합니다.** 같은 정점의 항목이 큐에 여러 개 남을 수 있습니다. 추출한 거리가 `dist[u]`와 다르면 이미 더 짧은 거리로 처리한 정점이므로 건너뜁니다.

**2-2. 그림 09에서 큐 추출은 8회이고 그중 3회가 생략입니다.** 정점 3은 거리 5와 3으로, 정점 4는 8과 5로, 정점 5는 10과 6으로 각각 2회 삽입됩니다. 거리 5 항목 2개 `{5, 3}`, `{5, 4}`는 `pair` 비교로 정점 번호가 작은 `{5, 3}`이 먼저 추출됩니다. 생략 검사를 제거해도 최종 거리는 같지만 처리 횟수가 5회에서 8회로 증가합니다. 추출 순서와 처리 횟수는 `quiz_test.cpp`에서 확인했습니다.

| 단계 | 시간 |
| --- | --- |
| 큐 삽입 | 거리 갱신 1회당 1회, 최대 E회, 각 O(log E) |
| 큐 추출 | 삽입 횟수 이하, 각 O(log E) |
| 전체 | O(E log E) |

## 3. C++ STL 사용 기준: pair 큐, greater<>, reverse

**3-1. 이 강의에서 사용하는 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `vector<vector<pair<int, int>>> adj(n + 1);` | 원소 `{도착 정점, 비용}` |
| `vector<long long> dist(n + 1, INF);` | 거리, `INF = LLONG_MAX / 4` |
| `priority_queue<pair<long long, int>, vector<pair<long long, int>>, greater<>> pq;` | 거리가 짧은 항목 우선, 거리가 같으면 정점 번호가 작은 항목 우선 |
| `auto [d, u] = pq.top(); pq.pop();` | 추출 후 구조적 바인딩 |
| `for (auto [v, w] : adj[u])` | 간선 순회 |
| `reverse(path.begin(), path.end());` | 역추적 경로 뒤집기 |

**3-2. `greater<>`는 C++14부터 사용하는 투명 비교자입니다.** 원소 타입을 생략하면 `pair<long long, int>`의 `operator>`를 사용합니다. `greater<pair<long long, int>>`와 동작이 같고 원소 타입을 바꿀 때 수정할 곳이 1곳 감소합니다.

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `greater<>` 생략 (최대 힙) | 먼 항목부터 추출, 그림 09에서 처리 9회 (정상 5회) | `greater<>` 명시 |
| 큐 원소를 `{정점, 거리}` 순서로 저장 | 정점 번호 기준 추출 | `{거리, 정점}` |
| `dist`를 `vector<int>`, INF를 `INT_MAX`로 선언 | `INF + w` 범위 초과, 정의되지 않은 동작 | `long long`, `LLONG_MAX / 4` |

## 4. 템플릿: long long 거리와 경로 복원

**4-1. 템플릿은 [`template/dijkstra.hpp`](../src/main/cpp/template/dijkstra.hpp)에 있습니다.** 테스트 [`dijkstra_test.cpp`](../src/test/cpp/template/dijkstra_test.cpp)는 그림 09의 거리와 경로, 도달 불가 정점, 비용 10^9 간선 999개 경로의 거리를 검사합니다. 인접 리스트 `WGraph`와 `INF`는 레슨 03의 `graph.hpp`에 있습니다.

```cpp
std::priority_queue<std::pair<long long, int>, std::vector<std::pair<long long, int>>, std::greater<>> pq;
dist[start] = 0;
pq.push({0, start});
while (!pq.empty()) {
    auto [d, u] = pq.top();
    pq.pop();
    if (d != dist[u]) continue;
    for (auto [v, w] : adj[u]) {
        long long nd = d + w;
        if (nd >= dist[v]) continue;
        dist[v] = nd;
        pre[v] = u;
        pq.push({nd, v});
    }
}
```

| 함수 | 반환 | 시간 복잡도 |
| --- | --- | --- |
| `dijkstra(adj, start)` | `dist`(도달 불가 `INF`), `pre`(직전 정점, 없으면 0) 쌍 | O(E log E) |
| `restorePath(pre, start, end)` | start부터 end까지 정점 목록, 도달 불가면 빈 벡터 | O(경로 길이) |

**4-2. `d + w`에서 `d`는 `long long`, `w`는 `int`이고 결과는 `long long`입니다.** 거리 벡터를 `vector<int>`로 선언하면 비용 10^9 간선 3개 경로에서 `int` 범위를 초과합니다.

## 5. 예제 문제: 가장 먼 배송지

**5-1. 문제는 직접 작성한 예제입니다.** 물류 센터 S에서 출발하는 일방통행 도로망이 주어집니다. 도달 가능한 지점 중 최단 거리가 가장 먼 지점과 그 경로를 출력합니다. 최단 거리가 같으면 번호가 작은 지점을 선택합니다. 선택한 지점의 최단 경로는 1개로 보장합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 지점 수 N, 도로 수 M (1 ≤ N ≤ 100,000, 0 ≤ M ≤ 300,000) |
| 입력 M줄 | u v w: u에서 v로 가는 비용 w 도로 (1 ≤ w ≤ 10^9) |
| 입력 마지막 줄 | 출발 지점 S |
| 출력 1줄 | 가장 먼 지점 번호, 최단 거리 |
| 출력 2줄 | S부터 그 지점까지 경로, 공백 구분 |

**5-2. 풀이는 [`example/dijkstra/delivery.cpp`](../src/main/cpp/example/dijkstra/delivery.cpp)에 있습니다.** 도달 불가 정점은 `dist[v] == INF` 검사로 제외합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.dijkstra.delivery/1.in) | 최소 크기 | N = 1, M = 0, 출발 지점 자신 출력 |
| [`2.in`](../src/test/resources/judge/example.dijkstra.delivery/2.in) | 경계값 | 비용 10^9 간선 4개 경로, 거리 4×10^9, 같은 거리 지점 6과 8, 도달 불가 지점 7 |
| [`3.in`](../src/test/resources/judge/example.dijkstra.delivery/3.in) | 무작위 | N = 3,000, M = 12,000, 비용 46,887~999,751,131 |

## 6. Kotlin 비교: 배열 원소 큐와 pair 큐

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 큐 선언 | `PriorityQueue(compareBy<LongArray> { it[0] })` | `priority_queue<pair<long long, int>, vector<...>, greater<>>` |
| 큐 원소 | `longArrayOf(거리, 정점.toLong())`, 원소마다 배열 객체 | `pair<long long, int>`, 값 타입 |
| 같은 거리 항목 순서 | 비교자에 없는 기준, 내부 배열 순서 | `pair` 비교, 정점 번호 작은 항목 우선 |
| 간선 순회 | `for ((w, v) in adj[u])` | `for (auto [v, w] : adj[u])` |
| 거리 배열 | `LongArray(n + 1) { INF }` | `vector<long long> dist(n + 1, INF);` |
| 경로 뒤집기 | `path.reverse()` | `reverse(path.begin(), path.end());` |

## 7. 퀴즈

**Q1.** 그림 09 그래프에서 정점이 확정되는 순서와 최종 `dist[1..5]`는 무엇입니까?

<details><summary>정답</summary>

확정 순서는 1, 2, 3, 4, 5이고 `dist[1..5]`는 0, 2, 3, 5, 6입니다. 정점 3은 직접 간선(5)보다 2를 경유한 경로(2 + 1 = 3)가 짧습니다.

</details>

**Q2.** 정점 100,000개, 간선 비용 최대 10^9일 때 최단 거리의 최댓값은 얼마입니까?

<details><summary>정답</summary>

99,999 × 10^9 = 99,999,000,000,000입니다. 경로의 간선 수는 최대 V - 1 = 99,999개입니다. `INT_MAX` 2,147,483,647을 초과하므로 `long long`을 사용합니다.

</details>

**Q3.** `if (d != dist[u]) continue;`를 제거하면 그림 09 그래프의 최종 거리와 처리 횟수는 어떻게 바뀝니까?

<details><summary>정답</summary>

최종 거리는 같고 처리 횟수는 5회에서 8회로 증가합니다. 이전 거리 항목을 처리해도 더 짧은 거리를 만들지 못하므로 갱신은 발생하지 않지만 간선 검사 비용이 추가됩니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 거리 벡터를 `int`, INF를 `INT_MAX`로 선언 | `INF + w` 범위 초과, 정의되지 않은 동작 | `vector<long long>`, `LLONG_MAX / 4` |
| 추출한 거리와 `dist` 비교 생략 | 이전 거리 항목 재처리, 그림 09에서 처리 8회 | `if (d != dist[u]) continue;` |
| `greater<>` 생략 | 먼 항목부터 추출, 그림 09에서 처리 9회, 정점 5를 3회 처리 | `greater<>` |
| `pre` 역추적 결과를 그대로 출력 | 도착점부터 출력 (그림 09: 5, 4, 3, 2, 1) | `reverse` |

## 9. BOJ 연습 문제: 필수 4, 권장 1

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x1D.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [1753](https://www.acmicpc.net/problem/1753) | 최단경로 | 필수 | `dijkstra` 템플릿, `INF` 출력 분기, `'\n'` 출력 |
| [11779](https://www.acmicpc.net/problem/11779) | 최소비용 구하기 2 | 필수 | `restorePath`, `path.size()` |
| [1238](https://www.acmicpc.net/problem/1238) | 파티 | 필수 | `dijkstra` 2회, 역방향 인접 리스트 |
| [1504](https://www.acmicpc.net/problem/1504) | 특정한 최단 경로 | 필수 | `dijkstra` 3회, 합계 `long long`, `min` |
| [1916](https://www.acmicpc.net/problem/1916) | 최소비용 구하기 | 권장 | `dijkstra`, `dist[end]` |

| 응용 문제 | 제목 |
| --- | --- |
| [1261](https://www.acmicpc.net/problem/1261) | 알고스팟 |
| [17835](https://www.acmicpc.net/problem/17835) | 면접보는 승범이네 |
| [20183](https://www.acmicpc.net/problem/20183) | 골목 대장 호석 - 효율성 2 |
| [24042](https://www.acmicpc.net/problem/24042) | 횡단보도 |
| [1162](https://www.acmicpc.net/problem/1162) | 도로포장 |
| [1854](https://www.acmicpc.net/problem/1854) | K번째 최단경로 찾기 |
| [5719](https://www.acmicpc.net/problem/5719) | 거의 최단 경로 |
| [13907](https://www.acmicpc.net/problem/13907) | 세금 |
| [22870](https://www.acmicpc.net/problem/22870) | 산책 (large) |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 4문제, 권장 1문제 저장소 채점, BOJ 제출 | 2027-03-07 | 학습자 |
| 14주차 완료 조건 확인: 다익스트라 템플릿 작성 | 2027-03-07 | 학습자 |
| [레슨 10. 0x1E KMP](10-0x1E-kmp.md) | 2027-03-14 | 학습자 |
