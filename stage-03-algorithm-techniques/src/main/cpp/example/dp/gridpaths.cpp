#include <bits/stdc++.h>
using namespace std;

const int MOD = 1000000007;

// 장애물 격자 경로 수: d[i][j] = d[i-1][j] + d[i][j-1], 장애물 칸은 0
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<string> board(n);
    for (auto& row : board) cin >> row;
    vector<vector<int>> d(n, vector<int>(m));
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < m; j++) {
            if (board[i][j] == '#') continue;
            if (i == 0 && j == 0) {
                d[i][j] = 1;
                continue;
            }
            int up = i > 0 ? d[i - 1][j] : 0;
            int left = j > 0 ? d[i][j - 1] : 0;
            // MOD 미만 두 값의 합 최대 2,000,000,012 <= INT_MAX: int 덧셈 후 나머지 연산
            d[i][j] = (up + left) % MOD;
        }
    }
    cout << d[n - 1][m - 1] << '\n';
}
