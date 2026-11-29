#include <bits/stdc++.h>
using namespace std;

// 호수 개수: 테두리에 닿지 않는 물('.') 영역 수
// - 탐색 방식: 스택 DFS, 재귀 DFS는 깊이 최대 N × M = 90,000으로 기본 스택 8MB에서 비정상 종료
int n, m;
string board[300];
bool visited[300][300];
int dr[4] = {1, 0, -1, 0};
int dc[4] = {0, 1, 0, -1};

// (sr, sc)가 속한 물 영역 방문, 테두리 칸 포함 여부 반환
bool touchesBorder(int sr, int sc) {
    bool border = false;
    stack<pair<int, int>> st;
    visited[sr][sc] = true;
    st.push({sr, sc});
    while (!st.empty()) {
        auto [r, c] = st.top();
        st.pop();
        if (r == 0 || c == 0 || r == n - 1 || c == m - 1) border = true;
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
            if (board[nr][nc] != '.' || visited[nr][nc]) continue;
            visited[nr][nc] = true;
            st.push({nr, nc});
        }
    }
    return border;
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    cin >> n >> m;
    for (int r = 0; r < n; r++) cin >> board[r];
    int lakes = 0;
    for (int r = 0; r < n; r++)
        for (int c = 0; c < m; c++) {
            if (board[r][c] != '.' || visited[r][c]) continue;
            if (!touchesBorder(r, c)) lakes++;
        }
    cout << lakes << '\n';
}
