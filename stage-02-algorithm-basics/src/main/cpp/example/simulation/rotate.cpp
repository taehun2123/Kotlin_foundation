#include <bits/stdc++.h>
using namespace std;

// 격자 회전: 4회 회전하면 원래 상태이므로 K % 4회만 회전
vector<string> rotate90(const vector<string>& board) {
    int n = board.size();
    int m = board[0].size();
    vector<string> out(m, string(n, ' '));
    for (int r = 0; r < m; r++)
        for (int c = 0; c < n; c++) out[r][c] = board[n - 1 - c][r];
    return out;
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m, k;
    cin >> n >> m >> k;
    vector<string> board(n);
    for (auto& row : board) cin >> row;
    for (int i = 0; i < k % 4; i++) board = rotate90(board);
    for (const auto& row : board) cout << row << '\n';
}
