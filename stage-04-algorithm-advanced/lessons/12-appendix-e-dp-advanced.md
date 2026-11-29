# 레슨 12. 부록 E 다이나믹 프로그래밍 심화

> **요약** (기준일 2026-11-29)
>
> - 부록 E는 2차원 DP, 하향식 DP(메모이제이션), 트리 DP, 위상 정렬 DP 4개 유형을 다룸
> - DP 설계는 상태 정의, 점화식, 계산 순서, 메모리 계산 4단계로 진행하고 메모리 = 상태 수 × 원소 크기
> - 비트 DP는 부록 E 범위 밖의 확장이고 3단계 부록 C 비트마스킹을 상태에 적용하여 소형 외판원 순회를 O(2^n × n^2)에 계산
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 외판원 순회 n = 16 상태 수 | 1,048,576개, `int dp[1 << 16][16]` 4,194,304바이트 | 순열 전체 탐색 15! 경로 |
> | 템플릿 단위 테스트 | `bit_dp_test.cpp` 통과, 검사 함수 3개 | 그림 12의 정답 21, n = 16 완전 그래프 포함 |
> | 예제 채점 케이스 | 3개 (`example.dp.tour`) | 최소 1, 순회 불가 1, n = 16 1 |
> | BOJ 문제 | 필수 16, 권장 0 | 응용 8문제는 선택 |
>
> **다음 작업**: 그림 12 비용 행렬에서 `cost[0][3]`을 5로 바꾸어 최소 순회 비용을 다시 계산하십시오.

![비트 DP 외판원 순회 상태 전이](../images/12-dp-advanced.svg)

## 1. DP 유형 4개: 상태 정의와 계산 순서

**1-1. 부록 E는 3단계 0x10 DP의 1차원 점화식을 2차원, 재귀, 트리, DAG 구조로 확장합니다.** 원문은 [부록 E 다이나믹 프로그래밍 심화](https://blog.encrypted.gg/1101)입니다. DP 계산 순서는 상태를 정점, 의존 관계를 간선으로 둔 DAG의 위상 정렬 순서와 같습니다.

| 유형 | 상태 정의 형식 | 계산 순서 | C++ 자료구조 |
| --- | --- | --- | --- |
| 2차원 DP | `d[i][j]`: 두 입력의 앞부분 i개, j개 기준 값 | i, j 오름차순 이중 반복문 | `vector<vector<int>> d(n + 1, vector<int>(m + 1))` |
| 하향식 DP | 재귀 함수 인자 = 상태, 반환값 = 정답 | 재귀 호출 순서, 계산한 값은 메모 | `vector<int> memo(n, -1)`, `unordered_map<long long, long long>` |
| 트리 DP | `d[v][상태]`: v를 루트로 하는 서브트리 기준 값 | 자식이 부모보다 먼저 (BFS 순서의 역순) | `vector<array<int, 2>> d(n + 1)` |
| 위상 정렬 DP | `d[v]`: v까지 선행 작업을 반영한 값 | 위상 정렬 순서 (레슨 05) | `vector<long long> d(n + 1)` |

**1-2. 하향식 DP는 계산 순서를 정하기 어려운 상태 공간에 사용합니다.** 격자에서 값이 큰 칸으로만 이동하는 경로처럼 의존 방향이 입력에 따라 달라지면 재귀 호출로 필요한 상태만 계산합니다. 상태 값의 범위가 10^12처럼 배열 크기를 초과하면 `unordered_map`이나 `map`에 메모합니다.

**1-3. 하향식 DP의 재귀 깊이는 상태 의존 사슬의 길이입니다.** 격자 500 × 500의 최대 깊이는 250,000입니다. 허용 재귀 깊이는 실행 환경의 스택 크기에 따라 다르므로 깊이가 수십만이면 1-4의 반복문 방식을 검토하십시오.

**1-4. 트리 DP는 재귀 대신 BFS 방문 순서의 역순으로 계산할 수 있습니다.** 레슨 04의 `parentAndDepth`와 같은 BFS로 방문 순서를 기록하고 역순으로 순회하면 자식의 값이 부모보다 먼저 확정됩니다. 재귀 깊이 제한이 없습니다.

## 2. 비트 DP: 방문 집합을 정수 1개로 표현

**2-1. 비트 DP는 정점 집합을 n비트 정수 mask로 표현하여 DP 상태에 포함합니다.** 비트 i가 1이면 정점 i를 방문한 상태입니다. 정점 4개에서 0101은 {0, 2}, 1111은 전체 집합입니다. 비트 연산은 3단계 부록 C 비트마스킹과 같습니다.

**2-2. 외판원 순회의 상태는 `dp[mask][cur]` = 0번에서 출발하여 집합 mask를 방문하고 cur에 있는 최소 비용입니다.** 전이는 mask에 없는 정점 nxt로 이동하는 `dp[mask | (1 << nxt)][nxt] = min(dp[mask][cur] + cost[cur][nxt])`입니다. 정답은 `min(dp[전체][last] + cost[last][0])`입니다.

**2-3. 비용이 가장 싼 간선을 우선 선택하는 방식은 최소 비용을 보장하지 않습니다.** 그림 12에서 0 → 1 (비용 2)부터 선택하면 합계 22이고, DP가 계산한 최소 비용은 0 → 2 → 3 → 1 → 0의 21입니다.

| 항목 | 값 |
| --- | --- |
| 상태 수 | 2^n × n |
| 상태당 전이 | n |
| 시간 복잡도 | O(2^n × n^2), n = 16이면 16,777,216회 |
| 메모리 (`int`) | 2^n × n × 4바이트, n = 16이면 4,194,304바이트 |

## 3. C++ STL 사용 기준: 비트 연산, 메모 컨테이너

**3-1. 이 강의에서 사용하는 연산자와 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `1 << n` | 2^n, 전체 집합 수 |
| `(1 << n) - 1` | 전체 집합 (n = 4이면 1111 = 15) |
| `(mask & (1 << i)) != 0` | 정점 i 방문 여부 |
| `mask \| (1 << i)` | 정점 i 추가 |
| `__builtin_popcount(mask)` | 1인 비트 수, GCC와 clang 내장 함수 |
| `int dp[1 << 16][16];` | 전역 상태 배열, 4,194,304바이트 |
| `vector<int> memo(n, -1);` | 하향식 DP 미계산 표시 -1 |
| `unordered_map<long long, long long> memo;` | 상태 값 범위가 넓은 하향식 DP 메모 |
| `max({a, b, c})` | 인자 3개 이상 최댓값, `<algorithm>` |

**3-2. C++ 연산자 우선순위는 `-` > `<<` > `==` > `&` 순서입니다.** `1 << n - 1`은 `1 << (n - 1)`이고, `mask & 1 << i == 0`은 `mask & ((1 << i) == 0)`입니다. 비트 연산식은 괄호로 묶으십시오. 두 식 모두 clang `-Wall`에서 괄호 경고가 출력됩니다.

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `1 << n - 1`로 전체 집합 작성 | `1 << (n - 1)` 계산, n = 4이면 8 | `(1 << n) - 1` |
| `mask & 1 << i == 0`으로 방문 검사 | 항상 0, 미방문 정점도 방문으로 판정 | `(mask & (1 << i)) == 0` |
| 미도달 상태를 `INT_MAX`로 두고 덧셈 | 범위 초과, 정의되지 않은 동작 | `1e9` 같은 여유 있는 값, 덧셈 전 검사 |
| `1 << 32` | 시프트 폭이 `int` 비트 수 이상, 정의되지 않은 동작 | `1LL << 32` |

## 4. 템플릿: 소형 외판원 순회

**4-1. 템플릿은 [`template/bit_dp.hpp`](../src/main/cpp/template/bit_dp.hpp)에 있습니다.** 테스트 [`bit_dp_test.cpp`](../src/test/cpp/template/bit_dp_test.cpp)는 그림 12의 정답 21, 정점 2개, 순회 불가, 정점 16개 완전 그래프를 검사합니다.

```cpp
std::vector<std::vector<int>> dp(1 << n, std::vector<int>(n, inf));
dp[1][0] = 0;
for (int mask = 1; mask <= full; mask++) {
    if ((mask & 1) == 0) continue;
    for (int cur = 0; cur < n; cur++) {
        int base = dp[mask][cur];
        if (base == inf) continue;
        for (int nxt = 0; nxt < n; nxt++) {
            if ((mask & (1 << nxt)) != 0 || cost[cur][nxt] == 0) continue;
            int nextMask = mask | (1 << nxt);
            dp[nextMask][nxt] = std::min(dp[nextMask][nxt], base + cost[cur][nxt]);
        }
    }
}
```

| 항목 | 값 |
| --- | --- |
| 입력 | 비용 행렬 `vector<vector<int>>`, 정점 수 2 이상 16 이하, 0은 이동 불가 |
| 반환 | 최소 순회 비용, 순회 불가 -1 |
| 시간 복잡도 | O(2^n × n^2) |

**4-2. 미도달 값 `inf`는 10^9입니다.** 비용 합 최댓값은 16 × 10^6 = 1.6 × 10^7이므로 `inf`와 구분되고, `inf` 검사 후에만 덧셈하므로 `int` 범위를 초과하지 않습니다.

## 5. 예제 문제: 창고 순회

**5-1. 문제는 직접 작성한 예제입니다.** 창고 N개 사이의 일방통행 이동 비용이 주어집니다. 1번 창고에서 출발하여 모든 창고를 1회씩 방문하고 1번 창고로 돌아오는 최소 비용을 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 창고 수 N (2 ≤ N ≤ 16) |
| 입력 N줄 | i번째 줄 j번째 값: i에서 j로 이동하는 비용 (0 ≤ 비용 ≤ 1,000,000), i ≠ j인데 0이면 이동 불가 |
| 출력 | 최소 순회 비용, 순회할 수 없으면 -1 |

**5-2. 풀이는 [`example/dp/tour.cpp`](../src/main/cpp/example/dp/tour.cpp)에 있습니다.** 입력의 1번 창고는 코드의 0번 정점입니다. 상태 배열은 전역 `int dp[1 << 16][16]`이고 사용할 `mask` 범위만 `fill`로 초기화합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.dp.tour/1.in) | 최소 크기 | N = 2, 왕복 비용 12 |
| [`2.in`](../src/test/resources/judge/example.dp.tour/2.in) | 경계값 | 복귀 간선 없음, -1 출력 |
| [`3.in`](../src/test/resources/judge/example.dp.tour/3.in) | 큰 입력 | N = 16, 이동 불가 칸 약 18% |

## 6. Kotlin 비교: 비트 연산 표기와 우선순위

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 비트 연산 | `and`, `or`, `shl`, `shr` 중위 함수 | `&`, `\|`, `<<`, `>>` 연산자 |
| 비교와 비트 AND 우선순위 | 중위 함수가 `==`보다 먼저 | `==`가 `&`보다 먼저, 괄호 필요 |
| 1인 비트 수 | `mask.countOneBits()` | `__builtin_popcount(mask)` |
| 상태 배열 | `Array(1 shl n) { IntArray(n) }`, 행마다 객체 | `int dp[1 << 16][16]`, 연속 메모리 1개 |
| 미계산 표시 초기화 | `IntArray(n) { -1 }` | `vector<int>(n, -1)`, `memset(d, -1, sizeof d)` |
| 메모 맵 | `HashMap<Long, Long>`, `getOrPut` | `unordered_map<long long, long long>`, `find` 후 삽입 |

## 7. 퀴즈

**Q1.** n = 4일 때 `1 << n - 1`과 `(1 << n) - 1`의 값은 각각 무엇입니까?

<details><summary>정답</summary>

8과 15입니다. 뺄셈이 `<<`보다 우선순위가 높으므로 `1 << n - 1`은 `1 << 3`입니다. 전체 집합 1111(15)은 `(1 << n) - 1`로 작성하십시오.

</details>

**Q2.** 그림 12 비용 행렬의 최소 순회 비용은 얼마이고, 0번에서 비용이 가장 싼 간선부터 선택한 순회 비용은 얼마입니까?

<details><summary>정답</summary>

최소 비용은 21(0 → 2 → 3 → 1 → 0, 9 + 8 + 3 + 1)이고 가장 싼 간선 우선 순회는 22(0 → 1 → 2 → 3 → 0, 2 + 6 + 8 + 6)입니다.

</details>

**Q3.** `mask = 0b0100`, `i = 1`일 때 `mask & 1 << i == 0`의 값은 무엇입니까?

<details><summary>정답</summary>

0입니다. `==`가 `&`보다 먼저 계산되므로 식은 `mask & ((1 << 1) == 0)` = `mask & 0` = 0입니다. 정점 1은 미방문이므로 의도한 결과는 1(true)이고, `(mask & (1 << i)) == 0`으로 작성하면 1입니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 전체 집합을 `1 << n - 1`로 작성 | `1 << (n - 1)` 계산 | `(1 << n) - 1` |
| `mask & 1 << i == 0`으로 방문 검사 | 항상 0, 전이 미발생 | `(mask & (1 << i)) == 0` |
| 미도달 상태를 `INT_MAX`로 두고 덧셈 | 범위 초과, 정의되지 않은 동작 | `1e9`, 덧셈 전 `inf` 검사 |
| 복귀 비용 0(이동 불가)을 검사하지 않음 | 존재하지 않는 길로 복귀, 복귀 불가 입력에서 -1 대신 5 출력 | `cost[last][0] == 0`이면 제외 |

## 9. BOJ 연습 문제: 필수 16, 권장 0

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/Appendix%20E.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오. 1005와 21276은 0x1A 문제집에도 포함된 문제입니다.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [9251](https://www.acmicpc.net/problem/9251) | LCS | 필수 | `vector<vector<int>> d(n + 1, vector<int>(m + 1))`, `max` |
| [9084](https://www.acmicpc.net/problem/9084) | 동전 | 필수 | `vector<int> d(m + 1)`, 테스트 케이스 반복 |
| [12865](https://www.acmicpc.net/problem/12865) | 평범한 배낭 | 필수 | `vector<int> d(k + 1)`, 역순 반복 |
| [1915](https://www.acmicpc.net/problem/1915) | 가장 큰 정사각형 | 필수 | 문자 격자 `s[j] - '0'`, `min({a, b, c})` |
| [1351](https://www.acmicpc.net/problem/1351) | 무한 수열 | 필수 | `unordered_map<long long, long long>` 메모 |
| [1937](https://www.acmicpc.net/problem/1937) | 욕심쟁이 판다 | 필수 | `vector<vector<int>>` 메모, 재귀 함수 |
| [1949](https://www.acmicpc.net/problem/1949) | 우수 마을 | 필수 | BFS 방문 순서 역순, `vector<array<int, 2>>` |
| [1005](https://www.acmicpc.net/problem/1005) | ACM Craft | 필수 | 위상 정렬 순서, `max` |
| [10942](https://www.acmicpc.net/problem/10942) | 팰린드롬? | 필수 | `vector<vector<bool>>`, 구간 길이 오름차순, `'\n'` 출력 |
| [1699](https://www.acmicpc.net/problem/1699) | 제곱수의 합 | 필수 | `vector<int> d(n + 1)`, 제곱수 반복 |
| [9657](https://www.acmicpc.net/problem/9657) | 돌 게임 3 | 필수 | `vector<bool> d(n + 1)` |
| [11660](https://www.acmicpc.net/problem/11660) | 구간 합 구하기 5 | 필수 | 2차원 누적 합 `vector<vector<int>>` |
| [2011](https://www.acmicpc.net/problem/2011) | 암호코드 | 필수 | `vector<long long>`, `% 1'000'000` |
| [12784](https://www.acmicpc.net/problem/12784) | 인하니카 공화국 | 필수 | 가중치 트리, BFS 순서 역순, `min` |
| [25515](https://www.acmicpc.net/problem/25515) | 트리 노드 합의 최댓값 | 필수 | `vector<long long>`, BFS 순서 역순, `max(0LL, x)` |
| [21276](https://www.acmicpc.net/problem/21276) | 계보 복원가 호석 | 필수 | `map<string, int>`, 위상 정렬, `sort` |

| 응용 문제 | 제목 |
| --- | --- |
| [2294](https://www.acmicpc.net/problem/2294) | 동전 2 |
| [2133](https://www.acmicpc.net/problem/2133) | 타일 채우기 |
| [1520](https://www.acmicpc.net/problem/1520) | 내리막 길 |
| [2482](https://www.acmicpc.net/problem/2482) | 색상환 |
| [27501](https://www.acmicpc.net/problem/27501) | RGB트리 |
| [24232](https://www.acmicpc.net/problem/24232) | 망가진 나무 |
| [3665](https://www.acmicpc.net/problem/3665) | 최종 순위 |
| [2611](https://www.acmicpc.net/problem/2611) | 자동차경주 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 16문제 저장소 채점, BOJ 제출 | 2027-03-14 | 학습자 |
| 15주차 완료 조건 확인: 4단계 73문제 채점 통과 | 2027-03-14 | 학습자 |
| [4단계 README 5절](../README.md#5-완료-조건) 완료 조건 확인 | 2027-03-14 | 학습자 |
| [5단계 C++과 Kotlin](../../stage-05-cpp-vs-kotlin/README.md) 시작 | 2027-03-15 | 학습자 |
