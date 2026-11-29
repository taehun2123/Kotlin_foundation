#include <algorithm>
#include <cassert>
#include <random>
#include <vector>

#include "template/binary_search.hpp"

int main() {
    std::vector<int> arr = {1, 3, 3, 3, 7};
    assert(lower_bound_index(arr, 3) == 1);
    assert(upper_bound_index(arr, 3) == 4);
    assert(upper_bound_index(arr, 3) - lower_bound_index(arr, 3) == 3);
    assert(lower_bound_index(arr, 0) == 0);
    assert(lower_bound_index(arr, 8) == 5);
    assert(lower_bound_index(arr, 4) == 4);
    assert(lower_bound_index({}, 1) == 0);

    // 무작위 정렬 배열에서 std::lower_bound, std::upper_bound 결과와 일치
    std::mt19937 rng(3);
    for (int t = 0; t < 200; t++) {
        std::vector<int> a(rng() % 30);
        for (int& x : a) x = static_cast<int>(rng() % 11) - 5;
        std::sort(a.begin(), a.end());
        int x = static_cast<int>(rng() % 15) - 7;
        assert(lower_bound_index(a, x) == std::lower_bound(a.begin(), a.end(), x) - a.begin());
        assert(upper_bound_index(a, x) == std::upper_bound(a.begin(), a.end(), x) - a.begin());
    }

    // 매개 변수 탐색: 제곱이 x 이하인 최댓값은 정수 제곱근
    const long long x = 2000000000000000000LL;
    assert(last_true(0, 3000000000LL, [&](long long v) { return v * v <= x; }) == 1414213562LL);
    assert(first_true(0, 100, [](long long v) { return v * v >= 100; }) == 10);
    assert(first_true(0, 100, [](long long) { return false; }) == 101);
    assert(last_true(0, 100, [](long long) { return false; }) == -1);
    return 0;
}
