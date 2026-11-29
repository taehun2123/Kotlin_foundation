# 레슨 01. 0x03 배열

> **요약** (기준일 2026-11-29)
>
> - 배열은 인덱스 조회 O(1), 중간 삽입과 삭제 O(N)
> - 값의 범위가 작으면 빈도 배열 `int cnt[범위 크기] = {}`로 개수를 O(N)에 집계, 음수 값은 오프셋을 더한 인덱스에 저장
> - `vector` 대입은 원소 전체 복사, `memset`은 바이트 단위이므로 0과 -1 외 값 초기화에 사용 금지
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 인덱스 조회 | O(1) | 연결 리스트 O(N) |
> | 중간 삽입, 삭제 | O(N) | 연결 리스트 O(1) |
> | BOJ 문제 | 필수 4, 권장 4 | 3주차 21문제 중 8문제 |
> | 검증 | 단위 테스트 검사 함수 3개, 예제 채점 케이스 4개 | 퀴즈 검증 `lesson01()` |
>
> **다음 작업**: 그림의 삽입 단계를 4절 `insertAt` 코드와 대조한 뒤 BOJ 10808을 제출하십시오.

![배열 중간 삽입과 빈도 배열](../images/01-array.svg)

## 1. 배열의 성질: 조회 O(1), 삽입과 삭제 O(N)

**1-1. 배열은 같은 타입의 원소를 메모리에 연속으로 저장합니다.** 원문은 [0x03 배열](https://blog.encrypted.gg/927)입니다. 시작 주소와 원소 크기로 k번째 원소의 주소를 계산하므로 인덱스 조회는 O(1)입니다.

| 연산 | 시간 복잡도 | 이유 |
| --- | --- | --- |
| k번째 원소 조회, 변경 | O(1) | 주소 계산 1회 |
| 맨 끝 추가, 삭제 | O(1) | 이동할 원소 없음 |
| 중간 삽입, 삭제 | O(N) | 뒤 원소를 1칸씩 이동 |

**1-2. 중간 삽입은 뒤 원소를 1칸씩 뒤로 이동한 뒤 빈칸에 값을 저장합니다.** 그림 왼쪽은 길이 4 배열의 인덱스 2에 25를 삽입하는 과정입니다. 맨 뒤 원소부터 이동하면 이동 전 값을 덮어쓰지 않습니다. 삭제는 반대로 삭제 위치 다음 원소부터 1칸씩 앞으로 이동합니다.

## 2. 빈도 배열: 값을 인덱스로 사용

**2-1. 값의 범위가 작으면 값 자체를 인덱스로 사용하여 개수를 집계합니다.** 소문자 알파벳은 `ch - 'a'`가 0~25이므로 크기 26 배열에 저장합니다. C++에서 `char - char`의 결과 타입은 `int`입니다.

```cpp
int cnt[26] = {};
for (char ch : string("banana")) cnt[ch - 'a']++;
// cnt[0] = 3 (a), cnt[1] = 1 (b), cnt[13] = 2 (n)
```

**2-2. 음수 값은 오프셋을 더한 인덱스에 저장합니다.** 값 범위가 -1000~1000이면 배열 크기는 2001이고 값 x의 인덱스는 `x + 1000`입니다. 값 범위가 10^9처럼 크면 배열 대신 3단계의 해시(`unordered_map`)를 사용합니다.

| 값 범위 | 배열 크기 | 값 x의 인덱스 |
| --- | --- | --- |
| 소문자 a~z | 26 | `x - 'a'` |
| 숫자 0~9 | 10 | `x` |
| -1000~1000 | 2001 | `x + 1000` |

## 3. C++ STL 사용 기준: 배열, vector, 초기화 함수

**3-1. 이 강의에서 사용하는 C++ 도구와 주의 사항은 아래와 같습니다.**

| 도구 | 사용 예 | 주의 |
| --- | --- | --- |
| 배열 | `int a[10] = {};` | 지역 배열은 `= {}` 없으면 쓰레기 값 |
| `fill` | `fill(a, a + n, -1);` | 끝 위치 미포함, 모든 값 지정 가능 |
| `memset` | `memset(a, 0, sizeof a);` | 바이트 단위, 0과 -1만 의도대로 설정 |
| `vector` | `vector<int> v(n, -1);` | 대입 `b = a`는 원소 전체 복사 |
| `v.insert`, `v.erase` | `v.insert(v.begin() + i, x);` | 뒤 원소 이동으로 O(N) |
| `count` | `count(v.begin(), v.end(), x)` | 전체 순회 O(N) |
| `accumulate` | `accumulate(v.begin(), v.end(), 0LL)` | 초기값 `0`이면 `int`로 누적 |

**3-2. `memset`은 지정한 값을 모든 바이트에 저장합니다.** `memset(a, 1, sizeof a)` 후 `int` 원소는 바이트 4개가 모두 1인 값 16,843,009(`0x01010101`)입니다. -1은 모든 비트가 1이므로 의도대로 설정됩니다. 그 외 값은 `fill`을 사용하십시오.

## 4. 템플릿: array_ops.hpp

**4-1. 템플릿은 [`template/array_ops.hpp`](../src/main/cpp/template/array_ops.hpp)에 있습니다.** 단위 테스트 [`array_ops_test.cpp`](../src/test/cpp/template/array_ops_test.cpp)는 삽입과 삭제, 알파벳 빈도, 음수 오프셋을 검사합니다.

```cpp
inline int insertAt(int arr[], int len, int idx, int num) {
    for (int i = len; i > idx; i--) arr[i] = arr[i - 1]; // 맨 뒤부터 이동해야 값 보존
    arr[idx] = num;
    return len + 1;
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `insertAt(arr, len, idx, num)` | idx 위치 삽입, 새 길이 반환 | O(N) |
| `eraseAt(arr, len, idx)` | idx 위치 삭제, 새 길이 반환 | O(N) |
| `letterCounts(s)` | 소문자 26개 빈도 | O(N) |
| `valueCounts(values, offset)` | -offset~offset 범위 빈도 | O(N + offset) |

## 5. 예제 문제: 최빈값

**5-1. 정수 N개 중 가장 많이 나온 값과 그 개수를 출력합니다.** 직접 작성한 문제입니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 100,000), 둘째 줄 정수 N개 (각 값 -1000 이상 1000 이하) |
| 출력 | 가장 많이 나온 값과 개수를 공백으로 구분하여 1줄, 개수가 같으면 가장 작은 값 |
| 풀이 | [`example/array/mode.cpp`](../src/main/cpp/example/array/mode.cpp) |
| 케이스 | `src/test/resources/judge/example.array.mode/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | N = 1, 값 -1000 | `-1000 1` | 최소 크기, 최솟값 경계 |
| 2 | -5와 3이 각각 2개 | `-5 2` | 개수가 같을 때 작은 값 |
| 3 | 1000이 3개, -1000이 2개 | `1000 3` | 최댓값 경계 |
| 4 | N = 20,000 무작위 | `-642 23` | 큰 입력 |

**5-2. 풀이의 핵심은 오프셋 1000을 더한 빈도 배열입니다.** 비교 연산자가 `>`이므로 개수가 같으면 먼저 확인한 작은 값을 유지합니다.

```cpp
int cnt[2001] = {}; // 지역 배열은 = {} 없이 선언하면 쓰레기 값
for (int i = 0; i < n; i++) {
    int x;
    cin >> x;
    cnt[x + 1000]++;
}
int best = 0;
for (int i = 1; i <= 2000; i++)
    if (cnt[i] > cnt[best]) best = i; // 같은 개수면 작은 값 유지
```

## 6. Kotlin 비교: 배열 생성, 복사, 비교

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 정수 배열 생성 | `val a = IntArray(n)` | `vector<int> a(n);` |
| 초기값 지정 | `IntArray(n) { -1 }` | `vector<int> a(n, -1);` |
| 대입 | `val b = a`, 같은 배열 공유 | `vector<int> b = a;`, 원소 복사 |
| 독립 복사 | `a.copyOf()` | `vector<int> b = a;` |
| 내용 비교 | `a.contentEquals(b)` | `a == b` |
| 정렬 | `a.sort()` | `sort(a.begin(), a.end());` |

## 7. 퀴즈

**Q1.** 아래 코드 실행 후 `cnt[0]`과 `cnt[1]`의 값은 무엇입니까?

```cpp
int cnt[26] = {};
for (char ch : string("banana")) cnt[ch - 'a']++;
```

<details><summary>정답</summary>

`cnt[0]`은 3, `cnt[1]`은 1입니다. 인덱스 0은 `'a'`, 인덱스 1은 `'b'`의 개수입니다.

</details>

**Q2.** `vector<int> a = {1, 2, 3}; vector<int> b = a; b[0] = 9;` 실행 후 `a[0]`의 값은 무엇입니까?

<details><summary>정답</summary>

1입니다. `vector` 대입은 원소 전체를 복사하므로 `b`를 수정해도 `a`는 바뀌지 않습니다. 1단계 Kotlin의 `val b = a`는 같은 배열을 참조하므로 결과가 9입니다.

</details>

**Q3.** `int a[3]; memset(a, 1, sizeof a);` 실행 후 `a[0]`의 값은 무엇입니까?

<details><summary>정답</summary>

16,843,009입니다. `memset`은 바이트 4개에 각각 1을 저장하므로 `0x01010101`입니다. 모든 원소를 1로 설정하려면 `fill(a, a + 3, 1)`을 사용하십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 대문자에 `cnt[ch - 'a']` 사용 | `'A' - 'a'` = -32, 범위 밖 접근, 정의되지 않은 동작 | `ch - 'A'` 또는 `tolower(ch) - 'a'` |
| 음수 값을 그대로 인덱스로 사용 | 범위 밖 접근, 정의되지 않은 동작 | 오프셋을 더한 인덱스 |
| `memset(a, 1, sizeof a)`로 1 초기화 | 원소 값 16,843,009 | `fill(a, a + n, 1)` |
| 지역 배열 `int cnt[26];` 초기화 누락 | 쓰레기 값에서 집계 시작 | `int cnt[26] = {};` |
| `accumulate(v.begin(), v.end(), 0)`로 큰 합 계산 | `int`로 누적, 오버플로 | 초기값 `0LL` |

## 9. BOJ 문제: 필수 4, 권장 4

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x03 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [10808](https://www.acmicpc.net/problem/10808) | 알파벳 개수 | 필수 | `int cnt[26] = {}`, 공백 구분 출력 |
| [2577](https://www.acmicpc.net/problem/2577) | 숫자의 개수 | 필수 | `int cnt[10] = {}`, `to_string`, 곱의 범위 확인 |
| [1475](https://www.acmicpc.net/problem/1475) | 방 번호 | 필수 | `int cnt[10] = {}`, `max_element` |
| [3273](https://www.acmicpc.net/problem/3273) | 두 수의 합 | 필수 | `bool` 전역 배열, 빠른 입출력 |
| [10807](https://www.acmicpc.net/problem/10807) | 개수 세기 | 권장 | 오프셋 인덱스 빈도 배열 |
| [13300](https://www.acmicpc.net/problem/13300) | 방 배정 | 권장 | 2차원 배열 `int cnt[2][7] = {}` |
| [11328](https://www.acmicpc.net/problem/11328) | Strfry | 권장 | 빈도 배열 2개, 배열 비교 또는 `vector` `==` |
| [1919](https://www.acmicpc.net/problem/1919) | 애너그램 만들기 | 권장 | `int cnt[26] = {}`, `abs` |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 10808 | | | |
| 2577 | | | |
| 1475 | | | |
| 3273 | | | |
| 10807 | | | |
| 13300 | | | |
| 11328 | | | |
| 1919 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 필수 4문제, 권장 4문제 제출 | 2026-12-20 | 학습자 |
| [레슨 02. 0x04 연결 리스트](02-0x04-linked-list.md) | 2026-12-20 | 학습자 |
