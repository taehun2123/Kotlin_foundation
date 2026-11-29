// 도시 간 최단 경로: 플로이드 1회 후 질의마다 nxt 표로 경로 복원
#include <bits/stdc++.h>
using namespace std;

const long long INF = LLONG_MAX / 4;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<vector<long long>> d(n + 1, vector<long long>(n + 1, INF));
    vector<vector<int>> nxt(n + 1, vector<int>(n + 1));
    for (int i = 1; i <= n; i++) {
        d[i][i] = 0;
        nxt[i][i] = i;
    }
    while (m--) {
        int u, v, w;
        cin >> u >> v >> w;
        if (w < d[u][v]) {  // 같은 도시 쌍 도로는 최소 비용만 저장
            d[u][v] = w;
            nxt[u][v] = v;
        }
    }
    for (int k = 1; k <= n; k++)
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= n; j++)
                if (d[i][k] + d[k][j] < d[i][j]) {
                    d[i][j] = d[i][k] + d[k][j];
                    nxt[i][j] = nxt[i][k];
                }

    int q;
    cin >> q;
    while (q--) {
        int a, b;
        cin >> a >> b;
        if (d[a][b] == INF) {
            cout << -1 << '\n';
            continue;
        }
        vector<int> path{a};
        for (int cur = a; cur != b;) {
            cur = nxt[cur][b];
            path.push_back(cur);
        }
        cout << d[a][b] << ' ' << path.size();
        for (int v : path) cout << ' ' << v;
        cout << '\n';
    }
}
