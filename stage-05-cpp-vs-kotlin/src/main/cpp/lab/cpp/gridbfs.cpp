// 격자 최단 거리: (1, 1)에서 BFS, 시작 칸을 1로 센 (N, M)까지의 칸 수, 도달 불가는 -1
// 입력: N M, 길이 M의 문자열 N줄 ('1' 이동 가능, '0' 벽)
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<string> grid(n);
    for (auto& row : grid) cin >> row;
    vector<vector<int>> dist(n, vector<int>(m));
    const int dr[] = {-1, 1, 0, 0};
    const int dc[] = {0, 0, -1, 1};
    queue<pair<int, int>> q;
    if (grid[0][0] == '1') {
        dist[0][0] = 1;
        q.push({0, 0});
    }
    while (!q.empty()) {
        auto [r, c] = q.front();
        q.pop();
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
            if (grid[nr][nc] != '1' || dist[nr][nc] != 0) continue;
            dist[nr][nc] = dist[r][c] + 1;
            q.push({nr, nc});
        }
    }
    cout << (dist[n - 1][m - 1] == 0 ? -1 : dist[n - 1][m - 1]) << '\n';
}
