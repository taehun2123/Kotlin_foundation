# 레슨 08. 0x1C 플로이드 알고리즘

> **요약** (기준일 2026-11-29)
>
> - 플로이드는 모든 정점 쌍의 최단 거리를 3중 반복문 1회로 계산하고 경유 정점 k가 가장 바깥 반복문
> - 무한대는 `LLONG_MAX / 4` 또는 `int`의 `0x3f3f3f3f`로 정하여 INF + INF 덧셈의 범위 초과 제거
> - 경로 복원은 `nxt[i][j]`(i 다음 정점) 표를 갱신하고 `nxt`를 따라 이동
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 시간 복잡도 | O(V^3) | 정점마다 다익스트라 O(V × E log E) |
> | 갱신 검사 횟수 | V = 100이면 10^6회, V = 500이면 1.25 × 10^8회 | 1단계 레슨 08 표: 1초 1억~3억 회 |
> | 템플릿 단위 테스트 | `floyd_test.cpp` 통과, 검사 함수 2개 | 그림 08의 최종 표와 경로 검증 |
> | 예제 채점 케이스 | 3개 (`example.floyd.route`) | 최소 1, 경계 1, 무작위 질의 200개 1 |
> | BOJ 문제 | 필수 4, 권장 2 | 응용 9문제는 선택 |
>
> **다음 작업**: 그림 08의 `k별 갱신` 목록을 보지 않고 k = 1, 2의 갱신 칸을 직접 계산하십시오.

![플로이드 거리 표 갱신](../images/08-floyd.svg)

## 1. 플로이드 알고리즘: 경유 정점을 1개씩 추가

**1-1. 플로이드 알고리즘은 경유 가능한 정점 집합을 {1}, {1, 2}, ..., {1, ..., V} 순서로 확장하며 거리 표를 갱신합니다.** 원문은 [0x1C 플로이드 알고리즘](https://blog.encrypted.gg/1035)입니다. k단계가 끝나면 `d[i][j]`는 경유 정점이 1..k로 제한된 경로 중 최단 거리입니다.

**1-2. 갱신식은 `d[i][j] = min(d[i][j], d[i][k] + d[k][j])`입니다.** k단계에서 i → j 최단 경로는 k를 경유하지 않는 경로(k - 1단계 값) 또는 i → k → j 경로입니다. 두 부분 경로는 k - 1단계에서 이미 최단으로 계산되어 있습니다.

**1-3. 반복문 순서는 k, i, j로 고정합니다.** k를 가장 안쪽에 배치하면 `d[i][k]`, `d[k][j]`가 아직 갱신되지 않은 상태에서 `d[i][j]`를 확정합니다. 7절 Q2의 그래프에서 이 순서는 1 → 2 거리 12를 도달 불가로 계산합니다.

| 항목 | 플로이드 | 다익스트라 (레슨 09) |
| --- | --- | --- |
| 결과 | 모든 정점 쌍 거리 | 시작 정점 1개 기준 거리 |
| 시간 복잡도 | O(V^3) | O(E log E) |
| 음수 간선 | 음수 사이클이 없으면 허용 | 허용하지 않음 |
| 적합한 V | 수백 이하 | 수십만 |

## 2. 경로 복원: nxt 표

**2-1. `nxt[i][j]`는 i에서 j로 가는 최단 경로에서 i 다음 정점입니다.** 간선 u → v를 입력할 때 `nxt[u][v] = v`로 설정하고, `d[i][j]`를 k 경유로 갱신할 때 `nxt[i][j] = nxt[i][k]`로 설정합니다. `using namespace std;` 아래에 전역 배열 `next`를 선언하면 `std::next`와 모호한 참조가 되어 컴파일 오류가 발생하므로 `nxt`를 사용합니다.

**2-2. 경로는 i에서 시작하여 `cur = nxt[cur][j]`를 j에 도달할 때까지 반복하여 얻습니다.** 그림 08에서 `nxt[1][4] = 3`, `nxt[3][4] = 2`, `nxt[2][4] = 4`이므로 경로는 1, 3, 2, 4입니다. 경로 길이가 L이면 복원 시간은 O(L)입니다.

## 3. C++ STL 사용 기준: 2차원 vector, memset, 무한대

**3-1. 이 강의에서 사용하는 STL과 무한대 표현은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `vector<vector<long long>> d(n + 1, vector<long long>(n + 1, INF));` | 거리 표 INF 초기화 |
| `const long long INF = LLONG_MAX / 4;` | INF + INF도 `long long` 범위 안 |
| `int d[105][105]; memset(d, 0x3f, sizeof d);` | 각 원소 `0x3f3f3f3f` = 1,061,109,567 |
| `d[u][v] = min(d[u][v], (long long)w);` | 중복 간선은 최솟값 |
| `for (k) for (i) for (j)` | k가 가장 바깥 |

**3-2. `memset`은 바이트 단위로 값을 채웁니다.** `int` 4바이트가 모두 `0x3f`이면 `0x3f3f3f3f`입니다. 이 값의 2배는 2,122,219,134이고 `INT_MAX` 2,147,483,647 이하이므로 INF + INF 덧셈이 `int` 범위 안입니다. 0, -1(모든 바이트 `0xFF`), `0x3f` 이외의 값은 바이트 반복 값이 되므로 `fill`을 사용하십시오.

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `INT_MAX`를 INF로 사용하고 덧셈 | 범위 초과, 정의되지 않은 동작 | `0x3f3f3f3f`, `LLONG_MAX / 4`, 덧셈 전 INF 검사 |
| `memset(d, 1, sizeof d)`로 1 초기화 | 각 원소 16,843,009 | `fill` |
| `using namespace std;`와 전역 배열 `next` | 컴파일 오류, `reference to 'next' is ambiguous` | 이름 `nxt` |
| 거리 합이 10^9 × 경로 길이 | `0x3f3f3f3f` 초과 가능 | `long long`, `LLONG_MAX / 4` |

## 4. 템플릿: 거리 표와 경로 복원

**4-1. 템플릿은 [`template/floyd.hpp`](../src/main/cpp/template/floyd.hpp)에 있습니다.** 테스트 [`floyd_test.cpp`](../src/test/cpp/template/floyd_test.cpp)는 그림 08의 최종 표 16칸, 경로 3건, 도달 불가와 중복 간선을 검사합니다. 무한대 `INF`는 레슨 03의 `graph.hpp`에 있습니다.

```cpp
for (int k = 1; k <= n; k++)
    for (int i = 1; i <= n; i++) {
        if (dist[i][k] == INF) continue;
        for (int j = 1; j <= n; j++) {
            if (dist[i][k] + dist[k][j] >= dist[i][j]) continue;
            dist[i][j] = dist[i][k] + dist[k][j];
            nxt[i][j] = nxt[i][k];
        }
    }
```

| 함수 | 반환 | 시간 복잡도 |
| --- | --- | --- |
| `floyd(n, edges)` | `dist`, `nxt` 표 쌍, 도달 불가 `INF`, 경로 없음 `nxt = 0` | O(V^3) |
| `floydPath(nxt, from, to)` | 정점 목록, 경로 없으면 빈 벡터 | O(경로 길이) |

**4-2. `dist[i][k] == INF`이면 j 반복을 건너뜁니다.** i에서 k로 갈 수 없으면 k 경유 갱신이 발생하지 않으므로 결과는 같고 검사 횟수가 감소합니다.

## 5. 예제 문제: 도시 간 최단 경로

**5-1. 문제는 직접 작성한 예제입니다.** 도시 N개와 일방통행 도로 M개가 주어집니다. 질의마다 출발 도시에서 도착 도시까지 최소 비용과 경로를 출력합니다. 질의한 도시 쌍의 최단 경로는 1개로 보장합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 도시 수 N, 도로 수 M (1 ≤ N ≤ 100, 0 ≤ M ≤ 10,000) |
| 입력 M줄 | u v w: u에서 v로 가는 비용 w 도로 (1 ≤ w ≤ 1,000,000), 같은 도시 쌍 도로 여러 개 가능 |
| 입력 다음 줄 | 질의 수 Q (1 ≤ Q ≤ 10,000) |
| 입력 Q줄 | 출발 a, 도착 b |
| 출력 | 질의마다 `비용 정점수 경로` 1줄, 도달 불가 -1, a = b이면 `0 1 a` |

**5-2. 풀이는 [`example/floyd/route.cpp`](../src/main/cpp/example/floyd/route.cpp)에 있습니다.** 플로이드를 1회 실행한 뒤 질의마다 `nxt` 표로 경로를 복원합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.floyd.route/1.in) | 최소 크기 | N = 1, M = 0, 같은 도시 질의 |
| [`2.in`](../src/test/resources/judge/example.floyd.route/2.in) | 경계값 | 같은 도시 쌍 도로 2개(비용 9, 4), 역방향 도달 불가, 같은 도시 질의 |
| [`3.in`](../src/test/resources/judge/example.floyd.route/3.in) | 무작위 | N = 60, M = 600, 최단 경로가 1개인 질의 200개 |

## 6. Kotlin 비교: 2차원 배열과 무한대

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 거리 표 생성 | `Array(n + 1) { i -> LongArray(n + 1) { j -> if (i == j) 0 else INF } }` | `vector<vector<long long>> d(n + 1, vector<long long>(n + 1, INF));` 후 대각선 0 |
| 무한대 | `const val INF = Long.MAX_VALUE / 4` | `const long long INF = LLONG_MAX / 4;` 또는 `0x3f3f3f3f` |
| 바이트 단위 초기화 | 지원 없음 | `memset(d, 0x3f, sizeof d)` (정적 배열) |
| 2개 표 반환 | `Pair`, `val (dist, next) = floyd(n, edges)` | `pair`, `auto [dist, nxt] = floyd(n, edges);` |
| 정수 범위 초과 | 값이 순환, 예외 없음 | 부호 있는 정수는 정의되지 않은 동작 |

## 7. 퀴즈

**Q1.** 그림 08 그래프에서 1 → 2 최단 거리와 경로는 무엇입니까?

<details><summary>정답</summary>

거리 3, 경로 1, 3, 2입니다. 직접 간선 비용은 4이고, k = 3 단계에서 `d[1][3] + d[3][2] = 1 + 2 = 3`으로 갱신됩니다.

</details>

**Q2.** 간선 2 → 3 (7), 1 → 4 (7), 4 → 3 (4), 3 → 2 (1)인 그래프에서 반복문 순서를 i, j, k(경유 정점이 가장 안쪽)로 작성하면 `d[1][2]`는 무엇입니까?

<details><summary>정답</summary>

INF(도달 불가)입니다. 정답은 1 → 4 → 3 → 2 경로의 12입니다. i = 1, j = 2를 처리하는 시점에 `d[1][3]`이 아직 INF이므로 k = 3 경유 갱신이 발생하지 않습니다. k를 가장 바깥 반복문으로 작성하면 12입니다.

</details>

**Q3.** `int d[4]; memset(d, 0x3f, sizeof d);` 실행 후 `d[0]`의 값은 무엇이고 `d[0] + d[0]`은 `int` 범위 안입니까?

<details><summary>정답</summary>

`d[0]`은 `0x3f3f3f3f` = 1,061,109,567이고 `d[0] + d[0]` = 2,122,219,134는 `INT_MAX` 2,147,483,647 이하이므로 범위 안입니다. INF를 `INT_MAX`로 정하면 INF + INF가 범위를 초과하여 정의되지 않은 동작입니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| k를 가장 안쪽 반복문에 배치 | 일부 최단 거리 누락 (Q2에서 12 대신 INF) | `for (k)`가 가장 바깥 |
| `INT_MAX`를 INF로 사용 | 덧셈 범위 초과, 정의되지 않은 동작 | `0x3f3f3f3f`, `LLONG_MAX / 4` |
| `d[i][i] = 0` 초기화 누락 | `d[i][i]`에 i를 지나는 사이클 비용 저장 (그림 08 그래프 `d[1][1] = 7`) | 대각선 0 초기화 |
| 중복 간선을 마지막 입력 비용으로 덮어쓰기 | 비용 4, 9 순서 입력에서 9 저장 | `min` |
| `memset(d, 1, sizeof d)`로 1 초기화 | 각 원소 16,843,009 | `fill` |

## 9. BOJ 연습 문제: 필수 4, 권장 2

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x1C.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [11404](https://www.acmicpc.net/problem/11404) | 플로이드 | 필수 | `floyd` 템플릿, 도달 불가 출력 분기 |
| [11780](https://www.acmicpc.net/problem/11780) | 플로이드 2 | 필수 | `floydPath`, `path.size()`, `'\n'` 출력 |
| [14938](https://www.acmicpc.net/problem/14938) | 서강그라운드 | 필수 | `floyd`, 아이템 수 `vector<int>`, 누적 합 |
| [21940](https://www.acmicpc.net/problem/21940) | 가운데에서 만나기 | 필수 | `floyd`, `max`, 결과 `vector<int>` |
| [17182](https://www.acmicpc.net/problem/17182) | 우주 탐사선 | 권장 | `floyd`, `next_permutation` 또는 비트 DP |
| [13168](https://www.acmicpc.net/problem/13168) | 내일로 여행 | 권장 | `map<string, int>` 도시 번호, `floyd` 2회 |

| 응용 문제 | 제목 |
| --- | --- |
| [1956](https://www.acmicpc.net/problem/1956) | 운동 |
| [11562](https://www.acmicpc.net/problem/11562) | 백양로 브레이크 |
| [1507](https://www.acmicpc.net/problem/1507) | 궁금한 민호 |
| [1719](https://www.acmicpc.net/problem/1719) | 택배 |
| [13314](https://www.acmicpc.net/problem/13314) | 플로이드에 오타가? |
| [23286](https://www.acmicpc.net/problem/23286) | 허들 넘기 |
| [13141](https://www.acmicpc.net/problem/13141) | Ignition |
| [23258](https://www.acmicpc.net/problem/23258) | 밤편지 |
| [1602](https://www.acmicpc.net/problem/1602) | 도망자 원숭이 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 4문제, 권장 2문제 저장소 채점, BOJ 제출 | 2027-03-07 | 학습자 |
| [레슨 09. 0x1D 다익스트라 알고리즘](09-0x1D-dijkstra.md) | 2027-03-07 | 학습자 |
