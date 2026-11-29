#include <cassert>
#include <climits>
#include <utility>
#include <vector>

#include "template/greedy.hpp"

// 완전 탐색 비교 기준: 정수 점 0~12의 부분집합 2^13개 전체 확인
static int brute(const std::vector<std::pair<int, int>>& iv) {
    const int points = 13;
    int best = INT_MAX;
    for (int mask = 0; mask < (1 << points); mask++) {
        bool all = true;
        for (const auto& [s, e] : iv) {
            bool hit = false;
            for (int p = s; p <= e; p++) hit = hit || (mask >> p & 1);
            all = all && hit;
        }
        if (all) best = std::min(best, __builtin_popcount(mask));
    }
    return best;
}

int main() {
    assert(min_stabbing_points({{1, 3}, {2, 5}, {4, 6}}) == 2);
    assert(min_stabbing_points({{1, 10}, {2, 3}, {4, 5}}) == 2);
    assert(min_stabbing_points({}) == 0);
    assert(min_stabbing_points({{-5, -5}}) == 1);

    // 작은 입력 전체에서 완전 탐색 결과와 비교
    unsigned seed = 11;
    for (int t = 0; t < 300; t++) {
        std::vector<std::pair<int, int>> iv;
        int n = t % 7;
        for (int i = 0; i < n; i++) {
            seed = seed * 1103515245u + 12345u;
            int s = static_cast<int>(seed >> 16) % 10;
            seed = seed * 1103515245u + 12345u;
            int len = static_cast<int>(seed >> 16) % 4;
            iv.push_back({s, s + len});
        }
        assert(min_stabbing_points(iv) == brute(iv));
    }
    return 0;
}
