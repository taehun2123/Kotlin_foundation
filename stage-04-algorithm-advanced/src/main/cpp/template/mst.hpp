// 최소 신장 트리
// - 입력: 정점 1..n, 간선 {비용, u, v} 무방향
// - 반환: 최소 비용 합, 모든 정점을 연결할 수 없으면 -1
#pragma once
#include <algorithm>
#include <functional>
#include <queue>
#include <tuple>
#include <utility>
#include <vector>

#include "template/union_find.hpp"

using Edge = std::tuple<int, int, int>;

// Kruskal: 비용 오름차순으로 사이클을 만들지 않는 간선 선택, O(E log E)
inline long long kruskal(int n, std::vector<Edge> edges) {
    std::sort(edges.begin(), edges.end());  // tuple 비교: 첫 원소(비용) 우선
    UnionFind uf(n + 1);
    long long total = 0;
    int used = 0;
    for (auto [cost, u, v] : edges) {
        if (used == n - 1) break;
        if (!uf.unite(u, v)) continue;
        total += cost;
        used++;
    }
    return used == n - 1 ? total : -1;
}

// Prim: 1번 정점에서 시작해 트리 밖으로 나가는 최소 비용 간선 선택, O(E log E)
inline long long prim(int n, const std::vector<Edge>& edges) {
    std::vector<std::vector<std::pair<int, int>>> adj(n + 1);  // {비용, 정점}
    for (auto [cost, u, v] : edges) {
        adj[u].push_back({cost, v});
        adj[v].push_back({cost, u});
    }
    std::vector<bool> inTree(n + 1);
    std::priority_queue<std::pair<int, int>, std::vector<std::pair<int, int>>, std::greater<>> pq;
    long long total = 0;
    int count = 1;
    inTree[1] = true;
    for (auto e : adj[1]) pq.push(e);
    while (!pq.empty() && count < n) {
        auto [cost, v] = pq.top();
        pq.pop();
        if (inTree[v]) continue;
        inTree[v] = true;
        total += cost;
        count++;
        for (auto e : adj[v])
            if (!inTree[e.second]) pq.push(e);
    }
    return count == n ? total : -1;
}
