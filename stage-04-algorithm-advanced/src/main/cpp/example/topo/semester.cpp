// 최소 학기: 위상 정렬 순서대로 term[v] = max(term[v], term[u] + 1) 갱신
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<vector<int>> adj(n + 1);
    vector<int> indegree(n + 1);
    while (m--) {
        int a, b;
        cin >> a >> b;
        adj[a].push_back(b);
        indegree[b]++;
    }
    queue<int> q;
    for (int v = 1; v <= n; v++)
        if (indegree[v] == 0) q.push(v);
    vector<int> order;
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        order.push_back(cur);
        for (int nxt : adj[cur])
            if (--indegree[nxt] == 0) q.push(nxt);
    }
    if ((int)order.size() != n) {  // 사이클
        cout << -1 << '\n';
        return 0;
    }
    vector<int> term(n + 1, 1);
    for (int u : order)
        for (int v : adj[u]) term[v] = max(term[v], term[u] + 1);
    for (int v = 1; v <= n; v++) cout << term[v] << (v == n ? '\n' : ' ');
}
