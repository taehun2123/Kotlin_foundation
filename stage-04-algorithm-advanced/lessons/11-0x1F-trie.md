# 레슨 11. 0x1F 트라이

> **요약** (기준일 2026-11-29)
>
> - 트라이는 문자 1개를 간선 1개로 저장하는 트리이고 같은 접두사는 노드를 공유
> - 배열 기반 구현은 `nxt[node][ch - 'a']`, 단어 끝 표시 `terminal`, 최대 노드 수 = 문자열 길이 합 + 1
> - 삽입, 검색, 접두사 질의는 문자열 길이 L에 대해 O(L)이고 메모리는 노드 수 × 26 × 4바이트
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 삽입, 검색, 삭제 | O(L) | `unordered_set<string>` 해시 계산 O(L) |
> | 접두사로 시작하는 단어 수 | O(L) | `unordered_set` 전체 순회 O(N × L) |
> | 템플릿 단위 테스트 | `trie_test.cpp` 통과, 검사 함수 3개 | 그림 11의 노드 수 11 검증 |
> | 예제 채점 케이스 | 3개 (`example.trie.dictionary`) | 최소 1, 경계 1, 무작위 1 |
> | BOJ 문제 | 필수 3, 권장 2 | 응용 5문제는 선택 |
>
> **다음 작업**: 그림 11 트라이에 `"bad"`를 삽입한 뒤 새로 생성되는 노드 번호와 `pass` 값을 계산하십시오.

![트라이 노드 번호와 단어 끝 표시](../images/11-trie.svg)

## 1. 트라이: 접두사를 공유하는 문자열 트리

**1-1. 트라이는 루트에서 노드까지의 경로가 문자열의 접두사를 나타내는 트리입니다.** 원문은 [0x1F 트라이](https://blog.encrypted.gg/1059)입니다. `"ban"`, `"banana"`, `"bat"`는 접두사 `"ba"`의 노드 2개를 공유합니다.

**1-2. 경로가 존재하는 것과 단어가 저장된 것은 다릅니다.** 그림 11에서 `"bana"`의 경로는 노드 4까지 존재하지만 노드 4는 단어 끝 표시가 없으므로 `contains("bana")`는 false입니다. 단어 끝 표시는 `terminal` 벡터에 저장합니다.

| 연산 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| 삽입 | 문자마다 자식이 없으면 새 노드 생성 후 이동, 마지막 노드에 `terminal` 표시 | O(L) |
| 검색 | 문자마다 자식으로 이동, 자식이 없으면 false, 마지막 노드의 `terminal` 반환 | O(L) |
| 삭제 | 검색 후 마지막 노드의 `terminal` 해제 | O(L) |
| 접두사 단어 수 | 접두사 마지막 노드의 `pass` 반환 | O(L) |

## 2. 배열 기반 구현: 최대 노드 수와 메모리

**2-1. 노드 수는 삽입할 문자열 길이 합 + 1(루트) 이하입니다.** 문자 1개를 처리할 때 새 노드는 최대 1개 생성됩니다. 예제 문제는 입력 조건의 `add` 단어 길이 합 200,000으로 전역 배열 크기 200,001을 정했습니다.

**2-2. 자식 배열 메모리는 노드 수 × 26 × 4바이트입니다.** 단어 1,000개, 길이 최대 100이면 노드 100,001개이고 `int nxt[100001][26]`의 크기는 10,400,104바이트입니다. 이 값은 `sizeof`로 확인했습니다.

**2-3. 문자열 집합 질의만 필요하면 `unordered_set<string>`이 구현이 짧습니다.** 접두사 질의, 사전 순 순회처럼 문자 단위 구조가 필요한 문제에 트라이를 사용합니다.

## 3. C++ STL 사용 기준: 전역 배열, array, memset

**3-1. 이 강의에서 사용하는 STL과 문법은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `const int MX = 200'000 + 1; int nxt[MX][26];` | 전역 배열, 0 초기화, 스택 대신 정적 영역 |
| `memset(nxt, -1, sizeof nxt);` | 모든 바이트 `0xFF`, 각 원소 -1 |
| `vector<array<int, 26>> nxt(maxNodes);` | 크기를 실행 중에 정하는 2차원 배열, `row.fill(-1)` |
| `ch - 'a'` | 문자를 인덱스 0~25로 변환, 결과 `int` |
| `char('a' + i)` | 인덱스를 문자로 변환 |
| `vector<bool> terminal(maxNodes);` | 단어 끝 표시 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| 지역 배열 `int a[26];`을 초기화 없이 읽음 | 값 미정, 정의되지 않은 동작 | 전역 배열(0 초기화) 또는 `int a[26] = {};` |
| 대문자 입력에 `ch - 'a'` | `'A' - 'a'` = -32, 음수 인덱스, 정의되지 않은 동작 | 문자 집합에 맞춘 배열 크기와 변환식 |
| 자식 없음 표시를 0으로 사용 | 루트 번호 0과 구분 불가 | -1, 또는 루트 번호 1부터 사용 |

## 4. 템플릿: 삽입, 검색, 삭제, 접두사 수

**4-1. 템플릿은 [`template/trie.hpp`](../src/main/cpp/template/trie.hpp)에 있습니다.** 테스트 [`trie_test.cpp`](../src/test/cpp/template/trie_test.cpp)는 그림 11의 노드 수, `pass` 값 6건, 삭제 후 접두사 수, 중복 삽입을 검사합니다.

```cpp
bool insert(const std::string& word) {
    if (contains(word)) return false;
    int cur = 0;
    pass[cur]++;
    for (char ch : word) {
        int c = ch - 'a';
        if (nxt[cur][c] == -1) nxt[cur][c] = nodeCount++;
        cur = nxt[cur][c];
        pass[cur]++;
    }
    terminal[cur] = true;
    return true;
}
```

| 함수 | 반환 | 시간 복잡도 |
| --- | --- | --- |
| `insert(word)` | 새로 추가하면 true, 이미 있으면 false | O(L) |
| `contains(word)` | 단어 저장 여부 | O(L) |
| `erase(word)` | 삭제하면 true, 없는 단어면 false | O(L) |
| `countPrefix(prefix)` | prefix로 시작하는 저장 단어 수 | O(L) |
| `walk(s)` | s의 마지막 노드 번호, 경로가 없으면 -1 | O(L) |
| `nodeCount` | 루트 포함 사용 노드 수 | O(1) |

**4-2. `pass[node]`는 노드를 지나는 저장 단어 수입니다.** 삽입과 삭제 때 경로의 모든 노드에서 1씩 증감하므로 `countPrefix`는 접두사 마지막 노드의 `pass`를 반환합니다. `erase`는 노드를 회수하지 않으므로 삭제 후에도 `nodeCount`는 감소하지 않습니다.

## 5. 예제 문제: 단어장

**5-1. 문제는 직접 작성한 예제입니다.** 단어장에 단어를 추가, 삭제하고 단어 존재 여부와 접두사로 시작하는 단어 수를 질의합니다. 같은 단어는 1개만 저장합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 명령 수 Q (1 ≤ Q ≤ 100,000) |
| 입력 Q줄 | `add w`, `del w`(없으면 무시), `has w`, `cnt p` |
| 문자열 조건 | 소문자, 길이 1~100, `add` 단어 길이 합 ≤ 200,000 |
| 출력 | `has`마다 `YES` 또는 `NO`, `cnt`마다 단어 수 |

**5-2. 풀이는 [`example/trie/dictionary.cpp`](../src/main/cpp/example/trie/dictionary.cpp)에 있습니다.** 전역 배열 `nxt[200001][26]`을 `memset(nxt, -1, sizeof nxt)`로 초기화합니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.trie.dictionary/1.in) | 최소 크기 | 빈 단어장 `has`, `NO` 출력 |
| [`2.in`](../src/test/resources/judge/example.trie.dictionary/2.in) | 경계값 | 중복 `add`, 없는 단어 `del`, 다른 단어의 접두사인 단어 `app` 삭제 |
| [`3.in`](../src/test/resources/judge/example.trie.dictionary/3.in) | 무작위 | Q = 3,000, 문자 a~c, 길이 1~6 |

## 6. Kotlin 비교: 문자 연산 결과 타입

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| `'c' - 'a'` | `Int` 2 | `int` 2 |
| `'a' + 2` | `Char` `'c'` | `int` 99, `char('a' + 2)`로 변환 필요 |
| 2차원 배열 | `Array(mx) { IntArray(26) { -1 } }`, 행마다 객체 | `int nxt[MX][26]`, 연속 메모리 1개 |
| -1 초기화 | 생성 람다 함수 | `memset(nxt, -1, sizeof nxt)` |
| 단어 끝 표시 | `BooleanArray(mx)` | `bool terminal[MX]`, `vector<bool>` |

## 7. 퀴즈

**Q1.** 빈 트라이에 `"ban"`, `"banana"`, `"bat"`, `"cat"`을 삽입하면 루트를 포함한 노드 수는 몇 개입니까?

<details><summary>정답</summary>

11개입니다. 문자 수 합은 3 + 6 + 3 + 3 = 15이고, `"banana"`가 `"ban"`의 노드 3개, `"bat"`가 `"ba"`의 노드 2개를 공유하므로 15 - 5 + 1 = 11입니다.

</details>

**Q2.** 단어 1,000개, 길이 최대 100일 때 최대 노드 수와 `int nxt[노드 수][26]`의 크기(바이트)는 무엇입니까?

<details><summary>정답</summary>

노드 100,001개, 100,001 × 26 × 4 = 10,400,104바이트입니다. `sizeof`로 같은 값을 확인할 수 있습니다.

</details>

**Q3.** C++에서 `'c' - 'a'`와 `'a' + 2`의 결과 타입과 값은 무엇입니까?

<details><summary>정답</summary>

두 식 모두 `int`이고 값은 2와 99입니다. `char` 연산은 `int`로 승격됩니다. 인덱스를 문자로 되돌릴 때 `char('a' + 2)`로 변환하면 `'c'`입니다. Kotlin의 `'a' + 2`는 `Char` `'c'`입니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 단어 끝 표시 없이 경로 존재만 확인 | 접두사 `"bana"`를 단어로 판정 | `terminal` 검사 |
| 최대 노드 수를 단어 수로 계산 | 범위 밖 접근, 정의되지 않은 동작 | 문자열 길이 합 + 1 |
| 대문자 입력에 `ch - 'a'` 사용 | `'A' - 'a'` = -32, 음수 인덱스 | 문자 집합 크기에 맞춘 배열과 변환식 |
| `'a' + i`를 그대로 출력 | 문자 대신 정수 출력 | `char('a' + i)` |

## 9. BOJ 연습 문제: 필수 3, 권장 2

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/0x1F.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [14425](https://www.acmicpc.net/problem/14425) | 문자열 집합 | 필수 | `Trie`, 최대 노드 수 계산, `unordered_set` 결과 비교 |
| [14426](https://www.acmicpc.net/problem/14426) | 접두사 찾기 | 필수 | `Trie::countPrefix` |
| [5052](https://www.acmicpc.net/problem/5052) | 전화번호 목록 | 필수 | 숫자 10개 자식 `array<int, 10>`, 테스트 케이스마다 초기화 |
| [7432](https://www.acmicpc.net/problem/7432) | 디스크 트리 | 권장 | 자식 맵 `map<string, int>`, 들여쓰기 `string(depth, ' ')` |
| [14725](https://www.acmicpc.net/problem/14725) | 개미굴 | 권장 | 자식 맵 `map<string, int>`, 사전 순 출력 |

| 응용 문제 | 제목 |
| --- | --- |
| [16934](https://www.acmicpc.net/problem/16934) | 게임 닉네임 |
| [9202](https://www.acmicpc.net/problem/9202) | Boggle |
| [16906](https://www.acmicpc.net/problem/16906) | 욱제어 |
| [5670](https://www.acmicpc.net/problem/5670) | 휴대폰 자판 |
| [5446](https://www.acmicpc.net/problem/5446) | 용량 부족 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 3문제, 권장 2문제 저장소 채점, BOJ 제출 | 2027-03-14 | 학습자 |
| [레슨 12. 부록 E 다이나믹 프로그래밍 심화](12-appendix-e-dp-advanced.md) | 2027-03-14 | 학습자 |
