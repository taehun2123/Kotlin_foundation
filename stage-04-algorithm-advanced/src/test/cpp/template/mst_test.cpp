#include "template/mst.hpp"

#include <cassert>
#include <random>

// 그림 07 그래프: {비용, u, v}
const std::vector<Edge> kEdges{{1, 1, 2}, {2, 2, 3}, {3, 1, 3}, {4, 3, 4}, {5, 2, 4}, {6, 4, 5}, {7, 3, 5}};

void figure07() {
    assert(kruskal(5, kEdges) == 13);
    assert(prim(5, kEdges) == 13);
    auto shuffled = kEdges;
    std::shuffle(shuffled.begin(), shuffled.end(), std::mt19937(7));
    assert(kruskal(5, shuffled) == 13);
    assert(prim(5, shuffled) == 13);
}

void disconnected() {
    std::vector<Edge> split{{1, 1, 2}, {1, 3, 4}};
    assert(kruskal(4, split) == -1);
    assert(prim(4, split) == -1);
}

void singleVertex() {
    assert(kruskal(1, {}) == 0);
    assert(prim(1, {}) == 0);
}

// 비용 합이 int 범위 초과
void largeSum() {
    const int n = 3'000;
    std::vector<Edge> chain;
    for (int i = 1; i < n; i++) chain.push_back({1'000'000, i, i + 1});
    assert(kruskal(n, chain) == 2'999'000'000LL);
    assert(prim(n, chain) == 2'999'000'000LL);
}

int main() {
    figure07();
    disconnected();
    singleVertex();
    largeSum();
}
