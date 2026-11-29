// 가장 먼 배송지: 도달 가능한 정점 중 최단 거리 최대, 같으면 번호 최소
#include <bits/stdc++.h>
using namespace std;

const long long INF = LLONG_MAX / 4;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<vector<pair<int, int>>> adj(n + 1);  // {도착 정점, 비용}
    while (m--) {
        int u, v, w;
        cin >> u >> v >> w;
        adj[u].push_back({v, w});
    }
    int s;
    cin >> s;

    vector<long long> dist(n + 1, INF);
    vector<int> pre(n + 1);
    priority_queue<pair<long long, int>, vector<pair<long long, int>>, greater<>> pq;
    dist[s] = 0;
    pq.push({0, s});
    while (!pq.empty()) {
        auto [d, u] = pq.top();
        pq.pop();
        if (d != dist[u]) continue;
        for (auto [v, w] : adj[u])
            if (d + w < dist[v]) {
                dist[v] = d + w;
                pre[v] = u;
                pq.push({dist[v], v});
            }
    }

    int far = s;
    for (int v = 1; v <= n; v++)
        if (dist[v] != INF && dist[v] > dist[far]) far = v;
    vector<int> path;
    for (int cur = far; cur != s; cur = pre[cur]) path.push_back(cur);
    path.push_back(s);
    reverse(path.begin(), path.end());

    cout << far << ' ' << dist[far] << '\n';
    for (size_t i = 0; i < path.size(); i++) cout << path[i] << (i + 1 == path.size() ? '\n' : ' ');
}
