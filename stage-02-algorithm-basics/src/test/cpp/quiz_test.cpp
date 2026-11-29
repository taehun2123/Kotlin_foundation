// 레슨 00~11 퀴즈 정답, 흔한 실수 표의 동작 검증
// - 정의되지 않은 동작(오버플로 결과, 빈 컨테이너 top 등)은 검증하지 않고 문서에만 기록
#include "template/array_linked_list.hpp"
#include "template/backtracking.hpp"
#include "template/brackets.hpp"
#include "template/grid_bfs.hpp"
#include "template/grid_dfs.hpp"
#include "template/int_stack.hpp"
#include "template/recursion.hpp"
#include "template/rotate.hpp"

#include <algorithm>
#include <cassert>
#include <cfloat>
#include <climits>
#include <cstdint>
#include <cstring>
#include <deque>
#include <functional>
#include <iomanip>
#include <limits>
#include <list>
#include <numeric>
#include <queue>
#include <set>
#include <sstream>
#include <stack>
#include <string>
#include <type_traits>
#include <vector>

static int globalArr[5];

static void addOneByValue(std::vector<int> v) {
    for (int& x : v) x++;
}

static void addOneByRef(std::vector<int>& v) {
    for (int& x : v) x++;
}

static void lesson00() {
    // 자료형 범위
    assert(sizeof(int) == 4 && sizeof(long long) == 8 && sizeof(double) == 8 && sizeof(char) == 1);
    assert(DBL_DIG == 15);
    assert(INT_MAX == 2'147'483'647);
    assert(LLONG_MAX == 9'223'372'036'854'775'807LL);
    // Q1: int 곱셈 결과는 long long 대입 전에 계산, 1LL을 먼저 곱하면 long long 곱셈
    int a = 50'000;
    assert(1LL * a * a == 2'500'000'000LL);
    // 부호 없는 정수는 2^32, 2^64 기준 순환 (정의된 동작)
    assert(0u - 1 == UINT_MAX);
    assert(std::vector<int>{}.size() - 1 == SIZE_MAX);
    assert(SIZE_MAX == 18'446'744'073'709'551'615ULL);
    // 실수 오차와 출력 형식
    assert(0.1 + 0.2 != 0.3);
    std::ostringstream o1, o2;
    o1 << 1234567.0;
    o2 << std::fixed << std::setprecision(2) << 3.14159;
    assert(o1.str() == "1.23457e+06");
    assert(o2.str() == "3.14");
    // Q2: 값 전달은 복사본 수정, 참조 전달은 원본 수정
    std::vector<int> v = {1, 2, 3};
    addOneByValue(v);
    assert((v == std::vector<int>{1, 2, 3}));
    addOneByRef(v);
    assert((v == std::vector<int>{2, 3, 4}));
    // 전역 배열은 0으로 초기화, vector::at은 범위 검사
    assert(globalArr[0] == 0 && globalArr[4] == 0);
    bool thrown = false;
    try { (void)v.at(3); } catch (const std::out_of_range&) { thrown = true; }
    assert(thrown);
    // pair 비교는 first, second 순서
    assert(std::make_pair(1, 9) < std::make_pair(2, 0));
    assert(std::make_pair(1, 2) < std::make_pair(1, 3));
    std::vector<std::pair<int, int>> ps = {{2, 1}, {1, 5}, {1, 3}};
    std::sort(ps.begin(), ps.end());
    assert((ps == std::vector<std::pair<int, int>>{{1, 3}, {1, 5}, {2, 1}}));
    std::sort(ps.begin(), ps.end(), std::greater<>());
    assert((ps == std::vector<std::pair<int, int>>{{2, 1}, {1, 5}, {1, 3}}));
    auto [px, py] = ps[0];
    assert(px == 2 && py == 1);
    // 예제 9-3: & 없는 구조 분해 반복 변수는 복사본
    std::vector<std::pair<int, std::string>> recs(2);
    for (auto [score, name] : recs) score = 7;
    assert(recs[0].first == 0);
    for (auto& [score, name] : recs) score = 7;
    assert(recs[0].first == 7 && recs[1].first == 7);
    // string 기본 함수
    std::string s = "kotlin";
    assert(s.substr(1, 3) == "otl");
    assert(s.find("lin") == 3);
    assert(s.find('z') == std::string::npos);
    assert(std::stoi("-42") == -42 && std::to_string(7) + "x" == "7x");
    // Q3: cin >> n 뒤 getline은 남은 줄바꿈까지 읽어 빈 문자열 반환
    std::istringstream in("3\nhello world\n");
    int n;
    std::string line;
    in >> n;
    std::getline(in, line);
    assert(n == 3 && line.empty());
    std::getline(in, line);
    assert(line == "hello world");
    // 흔한 실수 수정: getline 전에 ignore()로 줄바꿈 1개 제거
    std::istringstream in2("3\nhello world\n");
    in2 >> n;
    in2.ignore();
    std::getline(in2, line);
    assert(line == "hello world");
}

static void lesson01() {
    // Q1: 빈도 배열
    int cnt[26] = {};
    for (char ch : std::string("banana")) cnt[ch - 'a']++;
    assert(cnt[0] == 3 && cnt[1] == 1 && cnt[13] == 2);
    // Q2: vector 대입은 원소 복사
    std::vector<int> a = {1, 2, 3};
    std::vector<int> b = a;
    b[0] = 9;
    assert(a[0] == 1);
    assert(a != b && (a == std::vector<int>{1, 2, 3}));
    // Q3: memset은 바이트 단위, 1이면 0x01010101
    int m[3];
    std::memset(m, 1, sizeof m);
    assert(m[0] == 16'843'009);
    std::memset(m, -1, sizeof m);
    assert(m[0] == -1 && m[2] == -1);
    // 흔한 실수: 대문자에 - 'a'
    assert('A' - 'a' == -32);
    // 흔한 실수: 오프셋 범위
    int freq[2001] = {};
    freq[-1000 + 1000]++;
    assert(sizeof freq / sizeof freq[0] == 2001 && freq[0] == 1);
    // 흔한 실수: accumulate 초기값 0이면 int로 누적, 0LL이면 long long
    std::vector<int> big(3, 1'000'000'000);
    static_assert(std::is_same_v<decltype(std::accumulate(big.begin(), big.end(), 0)), int>);
    assert(std::accumulate(big.begin(), big.end(), 0LL) == 3'000'000'000LL);
    // fill은 모든 값 지정 가능
    int f[3];
    std::fill(f, f + 3, 1);
    assert(f[0] == 1 && f[2] == 1);
}

static void lesson02() {
    // Q1: 같은 노드 뒤 삽입은 나중 삽입이 앞
    ArrayLinkedList list(10);
    int a = list.insert(0, 1);
    list.insert(a, 2);
    list.insert(a, 3);
    assert((list.values() == std::vector<int>{1, 3, 2}));
    // Q2: 삭제는 unused를 바꾸지 않음
    ArrayLinkedList list2(10);
    std::vector<int> addrs;
    for (int i = 1; i <= 5; i++) addrs.push_back(list2.insert(0, i));
    for (int i = 0; i < 3; i++) list2.erase(addrs[i]);
    assert(list2.unused == 6);
    // Q3: insert는 반복자 앞에 삽입, 반복자는 기존 원소 유지
    std::list<int> L = {1, 2, 3};
    auto it = L.begin();
    it++;
    auto inserted = L.insert(it, 9);
    assert((L == std::list<int>{1, 9, 2, 3}));
    assert(*it == 2 && *inserted == 9);
    // 흔한 실수: erase 반환값으로 다음 반복자 갱신
    std::list<int> E = {1, 2, 3, 4};
    for (auto cur = E.begin(); cur != E.end();) {
        if (*cur % 2 == 0) cur = E.erase(cur);
        else cur++;
    }
    assert((E == std::list<int>{1, 3}));
    // 3-2: 커서 왼쪽 문자 삭제는 it-- 후 erase
    std::list<char> ed = {'a', 'b', 'c'};
    auto cursor = ed.end();
    if (cursor != ed.begin()) {
        cursor--;
        cursor = ed.erase(cursor);
    }
    assert((ed == std::list<char>{'a', 'b'}) && cursor == ed.end());
}

static void lesson03() {
    // Q1
    std::stack<int> s;
    s.push(1);
    s.push(2);
    s.push(3);
    s.pop();
    s.push(4);
    assert(s.top() == 4 && s.size() == 3);
    // Q2: pop()은 void, top()은 참조, 내부 컨테이너 기본값 deque
    static_assert(std::is_void_v<decltype(s.pop())>);
    static_assert(std::is_same_v<decltype(s.top()), int&>);
    static_assert(std::is_same_v<std::stack<int>::container_type, std::deque<int>>);
    // Q3: 템플릿 IntStack은 빈 스택 pop에서 예외
    IntStack st(1);
    bool thrown = false;
    try { st.pop(); } catch (const std::out_of_range&) { thrown = true; }
    assert(thrown);
    // 흔한 실수: clear() 대신 빈 스택 대입
    s = std::stack<int>();
    assert(s.empty());
}

static void lesson04() {
    // Q1
    std::queue<int> q;
    q.push(1);
    q.push(2);
    q.push(3);
    q.pop();
    q.push(4);
    assert(q.front() == 2 && q.back() == 4 && q.size() == 3);
    // Q2: 회전 2회 후 front
    std::queue<int> r;
    for (int i = 1; i <= 5; i++) r.push(i);
    for (int i = 0; i < 2; i++) {
        r.push(r.front());
        r.pop();
    }
    assert(r.front() == 3);
    // Q3: 반복 시작 시 크기 고정
    std::queue<int> lv;
    lv.push(1);
    lv.push(2);
    int sz = lv.size(), iterations = 0;
    for (int i = 0; i < sz; i++) {
        int x = lv.front();
        lv.pop();
        lv.push(x * 10);
        lv.push(x * 10 + 1);
        iterations++;
    }
    assert(iterations == 2);
    std::vector<int> rest;
    while (!lv.empty()) {
        rest.push_back(lv.front());
        lv.pop();
    }
    assert((rest == std::vector<int>{10, 11, 20, 21}));
    // 흔한 실수: 조건에 q.size()를 직접 쓰면 반복마다 크기 1 증가, 100회 상한에 도달
    std::queue<int> grow;
    grow.push(1);
    grow.push(2);
    int loops = 0;
    for (int i = 0; i < (int)grow.size() && loops < 100; i++, loops++) {
        int x = grow.front();
        grow.pop();
        grow.push(x);
        grow.push(x);
    }
    assert(loops == 100);
}

static void lesson05() {
    // Q1
    std::deque<int> dq;
    dq.push_front(1);
    dq.push_back(2);
    dq.push_front(3);
    dq.pop_back();
    assert((dq == std::deque<int>{3, 1}));
    // Q2: 왼쪽 회전 2회
    std::deque<int> rot = {1, 2, 3, 4, 5};
    for (int i = 0; i < 2; i++) {
        rot.push_back(rot.front());
        rot.pop_front();
    }
    assert((rot == std::deque<int>{3, 4, 5, 1, 2}));
    // 오른쪽 회전 2회로 복원
    for (int i = 0; i < 2; i++) {
        rot.push_front(rot.back());
        rot.pop_back();
    }
    assert((rot == std::deque<int>{1, 2, 3, 4, 5}));
    // Q3: deque 인덱스 조회
    std::deque<int> idx = {1, 2, 3, 4};
    assert(idx[2] == 3);
    // 흔한 실수: 원소 위치는 find 결과와 begin()의 차
    assert(std::find(idx.begin(), idx.end(), 4) - idx.begin() == 3);
}

static int fallthrough(char ch) {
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

static void lesson06() {
    // Q1, Q2
    assert(!isBalanced("([)]"));
    assert(!isBalanced("(("));
    // Q2: 마지막 empty() 검사가 없으면 남은 괄호 2개를 무시
    std::stack<char> st;
    for (char ch : std::string("((")) st.push(ch);
    assert(st.size() == 2);
    // Q3: break가 없으면 다음 case 실행
    assert(fallthrough('(') == 11);
    assert(fallthrough('[') == 10);
    assert(fallthrough('x') == 100);
    // 흔한 실수: cin >> s는 공백 전까지만 읽음
    std::istringstream in("Call f(a[0], g(b)) now.\n");
    std::string word, line;
    in >> word;
    assert(word == "Call");
    std::getline(in, line);
    assert(line[0] == ' ' && isBalanced(word + line));
}

static void lesson07() {
    // Q1: 3 × 3 빈 격자
    auto dist = gridBfs({"...", "...", "..."}, {{0, 0}});
    int two = 0;
    for (auto& row : dist)
        for (int x : row) two += x == 2;
    assert(dist[2][2] == 4 && two == 3);
    // Q2: 추출할 때 방문 표시하면 큐 삽입 13회
    const int dr[4] = {1, 0, -1, 0}, dc[4] = {0, 1, 0, -1};
    bool vis[3][3] = {};
    std::queue<std::pair<int, int>> q;
    q.push({0, 0});
    int pushes = 1;
    while (!q.empty()) {
        auto [r, c] = q.front();
        q.pop();
        if (vis[r][c]) continue;
        vis[r][c] = true;
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d], nc = c + dc[d];
            if (nr < 0 || nr >= 3 || nc < 0 || nc >= 3 || vis[nr][nc]) continue;
            q.push({nr, nc});
            pushes++;
        }
    }
    assert(pushes == 13);
    // Q3: 다중 시작점
    auto multi = gridBfs({"....."}, {{0, 0}, {0, 4}});
    assert((multi[0] == std::vector<int>{0, 1, 2, 1, 0}));
    // 흔한 실수: memset -1은 int 배열 전체를 -1로 설정
    int d2[3][3];
    std::memset(d2, -1, sizeof d2);
    assert(d2[0][0] == -1 && d2[2][2] == -1);
}

static void lesson08() {
    // Q1: 두 번째 방문 칸
    std::vector<std::string> board = {"...", ".#.", "..."};
    assert((dfsStackOrder(board, 0, 0)[1] == std::pair<int, int>{0, 1}));
    assert((dfsRecursiveOrder(board, 0, 0)[1] == std::pair<int, int>{1, 0}));
    // Q2: 방문 칸 집합은 같음
    auto s1 = dfsStackOrder(board, 0, 0), s2 = dfsRecursiveOrder(board, 0, 0);
    using CellSet = std::set<std::pair<int, int>>;
    assert(CellSet(s1.begin(), s1.end()) == CellSet(s2.begin(), s2.end()) && s1.size() == 8);
    // 흔한 실수: 2 × 2 격자 스택 DFS에서 거리 1인 (1, 0)을 4번째로 방문
    auto order = dfsStackOrder({"..", ".."}, 0, 0);
    assert((order[3] == std::pair<int, int>{1, 0}));
}

static int calls = 0;

static long long powTwice(long long a, long long b, long long m) {
    calls++;
    if (b == 0) return 1 % m;
    long long r = powTwice(a, b / 2, m) * powTwice(a, b / 2, m) % m;
    return b % 2 == 0 ? r : r * a % m;
}

static long long powOnce(long long a, long long b, long long m) {
    calls++;
    if (b == 0) return 1 % m;
    long long half = powOnce(a, b / 2, m);
    long long r = half * half % m;
    return b % 2 == 0 ? r : r * a % m;
}

static void lesson09() {
    // Q1, Q2
    assert(powMod(2, 10, 1000) == 24);
    assert(hanoi(3).size() == 7 && hanoi(20).size() == 1'048'575);
    // Q3: 46341 × 46341은 int 최댓값 초과, long long 곱셈으로 계산
    int x = 46'341;
    assert(1LL * x * x == 2'147'488'281LL && 1LL * x * x > INT_MAX);
    // 흔한 실수: 같은 재귀를 2회 호출하면 b = 1024에서 4,095회
    calls = 0;
    assert(powTwice(2, 1024, 1000) == powMod(2, 1024, 1000));
    assert(calls == 4095);
    calls = 0;
    powOnce(2, 1024, 1000);
    assert(calls == 12);
    // 흔한 실수: m = 1이면 정답 0
    assert(powMod(5, 0, 1) == 0);
}

static void permNoUndo(int k, int n, int m, std::vector<int>& arr, std::vector<bool>& used, int& count) {
    if (k == m) {
        count++;
        return;
    }
    for (int i = 1; i <= n; i++) {
        if (used[i]) continue;
        arr[k] = i;
        used[i] = true;
        permNoUndo(k + 1, n, m, arr, used, count);
    }
}

static void lesson10() {
    // Q1, Q2
    auto p = permutations(3, 2);
    assert(p.size() == 6 && (p.back() == std::vector<int>{3, 2}));
    auto c = combinations(5, 3);
    assert(c.size() == 10 && (c.front() == std::vector<int>{1, 2, 3}) && (c.back() == std::vector<int>{3, 4, 5}));
    // Q3: 선택 취소 누락 시 n = m = 3에서 결과 1개
    std::vector<int> arr(3);
    std::vector<bool> used(4);
    int count = 0;
    permNoUndo(0, 3, 3, arr, used, count);
    assert(count == 1);
    // 1-2: n = 3, m = 2에서 선택 취소 누락 시 결과 2개
    std::vector<bool> used2(4);
    count = 0;
    permNoUndo(0, 3, 2, arr, used2, count);
    assert(count == 2);
    // 2-3: 0, 1 선택 배열에 next_permutation을 적용한 조합, C(5, 3) = 10
    std::vector<int> pickMask = {0, 0, 1, 1, 1};
    int combos = 0;
    do combos++;
    while (std::next_permutation(pickMask.begin(), pickMask.end()));
    assert(combos == 10);
    // 흔한 실수: 정렬하지 않은 상태에서 next_permutation 시작
    std::vector<int> v = {2, 1, 3};
    int generated = 0;
    do generated++;
    while (std::next_permutation(v.begin(), v.end()));
    assert(generated == 4);
    // 흔한 실수: 조합에서 시작값 전달 누락 시 중복 순열 9개
    int dup = 0;
    for (int i = 1; i <= 3; i++)
        for (int j = 1; j <= 3; j++) dup++;
    assert(dup == 9 && combinations(3, 2).size() == 3);
}

static void lesson11() {
    // Q1
    assert((rotate90({{1, 2, 3}, {4, 5, 6}}) == std::vector<std::vector<int>>{{4, 1}, {5, 2}, {6, 3}}));
    // Q2: C++ %는 피제수 부호를 따름
    int d = 0;
    assert((d - 1) % 4 == -1);
    assert((d + 3) % 4 == 3);
    assert(((d - 1) % 4 + 4) % 4 == 3);
    // Q3: vector 2차원 대입은 행까지 복사
    std::vector<std::vector<int>> board = {{1, 2}, {3, 4}};
    auto copy = board;
    copy[0][0] = 9;
    assert(board[0][0] == 1);
    // 4진법 경우 생성: k = 2이면 16가지가 모두 다름
    std::set<std::vector<int>> cases;
    for (int mask = 0; mask < (1 << (2 * 2)); mask++) {
        int t = mask;
        std::vector<int> dirs;
        for (int i = 0; i < 2; i++) {
            dirs.push_back(t % 4);
            t /= 4;
        }
        cases.insert(dirs);
    }
    assert(cases.size() == 16);
    // K회 회전은 K % 4회
    assert(1'000'000'007 % 4 == 3);
    // 전역, 고정 크기 2차원 배열 복사는 memcpy
    int a2[2][2] = {{1, 2}, {3, 4}}, b2[2][2];
    std::memcpy(b2, a2, sizeof a2);
    b2[0][0] = 9;
    assert(a2[0][0] == 1 && b2[1][1] == 4);
    // 5-3: 방향 문자 변환
    const std::string dirs = "NESW";
    assert(dirs.find('S') == 2 && dirs.find('.') == std::string::npos);
}

int main() {
    lesson00();
    lesson01();
    lesson02();
    lesson03();
    lesson04();
    lesson05();
    lesson06();
    lesson07();
    lesson08();
    lesson09();
    lesson10();
    lesson11();
}
