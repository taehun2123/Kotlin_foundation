#include <algorithm>
#include <cassert>
#include <vector>

#include "template/dp.hpp"

int main() {
    // 동전 {1, 3, 4}로 6: 그리디(4 + 1 + 1, 3개)보다 DP(3 + 3, 2개)가 적음
    auto six = min_coins({1, 3, 4}, 6);
    assert(six.has_value());
    std::vector<int> path = *six;
    std::sort(path.begin(), path.end());
    assert((path == std::vector<int>{3, 3}));

    assert(min_coins({1, 3, 4}, 0)->empty());
    assert(!min_coins({5, 7}, 3).has_value());
    assert(min_coins({5, 7}, 24)->size() == 4);  // 5 + 5 + 7 + 7

    // 2차원 DP 경로 합
    std::vector<std::vector<int>> grid = {
        {1, 3, 1},
        {1, 5, 1},
        {4, 2, 1},
    };
    assert(max_path_sum(grid) == 1 + 3 + 5 + 2 + 1);
    assert(max_path_sum({{7}}) == 7);
    // 칸 값 10^9 × 칸 19개 = 1.9 × 10^10: long long 필요
    std::vector<std::vector<int>> wide(10, std::vector<int>(10, 1000000000));
    assert(max_path_sum(wide) == 19LL * 1000000000);
    return 0;
}
