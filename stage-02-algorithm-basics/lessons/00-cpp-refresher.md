# 레슨 00. C++ 코딩 테스트 기초

> **요약** (기준일 2026-11-29)
>
> - C++ 풀이는 `#include <bits/stdc++.h>`, 빠른 입출력 2줄, `int main()` 구조로 작성
> - 합이나 곱이 2,147,483,647을 초과할 수 있으면 `long long`으로 계산, 실수는 허용 오차로 비교
> - Kotlin과 달리 C++의 `vector`, `string`은 대입과 값 전달 시 전체 복사, 원본 수정은 참조(`&`) 전달
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 로컬 컴파일 | `c++ -std=c++17 -O2` | BOJ C++17: g++ 11.1.0, `-std=gnu++17` (2026-11-29 확인) |
> | `int` 최댓값 | 2,147,483,647 | `long long` 9,223,372,036,854,775,807 |
> | 대응 강의 | 0x00, 0x01, 0x02 | 0x02 문제 27개는 1단계에서 Kotlin으로 풀이 완료 |
> | 검증 | 단위 테스트 검사 함수 3개, 예제 채점 케이스 8개 | 퀴즈 검증 `lesson00()` |
>
> **다음 작업**: 1절 명령으로 [`example/basics/sum.cpp`](../src/main/cpp/example/basics/sum.cpp)를 직접 컴파일하고 실행하십시오.

![C++ 풀이의 컴파일, 실행, 출력 비교 순서와 정수 범위](../images/00-cpp-refresher.svg)

## 1. 컴파일과 실행: 소스, 컴파일, 실행, 비교 4단계

**1-1. C++ 풀이는 컴파일러로 실행 파일을 먼저 생성한 뒤 입력 파일을 연결하여 실행합니다.** 원문은 [0x00 오리엔테이션](https://blog.encrypted.gg/921), [0x01 기초 코드 작성 요령 I](https://blog.encrypted.gg/922), [0x02 기초 코드 작성 요령 II](https://blog.encrypted.gg/923)입니다. 1단계의 Kotlin은 Gradle이 컴파일과 실행을 함께 처리했습니다.

```bash
c++ -std=c++17 -O2 -Wall -o main main.cpp
./main < 1.in
```

| 옵션, 기호 | 의미 |
| --- | --- |
| `-std=c++17` | C++17 문법 사용, 구조 분해 `auto [a, b] = p;` 포함 |
| `-O2` | 최적화 단계 2, BOJ와 같은 단계 |
| `-Wall` | 초기화 누락, 미사용 변수 경고 출력 |
| `-o main` | 실행 파일 이름 |
| `< 1.in` | 파일 내용을 표준 입력으로 연결 |

**1-2. macOS의 Apple clang에는 `<bits/stdc++.h>`가 없습니다.** 저장소 루트에서 대체 헤더 폴더를 `-I`로 전달하면 같은 코드를 컴파일합니다. 저장소 채점기는 이 옵션을 자동으로 전달합니다.

```bash
c++ -std=c++17 -O2 -I judge/cpp-include -o main stage-02-algorithm-basics/src/main/cpp/example/basics/sum.cpp
```

**1-3. 저장소 채점은 풀이 파일 경로와 채점 케이스 폴더 이름으로 연결합니다.** [`example/basics/sum.cpp`](../src/main/cpp/example/basics/sum.cpp)는 `src/test/resources/judge/example.basics.sum/`의 `N.in`을 입력으로 실행하고 출력을 `N.out`과 비교합니다. 종료 코드가 0이 아니면 실패로 판정합니다. 풀이 작성 절차는 [단계 README 3절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출)에 있습니다.

```bash
./gradlew :stage-02-algorithm-basics:test
```

## 2. 빠른 입출력: sync_with_stdio, cin.tie, 줄바꿈 문자

**2-1. 입력이나 출력이 10만 줄 이상이면 `main()` 첫 부분에 아래 2줄을 작성합니다.** 이 저장소의 예제 풀이 14개는 모두 이 2줄로 시작합니다.

| 코드 | 동작 |
| --- | --- |
| `ios::sync_with_stdio(false);` | C 표준 입출력(`scanf`, `printf`)과의 동기화 해제 |
| `cin.tie(nullptr);` | `cin` 입력 전 `cout` 버퍼를 비우는 동작 해제 |
| `'\n'` | 줄바꿈 문자 1개 출력 |
| `endl` | 줄바꿈 후 버퍼 비우기(flush), 출력 줄마다 호출하면 출력 횟수만큼 flush 발생 |

**2-2. 동기화를 해제한 뒤에는 `cin`, `cout`과 `scanf`, `printf`를 함께 사용하지 마십시오.** 두 방식의 버퍼가 분리되므로 출력 순서가 코드 순서와 달라질 수 있습니다.

**2-3. 모든 예제 풀이는 아래 구조에서 시작합니다.** [`example/basics/sum.cpp`](../src/main/cpp/example/basics/sum.cpp)와 같은 구조입니다.

```cpp
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    // 풀이
}
```

**2-4. macOS 로컬 실행 시간은 BOJ 실행 시간과 다를 수 있습니다.** 5단계 누적 합 실습(N = M = 1,000,000, Apple clang 21, libc++)에서 `cin` 입력은 2,233.6ms, `scanf` 입력은 176.5ms가 걸렸습니다. BOJ의 C++17은 g++ 11.1.0과 libstdc++를 사용하므로 이 차이를 그대로 적용할 수 없습니다. 로컬에서 입력 시간이 길게 측정되면 [5단계 레슨 05](../../stage-05-cpp-vs-kotlin/lessons/05-performance-lab.md)의 측정 조건을 확인하십시오.

## 3. 자료형과 오버플로: int 21억 기준

**3-1. `int`는 약 ±21억, `long long`은 약 ±9.2 × 10^18까지 저장합니다.** 범위는 1단계 Kotlin의 `Int`, `Long`과 같습니다. 크기와 최댓값은 `quiz_test.cpp`의 `lesson00()`에서 확인합니다.

| 타입 | 크기 | 범위 | Kotlin |
| --- | --- | --- | --- |
| `int` | 4바이트 | -2,147,483,648 ~ 2,147,483,647 | `Int` |
| `long long` | 8바이트 | -9,223,372,036,854,775,808 ~ 9,223,372,036,854,775,807 | `Long` |
| `double` | 8바이트 | 유효 숫자 약 15자리 | `Double` |
| `char` | 1바이트 | 문자 코드 | `Char` (2바이트) |

**3-2. 부호 있는 정수의 오버플로는 정의되지 않은 동작입니다.** Kotlin은 `Int` 오버플로 결과가 2^32 기준으로 순환하지만 C++ 표준은 결과를 규정하지 않습니다. 컴파일러는 오버플로가 없다고 가정하고 최적화하므로 결과를 예측할 수 없습니다. 부호 없는 정수(`unsigned`, `size_t`)는 순환이 정의되어 있습니다.

**3-3. 곱셈 결과가 `int` 범위를 초과할 수 있으면 첫 피연산자를 `long long`으로 만듭니다.** `long long x = a * a;`는 `int` 곱셈을 먼저 실행한 뒤 대입하므로 대입 대상의 타입과 관계없이 오버플로가 발생합니다.

```cpp
int a = 50000;
long long bad = a * a;        // int 곱셈, 정의되지 않은 동작
long long good = 1LL * a * a; // 2,500,000,000
```

**3-4. `size()`의 반환 타입은 부호 없는 정수 `size_t`입니다.** 빈 벡터에서 `v.size() - 1`은 -1이 아니라 `SIZE_MAX`(64비트 환경 18,446,744,073,709,551,615)입니다. 반복문 조건은 `i + 1 < v.size()` 또는 `(int)v.size() - 1`로 작성하십시오.

## 4. 실수 오차: 비교는 허용 오차, 출력은 fixed

**4-1. `double`은 2진수 근삿값을 저장하므로 `0.1 + 0.2 == 0.3`은 false입니다.** 두 실수는 차의 절댓값이 허용 오차(예: 10^-9)보다 작은지로 비교하십시오. 금액, 좌표처럼 정수로 바꿀 수 있는 값은 정수로 계산하십시오.

**4-2. `cout`의 기본 실수 출력은 유효 숫자 6자리입니다.** `cout << 1234567.0`은 `1.23457e+06`을 출력합니다. 소수점 아래 자릿수는 `fixed`와 `setprecision`으로 지정하십시오.

```cpp
cout << fixed << setprecision(2) << 3.14159 << '\n'; // 3.14
```

## 5. 값 전달과 참조 전달: & 기호

**5-1. C++ 함수 인자는 기본이 값 전달이므로 `vector`, `string` 인자는 호출마다 전체 복사됩니다.** Kotlin은 `IntArray`, `MutableList` 인자가 같은 객체를 가리키지만 C++의 `void f(vector<int> v)`는 복사본을 받습니다. 원본을 수정하려면 참조 `&`, 복사 없이 읽으려면 `const&`를 사용하십시오.

| 선언 | 복사 | 원본 수정 | 용도 |
| --- | --- | --- | --- |
| `void f(vector<int> v)` | 전체 복사 O(N) | 불가 (복사본만 수정) | 복사본이 필요한 경우 |
| `void f(vector<int>& v)` | 없음 | 가능 | 원본 수정 |
| `void f(const vector<int>& v)` | 없음 | 컴파일 오류 | 큰 인자 읽기 |

**5-2. 재귀 함수에 큰 `vector`를 값으로 전달하면 호출마다 O(N) 복사가 발생합니다.** 레슨 08 DFS와 레슨 10 백트래킹에서는 전역 배열 또는 참조 인자를 사용하십시오.

## 6. BOJ 제출: 언어 C++17 선택

**6-1. BOJ 제출 시 언어를 "C++17"로 선택하십시오.** BOJ 언어 도움말(help.acmicpc.net/language/info, 2026-11-29 확인) 기준 C++17의 컴파일러는 g++ 11.1.0이고 컴파일 명령은 아래와 같습니다. `<bits/stdc++.h>`는 g++에서 사용할 수 있습니다.

```bash
g++ Main.cc -o Main -O2 -Wall -lm -static -std=gnu++17 -DONLINE_JUDGE -DBOJ
```

| 항목 | 저장소 채점 | BOJ C++17 |
| --- | --- | --- |
| 컴파일러 | 로컬 Apple clang 21.0.0, CI g++ | g++ 11.1.0 |
| 표준 옵션 | `-std=c++17` | `-std=gnu++17` |
| `<bits/stdc++.h>` | 대체 헤더 `judge/cpp-include` | g++ 기본 제공 |
| 시간 제한 | 케이스당 10초 | 문제별 제한 |
| 표준 오류 출력 | 채점에서 무시 | 확인하지 않음 |

**6-2. 제출 파일은 저장소 풀이 파일을 그대로 사용합니다.** C++ 풀이는 Kotlin의 `package` 줄 같은 저장소 전용 코드가 없습니다. 디버그용 `cout` 출력은 채점 대상이므로 제출 전에 삭제하십시오.

## 7. C++ STL 사용 기준: vector, pair, sort, string

**7-1. 크기가 고정이면 배열, 실행 중 크기가 바뀌면 `vector`를 사용합니다.**

| 코드 | 동작 | 주의 |
| --- | --- | --- |
| `int a[10] = {};` | 지역 배열 0으로 초기화 | `= {}` 없으면 쓰레기 값 |
| `int a[10];` (전역) | 0으로 초기화 | 전역 배열은 자동 초기화 |
| `vector<int> v(n, -1);` | 크기 n, 모든 원소 -1 | |
| `vector<vector<int>> g(n, vector<int>(m));` | n × m 2차원, 0으로 초기화 | |
| `v.push_back(x);` | 맨 뒤 추가, 분할 상환 O(1) | |
| `v[i]` | 범위 검사 없음 | 범위 밖은 정의되지 않은 동작 |
| `v.at(i)` | 범위 검사 | 범위 밖은 `std::out_of_range` 예외 |
| `vector<int> b = a;` | 원소 전체 복사 | Kotlin `val b = a`는 참조 공유 |

**7-2. 원소 100만 개 이상의 배열은 전역으로 선언합니다.** 지역 배열은 스택 메모리에 생성됩니다. 로컬 macOS(기본 스택 8MB)에서 지역 `int[1'000'000]`(4MB)은 정상 실행, 지역 `int[10'000'000]`(40MB)은 비정상 종료(종료 코드 139)했습니다.

**7-3. `pair`는 `first`, 다음 `second` 순서로 비교하므로 2개 기준 오름차순 정렬은 `sort`만으로 처리합니다.** 다른 기준은 비교 함수(람다)를 세 번째 인자로 전달합니다. 비교 함수는 같은 값에서 false를 반환해야 합니다. `a <= b`처럼 같은 값에 true를 반환하면 `sort`의 요구 조건(strict weak ordering) 위반으로 정의되지 않은 동작입니다.

```cpp
vector<pair<int, int>> v = {{2, 1}, {1, 5}, {1, 3}};
sort(v.begin(), v.end());              // {1, 3}, {1, 5}, {2, 1}
sort(v.begin(), v.end(), greater<>()); // {2, 1}, {1, 5}, {1, 3}
auto [x, y] = v[0];                    // x = 2, y = 1
```

**7-4. `string`은 문자 배열처럼 인덱스로 접근하고 아래 함수를 제공합니다.**

| 코드 | 동작 | 주의 |
| --- | --- | --- |
| `s.size()` | 길이 | 반환 타입 `size_t` |
| `s += c`, `s += t` | 뒤에 문자, 문자열 추가 | `s = s + t`는 새 문자열 생성 |
| `s.substr(pos, len)` | pos부터 len글자 | Kotlin `substring(start, end)`와 두 번째 인자 의미 다름 |
| `s.find(t)` | 첫 위치 | 없으면 `string::npos` |
| `stoi(s)`, `stoll(s)`, `to_string(x)` | 문자열과 정수 변환 | |
| `reverse(s.begin(), s.end())` | 원본 뒤집기 | |
| `getline(cin, s)` | 공백 포함 줄 전체 | `cin >>` 직후에는 빈 문자열 반환 |

## 8. 템플릿: basics.hpp

**8-1. 템플릿은 [`template/basics.hpp`](../src/main/cpp/template/basics.hpp)에 있습니다.** 단위 테스트 [`basics_test.cpp`](../src/test/cpp/template/basics_test.cpp)는 `long long` 합, 허용 오차 비교, 2개 기준 정렬을 검사합니다.

```cpp
inline long long sumAll(const std::vector<int>& values) {
    long long sum = 0;
    for (int x : values) sum += x;
    return sum;
}

inline void sortRecords(std::vector<std::pair<int, std::string>>& records) {
    std::sort(records.begin(), records.end(), [](const auto& a, const auto& b) {
        if (a.first != b.first) return a.first > b.first;
        return a.second < b.second;
    });
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `sumAll(values)` | `int` 값의 합을 `long long`으로 반환, `const&`로 복사 없음 | O(N) |
| `nearlyEqual(a, b, eps)` | 차의 절댓값이 eps 미만이면 true | O(1) |
| `sortRecords(records)` | 점수 내림차순, 같으면 이름 오름차순, 참조로 원본 정렬 | O(N log N) |

## 9. 예제 문제: 정수 합, 성적 정렬

**9-1. 정수 합은 `long long` 누적과 빠른 입출력을 확인하는 문제입니다.** 직접 작성한 문제입니다. 정수 N개의 합을 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 1,000,000), 둘째 줄 정수 N개 (각 값 -10^9 이상 10^9 이하) |
| 출력 | 합 |
| 풀이 | [`example/basics/sum.cpp`](../src/main/cpp/example/basics/sum.cpp) |
| 케이스 | `src/test/resources/judge/example.basics.sum/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | N = 1, 값 -10^9 | `-1000000000` | 최소 크기, 최솟값 경계 |
| 2 | 10^9 3개 | `3000000000` | `int` 범위 초과 합 |
| 3 | 음수와 0 포함 5개 | `-4` | 음수 합 |
| 4 | N = 10,000 무작위 | `-111374656311` | 큰 입력 |

**9-2. 성적 정렬은 `pair`, 비교 함수, 구조 분해를 확인하는 문제입니다.** 직접 작성한 문제입니다. 학생 N명의 이름과 점수를 점수 내림차순으로 출력하고 점수가 같으면 이름의 사전 순으로 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N (1 ≤ N ≤ 100,000), 다음 N줄에 이름(소문자 1~10자, 중복 없음)과 점수(0 이상 100 이하) |
| 출력 | N줄에 이름과 점수 |
| 풀이 | [`example/basics/ranking.cpp`](../src/main/cpp/example/basics/ranking.cpp) |
| 케이스 | `src/test/resources/judge/example.basics.ranking/` |

| 케이스 | 입력 특징 | 기대 출력 첫 줄 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | N = 1, 점수 0 | `solo 0` | 최소 크기 |
| 2 | 80점 2명, 95점, 100점 | `park 100` | 점수 내림차순, 같은 점수의 이름 순서 |
| 3 | 4명 모두 50점, 이름 `b`, `ab`, `a`, `abc` | `a 50` | 사전 순 `a`, `ab`, `abc`, `b` |
| 4 | N = 5,000 무작위 | `aaureeqw 100` | 큰 입력 |

**9-3. `for (auto& [score, name] : v)`의 `&`를 생략하면 입력 값이 복사본에 저장됩니다.** 반복 변수는 원소의 복사본이므로 벡터 원소는 기본값으로 남습니다.

```cpp
for (auto& [score, name] : v) cin >> name >> score; // 참조로 받아야 벡터 원소에 저장
```

## 10. Kotlin 비교: 1단계 문법 대응표

| Kotlin (1단계) | C++ | 비고 |
| --- | --- | --- |
| `fun main()` | `int main()` | 반환문 생략 시 0 반환 |
| `val x = 1` | `const int x = 1;` | |
| `var sum = 0L` | `long long sum = 0;` | |
| `readln().toInt()` | `cin >> n;` | 공백, 줄바꿈 기준 토큰 |
| `println(x)` | `cout << x << '\n';` | |
| `IntArray(n)` | `vector<int> v(n);` | 0으로 초기화 |
| `Array(n) { IntArray(m) }` | `vector<vector<int>> g(n, vector<int>(m));` | |
| `mutableListOf<Int>()`, `add(x)` | `vector<int>`, `push_back(x)` | |
| `val (x, y) = pair` | `auto [x, y] = p;` | C++17 구조 분해 |
| `list.sortedWith(compareBy(...))` | `sort(v.begin(), v.end(), 비교 함수)` | C++는 원본 정렬 |
| `for (i in 0 until n)` | `for (int i = 0; i < n; i++)` | |
| `when (x) { 1 -> ... }` | `switch (x) { case 1: ... break; }` | `break` 필요 |
| `val b = a` (배열) | `vector<int> b = a;` | Kotlin 참조 공유, C++ 전체 복사 |
| `s.substring(1, 4)` | `s.substr(1, 3)` | C++ 두 번째 인자는 길이 |
| `"%.2f".format(x)` | `fixed << setprecision(2) << x` | |

## 11. 퀴즈

**Q1.** `int a = 50000;`일 때 `long long x = a * a;`와 `long long y = 1LL * a * a;`의 결과는 무엇입니까?

<details><summary>정답</summary>

`x`는 정의되지 않은 동작입니다. `a * a`를 `int`로 계산하는 시점에 2,147,483,647을 초과합니다. `y`는 `long long` 곱셈이므로 2,500,000,000입니다.

</details>

**Q2.** 아래 코드 실행 후 `v`의 내용은 무엇입니까?

```cpp
void addOne(vector<int> v) { for (int& x : v) x++; }

vector<int> v = {1, 2, 3};
addOne(v);
```

<details><summary>정답</summary>

`{1, 2, 3}`입니다. 값 전달이므로 함수는 복사본을 수정합니다. 매개변수를 `vector<int>& v`로 바꾸면 `{2, 3, 4}`입니다.

</details>

**Q3.** 입력이 `3`과 `hello world` 2줄일 때 `cin >> n;` 다음 `getline(cin, s);`를 실행하면 `s`는 무엇입니까?

<details><summary>정답</summary>

빈 문자열입니다. `cin >> n`은 숫자 뒤 줄바꿈 문자를 남기고 `getline`은 그 줄바꿈까지 읽습니다. `getline` 전에 `cin.ignore();`를 1회 호출하면 `"hello world"`를 읽습니다.

</details>

## 12. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `long long x = a * a;` (`a`는 `int`) | `int` 곱셈 오버플로, 정의되지 않은 동작 | `1LL * a * a` |
| 출력 줄마다 `endl` | 줄마다 flush 발생 | `'\n'` |
| `sync_with_stdio(false)` 후 `printf` 혼용 | 출력 순서 불일치 가능 | `cout`만 사용 |
| 빈 벡터에서 `i < v.size() - 1` | `SIZE_MAX`와 비교, 범위 밖 접근 | `i + 1 < v.size()` |
| 지역 배열 `int a[10];`을 초기화 없이 읽음 | 쓰레기 값, 정의되지 않은 동작 | `int a[10] = {};` 또는 전역 선언 |
| 지역 배열 `int a[10'000'000];` | 스택 초과, 비정상 종료 (종료 코드 139) | 전역 선언 |
| 배열 대입 `b = a;` | 컴파일 오류 (`array type 'int[3]' is not assignable`) | `vector` 대입 또는 `copy` |
| `cin >> n` 직후 `getline` | 빈 문자열 | `cin.ignore()` 후 `getline` |
| `0.1 + 0.2 == 0.3` 비교 | false | 허용 오차 비교 |

## 13. BOJ 문제: 0x02 문제집 27문제, C++ 재풀이

**13-1. 0x00, 0x01은 문제집이 없고 0x02 문제 27개는 1단계에서 Kotlin으로 풀이했습니다.** 아래 표는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x02 기준입니다. 2단계 기본 120문제에 포함하지 않으므로 C++ 문법 확인용으로 선택하여 다시 풀이하십시오. 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [10871](https://www.acmicpc.net/problem/10871) | X보다 작은 수 | 필수 | 반복문 안 `cin >>`, 공백 구분 출력 |
| [1000](https://www.acmicpc.net/problem/1000) | A+B | 필수 | `cin >> a >> b` |
| [2557](https://www.acmicpc.net/problem/2557) | Hello World | 필수 | `cout`, 문자열 리터럴 |
| [10171](https://www.acmicpc.net/problem/10171) | 고양이 | 필수 | 원시 문자열 리터럴 `R"(...)"` |
| [10869](https://www.acmicpc.net/problem/10869) | 사칙연산 | 필수 | 정수 `/`, `%` |
| [9498](https://www.acmicpc.net/problem/9498) | 시험 성적 | 필수 | `if`, `else if` |
| [2752](https://www.acmicpc.net/problem/2752) | 세수정렬 | 필수 | `int a[3]`, `sort(a, a + 3)` |
| [2753](https://www.acmicpc.net/problem/2753) | 윤년 | 필수 | `%`, 논리 연산자 `&&` |
| [2480](https://www.acmicpc.net/problem/2480) | 주사위 세개 | 필수 | `max({a, b, c})`, 조건 분기 |
| [2490](https://www.acmicpc.net/problem/2490) | 윷놀이 | 필수 | 반복문, 문자열 인덱스 |
| [2576](https://www.acmicpc.net/problem/2576) | 홀수 | 필수 | `INT_MAX` 초기값, `%` |
| [2587](https://www.acmicpc.net/problem/2587) | 대표값2 | 필수 | `sort`, 정수 나눗셈 |
| [2309](https://www.acmicpc.net/problem/2309) | 일곱 난쟁이 | 필수 | 이중 반복문, `sort` |
| [10093](https://www.acmicpc.net/problem/10093) | 숫자 | 필수 | `long long`, `swap` |
| [1267](https://www.acmicpc.net/problem/1267) | 핸드폰 요금 | 필수 | 정수 나눗셈 `/` |
| [10804](https://www.acmicpc.net/problem/10804) | 카드 역배치 | 필수 | `reverse(a + l, a + r + 1)` |
| [15552](https://www.acmicpc.net/problem/15552) | 빠른 A+B | 필수 | 2절 빠른 입출력, `'\n'` |
| [2438](https://www.acmicpc.net/problem/2438) | 별 찍기 - 1 | 필수 | `string(k, '*')` |
| [2439](https://www.acmicpc.net/problem/2439) | 별 찍기 - 2 | 필수 | `string(k, ' ')`, `string(k, '*')` |
| [2440](https://www.acmicpc.net/problem/2440) | 별 찍기 - 3 | 필수 | 감소 반복문 |
| [2441](https://www.acmicpc.net/problem/2441) | 별 찍기 - 4 | 필수 | 공백 문자열 결합 |
| [2442](https://www.acmicpc.net/problem/2442) | 별 찍기 - 5 | 필수 | `string(2 * i - 1, '*')` |
| [2443](https://www.acmicpc.net/problem/2443) | 별 찍기 - 6 | 필수 | 감소 반복문, 공백 문자열 |
| [2444](https://www.acmicpc.net/problem/2444) | 별 찍기 - 7 | 필수 | 반복문 2개 |
| [2445](https://www.acmicpc.net/problem/2445) | 별 찍기 - 8 | 필수 | 문자열 3개 결합 |
| [2446](https://www.acmicpc.net/problem/2446) | 별 찍기 - 9 | 필수 | 반복문 2개, 공백 문자열 |
| [2562](https://www.acmicpc.net/problem/2562) | 최댓값 | 필수 | `max_element`, 반환 반복자와 시작 위치의 차 |

## 14. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 10871 | | | |
| 1000 | | | |
| 2557 | | | |
| 10171 | | | |
| 10869 | | | |
| 9498 | | | |
| 2752 | | | |
| 2753 | | | |
| 2480 | | | |
| 2490 | | | |
| 2576 | | | |
| 2587 | | | |
| 2309 | | | |
| 10093 | | | |
| 1267 | | | |
| 10804 | | | |
| 15552 | | | |
| 2438 | | | |
| 2439 | | | |
| 2440 | | | |
| 2441 | | | |
| 2442 | | | |
| 2443 | | | |
| 2444 | | | |
| 2445 | | | |
| 2446 | | | |
| 2562 | | | |

## 15. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 예제 2개 직접 컴파일, 저장소 채점 실행 | 2026-12-14 | 학습자 |
| 0x02 문제 중 C++ 재풀이 선택 | 2026-12-14 | 학습자 |
| [레슨 01. 0x03 배열](01-0x03-array.md) | 2026-12-20 | 학습자 |
