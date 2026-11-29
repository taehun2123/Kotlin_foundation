// Union-Find (서로소 집합)
// - 원소 범위: 0..n-1, 정점 1..n이면 UnionFind(n + 1)
// - find: 반복문 경로 압축, unite: 크기 기준 병합
// - 이름 unite: union은 C++ 예약어
#pragma once
#include <numeric>
#include <utility>
#include <vector>

struct UnionFind {
    std::vector<int> parent, size;

    explicit UnionFind(int n) : parent(n), size(n, 1) {
        std::iota(parent.begin(), parent.end(), 0);
    }

    int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        // 경로 압축: x에서 루트까지 지나간 원소의 부모를 루트로 변경
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    // 이미 같은 집합이면 false
    bool unite(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) std::swap(a, b);
        parent[b] = a;
        size[a] += size[b];
        return true;
    }

    int sizeOf(int x) { return size[find(x)]; }
};
