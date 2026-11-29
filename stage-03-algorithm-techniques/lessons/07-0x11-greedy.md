# 레슨 07. 0x11 그리디

> **요약** (기준일 2026-11-29)
>
> - 그리디는 매 단계에서 현재 기준의 최선을 선택하고 이전 선택을 번복하지 않는 방식
> - 정당성은 교환 논증으로 증명하고, 증명이 어려우면 작은 입력 완전 탐색 결과와 비교
> - 대표 형태는 정렬 후 순서대로 선택이며 정렬 기준 1개가 정답 여부를 결정
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 구간 찌르기 그리디 검증 | 무작위 300회 완전 탐색 결과와 일치 | `greedy_test` |
> | 동전 {1, 3, 4}, 금액 6 | 큰 동전 우선 3개 | DP 최적 2개 |
> | 동전 {10, 50, 100, 500} | 금액 10~2,000(10 단위) 전체에서 큰 동전 우선 결과 = DP 결과 | 큰 단위가 작은 단위의 배수 |
> | BOJ 문제 | 필수 9, 권장 4, 응용 4 | 필수 10주차, 권장 11주차 |
>
> **다음 작업**: 그림의 구간 5개를 시작점 기준으로 정렬했을 때의 선택 결과를 계산하고 끝점 기준 결과와 비교하십시오.

![구간 찌르기 그리디와 동전 반례](../images/07-greedy.svg)

## 1. 그리디 정의: 현재 최선 선택, 번복 없음

**1-1. 원문 강의는 [0x11 그리디](https://blog.encrypted.gg/975)입니다.** 이 레슨은 정당성 검증 절차와 C++ 정렬 기준 작성법을 다룹니다.

**1-2. 그리디 알고리즘은 각 단계에서 정해진 기준으로 최선의 원소를 선택하고 다시 검토하지 않습니다.** 정렬 O(N log N) 후 선형 순회 O(N)으로 끝나는 경우가 많아 DP보다 빠르고 코드가 짧습니다.

**1-3. 잘못된 기준의 오류는 예제 입력에서 발견되지 않는 경우가 있습니다.** 그림 오른쪽의 동전 {1, 3, 4}, 금액 6에서 큰 동전 우선은 4 + 1 + 1로 3개이고 최적은 3 + 3으로 2개입니다.

## 2. 정당성 검증: 교환 논증, 완전 탐색 비교

**2-1. 교환 논증은 최적해를 그리디 선택을 포함하는 형태로 바꿔도 결과가 나빠지지 않음을 보이는 증명입니다.** 구간 찌르기에서 끝점이 가장 작은 구간 [s, e]는 최적해의 점 p 1개 이상을 포함합니다. p가 포함되는 구간은 시작점이 p 이하이고 끝점이 e 이상이므로 p를 e로 이동해도 해당 구간은 모두 e를 포함합니다. 따라서 끝점 e를 선택해도 점 개수가 증가하지 않습니다.

**2-2. 증명이 어려우면 작은 입력에서 완전 탐색 결과와 비교합니다.** `greedy_test`는 시작점 0~9, 길이 0~3인 구간을 최대 6개 생성하는 무작위 입력 300개에서 정수 점 0~12의 부분집합 2^13개 완전 탐색 결과와 그리디 결과를 비교합니다.

**2-3. 반례가 발견되면 DP 또는 완전 탐색으로 전환합니다.** 동전 문제는 큰 단위가 작은 단위의 배수일 때 그리디가 성립하고, 그렇지 않으면 [레슨 05](05-0x10-dp.md)의 `min_coins`를 사용합니다.

| 단계 | 작업 | 도구 |
| --- | --- | --- |
| 1 | 그리디 기준 결정 | 정렬 기준 후보 2~3개 작성 |
| 2 | 손으로 반례 탐색 | 같은 값, 포함 관계, 끝점 일치 입력 |
| 3 | 작은 입력 완전 탐색 비교 | 비트마스크, `next_permutation` 전체 탐색 |
| 4 | 반례 발견 시 전환 | DP, 이분탐색 |

## 3. 정렬 기준 그리디: 끝점, 마감 시각

**3-1. 구간 선택 문제는 끝점 오름차순 정렬이 기본 기준입니다.** 그림은 끝점 순서로 구간을 확인하여 점이 없는 구간의 끝점 4, 7을 선택합니다. 시작점 기준으로 정렬하면 [1, 10], [2, 3], [4, 5]에서 점 10 하나만 선택하여 [2, 3]을 덮지 못합니다.

**3-2. 작업 순서 문제는 마감 시각 오름차순이 최대 지연을 최소화합니다.** 6절 예제가 이 기준을 사용합니다. 처리 시간이 짧은 작업부터 처리하면 작업 (1, 100), (10, 10)에서 최대 지연이 1이고 마감 순서는 0입니다.

**3-3. 같은 값의 처리 순서가 결과에 영향을 주면 두 번째 기준을 추가합니다.** 끝점이 같은 구간에서 시작점 순서가 필요하면 `pair`를 (끝점, 시작점) 순서로 저장한 뒤 기본 비교로 정렬하십시오.

## 4. C++ STL 사용 기준: 정렬 기준, 우선순위 큐

| STL | 용도 | 시간 | 주의 |
| --- | --- | --- | --- |
| `sort(v.begin(), v.end(), cmp)` | 그리디 기준 정렬 | O(N log N) | 비교 함수는 `<` 형태 |
| `priority_queue<int>` | 최대 힙 | `push`, `pop` O(log N) | 기본이 최대 힙 |
| `priority_queue<int, vector<int>, greater<int>>` | 최소 힙 | `push`, `pop` O(log N) | 세 번째 인자로 비교 객체 지정 |
| `accumulate(first, last, 0LL)` | 합계 | O(N) | 초기값 타입이 누적 타입 |
| `for (auto [s, e] : v)` | `pair` 구조 분해 | O(N) | C++17 문법 |
| `next_permutation(first, last)` | 순열 전체 탐색 | 호출 1회 최대 N/2회 교환 | 시작 전 정렬 필요 |

## 5. 템플릿: greedy.hpp

**5-1. 템플릿은 [`template/greedy.hpp`](../src/main/cpp/template/greedy.hpp)에 있습니다.** 테스트 [`greedy_test.cpp`](../src/test/cpp/template/greedy_test.cpp)의 `brute` 함수가 완전 탐색 비교 방법의 예시입니다.

```cpp
inline int min_stabbing_points(std::vector<std::pair<int, int>> intervals) {
    std::sort(intervals.begin(), intervals.end(),
              [](const auto& a, const auto& b) { return a.second < b.second; });
    int count = 0;
    long long last = LLONG_MIN;
    for (auto [s, e] : intervals) {
        if (s > last) {
            count++;
            last = e;
        }
    }
    return count;
}
```

| 함수 | 시간 | 검증 |
| --- | --- | --- |
| `min_stabbing_points(intervals)` | O(N log N) | 무작위 300회 완전 탐색 비교, 그림 예시 결과 2 |

**5-2. `last`를 `LLONG_MIN`으로 초기화하여 첫 구간을 항상 선택합니다.** 구간 시작점이 `INT_MIN`인 입력도 `s > last`가 true입니다. 인자를 값으로 받으므로 함수 안의 정렬은 호출한 쪽 배열을 변경하지 않습니다.

## 6. 예제 문제: 최대 지연 최소화

**6-1. 작업 N개의 처리 시간과 마감 시각이 주어질 때 작업을 순서대로 쉬지 않고 처리하여 최대 지연을 최소화하는 문제입니다.** 시각 0에 시작합니다. 작업의 지연은 종료 시각이 마감 시각보다 늦은 시간이고, 늦지 않으면 0입니다. 마감 시각 오름차순으로 처리하면 최적입니다. 풀이는 (마감 시각, 처리 시간) `pair`를 기본 비교로 정렬합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 100,000), 다음 N줄에 처리 시간 마감 시각 (처리 시간 1~10^9, 마감 시각 0~10^14) |
| 출력 | 최대 지연의 최솟값 |
| 풀이 | [`example/greedy/deadline.cpp`](../src/main/cpp/example/greedy/deadline.cpp) |
| 기대 출력 검증 | 케이스 5개 모두 순열 전체 탐색 결과와 일치 |

| 케이스 | 입력 요약 | 기대 출력 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.greedy.deadline/1.in) | (5, 10) | 0 | 최소 크기 |
| [2.in](../src/test/resources/judge/example.greedy.deadline/2.in) | (5, 3) | 2 | 지연 발생 |
| [3.in](../src/test/resources/judge/example.greedy.deadline/3.in) | 작업 3개, 입력 순서 ≠ 마감 순서 | 0 | 정렬 필요 |
| [4.in](../src/test/resources/judge/example.greedy.deadline/4.in) | (4, 4), (3, 5), (2, 6) | 3 | 일반 입력 |
| [5.in](../src/test/resources/judge/example.greedy.deadline/5.in) | (10^9, 10^9) 3개 | 2000000000 | 경계값, 종료 시각 3 × 10^9 |

## 7. Kotlin 비교: 정렬, 우선순위 큐

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 끝점 기준 정렬 | `list.sortedBy { it.second }` | `sort` + 비교 람다 함수 |
| 최소 힙 | `PriorityQueue<Int>()` 기본 | `priority_queue<int, vector<int>, greater<int>>` |
| 최대 힙 | `PriorityQueue(compareByDescending<Int> { it })` | `priority_queue<int>` 기본 |
| 합계 | `list.sumOf { it.toLong() }` | `accumulate(v.begin(), v.end(), 0LL)` |
| 구조 분해 | `for ((s, e) in list)` | `for (auto [s, e] : v)` |

## 8. 퀴즈: 3문제

**Q1.** 동전 {10, 50, 100, 500}에서 큰 동전부터 선택하는 그리디는 최적입니까? 동전 {1, 3, 4}에서는 어떻습니까?

<details><summary>정답</summary>

{10, 50, 100, 500}은 금액 10~2,000의 10 단위 전체에서 그리디 결과와 DP 결과가 같습니다. {1, 3, 4}는 금액 6에서 그리디 3개, DP 2개로 최적이 아닙니다.

</details>

**Q2.** 작업 (처리 시간 1, 마감 100), (처리 시간 10, 마감 10)을 처리 시간이 짧은 순서와 마감 순서로 처리하면 최대 지연은 각각 얼마입니까?

<details><summary>정답</summary>

처리 시간 순서는 1, 10으로 두 번째 작업이 시각 11에 끝나 지연 1입니다. 마감 순서는 10, 1로 시각 10, 11에 끝나 지연 0입니다.

</details>

**Q3.** `priority_queue<int> pq;`에 3, 1, 2를 추가한 뒤 `pq.top()`의 결과는 무엇입니까?

<details><summary>정답</summary>

3입니다. C++ `priority_queue`는 기본이 최대 힙입니다. 최솟값이 필요하면 `priority_queue<int, vector<int>, greater<int>>`를 사용하며 이때 `top()`은 1입니다.

</details>

## 9. 흔한 실수: 5건

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 구간 선택을 시작점 기준으로 정렬 | [1, 10], [2, 3], [4, 5]에서 점 1개로 판정, 정답 2개 | 끝점 기준 정렬 |
| 동전 구성 확인 없이 큰 동전 우선 | {1, 3, 4}, 금액 6에서 3개, 정답 2개 | 배수 관계 확인, 아니면 DP |
| `priority_queue<int>`를 최소 힙으로 사용 | `top()`이 최댓값 | `greater<int>` 지정 |
| `accumulate(v.begin(), v.end(), 0)`으로 큰 합 계산 | 초기값 `int`로 누적, 오버플로 | 초기값 `0LL` |
| 처리 시간 합을 `int`로 누적 | 10^9 3개 합에서 오버플로, 정의되지 않은 동작 | `long long` 누적 |

## 10. BOJ 문제: 필수 9, 권장 4, 응용 4

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [11047](https://www.acmicpc.net/problem/11047) | 동전 0 | 필수 | 정수 나눗셈 `/`, `%` |
| [1931](https://www.acmicpc.net/problem/1931) | 회의실 배정 | 필수 | (끝, 시작) 순서 `pair` 정렬 |
| [2217](https://www.acmicpc.net/problem/2217) | 로프 | 필수 | `sort(..., greater<int>())` |
| [1026](https://www.acmicpc.net/problem/1026) | 보물 | 필수 | `sort`, `greater<int>()` |
| [11399](https://www.acmicpc.net/problem/11399) | ATM | 필수 | `sort`, 누적 합 |
| [2457](https://www.acmicpc.net/problem/2457) | 공주님의 정원 | 필수 | 날짜를 `월 * 100 + 일` 정수로 변환 |
| [1541](https://www.acmicpc.net/problem/1541) | 잃어버린 괄호 | 필수 | 문자 단위 숫자 파싱, 부호 상태 변수 |
| [11501](https://www.acmicpc.net/problem/11501) | 주식 | 필수 | 역순 순회, `long long` 합 |
| [1744](https://www.acmicpc.net/problem/1744) | 수 묶기 | 필수 | 양수, 음수 `vector` 분리 |
| [2847](https://www.acmicpc.net/problem/2847) | 게임을 만든 동준이 | 권장 | 역순 순회 |
| [1439](https://www.acmicpc.net/problem/1439) | 뒤집기 | 권장 | 인접 문자 비교 `s[i] != s[i + 1]` |
| [11000](https://www.acmicpc.net/problem/11000) | 강의실 배정 | 권장 | `priority_queue<int, vector<int>, greater<int>>` |
| [15903](https://www.acmicpc.net/problem/15903) | 카드 합체 놀이 | 권장 | `long long` 최소 힙 |

| 응용 문제 | 제목 |
| --- | --- |
| [2170](https://www.acmicpc.net/problem/2170) | 선 긋기 |
| [1700](https://www.acmicpc.net/problem/1700) | 멀티탭 스케줄링 |
| [8980](https://www.acmicpc.net/problem/8980) | 택배 |
| [7570](https://www.acmicpc.net/problem/7570) | 줄 세우기 |

## 11. 풀이 기록: 문제별 결과

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| | | | |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 9문제 저장소 채점, BOJ 제출 | 2027-02-07 | 학습자 |
| 권장 4문제 저장소 채점, BOJ 제출 | 2027-02-14 | 학습자 |
| [레슨 08. 0x12 수학](08-0x12-math.md) | 2027-02-14 | 학습자 |
