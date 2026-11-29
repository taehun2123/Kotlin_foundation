#pragma once
#include <algorithm>
#include <climits>
#include <optional>
#include <vector>

// 1차원 DP: 금액 target을 만드는 최소 개수의 동전 목록, 불가능하면 std::nullopt
// d[x] = min(d[x - c] + 1), pre[x]에 마지막으로 사용한 동전 기록
inline std::optional<std::vector<int>> min_coins(const std::vector<int>& coins, int target) {
    const int inf = INT_MAX;
    std::vector<int> d(target + 1, inf), pre(target + 1);
    d[0] = 0;
    for (int x = 1; x <= target; x++) {
        for (int c : coins) {
            if (c <= x && d[x - c] != inf && d[x - c] + 1 < d[x]) {
                d[x] = d[x - c] + 1;
                pre[x] = c;
            }
        }
    }
    if (d[target] == inf) return std::nullopt;
    std::vector<int> path;
    for (int x = target; x > 0; x -= pre[x]) path.push_back(pre[x]);
    return path;
}

// 2차원 DP: 왼쪽 위에서 오른쪽 아래까지 오른쪽, 아래로만 이동할 때 경로 합 최댓값
// d[i][j] = grid[i][j] + max(d[i-1][j], d[i][j-1])
inline long long max_path_sum(const std::vector<std::vector<int>>& grid) {
    int n = static_cast<int>(grid.size()), m = static_cast<int>(grid[0].size());
    std::vector<std::vector<long long>> d(n, std::vector<long long>(m));
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < m; j++) {
            long long best = 0;
            if (i > 0 && j > 0) best = std::max(d[i - 1][j], d[i][j - 1]);
            else if (i > 0) best = d[i - 1][j];
            else if (j > 0) best = d[i][j - 1];
            d[i][j] = best + grid[i][j];
        }
    }
    return d[n - 1][m - 1];
}
