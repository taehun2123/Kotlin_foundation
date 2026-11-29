# 레슨 09. 0x13 이분탐색

> **요약** (기준일 2026-11-29)
>
> - 정렬된 배열의 탐색 구간을 절반씩 축소하여 O(log N)에 값의 위치를 탐색
> - 중복 값의 개수와 범위는 `lower_bound`(x 이상 첫 위치)와 `upper_bound`(x 초과 첫 위치)로 계산
> - 매개 변수 탐색은 최적화 문제를 단조인 결정 문제로 바꾼 뒤 경계를 이분탐색
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | N = 10^6 배열 탐색 비교 | 최대 약 20회 (log2 10^6 ≈ 19.9) | 선형 탐색 최대 10^6회 |
> | `binary_search(v, 4)`, v = {1, 3, 5} | false (존재 여부만 반환) | `lower_bound` 위치 2 |
> | 예제 문제 | 범위 개수 질의, 구간 분할 최솟값 | 채점 케이스 8개 |
> | BOJ 문제 | 필수 12, 권장 3, 응용 6 | 12주차 (2027-02-15 ~ 02-21) |
>
> **다음 작업**: 그림의 `lower_bound_index` 4단계를 `upper_bound_index(arr, 3)`으로 바꿔 직접 계산한 뒤 결과 4를 테스트로 확인하십시오.

![이분탐색 구간 축소와 매개 변수 탐색](../images/09-binary-search.svg)

## 1. 이분탐색: 정렬된 배열, O(log N)

**1-1. 원문 강의는 [0x13 이분탐색](https://blog.encrypted.gg/985)입니다.** 이 레슨은 STL 이분탐색 함수와 직접 구현한 lower bound, upper bound, 매개 변수 탐색을 정리합니다.

**1-2. 정렬된 배열의 가운데 값과 비교하면 탐색 구간이 절반으로 축소됩니다.** 길이 N 구간은 약 log2 N회 비교 후 길이 1이 됩니다. N = 10^6이면 약 20회입니다.

**1-3. 구간은 반열린 구간 [lo, hi)로 관리합니다.** 시작은 lo = 0, hi = N이고 `lo < hi` 동안 반복합니다. 결과가 "배열 끝(N)"인 경우도 같은 코드로 처리하며 STL 반복자의 `end()`와 같은 규칙입니다.

## 2. lower bound와 upper bound: 중복 값 처리

**2-1. lower bound는 x 이상인 첫 위치, upper bound는 x 초과인 첫 위치입니다.** 그림의 arr = [1, 3, 3, 3, 7, 9]에서 lower bound(3) = 1, upper bound(3) = 4입니다. x가 없으면 두 값이 같습니다.

**2-2. 값 x의 개수는 upper bound(x) - lower bound(x)입니다.** 범위 [lo, hi] 안 원소 개수는 `upper_bound(hi) - lower_bound(lo)`입니다. 6절 예제가 이 식을 사용합니다. `equal_range`는 두 위치를 `pair`로 한 번에 반환합니다.

**2-3. `binary_search`는 존재 여부 `bool`만 반환합니다.** 위치가 필요하면 `lower_bound(v.begin(), v.end(), x) - v.begin()`으로 인덱스를 계산하십시오. 결과가 `v.end()`이면 x 이상인 원소가 없으므로 역참조 전에 확인하십시오.

**2-4. 좌표 압축은 정렬 후 중복을 제거한 배열에서 lower bound 위치를 새 값으로 사용하는 기법입니다.** 중복 제거는 `sort` 후 `v.erase(unique(v.begin(), v.end()), v.end())`입니다. `unique`는 인접한 중복만 제거하므로 정렬하지 않은 [1, 2, 1]은 그대로 남습니다.

## 3. 매개 변수 탐색: 최적화를 결정 문제로 변환

**3-1. "조건을 만족하는 x의 최솟값"을 "x에서 조건 만족 여부"로 바꾸어 판정합니다.** 판정 결과가 x 증가에 따라 false에서 true로 1회만 바뀌면(단조) 경계를 이분탐색으로 탐색합니다. 그림 아래의 ok(x)는 x = 14에서 true로 바뀝니다.

**3-2. 전체 시간은 결정 1회 시간 × log2(탐색 범위)입니다.** 탐색 범위가 10^14이고 결정 1회가 O(N)이면 약 47 × N회 연산입니다.

**3-3. 템플릿 `first_true`는 최솟값, `last_true`는 최댓값을 반환합니다.** `last_true(0, 3000000000LL, [&](long long v) { return v * v <= x; })`는 x = 2 × 10^18의 정수 제곱근 1,414,213,562를 반환합니다. 판정 함수는 람다로 전달합니다.

**3-4. `lo = mid` 형태의 갱신은 `mid`를 올림으로 계산해야 무한 반복을 방지합니다.** lo = 0, hi = 1에서 `mid = (lo + hi) / 2 = 0`이고 조건이 true이면 lo = 0이 유지되어 반복이 끝나지 않습니다. 템플릿처럼 반열린 구간과 `hi = mid`, `lo = mid + 1` 형태를 사용하면 이 문제가 발생하지 않습니다.

## 4. C++ STL 사용 기준: binary_search, lower_bound, unique

| STL | 반환 | 시간 | 주의 |
| --- | --- | --- | --- |
| `binary_search(first, last, x)` | 존재 여부 `bool` | O(log N) | 위치 미반환 |
| `lower_bound(first, last, x)` | x 이상 첫 반복자 | O(log N) | `- v.begin()`으로 인덱스 변환 |
| `upper_bound(first, last, x)` | x 초과 첫 반복자 | O(log N) | 개수는 `upper - lower` |
| `equal_range(first, last, x)` | (lower, upper) `pair` | O(log N) | 구조 분해 `auto [lo, hi]` |
| `unique(first, last)` | 중복 제거 후 새 끝 반복자 | O(N) | 정렬 후 사용, `erase`와 함께 사용 |
| `set::lower_bound(x)` | x 이상 첫 반복자 | O(log N) | `set`에는 멤버 함수 사용 |

**4-1. 모든 이분탐색 함수는 범위가 정렬되어 있다는 전제가 필요합니다.** 정렬하지 않은 범위에 호출하면 결과를 보장하지 않습니다. 탐색 전에 `sort`를 호출하십시오.

## 5. 템플릿: binary_search.hpp

**5-1. 템플릿은 [`template/binary_search.hpp`](../src/main/cpp/template/binary_search.hpp)에 있습니다.** 테스트 [`binary_search_test.cpp`](../src/test/cpp/template/binary_search_test.cpp)는 무작위 정렬 배열 200개에서 직접 구현 결과를 `std::lower_bound`, `std::upper_bound` 결과와 비교합니다.

```cpp
inline int lower_bound_index(const std::vector<int>& arr, int x) {
    int lo = 0, hi = static_cast<int>(arr.size());
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (arr[mid] >= x) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}
```

| 함수 | 반환 | 시간 |
| --- | --- | --- |
| `lower_bound_index(arr, x)` | x 이상 첫 위치, 없으면 `arr.size()` | O(log N) |
| `upper_bound_index(arr, x)` | x 초과 첫 위치, 없으면 `arr.size()` | O(log N) |
| `first_true(lo, hi, ok)` | ok가 true인 최솟값, 없으면 hi + 1 | O(log 범위) × ok 1회 |
| `last_true(lo, hi, ok)` | ok가 true인 최댓값, 없으면 lo - 1 | O(log 범위) × ok 1회 |

## 6. 예제 문제: 범위 개수 질의, 구간 분할

**6-1. 범위 개수 질의 문제는 정수 N개와 질의 Q개 [lo, hi]에 대해 범위 안 원소 개수를 출력합니다.** 정렬 1회 O(N log N) 후 질의마다 `upper_bound(hi) - lower_bound(lo)`로 O(log N)입니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | N, 정수 N개 (절댓값 10^9 이하), Q, 질의 Q줄 lo hi (lo ≤ hi) |
| 출력 | 질의마다 개수 |
| 풀이 | [`example/search/rangecount.cpp`](../src/main/cpp/example/search/rangecount.cpp) |

| 케이스 | 입력 요약 | 기대 출력 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.search.rangecount/1.in) | N = 1, 원소 밖 질의 포함 | 1, 0, 0 | 최소 크기 |
| [2.in](../src/test/resources/judge/example.search.rangecount/2.in) | 중복 3개, 전체 범위 질의 | 3, 6, 0, 6 | 중복 값 |
| [3.in](../src/test/resources/judge/example.search.rangecount/3.in) | 원소 ±10^9 | 1, 1, 0 | 경계값 |

**6-2. 구간 분할 문제는 무게 N개를 순서대로 연속 구간 K개 이하로 나눌 때 구간 합 최댓값의 최솟값을 출력합니다.** 상한 cap을 정하면 앞에서부터 cap을 초과하기 직전까지 묶는 그리디로 필요한 구간 수를 O(N)에 계산합니다. cap이 커질수록 필요한 구간 수가 감소하므로 "구간 수 ≤ K"는 단조 조건입니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N K (1 ≤ K ≤ N ≤ 100,000), 둘째 줄 무게 N개 (1 이상 10^9 이하) |
| 출력 | 구간 합 최댓값의 최솟값 |
| 풀이 | [`example/search/split.cpp`](../src/main/cpp/example/search/split.cpp) |
| 탐색 범위 | 최대 무게 이상, 전체 합 이하 (최대 10^14), `accumulate(..., 0LL)` |

| 케이스 | 입력 요약 | 기대 출력 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.search.split/1.in) | N = 1 | 7 | 최소 크기 |
| [2.in](../src/test/resources/judge/example.search.split/2.in) | K = N | 5 (최대 무게) | 경계값 |
| [3.in](../src/test/resources/judge/example.search.split/3.in) | 1 2 3 4 5, K = 2 | 9 | 일반 입력 |
| [4.in](../src/test/resources/judge/example.search.split/4.in) | 7 2 5 10 8, K = 3 | 14 | 일반 입력 |
| [5.in](../src/test/resources/judge/example.search.split/5.in) | 10^9 3개, K = 1 | 3000000000 | 경계값, `long long` |

## 7. Kotlin 비교: 이분탐색 API

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 존재 확인 | `arr.binarySearch(x) >= 0` | `binary_search(v.begin(), v.end(), x)` |
| 찾지 못한 경우 반환 | `-(삽입 위치) - 1` | `binary_search`는 false, `lower_bound`는 삽입 위치 |
| x 이상 첫 위치 | 직접 구현 | `lower_bound(...) - v.begin()` |
| 정렬 후 중복 제거 | `distinct()` | `v.erase(unique(v.begin(), v.end()), v.end())` |
| 판정 함수 전달 | 람다 함수 `{ it * it <= x }` | 람다 함수 `[&](long long v) { return v * v <= x; }` |

## 8. 퀴즈: 3문제

**Q1.** `vector<int> v = {1, 3, 5};`에서 `binary_search(v.begin(), v.end(), 4)`와 `lower_bound(v.begin(), v.end(), 4) - v.begin()`의 결과는 무엇입니까?

<details><summary>정답</summary>

false와 2입니다. 4는 없고, 4 이상인 첫 원소 5의 위치가 2입니다.

</details>

**Q2.** arr = [1, 3, 3, 3, 7]에서 lower bound(3), upper bound(3), 3의 개수는 각각 얼마입니까?

<details><summary>정답</summary>

1, 4, 3입니다. `equal_range(arr.begin(), arr.end(), 3)`의 두 반복자 차이도 3입니다.

</details>

**Q3.** `while (lo < hi) { int mid = (lo + hi) / 2; if (ok(mid)) lo = mid; else hi = mid - 1; }`에서 lo = 0, hi = 1이고 ok가 항상 true이면 어떻게 됩니까?

<details><summary>정답</summary>

mid = 0이고 lo = 0이 유지되어 무한 반복입니다. `mid = (lo + hi + 1) / 2`로 올림 계산하거나 템플릿의 `last_true`를 사용하십시오.

</details>

## 9. 흔한 실수: 5건

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `int` 범위 `(lo + hi) / 2` | lo = 1.5 × 10^9, hi = 2 × 10^9에서 오버플로, 정의되지 않은 동작 | `lo + (hi - lo) / 2`, `long long` |
| 정렬하지 않은 배열에 `binary_search`, `lower_bound` | 결과 보장 없음 | 탐색 전 `sort` |
| `*lower_bound(...)`를 결과 확인 없이 사용 | `end()` 역참조, 정의되지 않은 동작 | `it != v.end()` 확인 |
| `lo = mid` 갱신에 내림 `mid` | lo = 0, hi = 1에서 무한 반복 | 올림 `mid`, 반열린 구간 템플릿 |
| 정렬 없이 `unique`로 중복 제거 | [1, 2, 1]이 그대로 남음 | `sort` 후 `unique` |

## 10. BOJ 문제: 필수 12, 권장 3, 응용 6

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [1920](https://www.acmicpc.net/problem/1920) | 수 찾기 | 필수 | `sort`, `binary_search` |
| [10816](https://www.acmicpc.net/problem/10816) | 숫자 카드 2 | 필수 | `upper_bound - lower_bound` |
| [18870](https://www.acmicpc.net/problem/18870) | 좌표 압축 | 필수 | `sort`, `unique`, `lower_bound` |
| [2295](https://www.acmicpc.net/problem/2295) | 세 수의 합 | 필수 | 두 수 합 `vector`, `binary_search` |
| [1654](https://www.acmicpc.net/problem/1654) | 랜선 자르기 | 필수 | `last_true`, `long long` 범위 |
| [10815](https://www.acmicpc.net/problem/10815) | 숫자 카드 | 필수 | `binary_search`, 빠른 출력 |
| [1822](https://www.acmicpc.net/problem/1822) | 차집합 | 필수 | `sort`, `binary_search` |
| [16401](https://www.acmicpc.net/problem/16401) | 과자 나눠주기 | 필수 | `last_true`, 결과 0 처리 |
| [2805](https://www.acmicpc.net/problem/2805) | 나무 자르기 | 필수 | `last_true`, `long long` 합 |
| [18869](https://www.acmicpc.net/problem/18869) | 멀티버스 Ⅱ | 필수 | 좌표 압축 결과 `vector` 비교 `==` |
| [2467](https://www.acmicpc.net/problem/2467) | 용액 | 필수 | `lower_bound`, `abs` 비교 |
| [3151](https://www.acmicpc.net/problem/3151) | 합이 0 | 필수 | `upper_bound - lower_bound`, `long long` 개수 |
| [14921](https://www.acmicpc.net/problem/14921) | 용액 합성하기 | 권장 | `lower_bound`, `abs` 비교 |
| [1253](https://www.acmicpc.net/problem/1253) | 좋다 | 권장 | `lower_bound`, 자기 자신 제외 |
| [2143](https://www.acmicpc.net/problem/2143) | 두 배열의 합 | 권장 | 부분 합 `vector` 정렬, `long long` 개수 |

| 응용 문제 | 제목 |
| --- | --- |
| [2473](https://www.acmicpc.net/problem/2473) | 세 용액 |
| [2110](https://www.acmicpc.net/problem/2110) | 공유기 설치 |
| [7453](https://www.acmicpc.net/problem/7453) | 합이 0인 네 정수 |
| [12015](https://www.acmicpc.net/problem/12015) | 가장 긴 증가하는 부분 수열 2 |
| [2512](https://www.acmicpc.net/problem/2512) | 예산 |
| [1477](https://www.acmicpc.net/problem/1477) | 휴게소 세우기 |

## 11. 풀이 기록: 문제별 결과

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| | | | |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 12문제, 권장 3문제 저장소 채점, BOJ 제출 | 2027-02-21 | 학습자 |
| `lower_bound_index` 템플릿 보지 않고 작성 | 2027-02-21 | 학습자 |
| [레슨 10. 0x14 투 포인터](10-0x14-two-pointer.md) | 2027-02-21 | 학습자 |
