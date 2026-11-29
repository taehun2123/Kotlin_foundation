#include "template/topological_sort.hpp"

#include <cassert>

// 그림 05 DAG
const std::vector<std::pair<int, int>> kEdges{{1, 2}, {1, 3}, {2, 4}, {3, 4}, {4, 5}, {6, 5}};

void figure05() {
    auto order = topologicalSort(6, kEdges);
    assert(order.has_value());
    assert(*order == (std::vector<int>{1, 6, 2, 3, 4, 5}));
}

void cycle() {
    auto edges = kEdges;
    edges.push_back({5, 2});
    assert(!topologicalSort(6, edges).has_value());
    assert(!topologicalSort(1, {{1, 1}}).has_value());  // 자기 간선
}

void noEdges() {
    assert(*topologicalSort(3, {}) == (std::vector<int>{1, 2, 3}));
}

int main() {
    figure05();
    cycle();
    noEdges();
}
