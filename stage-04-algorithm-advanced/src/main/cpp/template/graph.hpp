// 인접 리스트 그래프
// - 정점 번호: 1..n, 벡터 크기 n + 1
// - 가중치 그래프 원소: {도착 정점, 비용}
#pragma once
#include <climits>
#include <queue>
#include <tuple>
#include <utility>
#include <vector>

using Graph = std::vector<std::vector<int>>;
using WGraph = std::vector<std::vector<std::pair<int, int>>>;

// 최단 거리 무한대: INF + INF도 long long 범위 안
inline constexpr long long INF = LLONG_MAX / 4;

// 무방향 간선 {u, v}
inline Graph undirectedGraph(int n, const std::vector<std::pair<int, int>>& edges) {
    Graph adj(n + 1);
    for (auto [u, v] : edges) {
        adj[u].push_back(v);
        adj[v].push_back(u);
    }
    return adj;
}

// 방향 간선 {u, v, w}
inline WGraph weightedDirectedGraph(int n, const std::vector<std::tuple<int, int, int>>& edges) {
    WGraph adj(n + 1);
    for (auto [u, v, w] : edges) adj[u].push_back({v, w});
    return adj;
}

// start에서 각 정점까지 간선 수, 도달 불가 -1
inline std::vector<int> bfsDistance(const Graph& adj, int start) {
    std::vector<int> dist(adj.size(), -1);
    std::queue<int> q;
    dist[start] = 0;
    q.push(start);
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        for (int nxt : adj[cur]) {
            if (dist[nxt] != -1) continue;
            dist[nxt] = dist[cur] + 1;
            q.push(nxt);
        }
    }
    return dist;
}

// 연결 요소 수: 방문하지 않은 정점마다 BFS 1회, 전체 O(V + E)
inline int countComponents(const Graph& adj) {
    std::vector<bool> visited(adj.size());
    int count = 0;
    for (int s = 1; s < (int)adj.size(); s++) {
        if (visited[s]) continue;
        count++;
        visited[s] = true;
        std::queue<int> q;
        q.push(s);
        while (!q.empty()) {
            int cur = q.front();
            q.pop();
            for (int nxt : adj[cur]) {
                if (visited[nxt]) continue;
                visited[nxt] = true;
                q.push(nxt);
            }
        }
    }
    return count;
}
