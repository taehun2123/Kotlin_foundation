# 레슨 10. 0x14 투 포인터

> **요약** (기준일 2026-11-29)
>
> - 인덱스 2개 l, r를 각각 최대 N회 증가시켜 연속 구간이나 쌍을 O(N)에 탐색
> - 적용 조건은 단조성: 구간을 확장하면 합이 증가하고 축소하면 감소해야 함 (원소 0 이상)
> - 정렬 후 각 원소마다 이분탐색하는 O(N log N) 풀이를 O(N) 순회로 대체
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 포인터 이동 합계 | 2N 이하 (N = 6에서 9회) | 모든 구간 확인 O(N^2): N(N + 1) ÷ 2 = 21개 |
> | 원소에 음수 포함 [5, -5, 0], 합 0 이하 | 투 포인터 결과 2 | 실제 최장 구간 3 |
> | 예제 문제 | 차이 D 이하 쌍의 개수, 채점 케이스 4개 | 정답 최대 4,999,950,000: `long long` 필요 |
> | BOJ 문제 | 필수 4, 응용 7 | 12주차 (2027-02-15 ~ 02-21) |
>
> **다음 작업**: 그림의 6단계를 limit = 5로 바꿔 직접 계산한 뒤 결과를 `longest_with_sum_at_most`로 확인하십시오.

![투 포인터 구간 이동](../images/10-two-pointer.svg)

## 1. 투 포인터: 구간 양 끝 이동, O(N)

**1-1. 원문 강의는 [0x14 투 포인터](https://blog.encrypted.gg/1004)입니다.** 이 레슨은 같은 방향으로 이동하는 두 포인터 패턴을 C++ 반복문으로 작성합니다.

**1-2. r를 1칸씩 확장하고 조건을 위반하면 l을 이동합니다.** 그림은 합이 6 이하인 가장 긴 구간을 탐색합니다. 단계 4에서 r = 3을 추가하면 합이 10이 되어 l을 3칸 이동하고 합 4로 복구합니다.

**1-3. l과 r는 감소하지 않으므로 이동 횟수 합계는 2N 이하입니다.** 그림에서 r 이동 6회, l 이동 3회로 합계 9회입니다. 모든 구간을 확인하면 N(N + 1) ÷ 2 = 21개 구간을 검사합니다.

## 2. 적용 조건: 단조성

**2-1. 투 포인터는 구간 [l, r]이 조건을 위반하면 [l, r + 1]도 위반하는 문제에 적용합니다.** 원소가 모두 0 이상이면 구간 확장 시 합이 감소하지 않으므로 이 조건이 성립합니다.

**2-2. 원소에 음수가 있으면 단조성이 성립하지 않습니다.** [5, -5, 0], 합 0 이하에서 r = 0일 때 합 5가 조건을 위반하여 l을 이동합니다. 실제로는 [5, -5, 0] 전체 합이 0이므로 최장 길이는 3이지만 투 포인터 결과는 2입니다. 음수 원소가 있으면 누적 합과 정렬, 해시를 사용하십시오.

**2-3. 정렬된 배열의 쌍 문제도 같은 원리로 처리합니다.** 6절 예제는 정렬 후 a[r] - a[l] > D이면 l을 이동합니다. r가 증가하면 조건을 만족하는 최소 l도 감소하지 않습니다.

## 3. 구현 형태: for r, while l

**3-1. 바깥 반복은 r, 안쪽 반복은 l을 이동하는 형태를 기본으로 사용합니다.** l 이동 조건에 `l <= r`를 포함하면 limit가 음수인 입력에서도 범위를 초과하지 않습니다.

```cpp
for (int r = 0; r < static_cast<int>(arr.size()); r++) {
    sum += arr[r];
    while (sum > limit && l <= r) sum -= arr[l++];
    best = std::max(best, r - l + 1);
}
```

**3-2. 구간 안 값의 중복 여부는 빈도 배열이나 `unordered_map`으로 관리합니다.** 템플릿 `longest_distinct`는 r의 값 빈도가 2가 되면 l을 이동하여 중복을 제거합니다. 값 범위가 작으면 `int cnt[100001]` 배열을 사용하여 해시 계산 없이 인덱스로 접근하십시오.

## 4. C++ STL 사용 기준: 정렬, 빈도, 구간 합

| STL, 문법 | 용도 | 시간 | 주의 |
| --- | --- | --- | --- |
| `sort(v.begin(), v.end())` | 쌍 투 포인터 전 정렬 | O(N log N) | 정렬 없이 적용하면 결과 오류 |
| `long long sum` | 구간 합 누적 | O(1) | 원소 합 10^9 초과 시 `int` 오버플로 |
| `unordered_map<int, int> cnt` | 구간 안 값 빈도 | 평균 O(1) | `cnt[x]--` 후 0이면 `erase` 선택 |
| `int cnt[100001]` 전역 배열 | 값 범위가 작은 빈도 | O(1) | 음수 값은 오프셋 필요 |
| `min`, `max` | 최적 길이 갱신 | O(1) | 두 인자 타입 일치 |

## 5. 템플릿: two_pointer.hpp

**5-1. 템플릿은 [`template/two_pointer.hpp`](../src/main/cpp/template/two_pointer.hpp)에 있습니다.** 테스트 [`two_pointer_test.cpp`](../src/test/cpp/template/two_pointer_test.cpp)는 무작위 배열 300개에서 모든 구간 확인 결과와 비교합니다. `longest_with_sum_at_most`의 반복문은 3-1과 같습니다.

```cpp
// 같은 값이 없는 가장 긴 연속 구간 길이
inline int longest_distinct(const std::vector<int>& arr) {
    std::unordered_map<int, int> cnt;
    int best = 0, l = 0;
    for (int r = 0; r < static_cast<int>(arr.size()); r++) {
        cnt[arr[r]]++;
        while (cnt[arr[r]] > 1) cnt[arr[l++]]--;
        best = std::max(best, r - l + 1);
    }
    return best;
}
```

| 함수 | 시간 | 조건 |
| --- | --- | --- |
| `longest_with_sum_at_most(arr, limit)` | O(N) | 원소 0 이상, limit 음수 허용 |
| `longest_distinct(arr)` | 평균 O(N) | `unordered_map` 빈도 |

## 6. 예제 문제: 차이 D 이하 쌍의 개수

**6-1. 정수 N개에서 i < j이고 |a[i] - a[j]| ≤ D인 쌍의 개수를 출력하는 문제입니다.** 정렬 후 r마다 a[r] - a[l] ≤ D를 만족하는 최소 l을 유지하면 r와 짝을 이루는 원소는 r - l개입니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N D (1 ≤ N ≤ 100,000, 0 ≤ D ≤ 2 × 10^9), 둘째 줄 정수 N개 (절댓값 10^9 이하) |
| 출력 | 쌍의 개수 |
| 풀이 | [`example/twopointer/pairs.cpp`](../src/main/cpp/example/twopointer/pairs.cpp) |
| 정답 범위 | 최대 N(N - 1) ÷ 2 = 4,999,950,000: `long long` 필요 |

| 케이스 | 입력 요약 | 기대 출력 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.twopointer.pairs/1.in) | N = 1 | 0 | 최소 크기 |
| [2.in](../src/test/resources/judge/example.twopointer.pairs/2.in) | 같은 값 5개, D = 0 | 10 | 같은 값 |
| [3.in](../src/test/resources/judge/example.twopointer.pairs/3.in) | 1 10 4 7, D = 3 | 3 | 정렬 필요 |
| [4.in](../src/test/resources/judge/example.twopointer.pairs/4.in) | -10^9, 10^9, 0, D = 1,999,999,999 | 2 | 경계값, 최대 차이 2 × 10^9 |

**6-2. 값 범위로 필요한 타입을 계산합니다.** 최대 차이 2 × 10^9는 `INT_MAX` 2,147,483,647 이하이지만 D와 원소를 같은 `long long`으로 저장하면 비교식의 타입 변환을 고려하지 않아도 됩니다. 쌍 개수는 최대 4,999,950,000이므로 `long long`으로 누적합니다. 4번 케이스는 최대 차이 2 × 10^9가 D를 1 초과하는 경계값입니다.

## 7. Kotlin 비교: 반복문 변수

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 포인터 선언 | `var l = 0` | `int l = 0;` |
| 인덱스 반복 | `for (r in arr.indices)` | `for (int r = 0; r < n; r++)` |
| 후위 증가 사용 | `sum -= arr[l++]` | `sum -= arr[l++];` |
| 최댓값 갱신 | `best = maxOf(best, r - l + 1)` | `best = max(best, r - l + 1);` |
| 64비트 누적 | `var sum = 0L` | `long long sum = 0;` |

## 8. 퀴즈: 3문제

**Q1.** arr = [2, 1, 3, 4, 1, 1], limit = 6에서 `longest_with_sum_at_most`의 결과는 무엇입니까?

<details><summary>정답</summary>

3입니다. [2, 1, 3]과 [4, 1, 1]의 합이 각각 6입니다.

</details>

**Q2.** `longest_with_sum_at_most({5, -5, 0}, 0)`의 결과와 실제 최장 길이는 각각 얼마입니까?

<details><summary>정답</summary>

결과는 2, 실제 최장 길이는 3입니다. 음수 원소가 있으면 단조성이 성립하지 않아 투 포인터 결과가 틀립니다.

</details>

**Q3.** N = 100,000에서 `longest_with_sum_at_most`의 l, r 이동 횟수 합계의 상한은 얼마입니까?

<details><summary>정답</summary>

2N = 200,000회입니다. l과 r 모두 0에서 N까지 감소 없이 이동합니다. 그림의 N = 6 입력은 r 6회, l 3회로 합계 9회입니다.

</details>

## 9. 흔한 실수: 4건

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 음수 원소 배열에 합 기준 투 포인터 | [5, -5, 0], 합 0 이하에서 결과 2, 정답 3 | 누적 합, 정렬, 해시 |
| l 이동 조건에 `l <= r` 누락 | limit 음수 입력에서 범위 밖 읽기, 정의되지 않은 동작 | `while (sum > limit && l <= r)` |
| 쌍 개수를 `int`로 누적 | N = 10^5에서 4,999,950,000이 `int` 범위 초과 | `long long` 누적 |
| 정렬 없이 쌍 투 포인터 적용 | [5, 1, 3], D = 1에서 결과 3, 정답 0 | 먼저 `sort` |

## 10. BOJ 문제: 필수 4, 응용 7

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [2230](https://www.acmicpc.net/problem/2230) | 수 고르기 | 필수 | `sort`, 같은 방향 투 포인터 |
| [1806](https://www.acmicpc.net/problem/1806) | 부분합 | 필수 | `long long sum`, 구간 확장, 축소 |
| [1644](https://www.acmicpc.net/problem/1644) | 소수의 연속합 | 필수 | `sieve` 결과 소수 `vector<int>` |
| [2003](https://www.acmicpc.net/problem/2003) | 수들의 합 2 | 필수 | 구간 합 `long long` |

| 응용 문제 | 제목 |
| --- | --- |
| [13144](https://www.acmicpc.net/problem/13144) | List of Unique Numbers |
| [22862](https://www.acmicpc.net/problem/22862) | 가장 긴 짝수 연속한 부분 수열 (large) |
| [2531](https://www.acmicpc.net/problem/2531) | 회전 초밥 |
| [20922](https://www.acmicpc.net/problem/20922) | 겹치는 건 싫어 |
| [2461](https://www.acmicpc.net/problem/2461) | 대표 선수 |
| [2283](https://www.acmicpc.net/problem/2283) | 구간 자르기 |
| [20366](https://www.acmicpc.net/problem/20366) | 같이 눈사람 만들래? |

## 11. 풀이 기록: 문제별 결과

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| | | | |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 4문제 저장소 채점, BOJ 제출 | 2027-02-21 | 학습자 |
| 투 포인터 템플릿 보지 않고 작성 | 2027-02-21 | 학습자 |
| [레슨 11. 0x15 해시](11-0x15-hash.md) | 2027-02-21 | 학습자 |
