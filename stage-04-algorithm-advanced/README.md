# 4단계 알고리즘 III: 트리, 그래프, 최단 경로, 문자열, DP 심화

> **요약** (기준일 2026-11-29)
>
> - 학습 범위: 실전 알고리즘 0x16~0x1F 10강과 부록 D~E 2편, C++17로 학습
> - 핵심 패턴: `set`과 `map` 이웃 값 조회, `priority_queue` 비교자, 인접 리스트, 위상 정렬, Union-Find, 다익스트라, KMP 실패 함수, 트라이, 비트 DP
> - 레슨마다 그림, 템플릿, 직접 만든 예제 문제, 퀴즈, 흔한 실수 표를 제공하고 모두 저장소 테스트로 검증
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 13~15주차 (2027-02-22 ~ 03-14) | 20주 중 3주 |
> | 학습 시간 | 60시간 | 예상 소요 60.7시간, 0.7시간 초과분은 2단계 여유로 충당 |
> | 문제 | 기본 73문제 (필수 61, 권장 12) | 응용 64문제는 선택 |
> | 상태 | 레슨 12개, 그림 13개, 테스트 53개 통과 | 채점 케이스 40, 템플릿 단위 테스트 12, 퀴즈 검증 1 |
>
> **다음 작업**: [레슨 01](lessons/01-0x16-bst.md)을 읽고 `./gradlew :stage-04-algorithm-advanced:test`를 실행하십시오.

![4단계 강의 순서](images/lecture-map.svg)

## 1. 강의 목록: 12편, 기본 73문제

| 강의 | 레슨 | 주차 | 필수 | 권장 | 응용 | C++ 핵심 도구 |
| --- | --- | --- | --- | --- | --- | --- |
| [0x16 이진 검색 트리](https://blog.encrypted.gg/1013) | [01](lessons/01-0x16-bst.md) | 13 | 4 | 0 | 3 | `set`, `multiset`, `map`, `lower_bound`, `prev` |
| [0x17 우선순위 큐](https://blog.encrypted.gg/1015) | [02](lessons/02-0x17-priority-queue.md) | 13 | 4 | 2 | 2 | `priority_queue`, `greater<int>`, 비교 구조체 |
| [0x18 그래프](https://blog.encrypted.gg/1016) | [03](lessons/03-0x18-graph.md) | 13 | 6 | 3 | 4 | `vector<vector<int>> adj(n + 1)`, `queue<int>` |
| [0x19 트리](https://blog.encrypted.gg/1019) | [04](lessons/04-0x19-tree.md) | 13 | 5 | 2 | 6 | `vector<int> parent, depth`, 구조적 바인딩 |
| [0x1A 위상 정렬](https://blog.encrypted.gg/1020) | [05](lessons/05-0x1A-topological-sort.md) | 14 | 3 | 0 | 4 | `vector<int> indegree`, `optional<vector<int>>` |
| [부록 D Union-Find](https://blog.encrypted.gg/1097) | [06](lessons/06-appendix-d-union-find.md) | 14 | 4 | 0 | 5 | `struct UnionFind`, `iota`, `swap` |
| [0x1B 최소 신장 트리](https://blog.encrypted.gg/1024) | [07](lessons/07-0x1B-mst.md) | 14 | 5 | 0 | 4 | `tuple` 간선 `sort`, Union-Find, `priority_queue` |
| [0x1C 플로이드 알고리즘](https://blog.encrypted.gg/1035) | [08](lessons/08-0x1C-floyd.md) | 14 | 4 | 2 | 9 | `vector<vector<long long>>`, `memset(d, 0x3f, sizeof d)` |
| [0x1D 다익스트라 알고리즘](https://blog.encrypted.gg/1037) | [09](lessons/09-0x1D-dijkstra.md) | 14 | 4 | 1 | 9 | `vector<long long> dist`, `priority_queue<pair<long long, int>, ..., greater<>>` |
| [0x1E KMP](https://blog.encrypted.gg/1040) | [10](lessons/10-0x1E-kmp.md) | 15 | 3 | 0 | 5 | `vector<int>` 실패 함수, `string::find`, `getline` |
| [0x1F 트라이](https://blog.encrypted.gg/1059) | [11](lessons/11-0x1F-trie.md) | 15 | 3 | 2 | 5 | `int nxt[MX][26]`, `memset(nxt, -1, sizeof nxt)` |
| [부록 E DP 심화](https://blog.encrypted.gg/1101) | [12](lessons/12-appendix-e-dp-advanced.md) | 15 | 16 | 0 | 8 | 2차원 DP, 하향식 DP, 트리 DP, 비트 DP `int dp[1 << 16][16]` |

## 2. 강의별 C++ 패턴: 구현 기준과 주의 사항

| 강의 | 핵심 패턴 | C++ 구현 기준 | 주의 |
| --- | --- | --- | --- |
| 0x16 BST | 정렬 상태 유지, 이웃 값 조회 | `*prev(s.upper_bound(x))`, `s.lower_bound(x)` | `begin()`, `end()` 검사, `multiset::erase(x)`는 전체 삭제 |
| 0x17 우선순위 큐 | 최솟값, 최댓값 O(log N) 추출 | `priority_queue<int, vector<int>, greater<int>>` | C++ 기본은 최대 힙, `pop()` 반환형 `void` |
| 0x18 그래프 | 인접 리스트 BFS, DFS | `adj[u].push_back(v); adj[v].push_back(u);` | 방향, 무방향 구분, 크기 n + 1 |
| 0x19 트리 | 부모 배열, 깊이 계산 | 루트에서 BFS로 `parent` 채우기 | 재귀 깊이 = 트리 높이 |
| 0x1A 위상 정렬 | 진입 차수 0인 정점부터 처리 | `if (--indegree[nxt] == 0) q.push(nxt);` | 사이클 판정: 처리 정점 수 < n |
| 부록 D Union-Find | 집합 병합, 대표 조회 | 반복문 경로 압축 `find`, 크기 기준 `unite` | `union`은 예약어 |
| 0x1B MST | 가중치 오름차순 간선 선택 | `tuple` `{비용, u, v}` 정렬 + `unite` | 비용을 `tuple` 첫 원소에 저장 |
| 0x1C 플로이드 | 경유 정점 k 기준 3중 반복 | `for (k) for (i) for (j)` 순서 고정 | `INT_MAX` 무한대 덧셈 범위 초과 |
| 0x1D 다익스트라 | 거리 짧은 정점부터 확정 | `pq.push({dist, v})`, `greater<>` | 추출한 거리가 `dist`와 다르면 처리 생략 |
| 0x1E KMP | 실패 함수로 O(N + M) 매칭 | `vector<int> f(p.size())` | 일치 후 `j = f[j - 1]` |
| 0x1F 트라이 | 문자별 자식 노드 배열 | `nxt[node][ch - 'a']` | 최대 노드 수 = 길이 합 + 1 |
| 부록 E DP 심화 | 상태 정의, 계산 순서, 메모리 계산 | `int dp[1 << n][n]` | `(1 << n) - 1`, `(mask & (1 << i))` 괄호 |

## 3. 모듈 구성: 템플릿, 예제, 테스트

**3-1. Gradle 모듈 `stage-04-algorithm-advanced`는 C++ 채점 구성으로 생성되어 있습니다.** 아래 명령으로 템플릿 단위 테스트, 퀴즈 검증, 예제 채점, BOJ 풀이 채점을 함께 실행하십시오.

```bash
./gradlew :stage-04-algorithm-advanced:test
```

| 종류 | 위치 | 대상 |
| --- | --- | --- |
| 템플릿 | `src/main/cpp/template/*.hpp` | 레슨별 알고리즘 함수, 파일 12개 |
| 템플릿 단위 테스트 | `src/test/cpp/template/*_test.cpp` | 그림 수치, 경계값, 큰 입력, 파일 12개 |
| 퀴즈 검증 | `src/test/cpp/quiz_test.cpp` | 레슨 12개의 퀴즈 정답, 흔한 실수 표 동작 |
| 예제 문제 풀이 | `src/main/cpp/example/<주제>/<이름>.cpp` | 레슨별 직접 작성 문제 12개, BOJ 제출 형식 단일 파일 |
| 예제 채점 케이스 | `src/test/resources/judge/example.<주제>.<이름>/N.in, N.out` | 케이스 40개 |
| BOJ 풀이 | `src/main/cpp/boj/p<번호>.cpp` | 학습자 작성, 사이트 문제 현황 집계 대상 |

| 템플릿 | 레슨 | 내용 |
| --- | --- | --- |
| [`set_neighbors.hpp`](src/main/cpp/template/set_neighbors.hpp) | 01 | `set`, `map` 이웃 키 조회, `multiset` 1개 삭제, 가장 가까운 값 |
| [`priority_queues.hpp`](src/main/cpp/template/priority_queues.hpp) | 02 | 최소 힙, 최대 힙, 다중 기준 비교자 |
| [`graph.hpp`](src/main/cpp/template/graph.hpp) | 03 | 인접 리스트, BFS 거리, 연결 요소, `INF` |
| [`tree.hpp`](src/main/cpp/template/tree.hpp) | 04 | BFS 부모와 깊이, 공통 조상 |
| [`topological_sort.hpp`](src/main/cpp/template/topological_sort.hpp) | 05 | 위상 정렬, 사이클 판정 |
| [`union_find.hpp`](src/main/cpp/template/union_find.hpp) | 06 | 경로 압축, 크기 기준 병합 |
| [`mst.hpp`](src/main/cpp/template/mst.hpp) | 07 | Kruskal, Prim |
| [`floyd.hpp`](src/main/cpp/template/floyd.hpp) | 08 | 플로이드, 경로 복원 |
| [`dijkstra.hpp`](src/main/cpp/template/dijkstra.hpp) | 09 | 다익스트라 `long long` 거리, 경로 복원 |
| [`kmp.hpp`](src/main/cpp/template/kmp.hpp) | 10 | 실패 함수, 검색 |
| [`trie.hpp`](src/main/cpp/template/trie.hpp) | 11 | 삽입, 검색, 삭제, 접두사 수 |
| [`bit_dp.hpp`](src/main/cpp/template/bit_dp.hpp) | 12 | 소형 외판원 순회 |

**3-2. 예제 문제는 `boj` 경로를 사용하지 않습니다.** 사이트 문제 현황은 `boj.p<번호>` 채점 결과만 집계하므로 예제는 `example` 경로에 배치했습니다.

## 4. 풀이 작성 절차: 저장소 채점 후 BOJ 제출

**4-1. BOJ 문제 풀이는 2단계 README 3절과 같은 순서로 작성합니다.** 모듈 이름만 `stage-04-algorithm-advanced`로 바꾸십시오. 공통 절차는 [2단계 README 3절](../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출)에 있습니다.

| 순서 | 작업 | 위치 |
| --- | --- | --- |
| 1 | 풀이 작성, `#include <bits/stdc++.h>` | `src/main/cpp/boj/p1753.cpp` |
| 2 | 직접 만든 입력과 기대 출력 작성 | `src/test/resources/judge/boj.p1753/1.in`, `1.out` |
| 3 | 저장소 채점 | `./gradlew :stage-04-algorithm-advanced:test` |
| 4 | BOJ 제출 | BOJ 문제 페이지 |
| 5 | BOJ 맞음 확인 후 문제 번호 추가 | `accepted.txt` |
| 6 | 결과와 소요 시간 기록 | 레슨 문서의 풀이 기록 표 |

**4-2. 템플릿을 사용한 풀이를 BOJ에 제출할 때는 `#include "template/..."` 줄을 템플릿 본문으로 교체하십시오.** BOJ는 파일 1개만 컴파일합니다. `graph.hpp`를 포함하는 `tree.hpp`, `floyd.hpp`, `dijkstra.hpp`와 `union_find.hpp`를 포함하는 `mst.hpp`는 포함한 템플릿 본문도 함께 복사하십시오.

## 5. 완료 조건

- [ ] 기본 73문제 저장소 채점 통과, BOJ 제출
- [x] 템플릿 12개 작성, 단위 테스트 통과
- [ ] 템플릿 5개를 보지 않고 작성: 우선순위 큐 비교자, 위상 정렬, Union-Find, 다익스트라, KMP
- [x] 강의별 레슨 문서 12개 작성
- [ ] 레슨 12개의 퀴즈 정답 확인
- [ ] 2~4단계 기본 325문제 풀이 기록을 6단계 API 입력 데이터로 정리

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 01~04, 0x16~0x19 26문제 | 2027-02-28 | 학습자 |
| 레슨 05~09, 0x1A~0x1D, 부록 D 23문제 | 2027-03-07 | 학습자 |
| 레슨 10~12, 0x1E, 0x1F, 부록 E 24문제 | 2027-03-14 | 학습자 |
