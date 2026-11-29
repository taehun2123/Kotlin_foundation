// 위상 정렬 (진입 차수 방식)
// - 입력: 정점 1..n, 간선 {u, v}는 u가 v보다 앞
// - 반환: 정점 순서, 사이클이 있으면 std::nullopt
#pragma once
#include <optional>
#include <queue>
#include <utility>
#include <vector>

inline std::optional<std::vector<int>> topologicalSort(int n, const std::vector<std::pair<int, int>>& edges) {
    std::vector<std::vector<int>> adj(n + 1);
    std::vector<int> indegree(n + 1);
    for (auto [u, v] : edges) {
        adj[u].push_back(v);
        indegree[v]++;
    }
    std::queue<int> q;
    for (int v = 1; v <= n; v++)
        if (indegree[v] == 0) q.push(v);
    std::vector<int> order;
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        order.push_back(cur);
        for (int nxt : adj[cur])
            if (--indegree[nxt] == 0) q.push(nxt);
    }
    // 사이클 안의 정점은 진입 차수가 0이 되지 않으므로 order에 미포함
    if ((int)order.size() != n) return std::nullopt;
    return order;
}
