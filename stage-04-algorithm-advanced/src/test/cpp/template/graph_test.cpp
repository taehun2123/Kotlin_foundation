#include "template/graph.hpp"

#include <cassert>

// 그림 03 그래프: 정점 6개, 6번은 고립 정점
const std::vector<std::pair<int, int>> kEdges{{1, 2}, {1, 3}, {2, 4}, {3, 4}, {4, 5}};

void figure03() {
    Graph adj = undirectedGraph(6, kEdges);
    assert(adj[1] == (std::vector<int>{2, 3}));
    assert(adj[4] == (std::vector<int>{2, 3, 5}));
    assert(adj[6].empty());
    size_t total = 0;
    for (auto& list : adj) total += list.size();
    assert(total == 2 * kEdges.size());

    std::vector<int> dist = bfsDistance(adj, 1);
    assert(std::vector<int>(dist.begin() + 1, dist.end()) == (std::vector<int>{0, 1, 1, 2, 3, -1}));
    assert(countComponents(adj) == 2);
}

void noEdges() {
    Graph adj = undirectedGraph(3, {});
    assert(countComponents(adj) == 3);
    std::vector<int> dist = bfsDistance(adj, 2);
    assert(std::vector<int>(dist.begin() + 1, dist.end()) == (std::vector<int>{-1, 0, -1}));
}

void weighted() {
    WGraph adj = weightedDirectedGraph(2, {{1, 2, 9}});
    assert(adj[1].size() == 1 && adj[1][0] == std::make_pair(2, 9));
    assert(adj[2].empty());
    assert(INF + INF > 0);  // 덧셈 후에도 long long 범위 안
}

int main() {
    figure03();
    noEdges();
    weighted();
}
