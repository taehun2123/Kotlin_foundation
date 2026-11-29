#include <algorithm>
#include <cassert>
#include <random>
#include <vector>

#include "template/quick_sort.hpp"

int main() {
    // 값 범위가 좁은 무작위 20개 배열: 같은 값이 많은 입력
    std::mt19937 rng(2);
    std::uniform_int_distribution<int> dist(0, 10);
    for (int t = 1; t <= 20; t++) {
        std::vector<int> arr(1000 + t);
        for (int& x : arr) x = dist(rng);
        std::vector<int> expected = arr;
        std::sort(expected.begin(), expected.end());
        quick_sort(arr);
        assert(arr == expected);
    }

    // 같은 값 10만 개, 정렬된 10만 개: 가운데 피벗과 같은 값 정지 규칙으로 재귀 깊이 log N 유지
    std::vector<int> same(100000, 7);
    quick_sort(same);
    assert(std::all_of(same.begin(), same.end(), [](int x) { return x == 7; }));
    std::vector<int> sorted(100000);
    for (int i = 0; i < 100000; i++) sorted[i] = i;
    quick_sort(sorted);
    for (int i = 0; i < 100000; i++) assert(sorted[i] == i);

    // 빈 배열, 원소 1개, 원소 2개 역순
    std::vector<int> empty;
    quick_sort(empty);
    assert(empty.empty());
    std::vector<int> two = {2, 1};
    quick_sort(two);
    assert((two == std::vector<int>{1, 2}));
    return 0;
}
