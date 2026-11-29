# 레슨 06. 0x08 스택의 활용

> **요약** (기준일 2026-11-29)
>
> - 괄호 짝 검사는 여는 괄호를 스택에 추가하고 닫는 괄호에서 스택 맨 위와 종류 비교
> - 실패 조건 3개: 빈 스택에서 닫는 괄호, 종류 불일치, 문자열 끝에서 남은 여는 괄호
> - C++ `switch`는 `case`마다 `break`가 필요하고, 생략하면 다음 `case` 코드를 이어서 실행
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 괄호 짝 검사 | O(N), 스택 최대 크기 N | 길이 N 문자열 1회 순회 |
> | BOJ 문제 | 필수 2, 권장 1, 응용 2 | 3주차 21문제 중 3문제 |
> | 검증 | 단위 테스트 검사 함수 3개, 예제 채점 케이스 3개 | 퀴즈 검증 `lesson06()` |
>
> **다음 작업**: 그림의 두 문자열을 직접 추적한 뒤 `isBalanced` 템플릿 없이 BOJ 4949를 작성하십시오.

![괄호 짝 검사 스택 변화](../images/06-stack-application.svg)

## 1. 수식의 괄호 쌍: 가장 최근 여는 괄호와 비교

**1-1. 닫는 괄호는 아직 짝이 없는 여는 괄호 중 가장 최근 괄호와 쌍을 이룹니다.** 원문은 [0x08 스택의 활용(수식의 괄호 쌍)](https://blog.encrypted.gg/936)입니다. 가장 최근에 추가한 원소를 조회하는 자료구조가 스택이므로 여는 괄호를 스택에 저장합니다.

**1-2. 아래 3개 조건 중 하나라도 발생하면 올바르지 않은 괄호 문자열입니다.** 그림 아래쪽 `"([)]"`는 세 번째 문자 `')'`에서 스택 맨 위 `'['`와 종류가 달라 실패합니다.

| 조건 | 예 | 판정 |
| --- | --- | --- |
| 닫는 괄호를 읽을 때 스택이 비어 있음 | `")("` | 실패 |
| 스택 맨 위 여는 괄호와 종류 불일치 | `"([)]"` | 실패 |
| 문자열 끝에서 스택에 여는 괄호가 남음 | `"(("` | 실패 |
| 위 조건 없음 | `"([]{})"`, `""` | 성공 |

## 2. switch 문: 문자 분기와 break

**2-1. `case`를 연속으로 나열하면 나열한 값 중 하나와 같을 때 같은 코드를 실행합니다.** `case` 코드 끝에는 `break`를 작성합니다. `break`가 없으면 다음 `case`의 코드를 이어서 실행(fallthrough)합니다.

```cpp
switch (ch) {
    case '(':
    case '[':
    case '{':
        st.push(ch);
        break;
    case ')':
    case ']':
    case '}': {
        if (st.empty()) return false; // 빈 스택의 top()은 정의되지 않은 동작
        char open = st.top();
        st.pop();
        // 종류 비교
        break;
    }
}
```

**2-2. `case` 안에서 변수를 선언하면 중괄호로 범위를 지정합니다.** 중괄호 없이 `char open = ...;`을 선언하면 다음 `case`로 이동할 때 초기화를 건너뛰므로 컴파일 오류가 발생합니다.

**2-3. 의도한 fallthrough는 `[[fallthrough]];`로 표시합니다.** C++17 속성이며 `-Wimplicit-fallthrough` 경고를 해제합니다. 퀴즈 Q3은 `break` 생략 시 실행 결과를 확인합니다.

## 3. C++ STL 사용 기준: 문자 스택, string 입력

**3-1. 이 강의에서 사용하는 C++ 도구와 주의 사항은 아래와 같습니다.**

| 도구 | 사용 예 | 주의 |
| --- | --- | --- |
| `stack<char>` | `st.push(ch)` | 빈 스택 `top()`은 정의되지 않은 동작 |
| `for (char ch : s)` | 문자 순회 | |
| `switch (ch)` | 문자 분기 | `break` 누락 시 fallthrough |
| 삼항 연산자 | `ch == ')' ? '(' : ...` | 닫는 괄호의 짝 계산 |
| `cin >> s` | 공백 전까지 1단어 | 공백 포함 문장은 `getline` |
| `getline(cin, s)` | 줄 전체 | `cin >>` 직후에는 빈 문자열 |

## 4. 템플릿: brackets.hpp

**4-1. 템플릿은 [`template/brackets.hpp`](../src/main/cpp/template/brackets.hpp)에 있습니다.** 단위 테스트 [`brackets_test.cpp`](../src/test/cpp/template/brackets_test.cpp)는 성공 문자열 4개, 실패 조건별 문자열 4개, 깊이 10만 중첩 문자열을 검사합니다.

```cpp
case ')':
case ']':
case '}': {
    if (st.empty()) return false;
    char open = st.top();
    st.pop();
    char expected = ch == ')' ? '(' : ch == ']' ? '[' : '{';
    if (open != expected) return false;
    break;
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `isBalanced(s)` | `()`, `[]`, `{}` 짝 검사, 괄호 외 문자 무시, 마지막에 `st.empty()` 반환 | O(N) |

## 5. 예제 문제: 괄호 깊이

**5-1. 스택 크기의 최댓값이 괄호의 최대 중첩 깊이입니다.** 직접 작성한 문제입니다. 괄호 문자열마다 짝이 맞으면 최대 중첩 깊이, 맞지 않으면 -1을 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 T (1 ≤ T ≤ 100), 다음 T줄에 `()[]{}` 문자로만 구성된 문자열 (길이 1 이상 100,000 이하) |
| 출력 | 문자열마다 깊이 또는 -1을 1줄씩 |
| 풀이 | [`example/stackapp/depth.cpp`](../src/main/cpp/example/stackapp/depth.cpp) |
| 케이스 | `src/test/resources/judge/example.stackapp.depth/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | `()` | `1` | 최소 크기 |
| 2 | `([]{})`, `(]`, `((`, `)(`, `{[()()]}` | `2`, `-1`, `-1`, `-1`, `3` | 실패 조건 3개 |
| 3 | 길이 10,000 문자열 2개 | `5000`, `-1` | 큰 입력, 긴 문자열 끝의 종류 불일치 |

**5-2. 깊이는 여는 괄호를 추가한 직후의 스택 크기로 갱신합니다.** `st.size()`의 타입은 `size_t`이므로 `max`의 두 인자 타입을 `int`로 맞춥니다.

```cpp
if (ch == '(' || ch == '[' || ch == '{') {
    st.push(ch);
    best = max(best, (int)st.size()); // size()는 size_t, max 인자 타입 통일
    continue;
}
```

## 6. Kotlin 비교: when과 switch

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 문자 분기 | `when (ch) { '(', '[' -> ... }` | `switch (ch) { case '(': case '[': ... break; }` |
| 분기 종료 | 자동 | `break` 필요 |
| 문자 스택 | `ArrayDeque<Char>()` | `stack<char>` |
| 빈 스택 처리 | `s.removeLastOrNull() ?: return false` | `if (st.empty()) return false;` |
| 줄 입력 | `br.readLine()` | `getline(cin, s)` |
| 문자열 비교 | `s == "."` | `s == "."` (`string` 내용 비교) |

## 7. 퀴즈

**Q1.** `isBalanced("([)]")`의 결과는 무엇입니까?

<details><summary>정답</summary>

false입니다. 세 번째 문자 `')'`를 읽을 때 스택 맨 위가 `'['`이므로 종류가 다릅니다.

</details>

**Q2.** `isBalanced("((")`의 결과는 무엇입니까? 마지막 `return st.empty();`를 `return true;`로 바꾸면 어떻게 됩니까?

<details><summary>정답</summary>

false입니다. 반복이 끝난 뒤 스택에 `'('` 2개가 남습니다. `return true;`로 바꾸면 남은 여는 괄호를 검사하지 않으므로 true를 반환합니다.

</details>

**Q3.** 아래 함수에서 `f('(')`, `f('[')`, `f('x')`의 반환값은 무엇입니까?

```cpp
int f(char ch) {
    int r = 0;
    switch (ch) {
        case '(':
            r += 1;
            [[fallthrough]];
        case '[':
            r += 10;
            break;
        default:
            r += 100;
    }
    return r;
}
```

<details><summary>정답</summary>

11, 10, 100입니다. `'('`는 `break`가 없으므로 `case '['`의 `r += 10`까지 실행합니다. `[[fallthrough]];`는 의도를 표시하는 속성이고 동작은 `break` 생략과 같습니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 닫는 괄호에서 빈 스택 검사 누락 | 빈 스택 `top()`, 정의되지 않은 동작 | `if (st.empty()) return false;` |
| 반복 후 남은 스택 검사 누락 | `"(("`를 올바른 문자열로 판정 | `return st.empty();` |
| `case` 끝 `break` 누락 | 다음 `case` 코드 실행 | `break` 작성 |
| 공백 포함 문장을 `cin >> s`로 입력 | 첫 단어만 읽음 | `getline(cin, s)` |
| 여러 줄 검사에서 스택 재사용 | 이전 줄의 남은 괄호가 다음 줄 결과에 영향 | 줄마다 새 `stack` 선언 |

## 9. BOJ 문제: 필수 2, 권장 1, 응용 2

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x08 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [4949](https://www.acmicpc.net/problem/4949) | 균형잡힌 세상 | 필수 | `getline(cin, s)`, 종료 줄 `"."` 비교, `stack<char>` |
| [3986](https://www.acmicpc.net/problem/3986) | 좋은 단어 | 필수 | `stack<char>`, `top()` 비교 |
| [9012](https://www.acmicpc.net/problem/9012) | 괄호 | 권장 | `stack<char>` 또는 정수 카운터, `'\n'` 출력 |

**9-2. 응용 문제는 2단계 기본 120문제에 포함하지 않습니다.** [20주 계획](../../ROADMAP.md)의 16~20주차에 주 3문제씩 선택하여 풀이하십시오.

| 문제 | 제목 |
| --- | --- |
| [10799](https://www.acmicpc.net/problem/10799) | 쇠막대기 |
| [2504](https://www.acmicpc.net/problem/2504) | 괄호의 값 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 4949 | | | |
| 3986 | | | |
| 9012 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| BOJ 필수 2문제, 권장 1문제 제출 | 2026-12-20 | 학습자 |
| 3주차 21문제 풀이 기록 확인 | 2026-12-20 | 학습자 |
| [레슨 07. 0x09 BFS](07-0x09-bfs.md) | 2026-12-27 | 학습자 |
