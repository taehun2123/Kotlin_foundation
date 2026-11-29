// 플로이드 알고리즘
// - 입력: 정점 1..n, 방향 간선 {u, v, w}, w >= 0
// - 반환: dist[i][j] 최단 거리(도달 불가 INF), nxt[i][j] i에서 j로 갈 때 i 다음 정점(경로 없음 0)
#pragma once
#include <tuple>
#include <utility>
#include <vector>

#include "template/graph.hpp"

using Table = std::vector<std::vector<long long>>;

inline std::pair<Table, std::vector<std::vector<int>>> floyd(int n, const std::vector<std::tuple<int, int, int>>& edges) {
    Table dist(n + 1, std::vector<long long>(n + 1, INF));
    std::vector<std::vector<int>> nxt(n + 1, std::vector<int>(n + 1));
    for (int i = 1; i <= n; i++) {
        dist[i][i] = 0;
        nxt[i][i] = i;
    }
    for (auto [u, v, w] : edges) {
        if (w >= dist[u][v]) continue;  // 중복 간선은 최솟값
        dist[u][v] = w;
        nxt[u][v] = v;
    }
    // 경유 정점 k가 가장 바깥 반복문
    for (int k = 1; k <= n; k++)
        for (int i = 1; i <= n; i++) {
            if (dist[i][k] == INF) continue;
            for (int j = 1; j <= n; j++) {
                if (dist[i][k] + dist[k][j] >= dist[i][j]) continue;
                dist[i][j] = dist[i][k] + dist[k][j];
                nxt[i][j] = nxt[i][k];
            }
        }
    return {dist, nxt};
}

// nxt 표를 따라 경로 복원, 경로가 없으면 빈 벡터
inline std::vector<int> floydPath(const std::vector<std::vector<int>>& nxt, int from, int to) {
    if (nxt[from][to] == 0) return {};
    std::vector<int> path{from};
    while (from != to) {
        from = nxt[from][to];
        path.push_back(from);
    }
    return path;
}
