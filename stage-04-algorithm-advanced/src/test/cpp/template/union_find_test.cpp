#include "template/union_find.hpp"

#include <cassert>

std::vector<int> parents(const UnionFind& uf) {
    return std::vector<int>(uf.parent.begin() + 1, uf.parent.end());
}

// 그림 06 병합과 경로 압축
void figure06() {
    UnionFind uf(7);
    uf.unite(1, 2);
    assert(parents(uf) == (std::vector<int>{1, 1, 3, 4, 5, 6}));
    uf.unite(3, 4);
    assert(parents(uf) == (std::vector<int>{1, 1, 3, 3, 5, 6}));
    uf.unite(1, 3);
    assert(parents(uf) == (std::vector<int>{1, 1, 1, 3, 5, 6}));
    assert(uf.find(4) == 1);
    assert(parents(uf) == (std::vector<int>{1, 1, 1, 1, 5, 6}));
    assert(uf.sizeOf(4) == 4);
    assert(uf.sizeOf(6) == 1);
}

void sameSet() {
    UnionFind uf(4);
    assert(uf.unite(1, 2));
    assert(uf.unite(2, 3));
    assert(!uf.unite(1, 3));
    assert(!uf.unite(3, 3));
}

// 원소 100만 일자 병합
void million() {
    const int n = 1'000'000;
    UnionFind uf(n);
    for (int i = 1; i < n; i++) uf.unite(i, i - 1);
    assert(uf.sizeOf(0) == n);
    assert(uf.find(0) == uf.find(n - 1));
}

int main() {
    figure06();
    sameSet();
    million();
}
