#include "template/floyd.hpp"

#include <cassert>

// 그림 08 그래프: {u, v, w} 방향
const std::vector<std::tuple<int, int, int>> kEdges{{1, 2, 4}, {1, 3, 1}, {3, 2, 2}, {2, 4, 1}, {3, 4, 6}, {4, 1, 3}};

void figure08() {
    auto [dist, nxt] = floyd(4, kEdges);
    Table table;
    for (int i = 1; i <= 4; i++) table.push_back(std::vector<long long>(dist[i].begin() + 1, dist[i].end()));
    assert(table == (Table{{0, 3, 1, 4}, {4, 0, 5, 1}, {6, 2, 0, 3}, {3, 6, 4, 0}}));
    assert(floydPath(nxt, 1, 4) == (std::vector<int>{1, 3, 2, 4}));
    assert(floydPath(nxt, 2, 1) == (std::vector<int>{2, 4, 1}));
    assert(floydPath(nxt, 3, 3) == (std::vector<int>{3}));
}

void unreachableAndDuplicate() {
    auto [dist, nxt] = floyd(3, {{1, 2, 9}, {1, 2, 4}});
    assert(dist[1][2] == 4);
    assert(dist[2][1] == INF);
    assert(floydPath(nxt, 1, 3).empty());
}

int main() {
    figure08();
    unreachableAndDuplicate();
}
