# 레슨 10. 0x0C 백트래킹

> **요약** (기준일 2026-11-29)
>
> - 백트래킹은 선택, 재귀, 선택 취소 순서로 모든 후보를 탐색하고 조건을 위반하는 가지를 건너뜀
> - 순열은 `isUsed` 배열, 조합은 시작값 인자로 중복 선택을 제외
> - `next_permutation`은 정렬된 상태에서 시작해야 모든 순열을 사전 순으로 생성
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | `permutations(n, m)` 결과 수 | n! / (n - m)! | n = 3, m = 2에서 6 |
> | `combinations(n, m)` 결과 수 | C(n, m) | n = 5, m = 3에서 10 |
> | BOJ 문제 | 필수 15, 권장 1, 응용 4 | 5주차 20문제 중 16문제 |
> | 검증 | 단위 테스트 검사 함수 5개, 예제 채점 케이스 4개 | 퀴즈 검증 `lesson10()` |
>
> **다음 작업**: 그림의 [1] 노드 처리 순서를 `pickPerm` 코드와 대조한 뒤 BOJ 15649를 제출하십시오.

![permutations(3, 2)의 상태 공간 트리](../images/10-backtracking.svg)

## 1. 백트래킹 구조: 선택, 재귀, 선택 취소

**1-1. 백트래킹은 현재 상태에서 가능한 선택을 하나씩 적용하고 재귀 호출 후 선택을 취소하는 탐색입니다.** 원문은 [0x0C 백트래킹](https://blog.encrypted.gg/945)입니다. 선택 취소로 상태를 복구하므로 배열 1개로 모든 후보를 차례로 만듭니다.

| 단계 | 코드 | 목적 |
| --- | --- | --- |
| 종료 검사 | `if (k == m)` | 결과 저장 후 반환 |
| 선택 | `arr[k] = i;`, `isUsed[i] = true;` | k번째 자리 결정 |
| 재귀 | `pick(k + 1);` | 다음 자리 결정 |
| 선택 취소 | `isUsed[i] = false;` | 다음 후보 선택 가능 상태로 복구 |

**1-2. 그림은 `permutations(3, 2)`의 상태 공간 트리입니다.** 깊이 k의 노드는 k개를 선택한 상태이고 깊이 2의 노드 6개가 결과입니다. 점선 가지는 `isUsed` 검사로 건너뛴 가지입니다. 선택 취소를 누락하면 결과는 6개가 아니라 `[1, 2]`, `[1, 3]` 2개입니다.

**1-3. 조건을 위반하는 선택을 재귀 호출 전에 건너뛰면 탐색 노드 수가 감소합니다.** 이 방법을 가지치기라고 합니다. 5절 예제는 직전 수와의 차를 재귀 호출 전에 검사합니다.

## 2. 순열, 조합, 중복 허용 변형

**2-1. 반복 범위와 다음 호출 인자로 4가지 형태를 구분합니다.** 결과 수는 n = 3, m = 2 기준입니다.

| 형태 | 반복 범위 | 중복 제외 방법 | 결과 수 |
| --- | --- | --- | --- |
| 순열 | `1~n` | `isUsed[i]` 검사 | 6 |
| 조합 | `start~n` | 다음 호출에 `i + 1` 전달 | 3 |
| 중복 순열 | `1~n` | 없음 | 9 |
| 중복 조합 | `start~n` | 다음 호출에 `i` 전달 | 6 |

**2-2. 입력 수열에서 선택하는 문제는 입력을 정렬한 뒤 인덱스를 선택합니다.** `sort(nums, nums + n)` 후 `nums[i]`를 출력하면 결과가 사전 순입니다. 입력에 같은 값이 있으면 같은 깊이에서 직전에 선택한 값을 변수에 저장하고 같은 값을 건너뜁니다.

**2-3. `next_permutation`은 현재 배열을 사전 순 다음 순열로 바꾸고, 마지막 순열이면 false를 반환합니다.** n개 전체 순열은 정렬 후 `do-while`로 생성합니다. 조합은 0과 1로 구성된 선택 배열에 `next_permutation`을 적용하여 생성할 수 있습니다.

```cpp
vector<int> a = {1, 2, 3, 4};
do {
    // a를 사용
} while (next_permutation(a.begin(), a.end())); // 24회 실행
```

## 3. C++ STL 사용 기준: 전역 배열, next_permutation

**3-1. 이 강의에서 사용하는 C++ 도구와 주의 사항은 아래와 같습니다.**

| 도구 | 사용 예 | 주의 |
| --- | --- | --- |
| 전역 배열 | `int arr[10]; bool isUsed[10];` | 재귀 함수에서 인자 없이 접근, 0으로 자동 초기화 |
| 결과 저장 | `result.push_back(arr);` (`vector<int> arr`) | `push_back`은 복사본 저장 |
| `sort` | `sort(nums, nums + n);` | 사전 순 출력 전에 정렬 |
| `next_permutation` | `do { } while (next_permutation(...));` | 정렬하지 않고 시작하면 일부 순열만 생성 |
| 출력 결합 | `string out;`에 `+=`, 마지막 1회 출력 | 결과마다 `endl`은 결과 수만큼 flush |
| `abs` | `abs(arr[k - 1] - i)` | `<cstdlib>`, `int` 인자 |

## 4. 템플릿: backtracking.hpp

**4-1. 템플릿은 [`template/backtracking.hpp`](../src/main/cpp/template/backtracking.hpp)에 있습니다.** 단위 테스트 [`backtracking_test.cpp`](../src/test/cpp/template/backtracking_test.cpp)는 사전 순 결과, n ≤ 7 순열 개수, `next_permutation` 생성 순서와의 일치, n ≤ 10 조합 개수를 검사합니다.

```cpp
inline void pickPerm(int k, int n, int m, std::vector<int>& arr, std::vector<bool>& isUsed,
                     std::vector<std::vector<int>>& result) {
    if (k == m) {
        result.push_back(arr); // push_back은 arr의 복사본 저장
        return;
    }
    for (int i = 1; i <= n; i++) {
        if (isUsed[i]) continue;
        arr[k] = i;
        isUsed[i] = true;
        pickPerm(k + 1, n, m, arr, isUsed, result);
        isUsed[i] = false; // 선택 취소
    }
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `permutations(n, m)` | 1~n에서 m개 순열, 사전 순 | O(n! / (n - m)! × m) |
| `combinations(n, m)` | 1~n에서 m개 조합, 사전 순 | O(C(n, m) × m) |

## 5. 예제 문제: 간격 순열

**5-1. 다음 수를 선택하는 시점에 직전 수와의 차를 검사하여 조건 위반 가지를 건너뜁니다.** 직접 작성한 문제입니다. 1부터 N까지 정수를 한 번씩 사용한 순열 중 이웃한 두 수의 차가 2 이상인 순열을 모두 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | N (1 ≤ N ≤ 8) |
| 출력 | 첫 줄 순열 개수, 다음 줄부터 순열을 사전 순으로 1줄씩 (수는 공백 구분) |
| 풀이 | [`example/backtracking/gap.cpp`](../src/main/cpp/example/backtracking/gap.cpp) |
| 케이스 | `src/test/resources/judge/example.backtracking.gap/` |

| 케이스 | 입력 | 기대 출력 첫 줄 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | 1 | `1` (다음 줄 `1`) | 최소 크기 |
| 2 | 3 | `0` | 조건을 만족하는 순열 없음 |
| 3 | 4 | `2` (`2 4 1 3`, `3 1 4 2`) | 사전 순 |
| 4 | 8 | `5242` | 큰 입력, 출력 5,243줄 |

**5-2. 조건 검사는 `isUsed` 검사 다음 줄에 추가합니다.** 개수를 먼저 출력해야 하므로 순열은 `string`에 모은 뒤 개수 다음에 출력합니다.

```cpp
for (int i = 1; i <= n; i++) {
    if (isUsed[i]) continue;
    if (k > 0 && abs(arr[k - 1] - i) < 2) continue; // 조건 위반 시 다음 단계 생략
    arr[k] = i;
    isUsed[i] = true;
    pick(k + 1);
    isUsed[i] = false;
}
```

## 6. Kotlin 비교: 결과 저장과 순열 생성

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 상태 배열 | 지역 `IntArray(m)`, `BooleanArray(n + 1)` | 전역 `int arr[10]`, `bool isUsed[10]` |
| 재귀 함수 | 지역 함수 `fun pick(k: Int)` | 전역 함수 `void pick(int k)` |
| 결과 저장 | `result.add(arr.toList())` (복사 필요) | `result.push_back(arr)` (자동 복사) |
| 다음 순열 | 표준 함수 없음 | `next_permutation` |
| 출력 결합 | `arr.joinTo(sb, " ")` | 반복문으로 `out += to_string(x)` |

## 7. 퀴즈

**Q1.** `permutations(3, 2)`의 결과 개수와 마지막 결과는 무엇입니까?

<details><summary>정답</summary>

6개, 마지막 결과는 `{3, 2}`입니다. 사전 순 생성이므로 첫 자리 3에서 남은 수 1, 2 중 2가 마지막입니다.

</details>

**Q2.** `combinations(5, 3)`의 결과 개수, 첫 결과, 마지막 결과는 무엇입니까?

<details><summary>정답</summary>

10개, 첫 결과 `{1, 2, 3}`, 마지막 결과 `{3, 4, 5}`입니다. C(5, 3) = 10입니다.

</details>

**Q3.** 순열 코드에서 `isUsed[i] = false;`를 삭제하고 n = m = 3으로 실행하면 결과는 몇 개입니까?

<details><summary>정답</summary>

1개(`{1, 2, 3}`)입니다. 첫 결과 생성 후 1, 2, 3 모두 사용 중 상태로 남으므로 이후 선택이 불가능합니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 선택 취소 누락 | n = m = 3에서 결과 1개 | 재귀 호출 뒤 `isUsed[i] = false;` |
| `{2, 1, 3}`에서 `next_permutation` 시작 | 6개 중 4개만 생성 | `sort` 후 시작 |
| 조합에서 시작값 전달 누락 | n = 3, m = 2에서 `{1, 1}`, `{2, 1}` 포함 9개 생성 | `pick(k + 1, i + 1)` |
| 테스트 케이스마다 전역 배열 재사용 | 이전 케이스의 `isUsed` 상태 잔존 | 케이스 시작 시 초기화 |
| 결과마다 `endl` 출력 | 결과 수만큼 flush | `'\n'` 또는 `string` 결합 후 1회 출력 |

## 9. BOJ 문제: 필수 15, 권장 1, 응용 4

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x0C 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [15649](https://www.acmicpc.net/problem/15649) | N과 M (1) | 필수 | 전역 `arr`, `isUsed`, `'\n'` 출력 |
| [9663](https://www.acmicpc.net/problem/9663) | N-Queen | 필수 | `bool` 사용 여부 배열 3개 |
| [1182](https://www.acmicpc.net/problem/1182) | 부분수열의 합 | 필수 | 부분집합 재귀, 공집합 제외 확인 |
| [15650](https://www.acmicpc.net/problem/15650) | N과 M (2) | 필수 | 조합 시작값 인자 |
| [15651](https://www.acmicpc.net/problem/15651) | N과 M (3) | 필수 | 중복 순열, 빠른 출력 |
| [15652](https://www.acmicpc.net/problem/15652) | N과 M (4) | 필수 | 중복 조합, 시작값 인자 |
| [15654](https://www.acmicpc.net/problem/15654) | N과 M (5) | 필수 | `sort` 후 인덱스 순열 |
| [15655](https://www.acmicpc.net/problem/15655) | N과 M (6) | 필수 | `sort` 후 인덱스 조합 |
| [15656](https://www.acmicpc.net/problem/15656) | N과 M (7) | 필수 | `sort` 후 중복 순열 |
| [15657](https://www.acmicpc.net/problem/15657) | N과 M (8) | 필수 | `sort` 후 중복 조합 |
| [15663](https://www.acmicpc.net/problem/15663) | N과 M (9) | 필수 | 직전 선택값 변수, `isUsed` |
| [15664](https://www.acmicpc.net/problem/15664) | N과 M (10) | 필수 | 직전 선택값 변수, 시작값 인자 |
| [15665](https://www.acmicpc.net/problem/15665) | N과 M (11) | 필수 | 직전 선택값 변수, 중복 순열 |
| [15666](https://www.acmicpc.net/problem/15666) | N과 M (12) | 필수 | 직전 선택값 변수, 중복 조합 |
| [6603](https://www.acmicpc.net/problem/6603) | 로또 | 필수 | 조합 또는 0, 1 선택 배열 `next_permutation`, 입력 0 종료 |
| [1759](https://www.acmicpc.net/problem/1759) | 암호 만들기 | 권장 | `sort`, 모음 판별 `string("aeiou").find(ch)` |

**9-2. 응용 문제는 2단계 기본 120문제에 포함하지 않습니다.** [20주 계획](../../ROADMAP.md)의 16~20주차에 주 3문제씩 선택하여 풀이하십시오.

| 문제 | 제목 |
| --- | --- |
| [1941](https://www.acmicpc.net/problem/1941) | 소문난 칠공주 |
| [16987](https://www.acmicpc.net/problem/16987) | 계란으로 계란치기 |
| [18809](https://www.acmicpc.net/problem/18809) | Gaaaaaaaaaarden |
| [1799](https://www.acmicpc.net/problem/1799) | 비숍 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 15649 | | | |
| 9663 | | | |
| 1182 | | | |
| 15650 | | | |
| 15651 | | | |
| 15652 | | | |
| 15654 | | | |
| 15655 | | | |
| 15656 | | | |
| 15657 | | | |
| 15663 | | | |
| 15664 | | | |
| 15665 | | | |
| 15666 | | | |
| 6603 | | | |
| 1759 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 필수 15문제, 권장 1문제 제출 | 2027-01-03 | 학습자 |
| [레슨 11. 0x0D 시뮬레이션](11-0x0D-simulation.md) 연습 4문제 | 2027-01-03 | 학습자 |
