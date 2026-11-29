// lab/cpp/gridbfs.cpp의 입출력을 scanf, printf로 바꾼 측정용 버전 (알고리즘 동일)
// macOS libc++의 cin >> string 해석 시간을 제외하기 위한 비교 대상
#include <bits/stdc++.h>
using namespace std;

int main() {
    int n, m;
    scanf("%d %d", &n, &m);
    vector<string> grid(n);
    vector<char> line(m + 1);
    for (auto& row : grid) {
        scanf("%s", line.data());
        row = line.data();
    }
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
    printf("%d\n", dist[n - 1][m - 1] == 0 ? -1 : dist[n - 1][m - 1]);
}
