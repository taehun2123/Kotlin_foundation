# 레슨 10. 0x1E KMP

> **요약** (기준일 2026-11-29)
>
> - KMP는 실패 함수로 불일치 시 패턴 이동 위치를 정하여 문자열 검색을 O(N + M)에 처리
> - 실패 함수 `f[i]`는 `p[0..i]`에서 접두사와 접미사가 같은 최대 길이(자기 자신 제외)
> - `std::string::find`는 최악 입력에서 길이 2배마다 시간이 약 4배 증가하므로 큰 입력은 KMP 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | KMP 시간 복잡도 | O(N + M) | 단순 비교 최악 O(N × M) |
> | `string::find` 최악 입력 측정 | 텍스트 200,000자에서 177~181ms | 텍스트 100,000자에서 41~42ms |
> | 템플릿 단위 테스트 | `kmp_test.cpp` 통과, 검사 함수 3개 | 텍스트 1,000,000자 최악 입력 포함 |
> | 예제 채점 케이스 | 5개 (`example.kmp.find`) | 최소 1, 경계 2, 텍스트 200,000자 2 |
> | BOJ 문제 | 필수 3, 권장 0 | 응용 5문제는 선택 |
>
> **다음 작업**: 패턴 `"AABAAA"`의 실패 함수를 직접 계산한 뒤 `failure` 함수 결과와 비교하십시오.

![KMP 실패 함수와 패턴 이동](../images/10-kmp.svg)

## 1. 단순 비교의 최악 시간: O(N × M)

**1-1. 단순 문자열 검색은 텍스트의 시작 위치마다 패턴을 처음부터 비교합니다.** 원문은 [0x1E KMP](https://blog.encrypted.gg/1040)입니다. 텍스트 `"aaa...ab"`에서 패턴 `"aa...ab"`를 검색하면 시작 위치마다 패턴 끝까지 비교한 뒤 실패하므로 비교 횟수가 N × M에 비례합니다.

**1-2. `std::string::find`의 최악 입력 실행 시간은 아래와 같습니다.** 2026-11-29에 Apple clang 21.0.0, libc++, `-O2`로 3회 측정했습니다. 텍스트는 `'a'`를 n - 1개 반복하고 `"b"`를 붙인 문자열, 패턴은 `'a'`를 n / 2 - 1개 반복하고 `"b"`를 붙인 문자열입니다.

| 텍스트 길이 n | 패턴 길이 | `find` 시간 |
| --- | --- | --- |
| 50,000 | 25,000 | 10.1~10.6ms |
| 100,000 | 50,000 | 40.7~41.9ms |
| 200,000 | 100,000 | 177.3~181.0ms |

**1-3. 텍스트 길이가 2배가 될 때 시간은 약 4배 증가합니다.** O(N × M) 증가율과 같습니다. 템플릿 `kmpSearch`는 텍스트 1,000,000자, 패턴 500,000자 최악 입력을 `kmp_test.cpp`에서 처리합니다.

## 2. 실패 함수: 접두사와 접미사가 같은 최대 길이

**2-1. `f[i]`는 패턴의 앞부분 `p[0..i]`에서 접두사와 접미사가 같은 최대 길이입니다.** 문자열 전체는 제외합니다. 그림 10에서 `"ABABA"`의 접두사 `"ABA"`와 접미사 `"ABA"`가 같으므로 `f[4] = 3`입니다.

**2-2. 실패 함수는 패턴 자신에 KMP 검색을 적용하여 O(M)에 계산합니다.** j는 현재까지 일치한 접두사 길이입니다. `p[i] != p[j]`이면 `j = f[j - 1]`로 더 짧은 접두사로 이동하고, 같으면 j를 1 증가시킵니다.

| i | 0 | 1 | 2 | 3 | 4 | 5 |
| --- | --- | --- | --- | --- | --- | --- |
| `p[i]` | A | B | A | B | A | C |
| `f[i]` | 0 | 0 | 1 | 2 | 3 | 0 |

## 3. KMP 검색: 텍스트 위치는 감소하지 않음

**3-1. 텍스트 `t[i]`와 패턴 `p[j]`가 다르면 j만 `f[j - 1]`로 이동합니다.** 일치한 j글자 중 끝 `f[j - 1]`글자는 패턴 앞부분과 같으므로 다시 비교하지 않습니다. 그림 10에서 i = 5의 불일치 후 j는 5에서 3으로 이동하고 i는 5에 머뭅니다.

**3-2. 패턴 전체가 일치하면 시작 위치 `i - m + 1`을 기록하고 `j = f[j - 1]`로 이동합니다.** j를 0으로 초기화하면 겹치는 위치를 놓칩니다. `"aaaa"`에서 `"aa"`는 위치 0, 1, 2의 3회입니다.

**3-3. 전체 시간은 O(N + M)입니다.** i는 N회 증가하고, j는 i 증가 1회당 최대 1 증가합니다. `while`의 j 감소 총량은 j 증가 총량 이하이므로 N 이하입니다.

## 4. C++ STL 사용 기준: string, find, substr

**4-1. 이 강의에서 사용하는 STL은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `s.size()`, `s[i]` | 길이, i번째 `char` |
| `s.find(p)`, `s.find(p, pos)` | 단순 비교 검색, 없으면 `string::npos` |
| `s.substr(pos, len)` | pos부터 길이 len 부분 문자열 |
| `getline(cin, s);` | 공백 포함 1줄 입력, 줄 끝 문자 제외 |
| `vector<int> f(p.size());` | 실패 함수 |
| `string(n, 'a')` | 같은 문자 n개 문자열 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| `cin >> n;` 다음 `getline(cin, s);` | 숫자 뒤 줄 끝 문자까지만 읽어 빈 문자열 | `cin.ignore()` 후 `getline` |
| `find` 반복에서 다음 시작을 `pos + p.size()`로 지정 | 겹치는 위치 누락, `"aaaa"`에서 `"aa"` 2회 | `pos + 1` 또는 KMP |
| `substr(pos, len)`의 len을 끝 인덱스로 사용 | 다른 구간 추출 | len = 끝 - pos |
| `int pos = s.find(p);` | `npos`를 `int`로 변환, 구현 정의 값 | `size_t pos`, `pos != string::npos` |

## 5. 템플릿: 실패 함수와 검색

**5-1. 템플릿은 [`template/kmp.hpp`](../src/main/cpp/template/kmp.hpp)에 있습니다.** 테스트 [`kmp_test.cpp`](../src/test/cpp/template/kmp_test.cpp)는 그림 10의 실패 함수와 검색 위치, 겹치는 위치, 텍스트 1,000,000자 최악 입력을 검사합니다.

```cpp
inline std::vector<int> failure(const std::string& p) {
    std::vector<int> f(p.size());
    int j = 0;
    for (int i = 1; i < (int)p.size(); i++) {
        while (j > 0 && p[i] != p[j]) j = f[j - 1];
        if (p[i] == p[j]) j++;
        f[i] = j;
    }
    return f;
}

inline std::vector<int> kmpSearch(const std::string& text, const std::string& pattern) {
    std::vector<int> f = failure(pattern), result;
    const int m = pattern.size();
    int j = 0;
    for (int i = 0; i < (int)text.size(); i++) {
        while (j > 0 && text[i] != pattern[j]) j = f[j - 1];
        if (text[i] == pattern[j]) j++;
        if (j == m) {
            result.push_back(i - m + 1);
            j = f[j - 1];
        }
    }
    return result;
}
```

| 함수 | 반환 | 시간 복잡도 |
| --- | --- | --- |
| `failure(p)` | 실패 함수 `vector<int>` | O(M) |
| `kmpSearch(text, pattern)` | 0 기준 시작 위치 목록, 겹치는 위치 포함 | O(N + M) |

## 6. 예제 문제: 패턴 위치

**6-1. 문제는 직접 작성한 예제입니다.** 텍스트 T에서 패턴 P가 등장하는 횟수, 첫 위치, 마지막 위치를 출력합니다. 겹치는 등장도 각각 셉니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 텍스트 T, 소문자 (1 ≤ T 길이 ≤ 1,000,000) |
| 입력 2줄 | 패턴 P, 소문자 (1 ≤ P 길이 ≤ T 길이) |
| 출력 | `횟수 첫위치 마지막위치` 1줄 (위치는 1 기준), 등장하지 않으면 0 |

**6-2. 풀이는 [`example/kmp/find.cpp`](../src/main/cpp/example/kmp/find.cpp)에 있습니다.** 공백 없는 소문자 문자열이므로 `cin >> t >> p`로 입력합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.kmp.find/1.in) | 최소 크기 | 텍스트, 패턴 길이 1 |
| [`2.in`](../src/test/resources/judge/example.kmp.find/2.in) | 경계값 | `"aaaa"`, `"aa"` 겹치는 등장 3회 |
| [`3.in`](../src/test/resources/judge/example.kmp.find/3.in) | 경계값 | 등장 없음, 0 출력 |
| [`4.in`](../src/test/resources/judge/example.kmp.find/4.in) | 큰 입력 | 텍스트 200,000자, 패턴 1,000자, 단순 비교 최악 형태 |
| [`5.in`](../src/test/resources/judge/example.kmp.find/5.in) | 큰 입력 | 텍스트 200,000자, 패턴 100,000자, 등장 100,001회 |

## 7. Kotlin 비교: String API와 std::string

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 길이 | `s.length` | `s.size()` |
| 단순 검색 | `s.indexOf(p)`, 없으면 -1 | `s.find(p)`, 없으면 `string::npos` |
| 부분 문자열 | `s.substring(start, end)`, 끝 인덱스 | `s.substr(pos, len)`, 길이 |
| 공백 포함 줄 입력 | `br.readLine()` | `getline(cin, s)` |
| 실패 함수 배열 | `IntArray(p.length)` | `vector<int> f(p.size());` |
| 문자열 변경 | 불변, `StringBuilder` 사용 | 가변, `s[i] = 'x'` 가능 |

## 8. 퀴즈

**Q1.** `failure("ABABAC")`의 결과는 무엇입니까?

<details><summary>정답</summary>

`{0, 0, 1, 2, 3, 0}`입니다. 마지막 문자 C로 끝나는 접두사가 없으므로 `f[5] = 0`입니다.

</details>

**Q2.** 텍스트 `"aaaa"`에서 패턴 `"aa"`의 등장 횟수를 `kmpSearch`와 `pos = s.find(p, pos + p.size())` 반복으로 계산하면 각각 몇 회입니까?

<details><summary>정답</summary>

3회와 2회입니다. `kmpSearch`는 위치 0, 1, 2를 모두 반환합니다. 다음 검색을 일치 구간 뒤에서 시작하면 위치 0, 2만 찾습니다. `pos + 1`부터 다시 검색하면 3회입니다.

</details>

**Q3.** 실패 함수 계산의 `while (j > 0 && p[i] != p[j])`를 `if`로 바꾸면 `"aaab"`의 결과는 무엇입니까?

<details><summary>정답</summary>

`{0, 1, 2, 1}`입니다. 정답은 `{0, 1, 2, 0}`입니다. i = 3에서 `p[3] = 'b'`와 `p[2] = 'a'`가 달라 j가 2에서 `f[1] = 1`로 이동합니다. `p[3]`과 `p[1]`도 다르므로 j는 `f[0] = 0`까지 이동해야 합니다. `if`는 1회만 이동하고 j = 1을 `f[3]`에 저장합니다.

</details>

## 9. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `while` 대신 `if`로 j 1회 이동 | 실패 함수 값 오류 (`"aaab"`의 `f[3] = 1`) | `while (j > 0 && ...)` |
| 일치 후 j를 0으로 초기화 | 겹치는 위치 누락 (`"aaaa"`, `"aa"`에서 0, 2만 검색) | `j = f[j - 1]` |
| 실패 함수 반복을 i = 0부터 시작 | `f[0] = 1`, 자기 자신 포함 | `for (int i = 1; ...)` |
| `substr(2, 4)`를 인덱스 2~3 추출로 가정 | `"abcdef"`에서 `"cdef"` 추출 | 두 번째 인자는 길이 |
| `cin >> n` 직후 `getline` | 빈 문자열 입력 | `cin.ignore()` |

## 10. BOJ 연습 문제: 필수 3, 권장 0

**10-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x1E.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [16916](https://www.acmicpc.net/problem/16916) | 부분 문자열 | 필수 | `kmpSearch`, `empty()` |
| [16172](https://www.acmicpc.net/problem/16172) | 나는 친구가 적다 (Large) | 필수 | `isalpha`로 문자 선별, `kmpSearch` |
| [1786](https://www.acmicpc.net/problem/1786) | 찾기 | 필수 | 공백 포함 줄 `getline`, 1 기준 위치, `'\n'` 출력 |

| 응용 문제 | 제목 |
| --- | --- |
| [1893](https://www.acmicpc.net/problem/1893) | 시저 암호 |
| [1305](https://www.acmicpc.net/problem/1305) | 광고 |
| [4354](https://www.acmicpc.net/problem/4354) | 문자열 제곱 |
| [11585](https://www.acmicpc.net/problem/11585) | 속타는 저녁 메뉴 |
| [10266](https://www.acmicpc.net/problem/10266) | 시계 사진들 |

## 11. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 3문제 저장소 채점, BOJ 제출 | 2027-03-14 | 학습자 |
| [레슨 11. 0x1F 트라이](11-0x1F-trie.md) | 2027-03-14 | 학습자 |
