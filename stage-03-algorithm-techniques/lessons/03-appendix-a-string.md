# 레슨 03. 부록 A 문자열 기초

> **요약** (기준일 2026-11-29)
>
> - C++ `char`는 정수 타입이므로 `'a' + 2`는 `int` 99이고 문자로 출력하려면 `char('a' + 2)`로 변환
> - `std::string`은 수정 가능 객체이므로 `s += c`는 분할 상환 O(1), `s = s + c`는 매번 새 문자열을 만들어 O(N)
> - `substr(pos, len)`은 길이를 받고 Kotlin `substring(start, end)`는 끝 위치를 받음
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | `s = s + c` 2 × 10^5회 | 약 297ms (로컬 측정) | `s += c` 2 × 10^5회 약 0.4ms |
> | `cout << 'a' + 2` | 99 | `cout << char('a' + 2)`: c |
> | 예제 문제 | 카이사르 복호화, 채점 케이스 4개 | 이동 칸 수 최대 10^9: `k % 26` 사용 |
> | BOJ 문제 | 필수 9, 권장 7 | 필수 8주차, 권장 9주차 |
>
> **다음 작업**: 1절 표의 식 5개를 직접 컴파일하여 출력값을 확인하십시오.

![문자 코드 계산과 문자 추가 방식](../images/03-string-builder.svg)

## 1. 문자와 문자 코드: char는 정수 타입

**1-1. 원문 강의는 [부록 A 문자열 기초](https://blog.encrypted.gg/1081)입니다.** 강의는 C++ `string`과 `char` 연산, 문자열 처리 함수를 다룹니다. 이 레슨은 같은 범위를 직접 작성한 템플릿과 예제로 정리합니다.

**1-2. `char`와 정수의 산술 연산 결과는 `int`입니다.** 정수 승격 규칙으로 `char` 피연산자가 `int`로 변환된 뒤 계산됩니다. `cout`은 `int`를 숫자로, `char`를 문자로 출력하므로 결과를 문자로 출력하려면 `char`로 변환하십시오.

| 식 | 결과 타입 | 값 |
| --- | --- | --- |
| `'a' + 2` | `int` | 99 |
| `char('a' + 2)` | `char` | `'c'` |
| `'c' - 'a'` | `int` | 2 |
| `'7' - '0'` | `int` | 7 |
| `toupper('b')` | `int` | 66 (`char`로 변환하면 `'B'`) |

**1-3. 알파벳 빈도는 `int cnt[26]`과 `c - 'a'` 인덱스로 집계합니다.** 템플릿 `letter_count("banana, BANANA")`는 소문자만 집계하여 a 3개, n 2개, b 1개를 반환합니다.

**1-4. `isdigit`, `isalpha`에 음수 `char`를 전달하면 정의되지 않은 동작입니다.** 한글 UTF-8 바이트는 `char`가 부호 있는 환경에서 음수입니다. `isdigit(static_cast<unsigned char>(c))` 또는 `'0' <= c && c <= '9'`를 사용하십시오.

## 2. 문자 추가: s += c와 s = s + c

**2-1. `s += c`와 `s.push_back(c)`는 기존 버퍼 끝에 문자를 추가합니다.** 그림 오른쪽처럼 용량이 부족할 때만 더 큰 버퍼로 확장하므로 [레슨 04 동적 배열](04-appendix-b-dynamic-array.md)과 같은 원리로 추가 1회는 분할 상환 O(1)입니다.

**2-2. `s = s + c`는 `s + c`에서 길이 k + 1인 새 문자열을 만든 뒤 대입합니다.** 그림 왼쪽처럼 길이 k인 문자열에 1문자를 추가할 때마다 k문자를 복사하므로 N회 반복의 복사 합계는 N(N - 1) ÷ 2입니다. N = 10^5이면 4,999,950,000회입니다.

**2-3. 로컬 측정(Apple clang 21, -O2) 결과 N = 2 × 10^5에서 `s = s + c`는 약 297ms, `s += c`는 약 0.4ms입니다.** N = 10^5에서는 각각 약 112ms, 0.2ms입니다. N이 2배일 때 `s = s + c`의 시간은 2배를 초과하여 증가합니다.

## 3. 문자열 함수: 부분 문자열, 검색, 입력

**3-1. `substr(pos, len)`은 `pos`부터 길이 `len`인 부분 문자열을 반환합니다.** `string("hello").substr(1, 3)`은 `"ell"`입니다. `len`을 생략하면 끝까지 반환합니다. `pos`가 길이와 같으면 빈 문자열이고, 길이를 초과하면 `std::out_of_range` 예외가 발생합니다.

**3-2. `find`는 찾지 못하면 `string::npos`를 반환합니다.** 두 번째 인자로 검색 시작 위치를 지정합니다. 템플릿 `count_occurrences`는 찾은 위치 + 1부터 다시 검색하므로 겹치는 등장을 모두 집계합니다. `"aaa"`에서 `"aa"`는 2회입니다.

**3-3. 겹침을 허용하지 않는 문제는 찾은 위치 + 패턴 길이부터 다시 검색합니다.** 같은 입력 `"aaa"`, `"aa"`에서 겹침 미허용 결과는 1회입니다.

**3-4. `cin >> n` 직후 `getline`은 숫자 뒤의 줄바꿈만 읽어 빈 문자열을 반환합니다.** 숫자 다음 줄의 문장을 읽으려면 `getline(cin >> ws, line)`으로 앞쪽 공백 문자를 제거하십시오. `quiz_test.cpp`가 입력 `"3\nhello world\n"`으로 두 동작을 확인합니다.

## 4. C++ STL 사용 기준: string, 문자 함수

| STL | 용도 | 시간 | 주의 |
| --- | --- | --- | --- |
| `s += c`, `s.push_back(c)` | 끝에 문자 추가 | 분할 상환 O(1) | `s = s + c`는 O(N) |
| `s.substr(pos, len)` | 부분 문자열 | O(len) | 두 번째 인자는 길이 |
| `s.find(t, pos)` | 검색 | 구현 의존, 최악 O(N × M) | 실패 시 `string::npos` |
| `getline(cin >> ws, s)` | 공백 포함 한 줄 입력 | O(줄 길이) | `cin >>` 뒤 줄바꿈 처리 |
| `stoi(s)`, `stoll(s)`, `to_string(x)` | 문자열과 정수 변환 | O(자릿수) | `to_string(3.5)`는 `"3.500000"` |
| `reverse(s.begin(), s.end())` | 문자열 뒤집기 | O(N) | 원본 변경, 반환값 없음 |
| `sort(s.begin(), s.end())` | 문자 정렬 | O(N log N) | 철자 구성 비교 키 |

## 5. 템플릿: strings.hpp

**5-1. 템플릿은 [`template/strings.hpp`](../src/main/cpp/template/strings.hpp)에 있습니다.** 테스트 [`strings_test.cpp`](../src/test/cpp/template/strings_test.cpp)는 빈 문자열과 1문자 입력을 포함합니다.

```cpp
// 연속 같은 문자 압축: "aaabcc" → "a3b1c2"
inline std::string run_length(const std::string& s) {
    std::string out;
    for (std::size_t i = 0, j = 0; i < s.size(); i = j) {
        while (j < s.size() && s[j] == s[i]) j++;
        out += s[i];
        out += std::to_string(j - i);
    }
    return out;
}
```

| 함수 | 시간 | 내용 |
| --- | --- | --- |
| `is_palindrome(s)` | O(N) | 양 끝 위치를 가운데로 이동하며 비교 |
| `letter_count(s)` | O(N) | 소문자 빈도 `std::array<int, 26>` |
| `run_length(s)` | O(N) | 연속 같은 문자 압축 |
| `count_occurrences(text, pattern)` | `find` 호출 횟수에 비례 | 겹침 허용 등장 횟수 |
| `split(s, delim)` | O(N) | 구분 문자 기준 분리, 빈 문자열 포함 |

**5-2. C++ 표준 라이브러리에는 문자열 분리 함수가 없습니다.** 공백 기준 분리는 `istringstream`과 `>>`를 사용하고, 특정 문자 기준 분리는 템플릿 `split`을 사용하십시오. `split("a,,b", ',')`는 빈 문자열을 포함한 `["a", "", "b"]`입니다.

## 6. 예제 문제: 카이사르 복호화

**6-1. 소문자를 알파벳 순서로 k칸 뒤로 이동하여 암호화한 문장을 원래 문장으로 복원하는 문제입니다.** z 다음은 a로 순환하고 공백은 그대로 유지합니다. 복원은 각 소문자를 k칸 앞으로 이동합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 k (0 ≤ k ≤ 10^9), 둘째 줄 소문자와 공백으로 된 문장 (길이 1~100,000) |
| 출력 | 복원한 문장 |
| 풀이 | [`example/string/caesar.cpp`](../src/main/cpp/example/string/caesar.cpp) |
| 핵심 코드 | `c = char('a' + (c - 'a' - shift + 26) % 26);` |

| 케이스 | 입력 요약 | 기대 출력 | 종류 |
| --- | --- | --- | --- |
| [1.in](../src/test/resources/judge/example.string.caesar/1.in) | k = 0, `a` | `a` | 최소 크기 |
| [2.in](../src/test/resources/judge/example.string.caesar/2.in) | k = 1, `abc xyz` | `zab wxy` | a에서 z로 순환 |
| [3.in](../src/test/resources/judge/example.string.caesar/3.in) | k = 10^9, `hello world` | `vszzc kcfzr` | 큰 k |
| [4.in](../src/test/resources/judge/example.string.caesar/4.in) | k = 26, 연속 공백 포함 | `zz  a` | 경계값, 공백 유지 |

**6-2. `c - 'a' - shift`는 음수가 될 수 있으므로 26을 더한 뒤 나머지 연산을 적용합니다.** C++ `%`는 왼쪽 값의 부호를 따르므로 `(-1) % 26`은 -1입니다. 10^9 % 26 = 12이므로 3번 케이스는 12칸 앞으로 이동합니다. 문장은 공백을 포함하므로 `getline(cin >> ws, text)`로 읽습니다.

## 7. Kotlin 비교: 문자와 문자열

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 문자 + 정수 | `'a' + 2`는 `Char` `'c'` | `'a' + 2`는 `int` 99, `char('a' + 2)`는 `'c'` |
| 숫자 문자 값 | `c.digitToInt()`, `c - '0'` | `c - '0'` |
| 문자열 수정 | 불가, `StringBuilder` 사용 | `s[i] = 'x'`, `s += c` 가능 |
| 부분 문자열 | `substring(start, end)` 끝 위치 | `substr(pos, len)` 길이 |
| 검색 실패 반환 | `indexOf` -1 | `find` `string::npos` |
| 한 줄 입력 | `readln()` | `getline(cin, s)` |

## 8. 퀴즈: 3문제

**Q1.** `cout << 'a' + 2;`와 `cout << char('a' + 2);`의 출력은 각각 무엇입니까?

<details><summary>정답</summary>

99와 c입니다. `'a' + 2`는 `int` 타입이므로 숫자로 출력됩니다.

</details>

**Q2.** `string("hello").substr(1, 3)`의 결과는 무엇이고 Kotlin `"hello".substring(1, 3)`과 어떻게 다릅니까?

<details><summary>정답</summary>

`"ell"`입니다. C++는 두 번째 인자를 길이 3으로 사용하고 Kotlin은 끝 위치 3으로 사용하므로 Kotlin 결과는 `"el"`입니다.

</details>

**Q3.** 입력이 `3`과 `hello world` 두 줄일 때 `cin >> n; getline(cin, line);` 실행 후 `line`의 값은 무엇입니까?

<details><summary>정답</summary>

빈 문자열입니다. `cin >> n`은 숫자 뒤의 줄바꿈을 남기고 `getline`은 그 줄바꿈까지 읽습니다. `getline(cin >> ws, line)`을 사용하면 `"hello world"`를 읽습니다.

</details>

## 9. 흔한 실수: 6건

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `cin >> n` 직후 `getline(cin, s)` | 남은 줄바꿈만 읽어 빈 문자열 | `getline(cin >> ws, s)`, `cin.ignore()` |
| 반복문 안 `s = s + c` | 매번 새 문자열 생성, 전체 O(N^2) | `s += c`, `s.push_back(c)` |
| `cout << 'a' + i`로 문자 출력 | 문자 대신 정수 출력 | `char('a' + i)` |
| `s.substr(pos)`에서 `pos`가 길이 초과 | `std::out_of_range` 예외 | 길이 검사 후 호출 |
| `isdigit(c)`에 음수 `char` 전달 | 정의되지 않은 동작 | `isdigit(static_cast<unsigned char>(c))` |
| `to_string(3.5)`로 실수 출력 | `"3.500000"` 소수점 6자리 고정 | `cout << fixed << setprecision(1)` |

## 10. BOJ 문제: 필수 9, 권장 7

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [1543](https://www.acmicpc.net/problem/1543) | 문서 검색 | 필수 | `getline`, `find(pattern, pos)`, 겹침 미허용 |
| [2941](https://www.acmicpc.net/problem/2941) | 크로아티아 알파벳 | 필수 | `s.compare(i, len, t)` 또는 `substr` 비교 |
| [9996](https://www.acmicpc.net/problem/9996) | 한국이 그리울 땐 서버에 접속하지 | 필수 | `find('*')`, `substr`, 길이 검사 |
| [3613](https://www.acmicpc.net/problem/3613) | Java vs C++ | 필수 | `isupper`, `tolower`, `s += c` |
| [2870](https://www.acmicpc.net/problem/2870) | 수학숙제 | 필수 | 숫자 구간 추출, 앞 0 제거, (길이, 문자열) 비교 |
| [1969](https://www.acmicpc.net/problem/1969) | DNA | 필수 | 열 단위 빈도 `int cnt[26]` |
| [2999](https://www.acmicpc.net/problem/2999) | 비밀 이메일 | 필수 | `vector<string>` 2차원 문자 배열 |
| [9536](https://www.acmicpc.net/problem/9536) | 여우는 어떻게 울지? | 필수 | `getline`, `istringstream`, `set<string>` |
| [15312](https://www.acmicpc.net/problem/15312) | 이름 궁합 | 필수 | `c - 'A'` 인덱스, `% 10` |
| [3107](https://www.acmicpc.net/problem/3107) | IPv6 | 권장 | `split` 템플릿, `string(4 - len, '0')` |
| [16719](https://www.acmicpc.net/problem/16719) | ZOAC | 권장 | 재귀, `vector<bool>` 선택 표시 |
| [16113](https://www.acmicpc.net/problem/16113) | 시그널 | 권장 | 5행 `vector<string>` 분할 |
| [23304](https://www.acmicpc.net/problem/23304) | 아카라카 | 권장 | 재귀, `is_palindrome` 템플릿 |
| [6581](https://www.acmicpc.net/problem/6581) | HTML | 권장 | 토큰 단위 `cin >>`, 줄 길이 관리 |
| [17413](https://www.acmicpc.net/problem/17413) | 단어 뒤집기 2 | 권장 | `getline`, `reverse`, 상태 변수 |
| [1213](https://www.acmicpc.net/problem/1213) | 팰린드롬 만들기 | 권장 | `int cnt[26]` 빈도 |

## 11. 풀이 기록: 문제별 결과

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| | | | |

## 12. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 9문제 저장소 채점, BOJ 제출 | 2027-01-24 | 학습자 |
| [레슨 04. 부록 B 동적 배열](04-appendix-b-dynamic-array.md) | 2027-01-24 | 학습자 |
| 권장 7문제 저장소 채점, BOJ 제출 | 2027-01-31 | 학습자 |
