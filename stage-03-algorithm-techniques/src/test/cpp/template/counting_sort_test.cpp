#include <algorithm>
#include <cassert>
#include <random>
#include <vector>

#include "template/counting_sort.hpp"

int main() {
    // 음수 포함 범위 [-3, 5]
    assert((counting_sort({2, -3, 5, 0, -3}, -3, 5) == std::vector<int>{-3, -3, 0, 2, 5}));
    assert(counting_sort({}, 0, 0).empty());

    // 기수 정렬: 0 이상 무작위 5,000개를 std::sort 결과와 비교
    std::mt19937 rng(7);
    std::uniform_int_distribution<int> dist(0, 1000000000);
    std::vector<int> arr(5000);
    for (int& x : arr) x = dist(rng);
    std::vector<int> expected = arr;
    std::sort(expected.begin(), expected.end());
    assert(radix_sort(arr) == expected);
    assert(radix_sort({}).empty());
    assert((radix_sort({0, 0}) == std::vector<int>{0, 0}));
    assert((radix_sort({170, 45, 75, 90, 802, 24, 2, 66}) == std::vector<int>{2, 24, 45, 66, 75, 90, 170, 802}));
    return 0;
}
