// 0x0A 격자 DFS 방문 순서
// - board: '#'는 벽, 나머지 문자는 이동 가능 칸
// - 방향 순서: 아래, 오른쪽, 위, 왼쪽 (grid_bfs.hpp와 같음)
// - 시간: O(N × M)
#pragma once
#include <stack>
#include <string>
#include <utility>
#include <vector>

namespace grid_dfs_detail {
const int dr[4] = {1, 0, -1, 0};
const int dc[4] = {0, 1, 0, -1};

inline void visit(const std::vector<std::string>& board, std::vector<std::vector<bool>>& visited,
                  std::vector<std::pair<int, int>>& order, int r, int c) {
    int n = board.size();
    int m = board[0].size();
    visited[r][c] = true;
    order.push_back({r, c});
    for (int d = 0; d < 4; d++) {
        int nr = r + dr[d];
        int nc = c + dc[d];
        if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
        if (board[nr][nc] == '#' || visited[nr][nc]) continue;
        visit(board, visited, order, nr, nc);
    }
}
}  // namespace grid_dfs_detail

// 스택 DFS: gridBfs의 큐를 스택으로 교체, 스택에 넣을 때 방문 표시
inline std::vector<std::pair<int, int>> dfsStackOrder(const std::vector<std::string>& board, int sr, int sc) {
    using namespace grid_dfs_detail;
    int n = board.size();
    int m = board[0].size();
    std::vector<std::vector<bool>> visited(n, std::vector<bool>(m));
    std::vector<std::pair<int, int>> order;
    std::stack<std::pair<int, int>> st;
    visited[sr][sc] = true;
    st.push({sr, sc});
    while (!st.empty()) {
        auto [r, c] = st.top();
        st.pop();
        order.push_back({r, c});
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
            if (board[nr][nc] == '#' || visited[nr][nc]) continue;
            visited[nr][nc] = true;
            st.push({nr, nc});
        }
    }
    return order;
}

// 재귀 DFS: 진입 시 방문 표시, 재귀 깊이 최대 N × M
// - 기본 스택 8MB에서 250 × 250 빈 격자(깊이 62,500)는 비정상 종료, 큰 격자는 dfsStackOrder 사용
inline std::vector<std::pair<int, int>> dfsRecursiveOrder(const std::vector<std::string>& board, int sr, int sc) {
    std::vector<std::vector<bool>> visited(board.size(), std::vector<bool>(board[0].size()));
    std::vector<std::pair<int, int>> order;
    grid_dfs_detail::visit(board, visited, order, sr, sc);
    return order;
}
