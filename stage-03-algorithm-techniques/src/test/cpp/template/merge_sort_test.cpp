#include <algorithm>
#include <cassert>
#include <random>
#include <vector>

#include "template/merge_sort.hpp"

int main() {
    // 정렬된 두 배열 병합
    assert((merge_sorted({1, 3, 5}, {2, 3, 7}) == std::vector<int>{1, 2, 3, 3, 5, 7}));
    assert((merge_sorted({}, {4}) == std::vector<int>{4}));

    // 무작위 20개 배열을 std::sort 결과와 비교
    std::mt19937 rng(1);
    std::uniform_int_distribution<int> dist(-1000000000, 1000000000);
    for (int t = 1; t <= 20; t++) {
        std::vector<int> arr(1000 + t);
        for (int& x : arr) x = dist(rng);
        std::vector<int> expected = arr;
        std::sort(expected.begin(), expected.end());
        merge_sort(arr);
        assert(arr == expected);
    }

    // 복사 횟수: 원소 2^k개는 k단계 × 2^k개
    std::vector<int> eight = {5, 2, 8, 1, 9, 3, 7, 4};
    assert(merge_sort(eight) == 24);
    std::vector<int> sixteen(16);
    for (int i = 0; i < 16; i++) sixteen[i] = 16 - i;
    assert(merge_sort(sixteen) == 64);

    // 빈 배열, 원소 1개
    std::vector<int> empty;
    assert(merge_sort(empty) == 0 && empty.empty());
    std::vector<int> one = {7};
    assert(merge_sort(one) == 0 && one[0] == 7);

    // 원소 10만 개 역순 입력
    std::vector<int> big(100000);
    for (int i = 0; i < 100000; i++) big[i] = 100000 - i;
    merge_sort(big);
    assert(std::is_sorted(big.begin(), big.end()));
    return 0;
}
