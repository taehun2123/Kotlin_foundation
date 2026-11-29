// 0x09 격자 BFS 최단 거리
// - board: 같은 길이 문자열 N개, '#'는 벽, 나머지 문자는 이동 가능 칸
// - starts: 시작 칸 목록, 2개 이상이면 다중 시작점 BFS
// - 반환: 칸별 최단 거리, 도달 불가 칸은 -1
// - 시간: O(N × M)
#pragma once
#include <queue>
#include <string>
#include <utility>
#include <vector>

inline std::vector<std::vector<int>> gridBfs(const std::vector<std::string>& board,
                                             const std::vector<std::pair<int, int>>& starts) {
    const int dr[4] = {1, 0, -1, 0};
    const int dc[4] = {0, 1, 0, -1};
    int n = board.size();
    int m = board[0].size();
    std::vector<std::vector<int>> dist(n, std::vector<int>(m, -1));
    std::queue<std::pair<int, int>> q;
    for (auto [r, c] : starts) {
        dist[r][c] = 0;
        q.push({r, c});
    }
    while (!q.empty()) {
        auto [r, c] = q.front();
        q.pop();
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
            if (board[nr][nc] == '#' || dist[nr][nc] != -1) continue;
            dist[nr][nc] = dist[r][c] + 1; // 큐에 넣을 때 방문 표시
            q.push({nr, nc});
        }
    }
    return dist;
}
