# 레슨 11. 0x0D 시뮬레이션

> **요약** (기준일 2026-11-29)
>
> - 시뮬레이션은 문제 규칙을 회전, 이동, 복사 같은 함수로 분리하여 구현
> - 모든 경우 탐색은 백트래킹 또는 k진법 반복문으로 경우를 생성한 뒤 경우마다 보드를 복사하여 시뮬레이션
> - C++ `%`는 피제수 부호를 따르므로 왼쪽 회전 방향 번호는 `(d + 3) % 4`로 계산
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | `rotate90` | O(N × M), N × M → M × N | K회 회전은 K % 4회 실행 |
> | BOJ 문제 | 필수 19, 권장 42 | 5~7주차, 2단계 기본 120문제 중 61문제 |
> | 검증 | 단위 테스트 검사 함수 3개, 예제 채점 케이스 9개 | 퀴즈 검증 `lesson11()` |
>
> **다음 작업**: 그림의 회전 공식으로 2 × 3 배열을 직접 회전한 뒤 BOJ 15683을 제출하십시오.

![배열 회전과 방향 배열](../images/11-simulation.svg)

## 1. 시뮬레이션 구현 순서: 규칙을 함수로 분리

**1-1. 시뮬레이션 문제는 문제의 규칙을 순서대로 코드로 옮기는 문제입니다.** 원문은 [0x0D 시뮬레이션](https://blog.encrypted.gg/948)입니다. 규칙 1개를 함수 1개로 작성하고 함수마다 작은 입력으로 결과를 확인하십시오.

| 순서 | 작업 | C++ 도구 |
| --- | --- | --- |
| 1 | 입력 범위로 경우 수와 연산 횟수 계산 | [1단계 레슨 08의 1절](../../stage-01-kotlin-basics/lessons/08-coding-test-io.md#1-시간-복잡도-입력-크기로-알고리즘-선택) 표 |
| 2 | 규칙을 함수로 분리 | `rotate90(board)`, `move(dir)` |
| 3 | 경우 생성 | 레슨 10 백트래킹, k진법 반복문 |
| 4 | 경우마다 보드 복사 후 시뮬레이션 | `auto board2 = board;` (`vector`), `memcpy` (전역 배열) |
| 5 | 함수별 결과 확인 | 단위 테스트, 저장소 채점 케이스 |

**1-2. 구현 전에 문제의 규칙을 번호 목록으로 정리합니다.** 목록 번호마다 함수 또는 주석 1개를 대응시키면 구현하지 않은 규칙을 목록과 대조하여 확인합니다.

## 2. 배열 회전, 방향 배열, 경우 생성

**2-1. 시계 방향 90도 회전 결과의 `[r][c]` 칸은 원본의 `[N - 1 - c][r]` 칸입니다.** 그림 왼쪽처럼 원본의 0열 (1, 4)가 결과의 0행 (4, 1)이 됩니다. N × M 배열의 회전 결과는 M × N 배열입니다. 4회 회전하면 원본과 같으므로 K회 회전은 `K % 4`회만 실행합니다.

**2-2. 방향은 시계 방향 순서의 번호 0~3과 방향 배열 2개로 표현합니다.** 오른쪽 회전은 `(d + 1) % 4`, 왼쪽 회전은 `(d + 3) % 4`입니다. C++의 `%`는 피제수의 부호를 따르므로 `(d - 1) % 4`는 d = 0에서 -1이고 `dr[-1]`은 정의되지 않은 동작입니다.

```cpp
int dr[4] = {-1, 0, 1, 0}; // 0 북, 1 동, 2 남, 3 서
int dc[4] = {0, 1, 0, -1};
d = (d + 1) % 4; // 오른쪽 회전
d = (d + 3) % 4; // 왼쪽 회전
```

**2-3. 물체 k개가 각각 4방향 중 하나를 선택하는 경우는 0부터 4^k - 1까지 정수의 4진법 자릿수로 생성합니다.** k = 2이면 16가지 경우가 모두 다르게 생성됩니다(`lesson11()`).

```cpp
for (int mask = 0; mask < (1 << (2 * k)); mask++) { // 4^k = 2^(2k)
    int x = mask;
    for (int i = 0; i < k; i++) {
        int dir = x % 4; // i번째 물체의 방향
        x /= 4;
    }
}
```

**2-4. 경우마다 원본 보드를 복사한 뒤 시뮬레이션합니다.** `vector<vector<int>>` 대입은 행까지 모두 복사하므로 `auto board2 = board;` 1줄로 독립 복사본을 만듭니다. 전역 2차원 배열은 대입할 수 없으므로 `memcpy(board2, board, sizeof board)` 또는 이중 반복문으로 복사하십시오.

## 3. C++ STL 사용 기준: 2차원 vector, 복사, 나머지 연산

**3-1. 이 강의에서 사용하는 C++ 도구와 주의 사항은 아래와 같습니다.**

| 도구 | 사용 예 | 주의 |
| --- | --- | --- |
| 2차원 `vector` | `vector<vector<int>> b(n, vector<int>(m));` | 회전 결과는 M × N 크기로 생성 |
| 2차원 복사 | `auto b2 = b;` | `vector`는 행까지 복사, 경우마다 원본에서 복사 |
| 전역 배열 복사 | `memcpy(b2, b, sizeof b);` | 같은 크기 배열끼리만 사용 |
| 방향 배열 | `int dr[4] = {-1, 0, 1, 0};` | 시계 방향 순서로 작성 |
| 나머지 연산 | `(d + 3) % 4` | `(d - 1) % 4`는 d = 0에서 -1 |
| 음수 좌표 보정 | `((x % n) + n) % n` | 격자가 연결된 문제의 좌표 이동 |
| `deque` | 뱀 몸통, 컨베이어 벨트 | 양 끝 추가, 제거 O(1) |
| `tuple` 비교 | `tuple<int, int, int>`의 `<` | 다중 기준 우선순위 비교 |

## 4. 템플릿: rotate.hpp

**4-1. 템플릿은 [`template/rotate.hpp`](../src/main/cpp/template/rotate.hpp)에 있습니다.** 단위 테스트 [`rotate_test.cpp`](../src/test/cpp/template/rotate_test.cpp)는 2 × 3 배열 회전과 원본 유지, 4회 회전 후 원본, 2회 회전의 180도 결과를 검사합니다.

```cpp
inline std::vector<std::vector<int>> rotate90(const std::vector<std::vector<int>>& board) {
    int n = board.size();
    int m = board[0].size();
    std::vector<std::vector<int>> out(m, std::vector<int>(n));
    for (int r = 0; r < m; r++)
        for (int c = 0; c < n; c++) out[r][c] = board[n - 1 - c][r];
    return out;
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `rotate90(board)` | 시계 방향 90도 회전한 새 배열 반환, `const&`로 원본 유지 | O(N × M) |

## 5. 예제 문제: 격자 회전, 로봇 이동

**5-1. 격자 회전은 K를 4로 나눈 나머지만큼 `rotate90`을 실행합니다.** 직접 작성한 문제입니다. N × M 숫자 격자를 시계 방향으로 90도씩 K회 회전한 결과를 출력합니다. 풀이는 문자 격자용 `rotate90`을 파일 안에 작성합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N M K (1 ≤ N, M ≤ 100, 0 ≤ K ≤ 2,000,000,000), 다음 N줄에 길이 M 숫자 문자열 |
| 출력 | 회전 결과 격자 (M줄 또는 N줄) |
| 풀이 | [`example/simulation/rotate.cpp`](../src/main/cpp/example/simulation/rotate.cpp) |
| 케이스 | `src/test/resources/judge/example.simulation.rotate/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | 1 × 1, K = 5 | `7` | 최소 크기 |
| 2 | 2 × 3 `123`, `456`, K = 1 | `41`, `52`, `63` | 행과 열 크기 교환 |
| 3 | 같은 격자, K = 1,000,000,007 | `36`, `25`, `14` | K % 4 = 3 |
| 4 | 2 × 2, K = 0 | 입력과 같음 | 회전 0회 경계값 |
| 5 | 100 × 200 무작위, K = 2 | 180도 회전 격자 | 큰 입력 |

**5-2. 로봇 이동은 방향 번호와 방향 배열로 명령을 처리합니다.** 직접 작성한 문제입니다. 격자에 빈칸 `.`, 벽 `#`, 로봇 1개(`N`, `E`, `S`, `W`: 바라보는 방향)가 있습니다. 명령을 순서대로 실행한 뒤 로봇의 행, 열, 방향을 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 명령 `F` | 바라보는 방향으로 1칸 이동, 격자 밖 또는 벽이면 이동하지 않음 |
| 명령 `L`, `R` | 왼쪽, 오른쪽으로 90도 회전 |
| 입력 | 첫 줄 N M (1 ≤ N, M ≤ 50), 다음 N줄 격자, 마지막 줄 명령 문자열 (길이 1 이상 10,000 이하) |
| 출력 | `행 열 방향` (행, 열은 0부터) |
| 풀이 | [`example/simulation/robot.cpp`](../src/main/cpp/example/simulation/robot.cpp) |
| 케이스 | `src/test/resources/judge/example.simulation.robot/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | 1 × 1 `N`, 명령 `FFLR` | `0 0 N` | 최소 크기, 격자 밖 이동 무시 |
| 2 | 3 × 4, 벽 1개, 명령 `FFRFFLLF` | `1 3 N` | 회전과 이동 조합 |
| 3 | `W` 방향, 명령 `LLLLL` | `0 0 S` | 왼쪽 회전 5회, 음수 나머지 방지 |
| 4 | 50 × 50 무작위 벽, 명령 10,000개 | `17 35 E` | 큰 입력 |

**5-3. 방향 문자는 `string::find`로 방향 번호로 변환합니다.** `"NESW".find(ch)`는 0~3을 반환하고 방향 문자가 아니면 `string::npos`를 반환합니다.

## 6. Kotlin 비교: 배열 복사와 나머지

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 2차원 배열 복사 | `Array(n) { board[it].copyOf() }` | `auto copy = board;` (`vector`) |
| 얕은 복사 | `board.copyOf()`는 행 배열 공유 | `vector` 대입은 항상 전체 복사 |
| 음수 나머지 | `(-1) % 4` = -1, `(-1).mod(4)` = 3 | `-1 % 4` = -1, `((x % 4) + 4) % 4` = 3 |
| 방향 열거형 | `enum class Dir { N, E, S, W }` | `const string DIRS = "NESW";` 인덱스 |
| 변수 교환 | `a = b.also { b = a }` | `swap(a, b)` |

## 7. 퀴즈

**Q1.** 행이 `{1, 2, 3}`, `{4, 5, 6}`인 2 × 3 배열을 `rotate90`으로 회전한 결과는 무엇입니까?

<details><summary>정답</summary>

행이 `{4, 1}`, `{5, 2}`, `{6, 3}`인 3 × 2 배열입니다. 결과 `[r][c]`는 원본 `[1 - c][r]`입니다.

</details>

**Q2.** `int d = 0;`일 때 `(d - 1) % 4`와 `(d + 3) % 4`의 결과는 무엇입니까?

<details><summary>정답</summary>

-1과 3입니다. C++의 `%`는 피제수의 부호를 따릅니다. `dr[(d - 1) % 4]`는 `dr[-1]` 접근이므로 정의되지 않은 동작입니다.

</details>

**Q3.** 아래 코드 실행 후 `board[0][0]`의 값은 무엇입니까?

```cpp
vector<vector<int>> board = {{1, 2}, {3, 4}};
auto copy = board;
copy[0][0] = 9;
```

<details><summary>정답</summary>

1입니다. `vector` 대입은 행 `vector`까지 모두 복사하므로 `copy`를 수정해도 `board`는 바뀌지 않습니다. 1단계 Kotlin의 `board.copyOf()`는 행 배열을 공유하므로 같은 코드의 결과가 9입니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 왼쪽 회전을 `(d - 1) % 4`로 계산 | d = 0에서 -1, `dr[-1]` 정의되지 않은 동작 | `(d + 3) % 4` |
| N × M 회전 결과를 N × M 배열에 저장 | N ≠ M에서 범위 밖 접근 | M × N 배열 생성 |
| K회 회전을 K번 실행 | K = 2,000,000,000에서 회전 20억 회 | `K % 4`회 |
| 경우마다 보드 복사 누락 | 이전 경우의 시뮬레이션 결과가 다음 경우에 영향 | 경우 시작 시 원본에서 복사 |
| 전역 배열 대입 `b2 = b;` | 컴파일 오류 (`array type is not assignable`) | `memcpy` 또는 `vector` |

## 9. BOJ 문제: 필수 19, 권장 42

**9-1. 문제 목록과 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/tree/master/workbook)의 0x0D 기준입니다.** 풀이는 [단계 README 3-2절](../README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 순서로 작성하십시오. 주차 배정은 [20주 계획](../../ROADMAP.md) 기준입니다.

**9-2. 5주차 연습 문제 4개입니다.**

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [15683](https://www.acmicpc.net/problem/15683) | 감시 | 필수 | 4진법 경우 생성, 보드 복사, 방향 배열 |
| [18808](https://www.acmicpc.net/problem/18808) | 스티커 붙이기 | 필수 | `rotate90` 템플릿, 2차원 `vector` |
| [12100](https://www.acmicpc.net/problem/12100) | 2048 (Easy) | 필수 | `rotate90` 템플릿, 4진법 경우 생성 |
| [15686](https://www.acmicpc.net/problem/15686) | 치킨 배달 | 필수 | 조합, `abs`, `vector<pair<int, int>>` 좌표 목록 |

**9-3. 6주차 추천 기본 문제 15개입니다.**

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [11559](https://www.acmicpc.net/problem/11559) | Puyo Puyo | 필수 | `string board[12]`, BFS 템플릿 |
| [14891](https://www.acmicpc.net/problem/14891) | 톱니바퀴 | 필수 | `string` 8글자 배열, `rotate` 함수 |
| [14499](https://www.acmicpc.net/problem/14499) | 주사위 굴리기 | 필수 | `int dice[6]` 면 갱신, `switch (cmd)` |
| [13335](https://www.acmicpc.net/problem/13335) | 트럭 | 필수 | `queue<int>` 시뮬레이션 |
| [16985](https://www.acmicpc.net/problem/16985) | Maaaaaaaaaze | 필수 | `next_permutation`, `rotate90`, 3차원 BFS |
| [14503](https://www.acmicpc.net/problem/14503) | 로봇 청소기 | 필수 | 방향 배열, `(d + 3) % 4` |
| [3190](https://www.acmicpc.net/problem/3190) | 뱀 | 필수 | `deque<pair<int, int>>` 몸통 좌표, 방향 배열 |
| [14500](https://www.acmicpc.net/problem/14500) | 테트로미노 | 필수 | 모양 좌표 배열, `rotate90` |
| [13460](https://www.acmicpc.net/problem/13460) | 구슬 탈출 2 | 필수 | 4진법 경우 생성 또는 BFS, 좌표 4개 상태 |
| [14502](https://www.acmicpc.net/problem/14502) | 연구소 | 필수 | 조합, BFS 템플릿, 보드 복사 |
| [14888](https://www.acmicpc.net/problem/14888) | 연산자 끼워넣기 | 필수 | 백트래킹, `int op[4]` 연산자 개수 |
| [14889](https://www.acmicpc.net/problem/14889) | 스타트와 링크 | 필수 | 조합, `bool` 팀 구분 배열 |
| [14890](https://www.acmicpc.net/problem/14890) | 경사로 | 필수 | 행, 열 `vector<int>` 추출 함수, `bool` 설치 표시 |
| [15684](https://www.acmicpc.net/problem/15684) | 사다리 조작 | 필수 | 백트래킹, `bool ladder[31][11]` |
| [15685](https://www.acmicpc.net/problem/15685) | 드래곤 커브 | 필수 | `vector<int>` 방향 기록, `(d + 1) % 4` |

**9-4. 6주차 권장 문제 13개입니다.**

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [17281](https://www.acmicpc.net/problem/17281) | 야구 (제목은 야구공 기호 1글자) | 권장 | `next_permutation`, 타순 `int order[9]` |
| [5373](https://www.acmicpc.net/problem/5373) | 큐빙 | 권장 | `char cube[6][3][3]`, 면 회전 함수 |
| [16234](https://www.acmicpc.net/problem/16234) | 인구 이동 | 권장 | BFS 템플릿, 연합 좌표 `vector<pair<int, int>>` |
| [16235](https://www.acmicpc.net/problem/16235) | 나무 재테크 | 권장 | 칸별 `deque<int>` 나이 목록 |
| [16236](https://www.acmicpc.net/problem/16236) | 아기 상어 | 권장 | BFS 템플릿, `tuple` 다중 기준 비교 |
| [17140](https://www.acmicpc.net/problem/17140) | 이차원 배열과 연산 | 권장 | 빈도 배열, `vector<pair<int, int>>` 정렬 |
| [17141](https://www.acmicpc.net/problem/17141) | 연구소 2 | 권장 | 조합, 다중 시작점 BFS |
| [17142](https://www.acmicpc.net/problem/17142) | 연구소 3 | 권장 | 조합, 다중 시작점 BFS |
| [17143](https://www.acmicpc.net/problem/17143) | 낚시왕 | 권장 | `struct Shark`, 2차원 배열 교체 |
| [17144](https://www.acmicpc.net/problem/17144) | 미세먼지 안녕! | 권장 | 확산량 임시 배열, 테두리 순환 이동 함수 |
| [4991](https://www.acmicpc.net/problem/4991) | 로봇 청소기 | 권장 | BFS 템플릿, `next_permutation` |
| [16986](https://www.acmicpc.net/problem/16986) | 인싸들의 가위바위보 | 권장 | 순열, 2차원 상성 배열 |
| [17779](https://www.acmicpc.net/problem/17779) | 게리맨더링 2 | 권장 | 4중 반복문, 구역 번호 2차원 배열 |

**9-5. 7주차 권장 문제 29개입니다.**

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [17837](https://www.acmicpc.net/problem/17837) | 새로운 게임 2 | 권장 | 칸별 `vector<int>` 말 목록, 구간 `erase` |
| [17822](https://www.acmicpc.net/problem/17822) | 원판 돌리기 | 권장 | `deque<int>` 원판 회전, 평균 비교 |
| [17825](https://www.acmicpc.net/problem/17825) | 주사위 윷놀이 | 권장 | 백트래킹, 칸 연결 배열 |
| [19235](https://www.acmicpc.net/problem/19235) | 모노미노도미노 | 권장 | `bool board[6][4]` 보드 2개 |
| [20061](https://www.acmicpc.net/problem/20061) | 모노미노도미노 2 | 권장 | `bool board[6][4]` 보드 2개 |
| [19236](https://www.acmicpc.net/problem/19236) | 청소년 상어 | 권장 | 백트래킹, 재귀 단계별 보드 복사 |
| [19237](https://www.acmicpc.net/problem/19237) | 어른 상어 | 권장 | 냄새 2차원 배열 2개, 방향 우선순위 배열 |
| [19238](https://www.acmicpc.net/problem/19238) | 스타트 택시 | 권장 | BFS 템플릿, `tuple` 다중 기준 비교 |
| [20055](https://www.acmicpc.net/problem/20055) | 컨베이어 벨트 위의 로봇 | 권장 | `deque` 회전 또는 시작 인덱스 이동 |
| [20056](https://www.acmicpc.net/problem/20056) | 마법사 상어와 파이어볼 | 권장 | 칸별 `vector`, 음수 좌표 보정 |
| [20057](https://www.acmicpc.net/problem/20057) | 마법사 상어와 토네이도 | 권장 | 비율 배열, 나선 이동 방향 배열 |
| [20058](https://www.acmicpc.net/problem/20058) | 마법사 상어와 파이어스톰 | 권장 | 부분 격자 회전, BFS 템플릿 |
| [16637](https://www.acmicpc.net/problem/16637) | 괄호 추가하기 | 권장 | 백트래킹, `long long` 계산 |
| [17070](https://www.acmicpc.net/problem/17070) | 파이프 옮기기 1 | 권장 | 재귀, 방향 상태 3개 |
| [17135](https://www.acmicpc.net/problem/17135) | 캐슬 디펜스 | 권장 | 조합, `abs` 거리 계산 |
| [17136](https://www.acmicpc.net/problem/17136) | 색종이 붙이기 | 권장 | 백트래킹, `int remain[6]` 남은 개수 |
| [17406](https://www.acmicpc.net/problem/17406) | 배열 돌리기 4 | 권장 | `next_permutation`, 테두리 회전 함수, 보드 복사 |
| [17471](https://www.acmicpc.net/problem/17471) | 게리맨더링 | 권장 | 비트마스크 부분집합, BFS 템플릿 |
| [17472](https://www.acmicpc.net/problem/17472) | 다리 만들기 2 | 권장 | BFS 템플릿 섬 번호, 조합 |
| [15898](https://www.acmicpc.net/problem/15898) | 피아의 아틀리에 ~신비한 대회의 연금술사~ | 권장 | `next_permutation`, `rotate90` |
| [21608](https://www.acmicpc.net/problem/21608) | 상어 초등학교 | 권장 | `tuple` 다중 기준 정렬 |
| [21609](https://www.acmicpc.net/problem/21609) | 상어 중학교 | 권장 | BFS 템플릿, 반시계 회전, 중력 함수 |
| [21610](https://www.acmicpc.net/problem/21610) | 마법사 상어와 비바라기 | 권장 | 음수 좌표 보정, `bool` 구름 표시 배열 |
| [21611](https://www.acmicpc.net/problem/21611) | 마법사 상어와 블리자드 | 권장 | 나선 순서 좌표 목록, `vector<int>` |
| [23288](https://www.acmicpc.net/problem/23288) | 주사위 굴리기 2 | 권장 | `int dice[6]` 면 갱신, BFS 템플릿 |
| [23289](https://www.acmicpc.net/problem/23289) | 온풍기 안녕! | 권장 | 칸별 벽 `bool wall[20][20][4]`, BFS 템플릿 |
| [23290](https://www.acmicpc.net/problem/23290) | 마법사 상어와 복제 | 권장 | 보드 복사, 깊이 3 백트래킹 |
| [23291](https://www.acmicpc.net/problem/23291) | 어항 정리 | 권장 | `vector<vector<int>>`, `rotate90` |
| [2478](https://www.acmicpc.net/problem/2478) | 자물쇠 | 권장 | `rotate`, 구간 뒤집기 `reverse` |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 15683 | | | |
| 18808 | | | |
| 12100 | | | |
| 15686 | | | |
| 11559 | | | |
| 14891 | | | |
| 14499 | | | |
| 13335 | | | |
| 16985 | | | |
| 14503 | | | |
| 3190 | | | |
| 14500 | | | |
| 13460 | | | |
| 14502 | | | |
| 14888 | | | |
| 14889 | | | |
| 14890 | | | |
| 15684 | | | |
| 15685 | | | |
| 17281 | | | |
| 5373 | | | |
| 16234 | | | |
| 16235 | | | |
| 16236 | | | |
| 17140 | | | |
| 17141 | | | |
| 17142 | | | |
| 17143 | | | |
| 17144 | | | |
| 4991 | | | |
| 16986 | | | |
| 17779 | | | |
| 17837 | | | |
| 17822 | | | |
| 17825 | | | |
| 19235 | | | |
| 20061 | | | |
| 19236 | | | |
| 19237 | | | |
| 19238 | | | |
| 20055 | | | |
| 20056 | | | |
| 20057 | | | |
| 20058 | | | |
| 16637 | | | |
| 17070 | | | |
| 17135 | | | |
| 17136 | | | |
| 17406 | | | |
| 17471 | | | |
| 17472 | | | |
| 15898 | | | |
| 21608 | | | |
| 21609 | | | |
| 21610 | | | |
| 21611 | | | |
| 23288 | | | |
| 23289 | | | |
| 23290 | | | |
| 23291 | | | |
| 2478 | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 연습 문제 4개 (9-2) | 2027-01-03 | 학습자 |
| 추천 기본 15문제 (9-3), 권장 13문제 (9-4) | 2027-01-10 | 학습자 |
| 권장 29문제 (9-5), 2단계 기본 120문제 채점 통과 확인 | 2027-01-17 | 학습자 |
| 6~7주차 실제 소요 시간 기록 | 2027-01-17 | 학습자 |
| [3단계 알고리즘 II](../../stage-03-algorithm-techniques/README.md) 시작 | 2027-01-18 | 학습자 |
