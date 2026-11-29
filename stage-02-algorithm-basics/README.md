# 2단계 알고리즘 I: 기초 자료구조, 탐색, 구현

> **요약** (기준일 2026-11-29)
>
> - 학습 범위: 실전 알고리즘 0x00~0x0D 13강, 풀이 언어 C++17 (0x02 문제는 1단계에서 Kotlin으로 완료)
> - 핵심 패턴: 배열 기반 자료구조, STL `stack`, `queue`, `deque`, BFS 거리 배열, 재귀와 백트래킹, 방향 배열 시뮬레이션
> - 풀이 방식: 저장소 채점(`judge`) 통과 후 BOJ에 언어 C++17로 제출
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 3~7주차 (2026-12-14 ~ 2027-01-17) | 20주 중 5주 |
> | 학습 시간 | 100시간 | 예상 소요 93.0시간, 여유 7.0시간 |
> | 문제 | 기본 120문제 (필수 67, 권장 53) | 응용 32문제는 선택 |
> | 상태 | 레슨 12개, 템플릿 12개, 예제 14문제, 모듈 테스트 68개 | 채점 케이스 55, 템플릿 단위 테스트 12, 퀴즈 검증 1 |
>
> **다음 작업**: [레슨 00. C++ 코딩 테스트 기초](lessons/00-cpp-refresher.md)를 읽고 `./gradlew :stage-02-algorithm-basics:test`를 실행하십시오.

![2단계 강의 순서](images/lecture-map.svg)

## 1. 강의 목록: 13강, 기본 120문제

**1-1. 강의 원문, 레슨 문서, 문제 수는 아래 표와 같습니다.** 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 표시를 따릅니다. 레슨 00은 0x00~0x02의 C++ 기초를 다시 학습하는 레슨이고 3주차 첫 2일에 진행합니다.

| 강의 | 레슨 | 주차 | 필수 | 권장 | 응용 | C++ 핵심 도구 |
| --- | --- | --- | --- | --- | --- | --- |
| [0x00 오리엔테이션](https://blog.encrypted.gg/921) | [레슨 00](lessons/00-cpp-refresher.md) | 3 | 0 | 0 | 0 | 로컬 컴파일, BOJ C++17 제출 |
| [0x01 기초 코드 작성 요령 I](https://blog.encrypted.gg/922) | [레슨 00](lessons/00-cpp-refresher.md) | 3 | 0 | 0 | 0 | 빠른 입출력, `long long`, 실수 오차 |
| [0x02 기초 코드 작성 요령 II](https://blog.encrypted.gg/923) | [레슨 00](lessons/00-cpp-refresher.md), 문제는 [1단계](../stage-01-kotlin-basics/README.md) | 1~2 | 27 | 0 | 0 | `vector`, `pair`, `sort`, `string` |
| [0x03 배열](https://blog.encrypted.gg/927) | [레슨 01](lessons/01-0x03-array.md) | 3 | 4 | 4 | 0 | `int cnt[26] = {}`, `fill`, `vector` |
| [0x04 연결 리스트](https://blog.encrypted.gg/932) | [레슨 02](lessons/02-0x04-linked-list.md) | 3 | 3 | 0 | 0 | 배열 `pre`, `nxt`, `list`와 반복자 |
| [0x05 스택](https://blog.encrypted.gg/933) | [레슨 03](lessons/03-0x05-stack.md) | 3 | 2 | 0 | 6 | `stack`의 `push`, `top`, `pop` |
| [0x06 큐](https://blog.encrypted.gg/934) | [레슨 04](lessons/04-0x06-queue.md) | 3 | 3 | 0 | 0 | `queue`의 `push`, `front`, `pop` |
| [0x07 덱](https://blog.encrypted.gg/935) | [레슨 05](lessons/05-0x07-deque.md) | 3 | 2 | 0 | 2 | `deque` 양쪽 연산, `dq[i]` |
| [0x08 스택의 활용](https://blog.encrypted.gg/936) | [레슨 06](lessons/06-0x08-stack-application.md) | 3 | 2 | 1 | 2 | `stack<char>`, `switch`, `getline` |
| [0x09 BFS](https://blog.encrypted.gg/941) | [레슨 07](lessons/07-0x09-bfs.md) | 4 | 10 | 5 | 15 | `queue<pair<int, int>>`, `int dx[4]`, 거리 배열 -1 |
| [0x0A DFS](https://blog.encrypted.gg/942) | [레슨 08](lessons/08-0x0A-dfs.md) | 4 | 0 | 0 | 0 | `stack` DFS, 재귀 깊이 제한 |
| [0x0B 재귀](https://blog.encrypted.gg/943) | [레슨 09](lessons/09-0x0B-recursion.md) | 4 | 7 | 0 | 3 | 재귀 함수, `long long`, 피연산자 계산 순서 |
| [0x0C 백트래킹](https://blog.encrypted.gg/945) | [레슨 10](lessons/10-0x0C-backtracking.md) | 5 | 15 | 1 | 4 | 전역 `arr`, `isUsed`, `next_permutation` |
| [0x0D 시뮬레이션](https://blog.encrypted.gg/948) | [레슨 11](lessons/11-0x0D-simulation.md) | 5~7 | 19 | 42 | 0 | 방향 배열, `rotate90`, `vector` 2차원 복사 |

주: 0x02 문제 27개는 1단계 집계이므로 기본 120문제에 포함하지 않습니다. 0x0A DFS는 문제집이 없습니다. 0x09 BFS의 필수 문제 일부를 DFS로 다시 풀어 두 방식의 결과를 비교하십시오.

## 2. 강의별 C++ 패턴: 구현 기준과 주의 사항

**2-1. 각 레슨은 아래 패턴의 C++ 템플릿을 설명합니다.** 템플릿은 `src/main/cpp/template/*.hpp`에 있고 `src/test/cpp/template/*_test.cpp`의 단위 테스트로 검증합니다.

| 강의 | 핵심 패턴 | C++ 구현 기준 | 주의 |
| --- | --- | --- | --- |
| 0x00~0x02 C++ 기초 | 입출력, 자료형, 정렬 | `basics.hpp`, `sumAll`, `sortRecords` | `int` 곱셈 오버플로는 정의되지 않은 동작 |
| 0x03 배열 | 빈도 배열로 O(N) 집계 | `array_ops.hpp`, `cnt[ch - 'a']++` | `memset`은 0과 -1만 의도대로 설정 |
| 0x04 연결 리스트 | 커서 이동, 삽입, 삭제 O(1) | `array_linked_list.hpp`, 배열 3개(`dat`, `pre`, `nxt`) | `list::erase` 후 반환된 반복자 사용 |
| 0x05~0x07 스택, 큐, 덱 | LIFO, FIFO, 양방향 | `int_stack.hpp`, `int_queue.hpp`, `int_deque.hpp`, STL `stack`, `queue`, `deque` | `pop()` 반환값 없음, 빈 컨테이너 `top()`, `front()`는 정의되지 않은 동작 |
| 0x08 스택의 활용 | 여는 괄호 push, 닫는 괄호 pop | `brackets.hpp`, `switch (ch)` | `break` 누락, 남은 스택 검사 누락 |
| 0x09 BFS | 시작점 방문 표시 후 큐 순회 | `grid_bfs.hpp`, `queue<pair<int, int>>` | 큐에 넣을 때 방문 표시 |
| 0x0A DFS | 스택 또는 재귀로 깊이 우선 | `grid_dfs.hpp`, `dfsStackOrder`, `dfsRecursiveOrder` | 기본 스택 8MB에서 깊이 수만 이상이면 `stack` DFS |
| 0x0B 재귀 | 귀납적 정의, 기저 조건 | `recursion.hpp`, `powMod`, `hanoi` | `f() - g()`의 호출 순서는 미지정 |
| 0x0C 백트래킹 | 선택, 재귀, 선택 취소 | `backtracking.hpp`, `permutations`, `combinations` | 재귀 후 상태 복구 누락 |
| 0x0D 시뮬레이션 | 문제 규칙을 함수 단위로 분리 | `rotate.hpp`, `rotate90(board)` | `(d - 1) % 4`는 d = 0에서 -1 |

## 3. 풀이 작성 절차: 저장소 채점 후 BOJ 제출

**3-1. Gradle 모듈과 C++ 채점 구성은 main에 있습니다.** `build.gradle.kts`와 `src/test/kotlin/JudgeTest.kt`가 C++ 풀이를 `c++ -std=c++17 -O2`로 컴파일하여 채점합니다. 경로 규칙은 저장소 루트 `AGENTS.md`의 3-1절에 있습니다.

```bash
./gradlew :stage-02-algorithm-basics:test
```

**3-2. 문제마다 아래 순서로 작성합니다.** 명령은 `stage-02-algorithm-basics` 폴더 기준입니다.

| 순서 | 작업 | 위치, 명령 |
| --- | --- | --- |
| 1 | 풀이 작성 (`#include <bits/stdc++.h>`, 빠른 입출력 2줄) | `src/main/cpp/boj/p1926.cpp` |
| 2 | 직접 만든 입력과 기대 출력 작성 | `src/test/resources/judge/boj.p1926/1.in`, `1.out` |
| 3 | 로컬 컴파일, 실행 | `c++ -std=c++17 -O2 -I ../judge/cpp-include -o main src/main/cpp/boj/p1926.cpp` 후 `./main < src/test/resources/judge/boj.p1926/1.in` |
| 4 | 저장소 채점 | 저장소 루트에서 `./gradlew :stage-02-algorithm-basics:test` |
| 5 | BOJ에 언어 C++17로 제출 | 파일 내용 그대로 제출 |
| 6 | BOJ 맞음 확인 후 문제 번호 추가 | `accepted.txt` |
| 7 | 결과와 소요 시간 기록 | 강의 레슨 문서의 풀이 기록 표 |
| 8 | main 푸시 후 체크 표시 확인 | 사이트 [문제 현황](../problems.md) |

**3-3. 문제 본문과 예제는 저장소에 복사하지 않습니다.** 테스트 케이스는 문제 조건을 읽고 직접 작성하십시오. 최소 크기 입력, 최대 크기 입력, 경계값(0, 음수, 같은 값) 케이스를 1개씩 작성하면 예제만 사용할 때보다 오답 원인을 빨리 찾습니다.

**3-4. BOJ C++17은 g++ 11.1.0, `-std=gnu++17`로 컴파일합니다(BOJ 언어 도움말, 2026-11-29 확인).** 로컬 macOS의 Apple clang에는 `<bits/stdc++.h>`가 없으므로 `-I ../judge/cpp-include`를 전달합니다. 차이와 제출 방법은 [레슨 00의 6절](lessons/00-cpp-refresher.md#6-boj-제출-언어-c17-선택)에 있습니다.

**3-5. `src/main/cpp/boj/`는 학습자 풀이 전용 경로입니다.** 사이트 문제 현황은 `boj.p<번호>` 채점 결과만 집계합니다. 레슨 예제는 `example.<주제>.<이름>` 경로를 사용하므로 집계에 포함되지 않습니다.

**3-6. 모듈 테스트는 3종류, 68개입니다(2026-11-29 실행).**

| 종류 | 위치 | 개수 | 대상 |
| --- | --- | --- | --- |
| 입출력 채점 | `src/test/resources/judge/example.*/N.in`, `N.out` | 55 | 레슨 예제 14문제의 `.cpp` 풀이 |
| 템플릿 단위 테스트 | `src/test/cpp/template/*_test.cpp` | 12 | 템플릿 12개, 검사 함수 43개 |
| 퀴즈 검증 | `src/test/cpp/quiz_test.cpp` | 1 | 레슨 12개의 퀴즈 정답, 흔한 실수 표 (`lesson00()`~`lesson11()`) |

## 4. 레슨 문서 형식: 강의 1편당 1개

**4-1. 레슨 문서 이름은 `lessons/07-0x09-bfs.md` 형식(레슨 번호, 강의 번호, 주제)입니다.** 그림은 `images/NN-주제.svg`이고 레슨 00만 `00-cpp-refresher`입니다.

| 순서 | 절 | 내용 |
| --- | --- | --- |
| 1 | 요약, 그림 | 결론 3개, 수치 표, 알고리즘 동작 단계 그림 |
| 2 | 개념 | 원문 강의 링크, 직접 작성한 설명 |
| 3 | C++ STL 사용 기준 | 강의에서 사용하는 컨테이너, 함수, 주의 사항 |
| 4 | 템플릿 | 템플릿 파일 링크, 핵심 코드, 시간 복잡도 |
| 5 | 예제 문제 | 직접 작성한 문제, 풀이 `.cpp`, 채점 케이스 3개 이상 |
| 6 | Kotlin 비교 | 1단계 Kotlin 코드와 같은 동작의 C++ 코드 |
| 7 | 퀴즈, 흔한 실수 | `<details>` 정답, `quiz_test.cpp`로 검증 |
| 8 | BOJ 문제 | 필수, 권장 문제와 C++ 도구, 응용 문제 별도 표 |
| 9 | 풀이 기록, 다음 작업 | 문제, 결과, 소요 시간, 오답 원인 |

## 5. 완료 조건

- [x] 레슨 문서 12개 작성 (레슨 00 C++ 기초, 0x03~0x0D)
- [x] 템플릿 12개 작성, `./gradlew :stage-02-algorithm-basics:test` 통과 (2026-11-29)
- [ ] 레슨 12개의 퀴즈 정답 확인
- [ ] `grid_bfs.hpp`, `grid_dfs.hpp`, `backtracking.hpp`, `rotate.hpp`를 보지 않고 재작성
- [ ] 기본 120문제 저장소 채점 통과
- [ ] 기본 120문제 BOJ 제출, 맞은 문제 번호는 `accepted.txt`에 기록

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 레슨 00 예제 2개 컴파일, 실행 | 2026-12-14 | 학습자 |
| 레슨 01~06, 0x03~0x08 21문제 | 2026-12-20 | 학습자 |
| 레슨 07~09, 0x09~0x0B 22문제 | 2026-12-27 | 학습자 |
| 레슨 10, 11, 0x0C, 0x0D 연습 20문제 | 2027-01-03 | 학습자 |
| 0x0D 추천 기본 15문제, 권장 13문제 | 2027-01-10 | 학습자 |
| 0x0D 권장 29문제 | 2027-01-17 | 학습자 |
