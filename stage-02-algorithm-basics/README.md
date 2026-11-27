# 2단계 알고리즘 I: 기초 자료구조, 탐색, 구현

> **요약** (기준일 2026-11-27)
>
> - 학습 범위: 실전 알고리즘 0x00~0x0D 13강 (0x02는 1단계에서 완료)
> - 핵심 패턴: 배열 기반 자료구조, BFS 거리 배열, 재귀와 백트래킹, 방향 배열 시뮬레이션
> - 풀이 방식: 저장소 채점(`judge`) 통과 후 BOJ 제출
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 기간 | 3~7주차 (2026-12-14 ~ 2027-01-17) | 20주 중 5주 |
> | 학습 시간 | 100시간 | 예상 소요 93.0시간, 여유 7.0시간 |
> | 문제 | 기본 120문제 (필수 67, 권장 53) | 응용 32문제는 선택 |
> | 상태 | 목차, 그림, 풀이 절차 작성 | 강의별 레슨 문서는 3주차 시작 전 작성 |
>
> **다음 작업**: 3절 절차로 Gradle 모듈을 만들고 0x03 배열 연습 문제부터 풀이하십시오.

![2단계 강의 순서](images/lecture-map.svg)

## 1. 강의 목록: 13강, 기본 120문제

**1-1. 강의 원문과 문제집 링크는 아래 표와 같습니다.** 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 표시를 따릅니다.

| 강의 | 주차 | 필수 | 권장 | 응용 | Kotlin 핵심 도구 |
| --- | --- | --- | --- | --- | --- |
| [0x00 오리엔테이션](https://blog.encrypted.gg/921) | 3 | 0 | 0 | 0 | BOJ 제출 방법 |
| [0x01 기초 코드 작성 요령 I](https://blog.encrypted.gg/922) | 3 | 0 | 0 | 0 | 시간 복잡도, Long, Double 오차 (1단계 레슨 02, 08) |
| [0x02 기초 코드 작성 요령 II](https://blog.encrypted.gg/923) | 1~2 | 27 | 0 | 0 | 1단계에서 완료 |
| [0x03 배열](https://blog.encrypted.gg/927) | 3 | 4 | 4 | 0 | `IntArray`, 빈도 배열 `IntArray(26)` |
| [0x04 연결 리스트](https://blog.encrypted.gg/932) | 3 | 3 | 0 | 0 | 배열 기반 `pre`, `nxt`, `java.util.LinkedList`의 `ListIterator` |
| [0x05 스택](https://blog.encrypted.gg/933) | 3 | 2 | 0 | 6 | `ArrayDeque`, `addLast`, `removeLast` |
| [0x06 큐](https://blog.encrypted.gg/934) | 3 | 3 | 0 | 0 | `ArrayDeque`, `addLast`, `removeFirst` |
| [0x07 덱](https://blog.encrypted.gg/935) | 3 | 2 | 0 | 2 | `ArrayDeque` 양쪽 연산 |
| [0x08 스택의 활용](https://blog.encrypted.gg/936) | 3 | 2 | 1 | 2 | `when (ch)`, 괄호 짝 검사 |
| [0x09 BFS](https://blog.encrypted.gg/941) | 4 | 10 | 5 | 15 | `dx`, `dy`, 거리 배열 `Array(n) { IntArray(m) { -1 } }` |
| [0x0A DFS](https://blog.encrypted.gg/942) | 4 | 0 | 0 | 0 | 스택 DFS, 재귀 DFS (지역 함수) |
| [0x0B 재귀](https://blog.encrypted.gg/943) | 4 | 7 | 0 | 3 | 재귀 함수, 큰 스택 `Thread` |
| [0x0C 백트래킹](https://blog.encrypted.gg/945) | 5 | 15 | 1 | 4 | `IntArray arr`, `BooleanArray isUsed` |
| [0x0D 시뮬레이션](https://blog.encrypted.gg/948) | 5~7 | 19 | 42 | 0 | `enum Direction`, 배열 회전, 2차원 배열 복사 |

주: 0x0A DFS는 문제집이 없습니다. 0x09 BFS의 필수 문제 일부를 DFS로 다시 풀어 두 방식의 결과를 비교하십시오.

## 2. 강의별 Kotlin 패턴: 구현 기준과 주의 사항

**2-1. 각 강의의 레슨 문서는 아래 패턴의 Kotlin 템플릿을 작성하는 것이 목표입니다.** 템플릿은 `src/main/kotlin/template/`에 두고 테스트로 검증합니다.

| 강의 | 핵심 패턴 | Kotlin 구현 기준 | 주의 |
| --- | --- | --- | --- |
| 0x03 배열 | 빈도 배열로 O(N) 집계 | `cnt[ch - 'a']++` | 음수 값은 오프셋 더한 인덱스 |
| 0x04 연결 리스트 | 커서 이동, 삽입, 삭제 O(1) | `IntArray` 3개(`dat`, `pre`, `nxt`) | `MutableList.add(index)`는 O(N) |
| 0x05~0x07 스택, 큐, 덱 | LIFO, FIFO, 양방향 | `kotlin.collections.ArrayDeque` | 빈 덱의 `removeFirst()`는 예외 |
| 0x08 스택의 활용 | 여는 괄호 push, 닫는 괄호 pop | `when (ch) { '(', '[' -> ... }` | 남은 스택 검사 누락 |
| 0x09 BFS | 시작점 방문 표시 후 큐 순회 | 좌표를 `r * m + c` 정수 1개로 저장 | 큐에 넣을 때 방문 표시 |
| 0x0A DFS | 스택 또는 재귀로 깊이 우선 | 지역 함수 `fun dfs(r: Int, c: Int)` | 재귀 깊이 초과 시 큰 스택 `Thread` |
| 0x0B 재귀 | 귀납적 정의, 기저 조건 | `fun solve(n: Int): Long` | 기저 조건 누락 시 StackOverflowError |
| 0x0C 백트래킹 | 선택, 재귀, 선택 취소 | 전역 `IntArray`, `BooleanArray` | 재귀 후 상태 복구 누락 |
| 0x0D 시뮬레이션 | 문제 규칙을 함수 단위로 분리 | `rotate(board)`, `move(dir)` 함수 | 배열 복사 시 `map { it.copyOf() }` |

## 3. 풀이 작성 절차: 저장소 채점 후 BOJ 제출

**3-1. 3주차 시작 시 Gradle 모듈을 1회 생성합니다.**

1. 루트 `settings.gradle.kts`에 `include("stage-02-algorithm-basics")`를 추가하십시오.
2. `stage-01-kotlin-basics/build.gradle.kts`를 이 폴더에 복사하십시오.
3. `stage-01-kotlin-basics/src/test/kotlin/JudgeTest.kt`를 `src/test/kotlin/`에 복사하십시오.

**3-2. 문제마다 아래 순서로 작성합니다.**

| 순서 | 작업 | 위치 |
| --- | --- | --- |
| 1 | 풀이 작성, 첫 줄 `package boj.p1926` | `src/main/kotlin/boj/p1926/Main.kt` |
| 2 | 직접 만든 입력과 기대 출력 작성 | `src/test/resources/judge/boj.p1926/1.in`, `1.out` |
| 3 | 저장소 채점 | `./gradlew :stage-02-algorithm-basics:test` |
| 4 | `package` 줄 삭제 후 BOJ 제출 | BOJ 문제 페이지 |
| 5 | BOJ 맞음 확인 후 문제 번호 추가 | `accepted.txt` |
| 6 | 결과와 소요 시간 기록 | 강의 레슨 문서의 풀이 기록 표 |
| 7 | main 푸시 후 체크 표시 확인 | 사이트 [문제 현황](../problems.md) |

**3-3. 문제 본문과 예제는 저장소에 복사하지 않습니다.** 테스트 케이스는 문제 조건을 읽고 직접 작성하십시오. 최소 크기 입력, 최대 크기 입력, 경계값(0, 음수, 같은 값) 케이스를 1개씩 작성하면 예제만 사용할 때보다 오답 원인을 빨리 찾습니다.

**3-4. 입력 객체는 `main()` 안에서 생성합니다.** 채점기는 같은 JVM에서 케이스를 연속 실행합니다. 이유는 [1단계 레슨 08의 4-2](../stage-01-kotlin-basics/lessons/08-coding-test-io.md)에 있습니다.

## 4. 레슨 문서 형식: 강의 1편당 1개

**4-1. 강의별 레슨 문서는 `lessons/0x09-bfs.md` 형식의 이름으로 작성합니다.** 1단계 레슨과 같은 구성에 풀이 기록 표를 추가합니다.

| 절 | 내용 |
| --- | --- |
| 요약 | 핵심 패턴, 필수 문제 수, 템플릿 위치 |
| 개념 | 원문 강의 링크, 직접 작성한 그림 |
| C++ → Kotlin 변환 | 강의 코드의 Kotlin 대응 |
| 템플릿 | 테스트로 검증한 코드 |
| 풀이 기록 | 문제, 분류, 결과, 소요 시간, 오답 원인 |
| 퀴즈, 흔한 실수 | 1단계와 같은 형식 |

## 5. 완료 조건

- [ ] 기본 120문제 저장소 채점 통과
- [ ] 기본 120문제 BOJ 제출
- [ ] 템플릿 4개 작성: BFS, DFS, 백트래킹, 배열 회전
- [ ] 강의별 레슨 문서 11개 작성 (0x03~0x0D)

## 6. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| Gradle 모듈 생성, 0x03~0x08 21문제 | 2026-12-20 | 학습자 |
| 0x09~0x0B 22문제 | 2026-12-27 | 학습자 |
| 0x0C, 0x0D 연습 20문제 | 2027-01-03 | 학습자 |
| 0x0D 추천 기본 15문제, 권장 13문제 | 2027-01-10 | 학습자 |
| 0x0D 권장 29문제 | 2027-01-17 | 학습자 |
