// 전력망 연결: 입력 u v c를 tuple {c, u, v}로 저장하여 비용 기준 정렬
#include <bits/stdc++.h>
using namespace std;

vector<int> parent, sz;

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
    if (sz[a] < sz[b]) swap(a, b);
    parent[b] = a;
    sz[a] += sz[b];
    return true;
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<tuple<int, int, int>> edges(m);
    for (auto& [c, u, v] : edges) cin >> u >> v >> c;
    sort(edges.begin(), edges.end());
    parent.resize(n + 1);
    iota(parent.begin(), parent.end(), 0);
    sz.assign(n + 1, 1);
    long long total = 0;  // 최대 99,999 × 10^6, int 범위 초과
    int used = 0;
    for (auto [c, u, v] : edges) {
        if (used == n - 1) break;
        if (!unite(u, v)) continue;
        total += c;
        used++;
    }
    cout << (used == n - 1 ? total : -1) << '\n';
}
