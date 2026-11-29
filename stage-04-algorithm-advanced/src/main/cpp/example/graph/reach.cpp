// 연결 요소 수와 시작 정점 기준 BFS 거리
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m, s;
    cin >> n >> m >> s;
    vector<vector<int>> adj(n + 1);
    while (m--) {
        int u, v;
        cin >> u >> v;
        adj[u].push_back(v);
        adj[v].push_back(u);
    }

    // 연결 요소: 거리 배열을 방문 표시로 겸용하지 않도록 별도 배열 사용
    vector<bool> visited(n + 1);
    int components = 0;
    for (int st = 1; st <= n; st++) {
        if (visited[st]) continue;
        components++;
        visited[st] = true;
        queue<int> q;
        q.push(st);
        while (!q.empty()) {
            int cur = q.front();
            q.pop();
            for (int nxt : adj[cur])
                if (!visited[nxt]) {
                    visited[nxt] = true;
                    q.push(nxt);
                }
        }
    }

    vector<int> dist(n + 1, -1);
    queue<int> q;
    dist[s] = 0;
    q.push(s);
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        for (int nxt : adj[cur])
            if (dist[nxt] == -1) {
                dist[nxt] = dist[cur] + 1;
                q.push(nxt);
            }
    }

    cout << components << '\n';
    for (int v = 1; v <= n; v++) cout << dist[v] << (v == n ? '\n' : ' ');
}
