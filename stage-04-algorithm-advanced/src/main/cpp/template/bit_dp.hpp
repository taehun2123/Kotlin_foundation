// 비트 DP 소형 외판원 순회
// - 입력: 비용 행렬, 정점 수 2 이상 16 이하, i != j인데 cost[i][j] = 0이면 이동 불가
// - 반환: 0번에서 출발해 모든 정점을 1회 방문하고 0번으로 복귀하는 최소 비용, 불가능하면 -1
// - 상태 dp[mask][cur]: 방문 집합 mask, 현재 정점 cur, O(2^n × n^2)
#pragma once
#include <algorithm>
#include <vector>

inline int tsp(const std::vector<std::vector<int>>& cost) {
    const int n = cost.size();
    const int full = (1 << n) - 1;
    const int inf = 1e9;  // inf + 비용 합도 int 범위 안
    std::vector<std::vector<int>> dp(1 << n, std::vector<int>(n, inf));
    dp[1][0] = 0;
    for (int mask = 1; mask <= full; mask++) {
        if ((mask & 1) == 0) continue;
        for (int cur = 0; cur < n; cur++) {
            int base = dp[mask][cur];
            if (base == inf) continue;
            for (int nxt = 0; nxt < n; nxt++) {
                if ((mask & (1 << nxt)) != 0 || cost[cur][nxt] == 0) continue;
                int nextMask = mask | (1 << nxt);
                dp[nextMask][nxt] = std::min(dp[nextMask][nxt], base + cost[cur][nxt]);
            }
        }
    }
    int best = inf;
    for (int last = 1; last < n; last++) {
        if (dp[full][last] == inf || cost[last][0] == 0) continue;
        best = std::min(best, dp[full][last] + cost[last][0]);
    }
    return best == inf ? -1 : best;
}
