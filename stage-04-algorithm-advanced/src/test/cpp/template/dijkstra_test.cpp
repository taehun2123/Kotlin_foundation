#include "template/dijkstra.hpp"

#include <cassert>

// 그림 09 그래프: {u, v, w} 방향
const std::vector<std::tuple<int, int, int>> kEdges{
    {1, 2, 2}, {1, 3, 5}, {2, 3, 1}, {2, 4, 6}, {3, 4, 2}, {4, 5, 1}, {3, 5, 7}};

void figure09() {
    auto [dist, pre] = dijkstra(weightedDirectedGraph(5, kEdges), 1);
    assert(std::vector<long long>(dist.begin() + 1, dist.end()) == (std::vector<long long>{0, 2, 3, 5, 6}));
    assert(restorePath(pre, 1, 5) == (std::vector<int>{1, 2, 3, 4, 5}));
    assert(restorePath(pre, 1, 1) == (std::vector<int>{1}));
}

void unreachable() {
    auto [dist, pre] = dijkstra(weightedDirectedGraph(3, {{2, 1, 1}}), 1);
    assert(dist[2] == INF);
    assert(restorePath(pre, 1, 3).empty());
}

// 거리 합이 int 범위 초과
void largeDistance() {
    const int n = 1'000;
    std::vector<std::tuple<int, int, int>> chain;
    for (int i = 1; i < n; i++) chain.push_back({i, i + 1, 1'000'000'000});
    auto [dist, pre] = dijkstra(weightedDirectedGraph(n, chain), 1);
    assert(dist[n] == 999'000'000'000LL);
    assert(restorePath(pre, 1, n).size() == (size_t)n);
}

int main() {
    figure09();
    unreachable();
    largeDistance();
}
