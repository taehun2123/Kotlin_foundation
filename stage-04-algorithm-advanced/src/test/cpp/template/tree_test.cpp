#include "template/tree.hpp"

#include <cassert>

// 그림 04 트리: 루트 1
const std::vector<std::pair<int, int>> kEdges{{1, 2}, {1, 3}, {2, 4}, {2, 5}, {3, 6}, {5, 7}};

void figure04() {
    auto [parent, depth] = parentAndDepth(undirectedGraph(7, kEdges), 1);
    assert(std::vector<int>(parent.begin() + 1, parent.end()) == (std::vector<int>{0, 1, 1, 2, 2, 3, 5}));
    assert(std::vector<int>(depth.begin() + 1, depth.end()) == (std::vector<int>{0, 1, 1, 2, 2, 2, 3}));
    assert(commonAncestor(parent, depth, 4, 7) == 2);
    assert(commonAncestor(parent, depth, 7, 6) == 1);
    assert(commonAncestor(parent, depth, 5, 7) == 5);
    assert(commonAncestor(parent, depth, 3, 3) == 3);
}

// 깊이 10만 일자 트리
void chain() {
    const int n = 100'000;
    std::vector<std::pair<int, int>> edges;
    for (int i = 1; i < n; i++) edges.push_back({i, i + 1});
    auto [parent, depth] = parentAndDepth(undirectedGraph(n, edges), 1);
    assert(depth[n] == n - 1);
    assert(parent[n] == n - 1);
    assert(commonAncestor(parent, depth, n, 2) == 2);
}

int main() {
    figure04();
    chain();
}
