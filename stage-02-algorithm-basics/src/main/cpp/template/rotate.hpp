// 0x0D 2차원 배열 시계 방향 90도 회전
// - N × M 배열 → M × N 배열, 원본 유지
// - 결과[r][c] = 원본[N - 1 - c][r]
// - 시간: O(N × M)
#pragma once
#include <vector>

inline std::vector<std::vector<int>> rotate90(const std::vector<std::vector<int>>& board) {
    int n = board.size();
    int m = board[0].size();
    std::vector<std::vector<int>> out(m, std::vector<int>(n));
    for (int r = 0; r < m; r++)
        for (int c = 0; c < n; c++) out[r][c] = board[n - 1 - c][r];
    return out;
}
