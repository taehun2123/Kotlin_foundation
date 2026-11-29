# 레슨 06. 부록 D Union-Find

> **요약** (기준일 2026-11-29)
>
> - Union-Find는 `parent` 벡터로 서로소 집합을 저장하고 `find`로 대표, `unite`로 병합
> - `find`는 반복문 경로 압축, `unite`는 크기 기준 병합으로 작성하여 재귀 깊이 문제 제거
> - `unite`의 false 반환은 두 정점이 이미 연결된 상태이므로 사이클 판정과 Kruskal에 사용
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 연산 1회 분할 상환 시간 | O(α(N)), 실용 범위에서 상수 | 최적화 없는 `find` 최악 O(N) |
> | 템플릿 단위 테스트 | `union_find_test.cpp` 통과, 검사 함수 3개 | 원소 1,000,000 일자 병합 포함 |
> | 예제 채점 케이스 | 3개 (`example.unionfind.network`) | 최소 1, 경계 1, 원소 3만 1 |
> | BOJ 문제 | 필수 4, 권장 0 | 응용 5문제는 선택 |
>
> **다음 작업**: 그림 06의 4단계 뒤에 `unite(5, 4)`를 실행했을 때 `parent[1..6]`을 계산하십시오.

![Union-Find 병합과 경로 압축](../images/06-union-find.svg)

## 1. 서로소 집합: 대표 원소와 parent 벡터

**1-1. Union-Find는 원소를 겹치지 않는 집합으로 나누고 두 원소가 같은 집합인지 판정하는 자료구조입니다.** 원문은 [부록 D Union-Find](https://blog.encrypted.gg/1097)입니다. 각 집합은 트리 1개이고 루트가 대표 원소입니다.

| 연산 | 동작 |
| --- | --- |
| `find(x)` | x에서 `parent`를 따라 루트까지 이동하여 대표 반환 |
| `unite(a, b)` | 두 대표가 다르면 한 루트를 다른 루트의 자식으로 연결 |
| 같은 집합 판정 | `find(a) == find(b)` |

**1-2. 최적화 없이 병합하면 트리가 일자 형태가 되어 `find`가 O(N)입니다.** 원소 1을 2에, 2를 3에, ... 순서로 연결하면 깊이 N - 1 트리가 생성됩니다. 재귀 `find`의 재귀 깊이도 N - 1입니다.

## 2. 최적화 2종: 경로 압축과 크기 기준 병합

**2-1. 경로 압축은 `find`가 지나간 원소의 부모를 루트로 변경합니다.** 그림 06의 `find(4)`는 경로 4, 3, 1을 지나고 `parent[4]`를 3에서 1로 변경합니다. 다음 `find(4)`는 1단계로 끝납니다.

**2-2. 크기 기준 병합은 작은 집합의 루트를 큰 집합의 루트 아래로 연결합니다.** 원소가 속한 트리의 크기는 깊이가 1 증가할 때마다 2배 이상이 되므로 깊이는 log N 이하입니다. 강의 코드는 크기 대신 랭크(높이 상한)를 기준으로 사용하고 두 방식의 시간 복잡도는 같습니다.

**2-3. 두 최적화를 함께 사용하면 연산 1회의 분할 상환 시간은 O(α(N))입니다.** α는 아커만 함수의 역함수이고 실용 범위의 N에서 4 이하입니다. 템플릿 테스트는 원소 1,000,000개를 999,999회 병합한 뒤 크기와 대표를 검사합니다.

**2-4. 템플릿의 `find`는 반복문 2개로 작성합니다.** 첫 반복문으로 루트를 찾고 둘째 반복문으로 경로의 부모를 루트로 변경합니다. 재귀를 사용하지 않으므로 병합 순서와 무관하게 스택 사용량이 일정합니다.

## 3. C++ STL 사용 기준: vector, iota, swap

**3-1. 이 강의에서 사용하는 STL과 문법은 아래와 같습니다.**

| 코드 | 동작 |
| --- | --- |
| `vector<int> parent(n); iota(parent.begin(), parent.end(), 0);` | `parent[i] = i` 초기화, `<numeric>` 헤더 |
| `vector<int> size(n, 1);` | 집합 크기 초기화 |
| `swap(a, b);` | 두 변수 교환, 큰 집합의 루트를 a에 배치 |
| `struct UnionFind { ... };` | 상태와 함수를 묶은 구조체, 멤버 기본 공개 |
| `explicit UnionFind(int n)` | `UnionFind uf = 5;` 같은 암묵 변환 금지 |

| 상황 | 동작 | 대응 |
| --- | --- | --- |
| 함수 이름 `union` | 컴파일 오류, `union`은 C++ 예약어 | `unite`, `merge` |
| 정점 1..n에 `UnionFind(n)` 생성 | `parent[n]` 범위 밖 접근, 정의되지 않은 동작 | `UnionFind(n + 1)` |
| 테스트 케이스마다 전역 배열 재사용 | 이전 케이스 병합 결과 잔존 | 케이스마다 새 객체 생성 |

## 4. 템플릿: 반복문 경로 압축, 크기 기준 병합

**4-1. 템플릿은 [`template/union_find.hpp`](../src/main/cpp/template/union_find.hpp)에 있습니다.** 테스트 [`union_find_test.cpp`](../src/test/cpp/template/union_find_test.cpp)는 그림 06의 `parent` 벡터 4단계, 같은 집합 병합의 false, 원소 1,000,000 일자 병합을 검사합니다.

```cpp
int find(int x) {
    int root = x;
    while (parent[root] != root) root = parent[root];
    while (parent[x] != root) {
        int next = parent[x];
        parent[x] = root;
        x = next;
    }
    return root;
}

bool unite(int a, int b) {
    a = find(a);
    b = find(b);
    if (a == b) return false;
    if (size[a] < size[b]) std::swap(a, b);
    parent[b] = a;
    size[a] += size[b];
    return true;
}
```

| 함수 | 반환 | 시간 복잡도 |
| --- | --- | --- |
| `find(x)` | 대표 원소 | 분할 상환 O(α(N)) |
| `unite(a, b)` | 병합 여부, 이미 같은 집합이면 false | 분할 상환 O(α(N)) |
| `sizeOf(x)` | x가 속한 집합의 원소 수 | 분할 상환 O(α(N)) |

**4-2. 원소 범위는 0..n-1입니다.** 정점 번호가 1..n이면 `UnionFind(n + 1)`로 생성하십시오. 멤버 `parent`는 공개 멤버이므로 테스트에서 그림 06의 배열 상태를 직접 비교합니다.

## 5. 예제 문제: 서버 네트워크

**5-1. 문제는 직접 작성한 예제입니다.** 서버 N대 사이에 연결 명령이 주어집니다. 질의마다 두 서버가 같은 네트워크인지, 서버가 속한 네트워크의 서버 수가 몇 대인지 출력합니다.

| 항목 | 내용 |
| --- | --- |
| 입력 1줄 | 서버 수 N, 명령 수 Q (1 ≤ N ≤ 100,000, 1 ≤ Q ≤ 200,000) |
| 입력 Q줄 | `0 a b`: 연결, `1 a b`: 같은 네트워크 여부, `2 a`: a가 속한 네트워크의 서버 수 |
| 출력 | `1 a b`마다 `YES` 또는 `NO`, `2 a`마다 서버 수 |

**5-2. 풀이는 [`example/unionfind/network.cpp`](../src/main/cpp/example/unionfind/network.cpp)에 있습니다.** 전역 `vector` 2개와 함수 `find`, `unite`로 작성한 단일 파일입니다.

| 케이스 | 종류 | 확인 내용 |
| --- | --- | --- |
| [`1.in`](../src/test/resources/judge/example.unionfind.network/1.in) | 최소 크기 | N = 1, 자기 자신 질의 |
| [`2.in`](../src/test/resources/judge/example.unionfind.network/2.in) | 경계값 | 자기 연결 `0 1 1`, 같은 연결 반복, 연결 없는 서버 크기 1 |
| [`3.in`](../src/test/resources/judge/example.unionfind.network/3.in) | 큰 입력 | N = 30,000, 연결 29,999회를 역순과 교차 순서로 실행, 질의 102회 |

## 6. Kotlin 비교: 클래스와 값 교환

| 동작 | Kotlin | C++ |
| --- | --- | --- |
| 부모 초기화 | `IntArray(n) { it }` | `vector<int> parent(n); iota(...);` |
| 병합 함수 이름 | `union` 사용 가능 | `union` 예약어, `unite` 사용 |
| 두 변수 교환 | `ra = rb.also { rb = ra }` | `swap(a, b);` |
| 테스트용 내부 상태 접근 | `internal` 프로퍼티 | `struct`의 공개 멤버 |
| 같은 집합 판정 | `uf.find(a) == uf.find(b)` | `uf.find(a) == uf.find(b)` |

## 7. 퀴즈

**Q1.** 그림 06의 연산 4개를 실행한 뒤 `parent[1..6]`은 무엇입니까?

<details><summary>정답</summary>

1, 1, 1, 1, 5, 6입니다. `unite(1, 3)` 직후 `parent[4]`는 3이고, `find(4)`의 경로 압축으로 1이 됩니다.

</details>

**Q2.** `unite(1, 2)`, `unite(2, 3)` 다음에 `unite(1, 3)`의 반환값은 무엇입니까?

<details><summary>정답</summary>

false입니다. 1과 3은 이미 같은 집합입니다. 무방향 그래프에서 간선 (1, 3)을 추가하면 사이클 1-2-3-1이 생성된다는 의미이므로 사이클 판정에 사용합니다.

</details>

**Q3.** 병합 함수를 `bool union(int a, int b)`로 선언하면 어떤 결과가 발생합니까?

<details><summary>정답</summary>

컴파일 오류입니다. `union`은 공용체 선언 예약어이고 Apple clang 21.0.0은 "declaration of anonymous union must be a definition" 오류를 출력합니다. 함수 이름은 `unite` 또는 `merge`를 사용하십시오.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| `parent[a] == parent[b]`로 같은 집합 판정 | 경로 압축 전 깊이 2 이상 원소에서 오답 (그림 06 3단계의 2와 4) | `find(a) == find(b)` |
| 대표가 아닌 원소끼리 연결 (`parent[a] = b`) | 기존 집합 분리 | `unite(a, b)` |
| 함수 이름 `union` | 컴파일 오류 | `unite` |
| 정점 1..n에 `UnionFind(n)` 생성 | 범위 밖 접근, 정의되지 않은 동작 | `UnionFind(n + 1)` |

## 9. BOJ 연습 문제: 필수 4, 권장 0

**9-1. 문제 분류는 [basic-algo-lecture 문제집](https://github.com/encrypted-def/basic-algo-lecture/blob/master/workbook/Appendix%20D.md)의 표시를 따릅니다.** 풀이는 `src/main/cpp/boj/p<번호>.cpp`에 작성하고 [2단계 README 3절](../../stage-02-algorithm-basics/README.md#3-풀이-작성-절차-저장소-채점-후-boj-제출) 절차로 채점하십시오.

| 문제 | 제목 | 분류 | C++ 도구 힌트 |
| --- | --- | --- | --- |
| [1717](https://www.acmicpc.net/problem/1717) | 집합의 표현 | 필수 | `UnionFind` 템플릿, `'\n'` 출력 |
| [7511](https://www.acmicpc.net/problem/7511) | 소셜 네트워킹 어플리케이션 | 필수 | 테스트 케이스마다 `UnionFind` 새로 생성 |
| [1976](https://www.acmicpc.net/problem/1976) | 여행 가자 | 필수 | `UnionFind`, 인접 행렬 입력 |
| [20040](https://www.acmicpc.net/problem/20040) | 사이클 게임 | 필수 | `unite` 반환값 |

| 응용 문제 | 제목 |
| --- | --- |
| [18116](https://www.acmicpc.net/problem/18116) | 로봇 조립 |
| [17619](https://www.acmicpc.net/problem/17619) | 개구리 점프 |
| [14595](https://www.acmicpc.net/problem/14595) | 동방 프로젝트 (Large) |
| [10775](https://www.acmicpc.net/problem/10775) | 공항 |
| [2162](https://www.acmicpc.net/problem/2162) | 선분 그룹 |

## 10. 풀이 기록

| 문제 | 결과 | 소요 시간 | 오답 원인 |
| --- | --- | --- | --- |
|  |  |  |  |

## 11. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| 필수 4문제 저장소 채점, BOJ 제출 | 2027-03-07 | 학습자 |
| [레슨 07. 0x1B 최소 신장 트리](07-0x1B-mst.md) | 2027-03-07 | 학습자 |
