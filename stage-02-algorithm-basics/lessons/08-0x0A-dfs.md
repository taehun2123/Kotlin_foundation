# 레슨 08. 0x0A DFS

> **요약** (기준일 2026-11-29)
>
> - DFS는 BFS의 큐를 스택으로 바꾸거나 재귀 호출로 구현
> - 방문하는 칸 집합은 BFS와 같고 방문 순서만 다름, 최단 거리는 BFS로 계산
> - 재귀 DFS는 깊이만큼 스택 메모리를 사용하므로 깊이가 수만 이상이면 `stack` DFS로 작성
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 시간 복잡도 | O(N × M) | BFS와 같음 |
> | 재귀 깊이 | 최대 N × M | 로컬 macOS 기본 스택 8MB에서 깊이 62,500 템플릿 재귀 비정상 종료 |
> | BOJ 문제 | 문제집 없음 | 0x09 문제 3개 DFS 재풀이 (선택) |
> | 검증 | 단위 테스트 검사 함수 5개, 예제 채점 케이스 4개 | 퀴즈 검증 `lesson08()` |
>
> **다음 작업**: 그림의 세 격자를 `gridBfs`, `dfsStackOrder`, `dfsRecursiveOrder` 결과와 비교한 뒤 BOJ 1926을 `stack` DFS로 다시 작성하십시오.

![BFS 거리, 스택 DFS, 재귀 DFS 방문 순서 비교](../images/08-dfs.svg)

## 1. DFS 동작: 스택 또는 재귀

**1-1. 스택 DFS는 레슨 07 BFS 코드에서 `queue`를 `stack`으로, `front()`를 `top()`으로 바꾼 형태입니다.** 원문은 [0x0A DFS](https://blog.encrypted.gg/942)입니다. 나머지 코드(방향 배열, 범위 검사, 방문 표시)는 BFS와 같습니다.

**1-2. 그림의 3 × 3 격자에서 세 방식은 같은 8칸을 방문하고 방문 순서가 다릅니다.** 방향 순서는 아래, 오른쪽, 위, 왼쪽입니다.

| 방식 | 두 번째 방문 칸 | 이유 |
| --- | --- | --- |
| 스택 DFS | (0, 1) | 나중에 넣은 오른쪽 칸을 먼저 추출 |
| 재귀 DFS | (1, 0) | 첫 번째 방향인 아래 칸으로 즉시 진입 |

**1-3. 스택에 넣을 때 방문 표시하는 스택 DFS는 재귀 DFS와 방문 순서가 다를 수 있습니다.** 연결 요소 탐색처럼 방문 칸 집합만 필요한 문제에서는 두 방식의 결과가 같습니다. 방문 순서 자체가 필요한 문제는 재귀 DFS를 사용하십시오.

## 2. 재귀 DFS와 스택 크기: 깊이 수만 이상이면 stack DFS

**2-1. 재귀 DFS는 진입한 칸마다 함수 호출 1회를 스택 프레임으로 유지합니다.** 재귀 깊이는 최대 칸 수 N × M입니다. 로컬 macOS의 기본 스택은 8,176KB(`ulimit -s`)이고 아래 빈 격자 측정에서 깊이 수만 단계에서 비정상 종료(종료 코드 139, segmentation fault)했습니다.

| 측정 (Apple clang 21, `-O2`, 기본 스택) | 200 × 200 (깊이 40,000) | 250 × 250 (62,500) | 280 × 280 (78,400) | 300 × 300 (90,000) |
| --- | --- | --- | --- | --- |
| 템플릿 `dfsRecursiveOrder` (인자 5개) | 정상 | 비정상 종료 | 비정상 종료 | 비정상 종료 |
| 전역 배열 + `void dfs(int r, int c)` | 정상 | 정상 | 정상 | 비정상 종료 |

**2-2. 스택 프레임 크기는 인자 수, 지역 변수, 컴파일러에 따라 달라지므로 허용 깊이를 미리 계산할 수 없습니다.** BOJ 언어 도움말에는 C++ 스택 크기 항목이 없습니다(2026-11-29 확인). 깊이가 수만 이상이 될 수 있는 격자는 `stack` DFS 또는 BFS로 작성하십시오. 5절 예제는 300 × 300 격자에서 재귀 DFS가 비정상 종료하고 `stack` DFS가 통과하는 것을 확인합니다.

**2-3. 재귀 DFS는 전역 배열과 인자 2개(`r`, `c`)로 작성합니다.** 인자와 지역 변수가 적을수록 프레임이 작습니다. `vector`를 값으로 전달하면 호출마다 복사가 발생하므로 전역 배열 또는 참조로 전달하십시오.

```cpp
int n, m;
string board[300];
bool visited[300][300];

void dfs(int r, int c) {
    visited[r][c] = true;
    for (int d = 0; d < 4; d++) {
        int nr = r + dr[d], nc = c + dc[d];
        if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
        if (board[nr][nc] != '.' || visited[nr][nc]) continue;
        dfs(nr, nc);
    }
}
```

## 3. C++ STL 사용 기준: stack, 재귀 함수, 전역 배열

**3-1. 이 강의에서 사용하는 C++ 도구와 주의 사항은 아래와 같습니다.**

| 도구 | 사용 예 | 주의 |
| --- | --- | --- |
| `stack<pair<int, int>>` | `st.push({r, c});`, `auto [r, c] = st.top(); st.pop();` | 넣을 때 방문 표시 |
| 재귀 함수 | `void dfs(int r, int c)` | 깊이만큼 스택 메모리 사용 |
| 전역 배열 | `bool visited[300][300];` | 0(false)으로 자동 초기화, 테스트 케이스마다 재초기화 |
| `vector<vector<bool>>` | 크기를 입력으로 정할 때 | `vector<bool>`은 비트 단위 특수화, 원소 참조 `bool&` 불가 |
| 전역 카운터 | `int cnt = 0;` | 영역마다 0으로 재설정 |

## 4. 템플릿: grid_dfs.hpp

**4-1. 템플릿은 [`template/grid_dfs.hpp`](../src/main/cpp/template/grid_dfs.hpp)에 있습니다.** 단위 테스트 [`grid_dfs_test.cpp`](../src/test/cpp/template/grid_dfs_test.cpp)는 BFS와 같은 칸 집합, 방식별 방문 순서 2개, 2 × 2 격자 순서 차이, 200 × 200 격자 재귀를 검사합니다.

```cpp
while (!st.empty()) {
    auto [r, c] = st.top();
    st.pop();
    order.push_back({r, c});
    for (int d = 0; d < 4; d++) {
        int nr = r + dr[d];
        int nc = c + dc[d];
        if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
        if (board[nr][nc] == '#' || visited[nr][nc]) continue;
        visited[nr][nc] = true;
        st.push({nr, nc});
    }
}
```

| 함수 | 동작 | 시간 복잡도 |
| --- | --- | --- |
| `dfsStackOrder(board, sr, sc)` | 스택 DFS 방문 순서 | O(N × M) |
| `dfsRecursiveOrder(board, sr, sc)` | 재귀 DFS 방문 순서, 깊이 최대 N × M | O(N × M) |

## 5. 예제 문제: 호수 개수

**5-1. 물 영역마다 DFS를 1회 실행하고 테두리 칸 포함 여부를 반환합니다.** 직접 작성한 문제입니다. 격자에 땅 `#`과 물 `.`이 있습니다. 상하좌우로 연결된 물 영역 중 격자 테두리 칸을 포함하지 않는 영역을 호수라고 합니다. 호수 개수를 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 | 첫 줄 N M (1 ≤ N, M ≤ 300), 다음 N줄에 길이 M 격자 문자열 |
| 출력 | 호수 개수 |
| 풀이 | [`example/dfs/lakes.cpp`](../src/main/cpp/example/dfs/lakes.cpp) |
| 케이스 | `src/test/resources/judge/example.dfs.lakes/` |

| 케이스 | 입력 특징 | 기대 출력 | 확인 내용 |
| --- | --- | --- | --- |
| 1 | 1 × 1 물 | `0` | 최소 크기, 테두리 칸 |
| 2 | 5 × 7, 물 영역 3개 | `1` | 테두리 연결 영역 제외 |
| 3 | 300 × 300, 테두리 땅, 내부 전체 물 | `1` | 큰 입력, 깊은 탐색 |
| 4 | 100 × 100 무작위 | `763` | 영역 다수 |

**5-2. 풀이는 `stack` DFS입니다.** 같은 로직을 2-3절의 재귀 DFS로 작성하면 케이스 1, 2, 4는 통과하고 케이스 3(물 영역 298 × 298 = 88,804칸)은 로컬 macOS에서 종료 코드 139로 비정상 종료했습니다.

```cpp
bool touchesBorder(int sr, int sc) {
    bool border = false;
    stack<pair<int, int>> st;
    visited[sr][sc] = true;
    st.push({sr, sc});
    while (!st.empty()) {
        auto [r, c] = st.top();
        st.pop();
        if (r == 0 || c == 0 || r == n - 1 || c == m - 1) border = true;
        // 이웃 칸 방문 표시 후 push
    }
    return border;
}
```

## 6. Kotlin 비교: 재귀 깊이 대응

| 항목 | Kotlin (1단계) | C++ |
| --- | --- | --- |
| 스택 DFS | `ArrayDeque<Int>()`, `removeLast()` | `stack<pair<int, int>>`, `top()`, `pop()` |
| 재귀 함수 | `solve()` 안의 지역 함수 `fun dfs(r: Int, c: Int)` | 전역 함수 `void dfs(int r, int c)`, 전역 배열 |
| 깊은 재귀 | 스택 크기 지정 `Thread(null, ::solve, "solve", 1L shl 26)` | `stack` DFS로 변경 |
| 깊이 초과 결과 | StackOverflowError 예외 | segmentation fault, 종료 코드 139 |

## 7. 퀴즈

**Q1.** 그림의 격자에서 스택 DFS와 재귀 DFS의 두 번째 방문 칸은 각각 무엇입니까?

<details><summary>정답</summary>

스택 DFS는 (0, 1), 재귀 DFS는 (1, 0)입니다. 스택 DFS는 아래 칸, 오른쪽 칸 순서로 넣고 나중에 넣은 오른쪽 칸을 먼저 추출합니다.

</details>

**Q2.** BFS 코드의 `queue`를 `stack`으로 바꾸면 방문하는 칸 집합은 달라집니까?

<details><summary>정답</summary>

달라지지 않습니다. 그림의 격자에서 BFS, 스택 DFS, 재귀 DFS 모두 같은 8칸을 방문합니다. 방문 순서만 다릅니다.

</details>

**Q3.** 300 × 300 빈 격자에서 전역 배열 재귀 DFS를 로컬 macOS 기본 스택으로 실행하면 어떻게 됩니까?

<details><summary>정답</summary>

재귀 깊이 90,000에서 스택 메모리를 초과하여 종료 코드 139(segmentation fault)로 비정상 종료했습니다. C++는 Kotlin의 StackOverflowError 같은 예외를 발생시키지 않습니다. `stack` DFS로 작성하십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 300 × 300 격자를 재귀 DFS로 탐색 | 스택 초과, 종료 코드 139 | `stack` DFS 또는 BFS |
| 방문 표시 누락 | 두 칸 사이 무한 재귀, 스택 초과 | 진입 즉시 `visited[r][c] = true;` |
| 최단 거리 계산에 DFS 사용 | 2 × 2 격자 스택 DFS에서 거리 1인 (1, 0)을 4번째로 방문 | BFS |
| 재귀 함수에 `vector`를 값으로 전달 | 호출마다 O(N) 복사 | 전역 배열 또는 참조 |
| 영역별 상태 변수 초기화 누락 | 이전 영역의 결과가 다음 영역에 영향 | DFS 시작 전에 초기화 |

## 9. BOJ 문제: 문제집 없음, 0x09 재풀이

**9-1. 0x0A는 문제집이 없습니다.** 아래 0x09 필수 문제를 DFS로 다시 작성하고 BFS 풀이와 결과를 비교하십시오. 이미 0x09에서 집계한 문제이므로 기본 120문제에 다시 포함하지 않습니다.

| 문제 | 제목 | 분류 | C++ 도구 |
| --- | --- | --- | --- |
| [1926](https://www.acmicpc.net/problem/1926) | 그림 | 재풀이 | `stack<pair<int, int>>` DFS, 500 × 500 격자 |
| [1012](https://www.acmicpc.net/problem/1012) | 유기농 배추 | 재풀이 | 재귀 DFS, 케이스마다 전역 배열 초기화 |
| [10026](https://www.acmicpc.net/problem/10026) | 적록색약 | 재풀이 | 재귀 DFS 2회, 깊이 최대 N × M 확인 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
| 1926 (DFS) | | | |
| 1012 (DFS) | | | |
| 10026 (DFS) | | | |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 0x09 문제 3개 DFS 재풀이 | 2026-12-27 | 학습자 |
| [레슨 09. 0x0B 재귀](09-0x0B-recursion.md) | 2026-12-27 | 학습자 |
