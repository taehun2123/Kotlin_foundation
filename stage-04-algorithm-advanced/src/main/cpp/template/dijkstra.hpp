// 다익스트라 알고리즘
// - 입력: graph.hpp의 가중치 인접 리스트 {도착 정점, 비용}, 비용 >= 0
// - 반환: dist(도달 불가 INF), pre(최단 경로의 직전 정점, 없으면 0)
#pragma once
#include <algorithm>
#include <functional>
#include <queue>
#include <utility>
#include <vector>

#include "template/graph.hpp"

inline std::pair<std::vector<long long>, std::vector<int>> dijkstra(const WGraph& adj, int start) {
    std::vector<long long> dist(adj.size(), INF);
    std::vector<int> pre(adj.size());
    // {거리, 정점}, greater<>: 거리가 짧은 항목 우선
    std::priority_queue<std::pair<long long, int>, std::vector<std::pair<long long, int>>, std::greater<>> pq;
    dist[start] = 0;
    pq.push({0, start});
    while (!pq.empty()) {
        auto [d, u] = pq.top();
        pq.pop();
        if (d != dist[u]) continue;  // 큐에 남은 이전 거리 항목
        for (auto [v, w] : adj[u]) {
            long long nd = d + w;
            if (nd >= dist[v]) continue;
            dist[v] = nd;
            pre[v] = u;
            pq.push({nd, v});
        }
    }
    return {dist, pre};
}

// pre를 end에서 start까지 역추적 후 뒤집기, 도달 불가면 빈 벡터
inline std::vector<int> restorePath(const std::vector<int>& pre, int start, int end) {
    std::vector<int> path;
    for (int cur = end; cur != start; cur = pre[cur]) {
        if (cur == 0) return {};
        path.push_back(cur);
    }
    path.push_back(start);
    std::reverse(path.begin(), path.end());
    return path;
}
