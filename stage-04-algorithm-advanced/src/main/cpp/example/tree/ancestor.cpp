// 공통 조상과 거리: 거리 = depth[a] + depth[b] - 2 × depth[공통 조상]
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, root;
    cin >> n >> root;
    vector<vector<int>> adj(n + 1);
    for (int i = 0; i < n - 1; i++) {
        int u, v;
        cin >> u >> v;
        adj[u].push_back(v);
        adj[v].push_back(u);
    }

    // 재귀 없이 BFS로 부모와 깊이 계산, 일자 트리 5만 정점에서도 스택 사용량 일정
    vector<int> parent(n + 1), depth(n + 1);
    queue<int> q;
    q.push(root);
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        for (int nxt : adj[cur]) {
            if (nxt == parent[cur]) continue;
            parent[nxt] = cur;
            depth[nxt] = depth[cur] + 1;
            q.push(nxt);
        }
    }

    int queries;
    cin >> queries;
    while (queries--) {
        int a, b;
        cin >> a >> b;
        int u = a, v = b;
        while (depth[u] > depth[v]) u = parent[u];
        while (depth[v] > depth[u]) v = parent[v];
        while (u != v) {
            u = parent[u];
            v = parent[v];
        }
        cout << u << ' ' << depth[a] + depth[b] - 2 * depth[u] << '\n';
    }
}
