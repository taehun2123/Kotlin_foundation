// 창고 순회: 비트 DP 외판원 순회, 순회 불가면 -1
#include <bits/stdc++.h>
using namespace std;

const int INF = 1e9;
int cost[16][16];
int dp[1 << 16][16];  // 4,194,304바이트

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    for (int i = 0; i < n; i++)
        for (int j = 0; j < n; j++) cin >> cost[i][j];
    const int full = (1 << n) - 1;
    for (int mask = 0; mask <= full; mask++) fill(dp[mask], dp[mask] + n, INF);
    dp[1][0] = 0;  // 1번 창고 = 0번 정점
    for (int mask = 1; mask <= full; mask++) {
        if ((mask & 1) == 0) continue;
        for (int cur = 0; cur < n; cur++) {
            if (dp[mask][cur] == INF) continue;
            for (int nxt = 0; nxt < n; nxt++) {
                if ((mask & (1 << nxt)) != 0 || cost[cur][nxt] == 0) continue;
                int& target = dp[mask | (1 << nxt)][nxt];
                target = min(target, dp[mask][cur] + cost[cur][nxt]);
            }
        }
    }
    int best = INF;
    for (int last = 1; last < n; last++)
        if (dp[full][last] != INF && cost[last][0] != 0) best = min(best, dp[full][last] + cost[last][0]);
    cout << (best == INF ? -1 : best) << '\n';
}
