// 트리 부모, 깊이, 공통 조상
// - 입력: graph.hpp의 무방향 인접 리스트, 정점 번호 1..n
// - 재귀 없음: 깊이 10만 일자 트리도 스택 사용량 일정
#pragma once
#include <queue>
#include <utility>
#include <vector>

#include "template/graph.hpp"

// 루트에서 BFS로 부모와 깊이 계산, parent[root] = 0
inline std::pair<std::vector<int>, std::vector<int>> parentAndDepth(const Graph& adj, int root) {
    std::vector<int> parent(adj.size()), depth(adj.size());
    std::queue<int> q;
    q.push(root);
    while (!q.empty()) {
        int cur = q.front();
        q.pop();
        for (int nxt : adj[cur]) {
            if (nxt == parent[cur]) continue;
            parent[nxt] = cur;
            depth[nxt] = depth[cur] + 1;
            q.push(nxt);
        }
    }
    return {parent, depth};
}

// 공통 조상: 깊은 쪽을 같은 깊이까지 올린 뒤 두 정점을 함께 올림, 질의 1회 O(깊이)
inline int commonAncestor(const std::vector<int>& parent, const std::vector<int>& depth, int a, int b) {
    while (depth[a] > depth[b]) a = parent[a];
    while (depth[b] > depth[a]) b = parent[b];
    while (a != b) {
        a = parent[a];
        b = parent[b];
    }
    return a;
}
