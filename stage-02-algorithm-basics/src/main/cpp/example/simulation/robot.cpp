#include <bits/stdc++.h>
using namespace std;

// 로봇 이동: 방향 번호 0~3 = 북, 동, 남, 서 (시계 방향 순서)
const string DIRS = "NESW";
int dr[4] = {-1, 0, 1, 0};
int dc[4] = {0, 1, 0, -1};

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<string> board(n);
    for (auto& row : board) cin >> row;
    int r = 0, c = 0, d = 0;
    for (int i = 0; i < n; i++)
        for (int j = 0; j < m; j++) {
            size_t idx = DIRS.find(board[i][j]);
            if (idx == string::npos) continue;
            r = i;
            c = j;
            d = idx;
        }
    string cmds;
    cin >> cmds;
    for (char cmd : cmds) {
        if (cmd == 'L') {
            d = (d + 3) % 4; // (d - 1) % 4는 d = 0에서 -1
        } else if (cmd == 'R') {
            d = (d + 1) % 4;
        } else {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr < 0 || nr >= n || nc < 0 || nc >= m || board[nr][nc] == '#') continue;
            r = nr;
            c = nc;
        }
    }
    cout << r << ' ' << c << ' ' << DIRS[d] << '\n';
}
