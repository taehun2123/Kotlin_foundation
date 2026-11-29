# 레슨 02. 0x0F 정렬 II

> **요약** (기준일 2026-11-29)
>
> - 계수 정렬은 값 범위 K가 작을 때 O(N + K), 기수 정렬은 자릿수마다 안정 정렬 1회
> - C++ 비교 함수는 "a가 b보다 앞이면 true"를 반환하는 `bool` 함수이고 strict weak ordering 조건 필수
> - 다중 기준은 `if` 비교 또는 `tie(...) < tie(...)` 사전순 비교로 작성하고, 같은 키의 입력 순서가 필요하면 `stable_sort` 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 계수 정렬 값 범위 0~10^4 | `int cnt[10001]`, 약 40KB | 값 범위 0~10^9: 약 4GB로 불가 |
> | 기수 정렬 0~10^9 정수 | 자릿수 10회 × (N + 10) | `counting_sort_test`에서 5,000개를 `std::sort` 결과와 비교 |
> | 예제 문제 | 원점 거리 정렬, 채점 케이스 3개 | 거리 제곱 최대 2 × 10^18: `long long` 필요 |
> | BOJ 문제 | 필수 5, 권장 3, 응용 1 | 8주차 (2027-01-18 ~ 01-24) |
>
> **다음 작업**: 그림의 기수 정렬 2회를 직접 따라 작성한 뒤 6절 예제의 비교 기준을 `tuple` 비교로 작성하십시오.

![계수 정렬과 기수 정렬](../images/02-counting-radix.svg)

## 1. 계수 정렬: 값 범위 K, O(N + K)

**1-1. 원문 강의는 [0x0F 정렬 II](https://blog.encrypted.gg/966)입니다.** 강의는 값을 비교하지 않는 정렬 2종과 STL `sort`의 비교 함수 규칙을 다룹니다.

**1-2. 계수 정렬은 값마다 등장 횟수를 집계한 뒤 작은 값부터 횟수만큼 출력합니다.** 집계 O(N), 출력 O(N + K)입니다. 그림 왼쪽의 입력 7개는 `cnt[0..5]`에 집계한 뒤 `cnt[1] = 2`이면 1을 2회 출력합니다.

**1-3. 값 범위가 크면 개수 배열의 메모리가 한계입니다.** `int` 1칸은 4바이트이므로 값 범위 10^4는 약 40KB, 10^9는 약 4GB입니다. 값이 음수를 포함하면 `x - min_value`를 인덱스로 사용하십시오.

## 2. 기수 정렬: 낮은 자리부터 자릿수별 안정 정렬

**2-1. 기수 정렬은 1의 자리, 10의 자리 순서로 자릿수마다 계수 정렬을 1회씩 적용합니다.** 그림 오른쪽에서 1의 자리 정렬 후 12가 17보다 앞에 있습니다. 10의 자리 키가 같은 두 값은 이전 순서를 유지하므로 최종 결과에서도 12가 17보다 앞에 있습니다.

**2-2. 자릿수별 정렬은 반드시 안정 정렬이어야 합니다.** 템플릿은 누적 개수 배열을 만든 뒤 입력을 뒤에서부터 배치하여 안정성을 유지합니다. 같은 방식으로 앞에서부터 배치하면 그림의 입력 결과가 17, 12, 35, 31, 57, 52로 틀립니다.

**2-3. 코딩 테스트에서 기수 정렬을 직접 사용하는 경우는 드뭅니다.** 정수 정렬은 `sort`를 사용하고, 기수 정렬은 안정 정렬을 반복 적용하는 원리 확인용으로 학습하십시오.

## 3. 비교 함수 정렬: bool 반환, strict weak ordering

**3-1. 비교 함수 `cmp(a, b)`는 a가 b보다 앞에 와야 할 때만 true를 반환합니다.** 같은 순위이면 false입니다. 따라서 모든 x에 대해 `cmp(x, x)`는 false여야 합니다.

**3-2. `<=`로 작성한 비교 함수는 strict weak ordering 조건을 위반합니다.** `cmp(5, 5)`가 true이므로 `sort` 호출은 정의되지 않은 동작입니다. 비교 함수는 `<` 또는 `>`만 사용하십시오.

**3-3. 기준이 여러 개이면 앞 기준이 다를 때 바로 반환합니다.** 템플릿 비교 함수는 해결 수 내림차순, 벌점 오름차순, 이름 사전순입니다.

```cpp
inline bool rank_less(const Entry& a, const Entry& b) {
    if (a.solved != b.solved) return a.solved > b.solved;
    if (a.penalty != b.penalty) return a.penalty < b.penalty;
    return a.name < b.name;
}
```

**3-4. `tie`는 참조의 `tuple`을 만들어 사전순으로 비교합니다.** 내림차순 기준은 a와 b의 위치를 교환하여 작성합니다. `tie(b.solved, a.penalty, a.name) < tie(a.solved, b.penalty, b.name)`은 3-3과 같은 결과이고 `multi_key_sort_test`가 모든 쌍에서 확인합니다.

## 4. C++ STL 사용 기준: 비교 함수, pair, tuple

| STL | 용도 | 시간 | 주의 |
| --- | --- | --- | --- |
| `sort(first, last, cmp)` | 비교 함수 기준 정렬 | O(N log N) | `cmp(x, x)`는 false |
| `stable_sort(first, last, cmp)` | 같은 키의 입력 순서 유지 | O(N log N) (추가 메모리 사용 시) | 다중 기준 중 일부만 비교할 때 |
| `pair<int, int>`, `tuple<...>` 기본 비교 | 첫 원소, 다음 원소 순서 사전순 | 원소 수에 비례 | 정렬 기준을 저장 순서로 표현 |
| `tie(a.x, a.y) < tie(b.x, b.y)` | 구조체 다중 기준 비교 | 원소 수에 비례 | 내림차순 키는 a, b 위치 교환 |
| `greater<int>()` | 내림차순 비교 객체 | O(1) | `sort`, `priority_queue`에 사용 |
| `reverse(first, last)` | 범위 뒤집기 | O(N) | 안정 정렬 결과를 뒤집으면 같은 키 순서도 역전 |

## 5. 템플릿: counting_sort.hpp, multi_key_sort.hpp

**5-1. 템플릿은 [`template/counting_sort.hpp`](../src/main/cpp/template/counting_sort.hpp)와 [`template/multi_key_sort.hpp`](../src/main/cpp/template/multi_key_sort.hpp)에 있습니다.** [`counting_sort_test.cpp`](../src/test/cpp/template/counting_sort_test.cpp)는 음수 범위 계수 정렬과 0~10^9 정수 5,000개 기수 정렬을 검사합니다. [`multi_key_sort_test.cpp`](../src/test/cpp/template/multi_key_sort_test.cpp)는 3개 기준 비교 함수를 검사합니다.

```cpp
inline std::vector<int> counting_sort(const std::vector<int>& arr, int min_value, int max_value) {
    std::vector<int> cnt(max_value - min_value + 1);
    for (int x : arr) cnt[x - min_value]++;
    std::vector<int> out;
    out.reserve(arr.size());
    for (int v = 0; v < static_cast<int>(cnt.size()); v++) out.insert(out.end(), cnt[v], v + min_value);
    return out;
}
```

| 함수 | 시간 | 추가 공간 | 조건 |
| --- | --- | --- | --- |
| `counting_sort(arr, min_value, max_value)` | O(N + K) | O(N + K) | K = max_value - min_value + 1 |
| `radix_sort(arr)` | O(D(N + 10)) | O(N) | 0 이상 정수, D = 최댓값 자릿수 |
| `rank_entries(entries)` | O(N log N) | O(N) | `rank_less` 비교 함수 |

## 6. 예제 문제: 원점 거리 정렬

**6-1. 좌표 N개를 원점 거리 오름차순, 거리가 같으면 x 오름차순, x도 같으면 y 오름차순으로 출력하는 문제입니다.** 거리는 제곱 합 x^2 + y^2로 비교하여 실수 오차를 제거합니다. 풀이는 `tuple<long long, int, int>`에 (거리 제곱, x, y)를 저장하고 기본 비교로 정렬합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 100,000), 다음 N줄에 x y (절댓값 10^9 이하) |
| 출력 | 정렬된 좌표를 한 줄에 하나씩 |
| 풀이 | [`example/sort/distance.cpp`](../src/main/cpp/example/sort/distance.cpp) |
| 핵심 코드 | `d = 1LL * x * x + 1LL * y * y;`, `sort(pts.begin(), pts.end());` |

| 케이스 | 입력 요약 | 기대 출력 첫 줄 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.sort.distance/1.in) | 원점 1개 | 0 0 | 최소 크기 |
| [2.in](../src/test/resources/judge/example.sort.distance/2.in) | 거리 1인 점 4개 | -1 0 | 같은 거리, x, y 기준 |
| [3.in](../src/test/resources/judge/example.sort.distance/3.in) | 좌표 10^9, 46341 | 0 -46341 | 경계값, int 오버플로 |

**6-2. 46341^2 = 2,147,488,281은 `INT_MAX` 2,147,483,647을 초과합니다.** `x * x`를 `int`로 계산하면 부호 있는 정수 오버플로로 정의되지 않은 동작입니다. `1LL * x * x`처럼 첫 피연산자를 `long long`으로 만든 뒤 곱하십시오.

## 7. Kotlin 비교: 비교 함수 작성

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 비교 함수 반환 | 음수, 0, 양수 `Int` | `bool` (a가 앞이면 true) |
| 단일 기준 | `sortedBy { it.x }` | `sort(..., [](auto& a, auto& b) { return a.x < b.x; })` |
| 다중 기준 | `compareBy({ it.x }, { it.y })` | `tie(a.x, a.y) < tie(b.x, b.y)` |
| 내림차순 기준 | `compareByDescending { it.x }` | `return a.x > b.x;` |
| 같은 키 순서 유지 | `sortWith` 기본 안정 정렬 | `stable_sort` |

## 8. 퀴즈: 3문제

**Q1.** `vector<pair<int, char>> v = { {3, 'a'}, {1, 'b'}, {3, 'c'} };`를 첫 원소만 비교하는 `stable_sort`로 정렬하면 두 번째 원소의 순서는 무엇입니까?

<details><summary>정답</summary>

b, a, c입니다. `stable_sort`는 키 3인 a와 c의 입력 순서를 유지합니다. `sort`는 같은 키의 순서를 보장하지 않습니다.

</details>

**Q2.** 비교 함수 `[](int a, int b) { return a <= b; }`로 `sort`를 호출하면 어떻게 됩니까?

<details><summary>정답</summary>

정의되지 않은 동작입니다. `cmp(5, 5)`가 true이므로 strict weak ordering 조건을 위반합니다. `return a < b;`로 작성하십시오.

</details>

**Q3.** 값 범위 0~10^9인 정수 10^5개를 계수 정렬하면 `int` 개수 배열의 메모리는 얼마입니까?

<details><summary>정답</summary>

10^9 + 1칸 × 4바이트 = 4,000,000,004바이트(약 4GB)입니다. 값 범위가 원소 수보다 매우 크면 `sort`를 사용하십시오.

</details>

## 9. 흔한 실수: 5건

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 비교 함수에 `<=` 사용 | strict weak ordering 위반, 정의되지 않은 동작 | `<` 또는 `>`만 사용 |
| 같은 키의 입력 순서를 `sort`에 기대 | 순서 보장 없음 | `stable_sort` |
| 오름차순 `stable_sort` 후 `reverse`로 내림차순 | 같은 키의 입력 순서도 역전 | 비교 함수에서 `>` 사용 |
| 계수 정렬에 음수 값을 인덱스로 사용 | 범위 밖 접근, 정의되지 않은 동작 | `x - min_value` 인덱스 |
| 기수 정렬 배치를 앞에서부터 진행 | 같은 자릿값 순서 역전, 정렬 결과 오류 | 누적 개수 배열 사용 시 뒤에서부터 배치 |

## 10. BOJ 문제: 필수 5, 권장 3, 응용 1

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [1431](https://www.acmicpc.net/problem/1431) | 시리얼 번호 | 필수 | 3개 기준 비교 함수, `c - '0'` 자릿수 합 |
| [11652](https://www.acmicpc.net/problem/11652) | 카드 | 필수 | `vector<long long>` 정렬, 같은 값 구간 길이 |
| [5648](https://www.acmicpc.net/problem/5648) | 역원소 정렬 | 필수 | `reverse`, `stoll`, 토큰 단위 `cin >>` |
| [1181](https://www.acmicpc.net/problem/1181) | 단어 정렬 | 필수 | (길이, 문자열) 비교, `unique` |
| [2910](https://www.acmicpc.net/problem/2910) | 빈도 정렬 | 필수 | `map` 빈도와 첫 등장 위치, `stable_sort` |
| [10814](https://www.acmicpc.net/problem/10814) | 나이순 정렬 | 권장 | `stable_sort` (0x0E와 중복) |
| [11656](https://www.acmicpc.net/problem/11656) | 접미사 배열 | 권장 | `substr(i)`, `sort` |
| [10825](https://www.acmicpc.net/problem/10825) | 국영수 | 권장 | `tie` 비교, 내림차순 키 위치 교환 |

| 응용 문제 | 제목 |
| --- | --- |
| [7795](https://www.acmicpc.net/problem/7795) | 먹을 것인가 먹힐 것인가 |

## 11. 풀이 기록: 문제별 결과

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| | | | |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 5문제, 권장 3문제 저장소 채점, BOJ 제출 | 2027-01-24 | 학습자 |
| [레슨 03. 부록 A 문자열 기초](03-appendix-a-string.md) | 2027-01-24 | 학습자 |
