# 레슨 07. 0x1B 최소 신장 트리

> **요약** (기준일 2026-11-29)
>
> - 최소 신장 트리는 모든 정점을 잇는 간선 V - 1개의 가중치 합이 최소인 트리
> - Kruskal은 `tuple` 간선 정렬과 Union-Find, Prim은 우선순위 큐로 구현하고 두 결과의 비용은 같음
> - 비용 합은 `long long`으로 누적하고 선택 간선 수가 V - 1 미만이면 연결 불가로 판정
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | Kruskal 시간 | O(E log E) | 간선 정렬 비용 |
> | Prim 시간 | O(E log E) | 우선순위 큐 삽입 최대 2E회 |
> | 템플릿 단위 테스트 | `mst_test.cpp` 통과, 검사 함수 4개 | 두 알고리즘 결과 일치, 합계 2,999,000,000 |
> | 예제 채점 케이스 | 4개 (`example.mst.power`) | 최소 1, 연결 불가 1, `int` 초과 합계 1, 무작위 1 |
> | BOJ 문제 | 필수 5, 권장 0 | 응용 4문제는 선택 |
>
> **다음 작업**: 그림 07 그래프에서 간선 (2, 4)의 비용을 3으로 바꾸어 Kruskal 선택 간선과 합계를 다시 계산하십시오.

![Kruskal 간선 선택 과정](../images/07-mst.svg)

## 1. 신장 트리: 모든 정점을 잇는 간선 V - 1개

**1-1. 신장 트리는 연결 무방향 그래프의 모든 정점을 포함하는 부분 그래프 중 트리인 그래프입니다.** 원문은 [0x1B 최소 신장 트리](https://blog.encrypted.gg/1024)입니다. 정점이 V개이면 간선은 V - 1개이고, 간선 가중치 합이 최소인 신장 트리를 최소 신장 트리(MST)라고 합니다.

**1-2. 같은 가중치 간선이 있으면 최소 신장 트리는 여러 개일 수 있습니다.** 문제가 비용 합만 요구하면 어느 트리를 선택해도 같은 정답입니다. 선택한 간선 목록을 출력하는 문제는 동점 처리 규칙을 확인하십시오.

**1-3. 그래프가 연결되지 않으면 신장 트리가 없습니다.** 템플릿은 선택 간선 수가 V - 1에 도달하지 못하면 -1을 반환합니다.

## 2. Kruskal과 Prim: 간선 기준과 정점 기준

**2-1. Kruskal은 비용이 작은 간선부터 검사하고 사이클을 만드는 간선을 제외합니다.** 두 끝점이 이미 같은 집합이면 간선을 추가할 때 사이클이 생성됩니다. 집합 판정은 레슨 06의 `UnionFind::unite` 반환값으로 처리합니다.

**2-2. Prim은 트리에 포함된 정점에서 트리 밖으로 나가는 간선 중 비용이 가장 작은 간선을 선택합니다.** 우선순위 큐에서 추출한 간선의 도착 정점이 이미 트리에 있으면 건너뜁니다.

| 항목 | Kruskal | Prim |
| --- | --- | --- |
| 입력 형태 | 간선 목록 | 인접 리스트 |
| 핵심 자료구조 | `sort`, Union-Find | `priority_queue`, `vector<bool>` |
| 시간 복잡도 | O(E log E) | O(E log E) |
| 종료 조건 | 선택 간선 V - 1개 | 트리 정점 V개 |

## 3. C++ STL 사용 기준: tuple 정렬, greater<>

**3-1. 이 강의에서 사용하는 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `vector<tuple<int, int, int>> edges;` | 간선 `{비용, u, v}` |
| `sort(edges.begin(), edges.end());` | `tuple` 사전 순 비교, 첫 원소(비용) 오름차순 |
| `for (auto [cost, u, v] : edges)` | 구조적 바인딩으로 원소 분해 |
| `for (auto& [c, u, v] : edges) cin >> u >> v >> c;` | 입력 순서와 저장 순서가 다를 때 참조로 입력 |
| `priority_queue<pair<int, int>, vector<pair<int, int>>, greater<>> pq;` | `{비용, 정점}` 비용 최소 우선 |
| `long long total = 0;` | 비용 합 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `tuple`을 `{u, v, 비용}` 순서로 저장 후 `sort` | 정점 번호 기준 정렬, 그림 07에서 합계 16 | 비용을 첫 원소로 저장 |
| `for (auto [c, u, v] : edges) cin >> ...` | 복사본에 입력, 벡터 원소는 변경 없음 | `auto&` |
| `greater<>` 생략 | 비용 큰 간선부터 추출 | `greater<>` 명시 |

## 4. 템플릿: Kruskal과 Prim

**4-1. 템플릿은 [`template/mst.hpp`](../src/main/cpp/template/mst.hpp)에 있습니다.** 테스트 [`mst_test.cpp`](../src/test/cpp/template/mst_test.cpp)는 그림 07 그래프의 두 알고리즘 결과 13, 간선 순서 섞기, 연결 불가, 정점 1개, `int` 초과 합계를 검사합니다. Union-Find는 레슨 06의 `union_find.hpp`를 사용합니다.

```cpp
inline long long kruskal(int n, std::vector<Edge> edges) {
    std::sort(edges.begin(), edges.end());
    UnionFind uf(n + 1);
    long long total = 0;
    int used = 0;
    for (auto [cost, u, v] : edges) {
        if (used == n - 1) break;
        if (!uf.unite(u, v)) continue;
        total += cost;
        used++;
    }
    return used == n - 1 ? total : -1;
}
```

```cpp
// prim 핵심 반복문
while (!pq.empty() && count < n) {
    auto [cost, v] = pq.top();
    pq.pop();
    if (inTree[v]) continue;
    inTree[v] = true;
    total += cost;
    count++;
    for (auto e : adj[v])
        if (!inTree[e.second]) pq.push(e);
}
```

| 함수 | 입력 | 반환 | 시간 복잡도 |
| --- | --- | --- | --- |
| `kruskal(n, edges)` | 간선 `Edge = tuple<int, int, int>` `{비용, u, v}` | 최소 비용 합, 연결 불가 -1 | O(E log E) |
| `prim(n, edges)` | 같은 간선 목록, 내부에서 인접 리스트 생성 | 최소 비용 합, 연결 불가 -1 | O(E log E) |

**4-2. `kruskal`의 `edges` 인자는 값 전달입니다.** 함수 안에서 정렬하므로 호출부의 간선 순서는 변경되지 않습니다. 간선 수가 크고 호출부 순서가 필요 없으면 `std::move(edges)`로 전달하여 복사를 생략하십시오.

## 5. 예제 문제: 전력망 연결

**5-1. 문제는 직접 작성한 예제입니다.** 도시 N개와 설치 가능한 전선 M개가 주어집니다. 모든 도시를 전력망으로 연결하는 최소 설치 비용을 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 도시 수 N, 전선 수 M (1 ≤ N ≤ 100,000, 0 ≤ M ≤ 200,000) |
| 입력 M줄 | u v c: 도시 u, v를 비용 c로 연결 (1 ≤ c ≤ 1,000,000), 자기 간선과 중복 간선 가능 |
| 출력 | 최소 비용 합, 모든 도시를 연결할 수 없으면 -1 |

**5-2. 풀이는 [`example/mst/power.cpp`](../src/main/cpp/example/mst/power.cpp)에 있습니다.** 입력 순서 `u v c`를 `tuple` `{c, u, v}`에 참조로 입력하여 비용 기준 정렬을 사용합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.mst.power/1.in) | 최소 크기 | N = 1, M = 0, 비용 0 |
| [`2.in`](../src/test/resources/judge/example.mst.power/2.in) | 연결 불가 | 연결 요소 2개, -1 출력 |
| [`3.in`](../src/test/resources/judge/example.mst.power/3.in) | 경계값 | N = 3,000, 비용 10^6 일자 경로, 자기 간선, 합계 2,999,000,000 |
| [`4.in`](../src/test/resources/judge/example.mst.power/4.in) | 무작위 | N = 1,000, M = 4,999, 자기 간선 3개 |

## 6. Kotlin 비교: 정렬 기준과 구조 분해

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 간선 저장 | `List<IntArray>`, 원소 `[비용, u, v]` | `vector<tuple<int, int, int>>`, 원소 `{비용, u, v}` |
| 비용 기준 정렬 | `edges.sortedBy { it[0] }`, 기준 명시 | `sort(edges.begin(), edges.end())`, 첫 원소 우선 |
| 간선 분해 | `for ((cost, u, v) in edges)` | `for (auto [cost, u, v] : edges)` |
| 비용 최소 큐 | `PriorityQueue(compareBy<IntArray> { it[0] })` | `priority_queue<pair<int, int>, vector<pair<int, int>>, greater<>>` |
| 비용 합 | `var total = 0L` | `long long total = 0;` |

## 7. 퀴즈

**Q1.** 그림 07 그래프에서 Kruskal이 선택하는 간선의 비용 목록과 합계는 무엇입니까?

<details><summary>정답</summary>

비용 1, 2, 4, 6 간선을 선택하고 합계는 13입니다. 비용 3 간선(1-3)과 비용 5 간선(2-4)은 같은 집합을 잇는 간선이므로 제외합니다. 비용 7 간선은 선택 간선이 4개가 된 뒤이므로 검사하지 않습니다.

</details>

**Q2.** 정점 4개, 간선 (1-2, 비용 1)과 (3-4, 비용 1)만 있는 그래프에서 `kruskal`의 반환값은 무엇입니까?

<details><summary>정답</summary>

-1입니다. 선택 간선이 2개이고 필요한 간선 수 3에 도달하지 못합니다.

</details>

**Q3.** 그림 07 그래프의 간선을 `tuple` `{u, v, 비용}` 순서로 저장한 뒤 `sort`하고 Kruskal을 실행하면 합계는 얼마입니까?

<details><summary>정답</summary>

16입니다. `tuple`은 첫 원소부터 비교하므로 정점 번호 순서로 정렬되고 비용 3 간선(1-3)이 비용 2 간선(2-3)보다 먼저 선택됩니다. 비용을 첫 원소로 저장하십시오. 정답은 13입니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `tuple`을 `{u, v, 비용}` 순서로 저장 | 그림 07 그래프에서 합계 16 (정답 13) | `{비용, u, v}` |
| 비용 합을 `int`로 누적 | 범위 초과 시 정의되지 않은 동작 | `long long total` |
| 선택 간선 수 미확인 | 연결 불가 그래프에서 일부 합계 출력 (Q2 그래프에서 2) | `used == n - 1` 확인 |
| Prim에서 `inTree` 검사 생략 | 그림 07 그래프에서 합계 10, 정점 5 누락 | `if (inTree[v]) continue;` |
| 입력 반복문에서 `auto` 사용 | 복사본에 입력, 간선 값 0 유지 | `auto&` |

## 9. BOJ 연습 문제: 필수 5, 권장 0

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x1B.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [1197](https://www.acmicpc.net/problem/1197) | 최소 스패닝 트리 | 필수 | `kruskal` 또는 `prim` 템플릿, 음수 비용 입력 |
| [1368](https://www.acmicpc.net/problem/1368) | 물대기 | 필수 | `kruskal`, 우물 비용 `vector<int>`, 인접 행렬 입력 |
| [9372](https://www.acmicpc.net/problem/9372) | 상근이의 여행 | 필수 | 테스트 케이스 반복 입력, `'\n'` 출력 |
| [16398](https://www.acmicpc.net/problem/16398) | 행성 연결 | 필수 | 인접 행렬을 `tuple` 간선 목록으로 변환, 합계 `long long` |
| [1647](https://www.acmicpc.net/problem/1647) | 도시 분할 계획 | 필수 | `kruskal` 변형, 마지막 선택 간선 비용 |

| 응용 문제 | 제목 |
| --- | --- |
| [13418](https://www.acmicpc.net/problem/13418) | 학교 탐방하기 |
| [1774](https://www.acmicpc.net/problem/1774) | 우주신과의 교감 |
| [10423](https://www.acmicpc.net/problem/10423) | 전기가 부족해 |
| [2887](https://www.acmicpc.net/problem/2887) | 행성 터널 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 5문제 저장소 채점, BOJ 제출 | 2027-03-07 | 학습자 |
| [레슨 08. 0x1C 플로이드 알고리즘](08-0x1C-floyd.md) | 2027-03-07 | 학습자 |
