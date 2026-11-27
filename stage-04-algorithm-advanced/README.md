# 4단계 알고리즘 III: 트리, 그래프, 최단 경로, 문자열, DP 심화

> **요약** (기준일 2026-11-27)
>
> - 학습 범위: 실전 알고리즘 0x16~0x1F 10강과 부록 D~E 2편
> - 핵심 패턴: TreeMap, 우선순위 큐, 인접 리스트, 위상 정렬, Union-Find, 다익스트라, KMP 실패 함수, 트라이
> - Kotlin 표준 라이브러리에 없는 정렬 맵과 힙은 `java.util` 클래스 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 13~15주차 (2027-02-22 ~ 03-14) | 20주 중 3주 |
> | 학습 시간 | 60시간 | 예상 소요 60.7시간, 0.7시간 초과분은 2단계 여유로 충당 |
> | 문제 | 기본 73문제 (필수 61, 권장 12) | 응용 64문제는 선택 |
> | 상태 | 목차, 그림 작성 | 강의별 레슨 문서는 13주차 시작 전 작성 |
>
> **다음 작업**: 0x17 우선순위 큐 템플릿을 먼저 작성하십시오. 0x1B와 0x1D에서 재사용합니다.

![4단계 강의 순서](images/lecture-map.svg)

## 1. 강의 목록: 12편, 기본 73문제

| 강의 | 주차 | 필수 | 권장 | 응용 | Kotlin 핵심 도구 |
| --- | --- | --- | --- | --- | --- |
| [0x16 이진 검색 트리](https://blog.encrypted.gg/1013) | 13 | 4 | 0 | 3 | `java.util.TreeMap`, `TreeSet`, `floorKey`, `ceilingKey` |
| [0x17 우선순위 큐](https://blog.encrypted.gg/1015) | 13 | 4 | 2 | 2 | `java.util.PriorityQueue`, `compareBy` |
| [0x18 그래프](https://blog.encrypted.gg/1016) | 13 | 6 | 3 | 4 | `Array(n + 1) { mutableListOf<Int>() }` |
| [0x19 트리](https://blog.encrypted.gg/1019) | 13 | 5 | 2 | 6 | `IntArray parent`, `IntArray depth` |
| [0x1A 위상 정렬](https://blog.encrypted.gg/1020) | 14 | 3 | 0 | 4 | `IntArray indegree`, `ArrayDeque` |
| [부록 D Union-Find](https://blog.encrypted.gg/1097) | 14 | 4 | 0 | 5 | `IntArray parent`, 경로 압축 |
| [0x1B 최소 신장 트리](https://blog.encrypted.gg/1024) | 14 | 5 | 0 | 4 | 간선 정렬 + Union-Find, 우선순위 큐 |
| [0x1C 플로이드 알고리즘](https://blog.encrypted.gg/1035) | 14 | 4 | 2 | 9 | `Array(n) { IntArray(n) { INF } }` |
| [0x1D 다익스트라 알고리즘](https://blog.encrypted.gg/1037) | 14 | 4 | 1 | 9 | `LongArray dist`, `PriorityQueue<LongArray>` |
| [0x1E KMP](https://blog.encrypted.gg/1040) | 15 | 3 | 0 | 5 | `IntArray` 실패 함수 |
| [0x1F 트라이](https://blog.encrypted.gg/1059) | 15 | 3 | 2 | 5 | `Array(MX) { IntArray(26) { -1 } }` |
| [부록 E DP 심화](https://blog.encrypted.gg/1101) | 15 | 16 | 0 | 8 | 비트 DP, 구간 DP, `LongArray` 2차원 |

## 2. 강의별 Kotlin 패턴: 구현 기준과 주의 사항

| 강의 | 핵심 패턴 | Kotlin 구현 기준 | 주의 |
| --- | --- | --- | --- |
| 0x16 BST | 정렬 상태 유지, 이웃 값 조회 | `TreeMap<Int, Int>`, `floorKey(x)` | 없는 키 조회 결과 null |
| 0x17 우선순위 큐 | 최솟값, 최댓값 O(log N) 추출 | `PriorityQueue<Int>(compareByDescending { it })` | Java 기본은 최소 힙 |
| 0x18 그래프 | 인접 리스트 BFS, DFS | `adj[u].add(v); adj[v].add(u)` | 방향, 무방향 구분 |
| 0x19 트리 | 부모 배열, 깊이 계산 | 루트에서 BFS로 `parent` 채우기 | 재귀 DFS 깊이 초과 |
| 0x1A 위상 정렬 | 진입 차수 0인 정점부터 처리 | `indegree` 감소 후 0이면 큐 삽입 | 사이클 판정: 처리 정점 수 < n |
| 부록 D Union-Find | 집합 병합, 대표 조회 | 반복문으로 작성한 경로 압축 `find` | 재귀 `find`는 병합 순서에 따라 깊이 초과 |
| 0x1B MST | 가중치 오름차순 간선 선택 | `edges.sortBy { it[0] }` + `union` | 간선 수 n - 1 도달 시 종료 |
| 0x1C 플로이드 | 경유 정점 k 기준 3중 반복 | `for (k) for (i) for (j)` 순서 고정 | INF 덧셈 오버플로 |
| 0x1D 다익스트라 | 거리 짧은 정점부터 확정 | `pq.add(longArrayOf(dist, v))` | 추출한 거리가 dist 값보다 크면 처리 생략 |
| 0x1E KMP | 실패 함수로 O(N + M) 매칭 | `val f = IntArray(p.length)` | 인덱스 경계 |
| 0x1F 트라이 | 문자별 자식 노드 배열 | `nxt[node][ch - 'a']` | 최대 노드 수 계산 |
| 부록 E DP 심화 | 상태에 비트, 구간 포함 | `Array(1 shl n) { IntArray(n) }` | 메모리 = 상태 수 × 4바이트 |

## 3. 풀이 작성 절차

**3-1. 2단계 README 3절과 같은 절차를 사용합니다.** 모듈 이름만 `stage-04-algorithm-advanced`로 바꾸십시오. 절차는 [2단계 README 3절](../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출)에 있습니다.

## 4. 완료 조건

- [ ] 기본 73문제 저장소 채점 통과, BOJ 제출
- [ ] 템플릿 5개 작성: 우선순위 큐 비교자, 위상 정렬, Union-Find, 다익스트라, KMP
- [ ] 강의별 레슨 문서 12개 작성
- [ ] 2~4단계 기본 325문제 풀이 기록을 6단계 API 입력 데이터로 정리

## 5. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 0x16~0x19 26문제 | 2027-02-28 | 학습자 |
| 0x1A~0x1D, 부록 D 23문제 | 2027-03-07 | 학습자 |
| 0x1E, 0x1F, 부록 E 24문제 | 2027-03-14 | 학습자 |
