# 레슨 01. 0x0E 정렬 I

> **요약** (기준일 2026-11-29)
>
> - 선택 정렬과 버블 정렬은 O(N^2), 병합 정렬은 최악에도 O(N log N)
> - 퀵 정렬은 추가 배열 없이 평균 O(N log N)이지만 피벗 선택에 따라 최악 O(N^2)
> - 실전 풀이는 `std::sort`, 같은 값의 입력 순서가 필요하면 `std::stable_sort` 사용, 직접 구현한 병합 과정은 역순 쌍 개수 같은 응용에 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 원소 8개 병합 정렬 복사 횟수 | 24회 (3단계 × 8개) | 선택 정렬 비교 28회 (8 × 7 ÷ 2) |
> | 정렬된 원소 1,000개, 첫 원소 피벗 퀵 정렬 | 비교 499,500회 | 가운데 피벗 템플릿은 정렬된 10만 개 테스트 통과 |
> | 예제 문제 | 역순 쌍 개수, 채점 케이스 4개 | 정답 최대 4,999,950,000: `long long` 필요 |
> | BOJ 문제 | 필수 8 | 8주차 (2027-01-18 ~ 01-24) |
>
> **다음 작업**: 그림의 병합 3단계를 손으로 따라 작성한 뒤 5절 템플릿을 보지 않고 `merge_sort`를 구현하십시오.

![병합 정렬 분할과 병합 과정](../images/01-merge-sort.svg)

## 1. O(N^2) 정렬: 선택 정렬, 버블 정렬

**1-1. 원문 강의는 [0x0E 정렬 I](https://blog.encrypted.gg/955)입니다.** 강의는 O(N^2) 정렬 2종을 먼저 다루고 이어서 병합 정렬과 퀵 정렬을 다룹니다. 이 레슨은 같은 순서로 C++ 구현 기준을 정리합니다.

**1-2. 선택 정렬은 남은 구간의 최댓값을 찾아 구간 끝과 교환합니다.** 구간 길이를 N, N - 1, ..., 2로 1씩 감소시키며 반복하므로 비교 횟수는 N(N - 1) ÷ 2입니다. 원소 8개는 비교 28회입니다.

**1-3. 버블 정렬은 인접한 두 원소를 비교하여 큰 값을 뒤로 이동합니다.** 1회 순회가 끝나면 가장 큰 값이 끝 위치에 확정되고 비교 횟수는 선택 정렬과 같은 O(N^2)입니다.

| 정렬 | 시간 | 추가 공간 | 안정 정렬 | N = 10^5 대입 (N^2 또는 N log2 N) |
| --- | --- | --- | --- | --- |
| 선택 정렬 | O(N^2) | O(1) | 아님 | 약 5 × 10^9 |
| 버블 정렬 | O(N^2) | O(1) | 맞음 | 약 5 × 10^9 |
| 병합 정렬 | O(N log N) | O(N) | 맞음 | 약 1.7 × 10^6 |
| 퀵 정렬 | 평균 O(N log N), 최악 O(N^2) | O(log N) 재귀 | 아님 | 평균 약 1.7 × 10^6, 최악 약 5 × 10^9 |

**1-4. 안정 정렬은 값이 같은 원소의 입력 순서를 유지하는 정렬입니다.** 나이순으로 정렬할 때 같은 나이의 가입 순서를 유지해야 하는 문제(10814)에서 필요합니다.

## 2. 병합 정렬: 절반 분할 후 병합, O(N log N)

**2-1. 정렬된 두 배열은 앞 원소끼리 비교하여 O(N + M)에 병합합니다.** 그림 오른쪽처럼 `l`, `r` 두 위치를 두고 작은 값을 결과 배열에 배치한 뒤 해당 위치를 1칸 이동합니다. 한쪽이 소진되면 남은 쪽을 순서대로 배치합니다.

**2-2. 병합 정렬은 구간을 절반으로 분할하여 각각 정렬한 뒤 병합합니다.** 원소 N개는 log2 N 단계로 분할되고 단계마다 원소 N개를 복사합니다. 그림의 원소 8개는 3단계 × 8개 = 24회 복사입니다. 템플릿 `merge_sort`는 복사 횟수를 반환하므로 이 값을 테스트로 확인합니다.

**2-3. 같은 값이면 왼쪽 구간 원소를 먼저 배치하여 안정 정렬을 유지합니다.** 비교 조건 `arr[l] <= arr[r]`의 `<=`가 이 규칙입니다. `<`로 바꾸면 정렬 결과의 값 순서는 같지만 같은 값의 입력 순서가 바뀝니다.

**2-4. 임시 배열은 1회만 생성하여 참조로 전달합니다.** 재귀마다 `vector<int> tmp(n)`을 새로 생성하면 할당 횟수가 원소 수에 비례하여 증가합니다.

## 3. 퀵 정렬: 피벗 기준 분할, 평균 O(N log N)

**3-1. 퀵 정렬은 피벗보다 작은 값을 왼쪽, 큰 값을 오른쪽에 배치한 뒤 양쪽을 재귀 정렬합니다.** 분할을 배열 안에서 `swap`으로 처리하므로 추가 배열이 필요하지 않습니다.

**3-2. 피벗이 매번 구간의 최솟값이면 분할이 N - 1개와 0개로 나뉘어 O(N^2)이 됩니다.** 첫 원소를 피벗으로 사용하면 이미 정렬된 입력이 이 경우에 해당합니다. 정렬된 원소 1,000개에서 비교 횟수는 999 + 998 + ... + 1 = 499,500회입니다.

**3-3. 템플릿은 가운데 원소를 피벗으로 사용하고 피벗과 같은 값에서 포인터를 정지합니다.** 같은 값 10만 개와 정렬된 10만 개 입력은 `quick_sort_test`에서 통과합니다. 의도적으로 만든 입력에서는 여전히 최악 O(N^2)이 가능하므로 시간 제한이 빠듯한 문제는 `std::sort`를 사용하십시오.

## 4. C++ STL 사용 기준: sort, stable_sort, merge

**4-1. 범위는 항상 반열린 구간 [first, last)입니다.** `sort(v.begin(), v.end())`의 `v.end()`는 마지막 원소 다음 위치입니다. 배열은 `sort(a, a + n)`으로 작성합니다.

| STL | 용도 | 시간 | 주의 |
| --- | --- | --- | --- |
| `sort(first, last)` | 오름차순 정렬 | O(N log N) (C++11 표준 규정) | 불안정 정렬 |
| `sort(first, last, greater<int>())` | 내림차순 정렬 | O(N log N) | `<functional>` 포함 |
| `stable_sort(first, last, cmp)` | 같은 값의 입력 순서 유지 | O(N log N) (추가 메모리 사용 시) | 10814 나이순 정렬 |
| `merge(a1, a2, b1, b2, out)` | 정렬된 두 범위 병합 | O(N + M) | 출력 범위 크기 미리 확보, 같은 값은 첫 범위 우선 |
| `swap(a, b)` | 두 값 교환 | O(1) | 퀵 정렬 분할 |
| `is_sorted(first, last)` | 정렬 여부 확인 | O(N) | 테스트 검증 |

**4-2. `merge`와 `stable_sort`의 같은 값 처리는 `quiz_test.cpp`에서 확인합니다.** 키가 같은 `(20, 'a')`, `(20, 'c')`는 `stable_sort` 후에도 a, c 순서입니다.

## 5. 템플릿: merge_sort.hpp, quick_sort.hpp

**5-1. 템플릿은 [`template/merge_sort.hpp`](../src/main/cpp/template/merge_sort.hpp)와 [`template/quick_sort.hpp`](../src/main/cpp/template/quick_sort.hpp)에 있습니다.** 테스트 [`merge_sort_test.cpp`](../src/test/cpp/template/merge_sort_test.cpp), [`quick_sort_test.cpp`](../src/test/cpp/template/quick_sort_test.cpp)는 무작위 배열 20개를 `std::sort` 결과와 비교합니다.

```cpp
// 구간 [st, en) 정렬, 반환값은 tmp에 기록한 원소 수(복사 횟수 확인용)
inline long long merge_sort(std::vector<int>& arr, std::vector<int>& tmp, int st, int en) {
    if (en - st <= 1) return 0;
    int mid = (st + en) / 2;
    long long copies = merge_sort(arr, tmp, st, mid) + merge_sort(arr, tmp, mid, en);
    int l = st, r = mid;
    for (int k = st; k < en; k++) {
        if (r == en || (l < mid && arr[l] <= arr[r])) tmp[k] = arr[l++];
        else tmp[k] = arr[r++];
    }
    for (int k = st; k < en; k++) arr[k] = tmp[k];
    return copies + (en - st);
}
```

| 함수 | 시간 | 추가 공간 | 테스트 |
| --- | --- | --- | --- |
| `merge_sorted(a, b)` | O(N + M) | O(N + M) | 정렬된 두 배열 병합, 빈 배열 |
| `merge_sort(arr)` | O(N log N) | O(N) | 무작위 20개, 복사 24회와 64회, 역순 10만 개 |
| `quick_sort(arr)` | 평균 O(N log N), 최악 O(N^2) | O(log N) 재귀 | 무작위 20개, 같은 값 10만 개, 정렬된 10만 개 |

## 6. 예제 문제: 역순 쌍 개수

**6-1. 정수 N개의 배열에서 i < j이고 a[i] > a[j]인 쌍의 개수를 출력하는 문제입니다.** 이중 반복문은 O(N^2)이므로 N = 10^5에서 약 5 × 10^9회 비교가 필요합니다. 병합 과정에서 오른쪽 원소가 먼저 배치되면 왼쪽 구간에 남은 원소가 모두 그 원소보다 큽니다. 이 개수 `mid - l`을 누적하면 O(N log N)입니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 100,000), 둘째 줄 정수 N개 (절댓값 10^9 이하) |
| 출력 | 역순 쌍 개수 |
| 풀이 | [`example/sort/inversion.cpp`](../src/main/cpp/example/sort/inversion.cpp) |
| 정답 범위 | 최대 N(N - 1) ÷ 2 = 4,999,950,000: `long long` 필요 |

| 케이스 | 입력 요약 | 기대 출력 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.sort.inversion/1.in) | N = 1 | 0 | 최소 크기 |
| [2.in](../src/test/resources/judge/example.sort.inversion/2.in) | 5 4 3 2 1 | 10 | 역순 정렬 |
| [3.in](../src/test/resources/judge/example.sort.inversion/3.in) | 같은 값 포함, -10^9 포함 | 11 | 경계값 |
| [4.in](../src/test/resources/judge/example.sort.inversion/4.in) | 1 2 3 4 | 0 | 정렬된 입력 |

**6-2. 같은 값은 역순 쌍이 아니므로 병합 비교는 `<=`를 유지합니다.** 3번 케이스의 3, 3과 2, 2 쌍이 이 조건을 검사합니다.

## 7. Kotlin 비교: 정렬 API

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 배열 오름차순 정렬 | `arr.sort()` | `sort(v.begin(), v.end())` |
| 정렬된 새 배열 | `arr.sortedArray()` | `auto b = a; sort(b.begin(), b.end());` |
| 내림차순 | `arr.sortDescending()` | `sort(v.begin(), v.end(), greater<int>())` |
| 객체 리스트 정렬 안정성 | `sortedBy`, `sortWith` 기본 안정 정렬 | `sort` 불안정, `stable_sort` 별도 함수 |
| 두 값 교환 | `a = b.also { b = a }` | `swap(a, b)` |

## 8. 퀴즈: 3문제

**Q1.** 병합 정렬의 비교 조건 `arr[l] <= arr[r]`를 `arr[l] < arr[r]`로 바꾸면 결과는 어떻게 달라집니까?

<details><summary>정답</summary>

값의 정렬 순서는 같지만 같은 값의 입력 순서가 바뀌어 안정 정렬이 아니게 됩니다. 왼쪽 `(1, 'a')`, 오른쪽 `(1, 'b')`를 병합하면 `<` 조건에서는 `'b'`가 먼저 배치됩니다.

</details>

**Q2.** 원소 16개를 병합 정렬하면 분할 단계 수와 전체 복사 횟수는 얼마입니까?

<details><summary>정답</summary>

분할 단계는 log2 16 = 4단계이고 단계마다 16개를 복사하므로 전체 64회입니다. 템플릿 `merge_sort`의 반환값이 64입니다.

</details>

**Q3.** 첫 원소를 피벗으로 사용하는 퀵 정렬에 정렬된 원소 1,000개를 입력하면 비교 횟수는 얼마입니까?

<details><summary>정답</summary>

999 + 998 + ... + 1 = 499,500회입니다. 피벗이 매번 구간의 최솟값이므로 분할이 999개와 0개로 나뉩니다.

</details>

## 9. 흔한 실수: 5건

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `sort(v.begin(), v.end() + 1)` | 범위 밖 원소 접근, 정의되지 않은 동작 | 끝은 `v.end()`, 배열은 `a + n` |
| 병합에서 `r == en` 검사 누락 | 오른쪽 소진 후 범위 밖 읽기, 정의되지 않은 동작 | 조건 `r == en ||`를 먼저 검사 |
| 정렬 함수 인자를 `vector<int> v` 값 전달로 선언 | 호출마다 O(N) 복사, 호출한 쪽 배열 미변경 | `vector<int>& v` 참조 전달 |
| 재귀마다 `vector<int> tmp(n)` 생성 | 할당 횟수 증가, 시간 초과 가능 | 임시 배열 1회 생성 후 참조 전달 |
| 퀵 정렬 분할에서 `arr[l] <= pivot` 조건으로 이동 | 같은 값 1,000개 입력에서 비교 499,500회, O(N^2) | 피벗과 같은 값에서 정지 (`arr[l] < pivot`) |

## 10. BOJ 문제: 필수 8

**10-1. 문제 분류는 [문제 현황](../../problems.md)과 같습니다.** 0x0E는 추천 표시가 없어 기본 문제 8개가 모두 필수입니다.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [2750](https://www.acmicpc.net/problem/2750) | 수 정렬하기 | 필수 | 선택 정렬 직접 구현 연습, `swap` |
| [2751](https://www.acmicpc.net/problem/2751) | 수 정렬하기 2 | 필수 | `merge_sort` 템플릿, `'\n'` 출력 |
| [10989](https://www.acmicpc.net/problem/10989) | 수 정렬하기 3 | 필수 | 값 빈도 배열 `int cnt[10001]`, 메모리 제한 확인 |
| [11931](https://www.acmicpc.net/problem/11931) | 수 정렬하기 4 | 필수 | `sort(..., greater<int>())` |
| [15688](https://www.acmicpc.net/problem/15688) | 수 정렬하기 5 | 필수 | `sort`, `ios::sync_with_stdio(false)` |
| [10814](https://www.acmicpc.net/problem/10814) | 나이순 정렬 | 필수 | `stable_sort`, 나이만 비교하는 람다 함수 |
| [11650](https://www.acmicpc.net/problem/11650) | 좌표 정렬하기 | 필수 | `vector<pair<int, int>>` 기본 비교 |
| [11651](https://www.acmicpc.net/problem/11651) | 좌표 정렬하기 2 | 필수 | `pair`를 (y, x) 순서로 저장 |

## 11. 풀이 기록: 문제별 결과

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| | | | |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 8문제 저장소 채점, BOJ 제출 | 2027-01-24 | 학습자 |
| `merge_sort` 템플릿 보지 않고 작성 | 2027-01-24 | 학습자 |
| [레슨 02. 0x0F 정렬 II](02-0x0F-sort-2.md) | 2027-01-24 | 학습자 |
