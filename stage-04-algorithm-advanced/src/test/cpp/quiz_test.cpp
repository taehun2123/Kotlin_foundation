// 레슨 01~12 퀴즈 정답과 흔한 실수 표 동작 검증
// - 컴파일 오류 퀴즈: 임시 파일로 확인, 이 파일에 미포함
// - 정의되지 않은 동작: assert 대상 아님, 레슨 문서에만 설명
#include <array>
#include <cassert>
#include <climits>
#include <cstring>
#include <map>
#include <optional>
#include <sstream>
#include <stdexcept>
#include <string>
#include <type_traits>
#include <vector>

// Q1, Q3 연산자 우선순위 퀴즈의 괄호 경고 제외
#pragma GCC diagnostic ignored "-Wparentheses"
#ifdef __clang__
#pragma clang diagnostic ignored "-Wshift-op-parentheses"
#endif

#include "template/bit_dp.hpp"
#include "template/dijkstra.hpp"
#include "template/floyd.hpp"
#include "template/graph.hpp"
#include "template/kmp.hpp"
#include "template/mst.hpp"
#include "template/priority_queues.hpp"
#include "template/set_neighbors.hpp"
#include "template/topological_sort.hpp"
#include "template/tree.hpp"
#include "template/trie.hpp"
#include "template/union_find.hpp"

template <class T>
std::vector<T> tail(const std::vector<T>& v) {
    return std::vector<T>(v.begin() + 1, v.end());
}

// 레슨 01: set, multiset, map
void lesson01() {
    // Q1 lower_bound, upper_bound, end
    std::set<int> s{10, 20, 30};
    assert(*s.lower_bound(25) == 30);
    assert(*s.upper_bound(20) == 30);
    assert(s.upper_bound(30) == s.end());
    assert(*std::prev(s.lower_bound(25)) == 20);
    // Q2 multiset erase(find(x))와 erase(x)
    std::multiset<int> ms{5, 5, 5};
    ms.erase(ms.find(5));
    assert(ms.count(5) == 2);
    assert(ms.erase(5) == 2);
    assert(ms.empty());
    // Q3 map operator[]는 없는 키 삽입
    std::map<std::string, int> m;
    if (m["a"] == 0) (void)m.count("b");
    assert(m.size() == 1);
    assert(m.find("c") == m.end() && m.size() == 1);
    // 흔한 실수: set 중복 삽입 무시
    std::set<int> dup{7};
    assert(!dup.insert(7).second && dup.size() == 1);
    // 흔한 실수: 차이 계산은 long long
    int x = 2'000'000'000, lo = -2'000'000'000;
    assert(1LL * x - lo == 4'000'000'000LL);
}

// 레슨 02: priority_queue
struct InspectMinHeap : MinHeap {
    const std::vector<int>& raw() const { return c; }
};

struct Greater {
    bool operator()(int a, int b) const { return a > b; }
};

void lesson02() {
    // Q1 기본 최대 힙
    std::priority_queue<int> maxPq;
    std::priority_queue<int, std::vector<int>, std::greater<int>> minPq;
    for (int v : {3, 1, 2}) {
        maxPq.push(v);
        minPq.push(v);
    }
    assert(maxPq.top() == 3);
    assert(minPq.top() == 1);
    // Q2 내부 배열은 정렬 순서 아님
    InspectMinHeap pq;
    for (int v : {5, 1, 4, 2, 3}) pq.push(v);
    assert(pq.raw() == (std::vector<int>{1, 2, 4, 5, 3}));
    assert(drain(static_cast<MinHeap&>(pq)) == (std::vector<int>{1, 2, 3, 4, 5}));
    // Q3 같은 비교자, sort는 내림차순, priority_queue는 최솟값 우선
    std::vector<int> v{3, 1, 2};
    std::sort(v.begin(), v.end(), Greater());
    assert(v == (std::vector<int>{3, 2, 1}));
    std::priority_queue<int, std::vector<int>, Greater> custom;
    for (int x : {3, 1, 2}) custom.push(x);
    assert(custom.top() == 1);
    // 3-1 표: pair 기본 비교는 first, second 순서로 큰 값 우선
    std::priority_queue<std::pair<int, int>> pairs;
    for (auto e : {std::pair{1, 2}, std::pair{1, 5}, std::pair{0, 9}}) pairs.push(e);
    assert(pairs.top() == std::make_pair(1, 5));
}

// 레슨 03: 그래프 표현, BFS 방문 표시 시점
int bfsPushCount(const Graph& adj, int start, bool markOnPush) {
    std::vector<bool> visited(adj.size());
    std::queue<int> q;
    int pushes = 1;
    q.push(start);
    visited[start] = true;
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        visited[cur] = true;
        for (int nxt : adj[cur]) {
            if (visited[nxt]) continue;
            if (markOnPush) visited[nxt] = true;
            q.push(nxt);
            pushes++;
        }
    }
    return pushes;
}

void recursiveDfs(const Graph& adj, int cur, std::vector<bool>& visited, std::vector<int>& order) {
    visited[cur] = true;
    order.push_back(cur);
    for (int nxt : adj[cur])
        if (!visited[nxt]) recursiveDfs(adj, nxt, visited, order);
}

void lesson03() {
    const std::vector<std::pair<int, int>> fig{{1, 2}, {1, 3}, {2, 4}, {3, 4}, {4, 5}};
    // Q1 무방향 간선 5개 → 원소 10개
    Graph adj = undirectedGraph(6, fig);
    size_t total = 0;
    for (auto& list : adj) total += list.size();
    assert(total == 10);
    // Q2 인접 행렬 int 데이터 크기
    assert(100'000LL * 100'000 * (long long)sizeof(int) == 40'000'000'000LL);
    // Q3 완전 그래프 K4 큐 삽입 횟수
    Graph k4 = undirectedGraph(4, {{1, 2}, {1, 3}, {1, 4}, {2, 3}, {2, 4}, {3, 4}});
    assert(bfsPushCount(k4, 1, true) == 4);
    assert(bfsPushCount(k4, 1, false) == 7);
    // 흔한 실수: 한 방향만 추가
    Graph oneWay(3);
    oneWay[1].push_back(2);
    assert(bfsDistance(oneWay, 2)[1] == -1);
    // 흔한 실수: 크기 n 벡터에서 정점 n 접근, at()은 예외
    std::vector<std::vector<int>> small(3);
    bool thrown = false;
    try {
        small.at(3).push_back(1);
    } catch (const std::out_of_range&) {
        thrown = true;
    }
    assert(thrown);
    // 흔한 실수: 스택 DFS 순서와 재귀 DFS 순서 차이
    std::vector<bool> visited(7);
    std::vector<int> rec;
    recursiveDfs(adj, 1, visited, rec);
    assert(rec == (std::vector<int>{1, 2, 4, 3, 5}));
    std::vector<int> iter;
    std::vector<bool> seen(7);
    std::vector<int> st{1};
    seen[1] = true;
    while (!st.empty()) {
        int cur = st.back();
        st.pop_back();
        iter.push_back(cur);
        for (int nxt : adj[cur])
            if (!seen[nxt]) {
                seen[nxt] = true;
                st.push_back(nxt);
            }
    }
    assert(iter == (std::vector<int>{1, 3, 4, 5, 2}));
    // 3-1 주의 표: auto 순회는 목록 복사, auto&는 원본 참조
    for (auto list : adj) list.push_back(0);
    assert(adj[6].empty());
    for (auto& list : adj) list.push_back(0);
    assert(adj[6].size() == 1);
}

// 레슨 04: 트리 순회, 부모 배열
void postorder(int cur, const std::vector<int>& lc, const std::vector<int>& rc, std::vector<int>& out) {
    if (cur == 0) return;
    postorder(lc[cur], lc, rc, out);
    postorder(rc[cur], lc, rc, out);
    out.push_back(cur);
}

void lesson04() {
    // Q1 그림 04 후위 순회
    std::vector<int> lc{0, 2, 4, 6, 0, 7, 0, 0}, rc{0, 3, 5, 0, 0, 0, 0, 0};
    std::vector<int> post;
    postorder(1, lc, rc, post);
    assert(post == (std::vector<int>{4, 7, 5, 2, 6, 3, 1}));
    // Q2 정점 0이 있는 트리에서 parent[root] = 0 초깃값
    Graph zero(3);
    zero[1] = {0, 2};
    zero[0] = {1};
    zero[2] = {1};
    auto [parent, depth] = parentAndDepth(zero, 1);
    assert(depth[0] == 0 && depth[2] == 1);
    // Q3 정점 10만 일자 트리
    const int n = 100'000;
    std::vector<std::pair<int, int>> chain;
    for (int i = 1; i < n; i++) chain.push_back({i, i + 1});
    assert(parentAndDepth(undirectedGraph(n, chain), 1).second[n] == n - 1);
    // 흔한 실수: 간선을 N줄 입력, 입력 끝에서 추출 실패 후 변수는 이전 값 유지
    std::istringstream in("1 2\n2 3\n");
    int u = -1, v = -1;
    for (int i = 0; i < 3; i++) in >> u >> v;
    assert(in.fail() && u == 2 && v == 3);
    // 뒤에 입력이 남아 있으면 다음 값을 간선으로 추출
    std::istringstream rest("1 2\n2 3\n1\n4 5\n");
    for (int i = 0; i < 3; i++) rest >> u >> v;
    assert(!rest.fail() && u == 1 && v == 4);
    // 흔한 실수: 부모 검사 생략 시 큐가 비지 않음
    Graph tiny = undirectedGraph(2, {{1, 2}});
    std::queue<int> q;
    q.push(1);
    int pops = 0;
    while (!q.empty() && pops < 100) {
        int cur = q.front();
        q.pop();
        pops++;
        for (int nxt : tiny[cur]) q.push(nxt);
    }
    assert(pops == 100 && !q.empty());
    // 흔한 실수: 'A' + x - 1은 int, 출력하면 정수
    int x = 1;
    std::ostringstream out;
    out << 'A' + x - 1 << ' ' << char('A' + x - 1);
    assert(out.str() == "65 A");
}

// 레슨 05: 위상 정렬
bool validOrder(const std::vector<int>& order, const std::vector<std::pair<int, int>>& edges) {
    std::vector<int> pos(order.size() + 1);
    for (size_t i = 0; i < order.size(); i++) pos[order[i]] = i;
    for (auto [u, v] : edges)
        if (pos[u] > pos[v]) return false;
    return true;
}

void lesson05() {
    const std::vector<std::pair<int, int>> fig{{1, 2}, {1, 3}, {2, 4}, {3, 4}, {4, 5}, {6, 5}};
    // Q1
    assert(*topologicalSort(6, fig) == (std::vector<int>{1, 6, 2, 3, 4, 5}));
    // Q2 간선 5 → 2 추가: 처리 정점 3개, nullopt
    auto cyc = fig;
    cyc.push_back({5, 2});
    std::vector<int> indegree(7);
    Graph adj(7);
    for (auto [u, v] : cyc) {
        adj[u].push_back(v);
        indegree[v]++;
    }
    std::queue<int> q;
    for (int v = 1; v <= 6; v++)
        if (indegree[v] == 0) q.push(v);
    std::vector<int> processed;
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        processed.push_back(cur);
        for (int nxt : adj[cur])
            if (--indegree[nxt] == 0) q.push(nxt);
    }
    assert(processed == (std::vector<int>{1, 6, 3}));
    assert(!topologicalSort(6, cyc).has_value());
    // Q3 다른 유효 순서
    assert(validOrder({1, 3, 2, 4, 6, 5}, fig));
    assert(validOrder({6, 1, 2, 3, 4, 5}, fig));
    assert(!validOrder({1, 4, 2, 3, 6, 5}, fig));
    // 흔한 실수: 나가는 간선 수를 진입 차수로 계산
    std::vector<int> outdegree(7);
    for (auto [u, v] : fig) outdegree[u]++;
    std::vector<int> wrongStart;
    for (int v = 1; v <= 6; v++)
        if (outdegree[v] == 0) wrongStart.push_back(v);
    assert(wrongStart == (std::vector<int>{5}));
    // 흔한 실수: 번호 순서 규칙이면 최소 힙
    std::vector<int> deg(7);
    Graph g(7);
    for (auto [u, v] : fig) {
        g[u].push_back(v);
        deg[v]++;
    }
    MinHeap pq;
    for (int v = 1; v <= 6; v++)
        if (deg[v] == 0) pq.push(v);
    std::vector<int> smallest;
    while (!pq.empty()) {
        int cur = pq.top();
        pq.pop();
        smallest.push_back(cur);
        for (int nxt : g[cur])
            if (--deg[nxt] == 0) pq.push(nxt);
    }
    assert(smallest == (std::vector<int>{1, 2, 3, 4, 6, 5}));
    // 흔한 실수: nullopt에 value() 호출 시 예외
    bool thrown = false;
    try {
        (void)topologicalSort(6, cyc).value();
    } catch (const std::bad_optional_access&) {
        thrown = true;
    }
    assert(thrown);
}

// 레슨 06: Union-Find
void lesson06() {
    // Q1 그림 06 최종 parent
    UnionFind uf(7);
    uf.unite(1, 2);
    uf.unite(3, 4);
    uf.unite(1, 3);
    assert(uf.parent[4] == 3);  // 경로 압축 전
    uf.find(4);
    assert(tail(uf.parent) == (std::vector<int>{1, 1, 1, 1, 5, 6}));
    // Q2 같은 집합 병합
    UnionFind cyc(4);
    assert(cyc.unite(1, 2) && cyc.unite(2, 3));
    assert(!cyc.unite(1, 3));
    // 흔한 실수: parent 비교로 같은 집합 판정
    UnionFind before(7);
    before.unite(1, 2);
    before.unite(3, 4);
    before.unite(1, 3);
    assert(before.parent[2] != before.parent[4]);
    assert(before.find(2) == before.find(4));
    // 흔한 실수: 루트가 아닌 원소를 직접 연결
    UnionFind direct(5);
    direct.unite(1, 2);  // 루트 1, parent[2] = 1
    direct.parent[2] = 3;
    assert(direct.find(1) != direct.find(2));
}

// 레슨 07: 최소 신장 트리
long long kruskalBySortedOrder(int n, const std::vector<Edge>& sorted, std::vector<int>* chosen) {
    UnionFind uf(n + 1);
    long long total = 0;
    int used = 0;
    for (auto [cost, u, v] : sorted) {
        if (used == n - 1) break;
        if (!uf.unite(u, v)) continue;
        total += cost;
        used++;
        if (chosen) chosen->push_back(cost);
    }
    return total;
}

void lesson07() {
    const std::vector<Edge> fig{{1, 1, 2}, {2, 2, 3}, {3, 1, 3}, {4, 3, 4}, {5, 2, 4}, {6, 4, 5}, {7, 3, 5}};
    // Q1 선택 간선 비용 1, 2, 4, 6
    std::vector<int> chosen;
    assert(kruskalBySortedOrder(5, fig, &chosen) == 13);
    assert(chosen == (std::vector<int>{1, 2, 4, 6}));
    // Q2 연결 불가, 흔한 실수: 선택 간선 수 미확인 시 2
    std::vector<Edge> split{{1, 1, 2}, {1, 3, 4}};
    assert(kruskal(4, split) == -1);
    assert(kruskalBySortedOrder(4, split, nullptr) == 2);
    // Q3 {u, v, 비용} 순서 tuple 정렬
    std::vector<std::tuple<int, int, int>> uvc;
    for (auto [c, u, v] : fig) uvc.push_back({u, v, c});
    std::sort(uvc.begin(), uvc.end());
    std::vector<Edge> wrongOrder;
    for (auto [u, v, c] : uvc) wrongOrder.push_back({c, u, v});
    assert(kruskalBySortedOrder(5, wrongOrder, nullptr) == 16);
    // 흔한 실수: Prim에서 inTree 검사 생략
    std::vector<std::vector<std::pair<int, int>>> adj(6);
    for (auto [c, u, v] : fig) {
        adj[u].push_back({c, v});
        adj[v].push_back({c, u});
    }
    std::vector<bool> inTree(6);
    std::priority_queue<std::pair<int, int>, std::vector<std::pair<int, int>>, std::greater<>> pq;
    inTree[1] = true;
    for (auto e : adj[1]) pq.push(e);
    long long total = 0;
    int count = 1;
    while (!pq.empty() && count < 5) {
        auto [c, v] = pq.top();
        pq.pop();
        inTree[v] = true;
        total += c;
        count++;
        for (auto e : adj[v])
            if (!inTree[e.second]) pq.push(e);
    }
    assert(total == 10 && !inTree[5]);
    // 흔한 실수: auto 반복 변수에 입력하면 복사본만 변경
    std::vector<Edge> read(1);
    std::istringstream in("1 2 5");
    for (auto [c, u, v] : read) in >> u >> v >> c;
    assert(read[0] == Edge(0, 0, 0));
    std::istringstream again("1 2 5");
    for (auto& [c, u, v] : read) again >> u >> v >> c;
    assert(read[0] == Edge(5, 1, 2));
}

// 레슨 08: 플로이드
void lesson08() {
    const std::vector<std::tuple<int, int, int>> fig{{1, 2, 4}, {1, 3, 1}, {3, 2, 2}, {2, 4, 1}, {3, 4, 6}, {4, 1, 3}};
    // Q1
    auto [dist, nxt] = floyd(4, fig);
    assert(dist[1][2] == 3);
    assert(floydPath(nxt, 1, 2) == (std::vector<int>{1, 3, 2}));
    // Q2 반복문 순서 i, j, k
    const std::vector<std::tuple<int, int, int>> q2{{2, 3, 7}, {1, 4, 7}, {4, 3, 4}, {3, 2, 1}};
    Table d(5, std::vector<long long>(5, INF));
    for (int i = 1; i <= 4; i++) d[i][i] = 0;
    for (auto [u, v, w] : q2) d[u][v] = w;
    for (int i = 1; i <= 4; i++)
        for (int j = 1; j <= 4; j++)
            for (int k = 1; k <= 4; k++) d[i][j] = std::min(d[i][j], d[i][k] + d[k][j]);
    assert(d[1][2] == INF);
    assert(floyd(4, q2).first[1][2] == 12);
    // Q3 0x3f3f3f3f 무한대
    int arr[4];
    std::memset(arr, 0x3f, sizeof arr);
    assert(arr[0] == 0x3f3f3f3f && arr[0] == 1'061'109'567);
    assert(2LL * arr[0] == 2'122'219'134LL && 2LL * arr[0] <= INT_MAX);
    // 흔한 실수: d[i][i] = 0 누락
    Table noSelf(5, std::vector<long long>(5, INF));
    for (auto [u, v, w] : fig) noSelf[u][v] = w;
    for (int k = 1; k <= 4; k++)
        for (int i = 1; i <= 4; i++)
            for (int j = 1; j <= 4; j++) noSelf[i][j] = std::min(noSelf[i][j], noSelf[i][k] + noSelf[k][j]);
    assert(noSelf[1][1] == 7);
    // 흔한 실수: 중복 간선 덮어쓰기
    long long overwrite = INF;
    for (int w : {4, 9}) overwrite = w;
    assert(overwrite == 9);
    // 흔한 실수: memset으로 1 초기화
    std::memset(arr, 1, sizeof arr);
    assert(arr[0] == 16'843'009);
}

// 레슨 09: 다익스트라
struct DijkstraTrace {
    std::vector<long long> dist;
    int processed = 0;
    std::vector<int> settled;
    std::vector<std::pair<long long, int>> popped;
};

template <class PQ>
DijkstraTrace traceDijkstra(const WGraph& adj, int start, bool skipStale) {
    DijkstraTrace t{std::vector<long long>(adj.size(), INF), 0, {}, {}};
    PQ pq;
    t.dist[start] = 0;
    pq.push({0, start});
    while (!pq.empty()) {
        auto [d, u] = pq.top();
        pq.pop();
        t.popped.push_back({d, u});
        if (skipStale && d != t.dist[u]) continue;
        t.processed++;
        t.settled.push_back(u);
        for (auto [v, w] : adj[u])
            if (d + w < t.dist[v]) {
                t.dist[v] = d + w;
                pq.push({t.dist[v], v});
            }
    }
    return t;
}

using MinPq = std::priority_queue<std::pair<long long, int>, std::vector<std::pair<long long, int>>, std::greater<>>;
using MaxPq = std::priority_queue<std::pair<long long, int>>;

void lesson09() {
    WGraph adj = weightedDirectedGraph(5, {{1, 2, 2}, {1, 3, 5}, {2, 3, 1}, {2, 4, 6}, {3, 4, 2}, {4, 5, 1}, {3, 5, 7}});
    const std::vector<long long> expected{0, 2, 3, 5, 6};
    // Q1 확정 순서와 거리
    DijkstraTrace normal = traceDijkstra<MinPq>(adj, 1, true);
    assert(normal.settled == (std::vector<int>{1, 2, 3, 4, 5}));
    assert(tail(normal.dist) == expected);
    assert(normal.processed == 5);
    // 그림 09 추출 표 8행: 거리가 같으면 pair 비교로 정점 번호가 작은 항목 우선
    const std::vector<std::pair<long long, int>> popped{{0, 1}, {2, 2}, {3, 3}, {5, 3}, {5, 4}, {6, 5}, {8, 4}, {10, 5}};
    assert(normal.popped == popped);
    // Q2 최단 거리 최댓값
    assert(99'999LL * 1'000'000'000 == 99'999'000'000'000LL);
    // Q3 이전 거리 항목 생략 검사 제거
    DijkstraTrace noSkip = traceDijkstra<MinPq>(adj, 1, false);
    assert(tail(noSkip.dist) == expected && noSkip.processed == 8);
    // 흔한 실수: greater<> 누락, 거리가 긴 항목부터 추출
    DijkstraTrace maxHeap = traceDijkstra<MaxPq>(adj, 1, true);
    assert(tail(maxHeap.dist) == expected);
    assert(maxHeap.processed == 9);
    assert(maxHeap.settled == (std::vector<int>{1, 3, 5, 4, 5, 2, 3, 4, 5}));
    // 흔한 실수: pre 역추적 결과를 뒤집지 않음
    auto [dist, pre] = dijkstra(adj, 1);
    std::vector<int> back;
    for (int cur = 5; cur != 0; cur = pre[cur]) back.push_back(cur);
    assert(back == (std::vector<int>{5, 4, 3, 2, 1}));
}

// 레슨 10: KMP
std::vector<int> failureWith(const std::string& p, bool useWhile, int startI) {
    std::vector<int> f(p.size());
    int j = 0;
    for (int i = startI; i < (int)p.size(); i++) {
        if (useWhile) {
            while (j > 0 && p[i] != p[j]) j = f[j - 1];
        } else if (j > 0 && p[i] != p[j]) {
            j = f[j - 1];
        }
        if (p[i] == p[j]) j++;
        f[i] = j;
    }
    return f;
}

int countByFind(const std::string& s, const std::string& p, bool overlap) {
    int count = 0;
    for (size_t pos = s.find(p); pos != std::string::npos; pos = s.find(p, pos + (overlap ? 1 : p.size()))) count++;
    return count;
}

void lesson10() {
    // Q1
    assert(failure("ABABAC") == (std::vector<int>{0, 0, 1, 2, 3, 0}));
    // Q2 겹치는 등장
    assert(kmpSearch("aaaa", "aa").size() == 3);
    assert(countByFind("aaaa", "aa", false) == 2);
    assert(countByFind("aaaa", "aa", true) == 3);
    // Q3 while 대신 if
    assert(failureWith("aaab", false, 1) == (std::vector<int>{0, 1, 2, 1}));
    assert(failureWith("aaab", true, 1) == (std::vector<int>{0, 1, 2, 0}));
    // 흔한 실수: 일치 후 j = 0
    std::string t = "aaaa", p = "aa";
    std::vector<int> found;
    for (int i = 0, j = 0; i < (int)t.size(); i++) {
        if (t[i] == p[j]) j++;
        if (j == (int)p.size()) {
            found.push_back(i - j + 1);
            j = 0;
        }
    }
    assert(found == (std::vector<int>{0, 2}));
    // 흔한 실수: 실패 함수 반복을 i = 0부터 시작
    assert(failureWith("ABABAC", true, 0)[0] == 1);
    // 흔한 실수: substr 두 번째 인자는 길이
    assert(std::string("abcdef").substr(2, 4) == "cdef");
    // 흔한 실수: 숫자 입력 직후 getline은 남은 줄 끝 문자까지만 읽음
    std::istringstream in("3\nab cd\n");
    int n;
    std::string line;
    in >> n;
    std::getline(in, line);
    assert(line.empty());
    std::getline(in, line);
    assert(line == "ab cd");
    std::istringstream again("3\nab cd\n");
    again >> n;
    again.ignore();
    std::getline(again, line);
    assert(line == "ab cd");
}

// 레슨 11: 트라이
int naiveNxt[100'001][26];

void lesson11() {
    // Q1 노드 수
    Trie trie(20);
    for (const char* w : {"ban", "banana", "bat", "cat"}) trie.insert(w);
    assert(trie.nodeCount == 11);
    // Q2 전역 배열 크기
    assert(sizeof naiveNxt == 10'400'104);
    // Q3 char 연산 결과 타입
    static_assert(std::is_same_v<decltype('c' - 'a'), int>);
    static_assert(std::is_same_v<decltype('a' + 2), int>);
    assert('c' - 'a' == 2 && 'a' + 2 == 99 && char('a' + 2) == 'c');
    // 흔한 실수: 경로 존재만 확인
    assert(trie.walk("bana") != -1 && !trie.contains("bana"));
    // 흔한 실수: 대문자 인덱스
    assert('A' - 'a' == -32);
    // memset -1 초기화
    std::memset(naiveNxt, -1, sizeof naiveNxt);
    assert(naiveNxt[100'000][25] == -1);
}

// 레슨 12: 비트 DP
int tspNoReturnCheck(const std::vector<std::vector<int>>& cost) {
    const int n = cost.size(), full = (1 << n) - 1, inf = 1e9;
    std::vector<std::vector<int>> dp(1 << n, std::vector<int>(n, inf));
    dp[1][0] = 0;
    for (int mask = 1; mask <= full; mask++)
        for (int cur = 0; cur < n; cur++) {
            if (dp[mask][cur] == inf) continue;
            for (int nxt = 0; nxt < n; nxt++) {
                if ((mask & (1 << nxt)) != 0 || cost[cur][nxt] == 0) continue;
                dp[mask | (1 << nxt)][nxt] = std::min(dp[mask | (1 << nxt)][nxt], dp[mask][cur] + cost[cur][nxt]);
            }
        }
    int best = inf;
    for (int last = 1; last < n; last++) best = std::min(best, dp[full][last] + cost[last][0]);
    return best;
}

int dpTable[1 << 16][16];

void lesson12() {
    // Q1 연산자 우선순위: - 가 << 보다 먼저
    int n = 4;
    assert((1 << n - 1) == 8);
    assert(((1 << n) - 1) == 15);
    // Q2 최소 순회와 가장 싼 간선 우선 순회
    std::vector<std::vector<int>> cost{{0, 2, 9, 0}, {1, 0, 6, 4}, {0, 7, 0, 8}, {6, 3, 0, 0}};
    assert(tsp(cost) == 21);
    assert(9 + 8 + 3 + 1 == 21 && 2 + 6 + 8 + 6 == 22);
    // Q3 실제 계산: mask & ((1 << i) == 0)
    int mask = 0b0100;
    assert((mask & 1 << 1 == 0) == 0);    // 정점 1 미방문인데 0
    assert(((mask & (1 << 1)) == 0) == 1);
    // 상태 배열 크기, 1인 비트 수
    assert(sizeof dpTable == 4'194'304);
    assert(__builtin_popcount(0b1011) == 3);
    // 흔한 실수: 복귀 비용 0 미검사
    assert(tsp({{0, 5}, {0, 0}}) == -1);
    assert(tspNoReturnCheck({{0, 5}, {0, 0}}) == 5);
}

int main() {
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
    lesson12();
}
