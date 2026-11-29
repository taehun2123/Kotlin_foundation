#include <bits/stdc++.h>
using namespace std;

// 가장 가까운 출구: S에서 시작하는 BFS, 큐에서 처음 추출한 E의 거리가 최단 거리
int dist[1000][1000];
int dr[4] = {1, 0, -1, 0};
int dc[4] = {0, 1, 0, -1};

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<string> board(n);
    for (auto& row : board) cin >> row;
    queue<pair<int, int>> q;
    for (int r = 0; r < n; r++) {
        fill(dist[r], dist[r] + m, -1);
        for (int c = 0; c < m; c++) {
            if (board[r][c] != 'S') continue;
            dist[r][c] = 0;
            q.push({r, c});
        }
    }
    while (!q.empty()) {
        auto [r, c] = q.front();
        q.pop();
        if (board[r][c] == 'E') {
            cout << dist[r][c] << '\n';
            return 0;
        }
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
            if (board[nr][nc] == '#' || dist[nr][nc] != -1) continue;
            dist[nr][nc] = dist[r][c] + 1;
            q.push({nr, nc});
        }
    }
    cout << -1 << '\n';
}
