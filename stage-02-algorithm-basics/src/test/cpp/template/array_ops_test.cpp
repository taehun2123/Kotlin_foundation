// array_ops.hpp 검증
#include "template/array_ops.hpp"

#include <cassert>
#include <numeric>

static void insertAndErase() {
    int arr[10] = {};
    int len = 0;
    len = insertAt(arr, len, 0, 10);
    len = insertAt(arr, len, 1, 30);
    len = insertAt(arr, len, 1, 20);
    assert((std::vector<int>(arr, arr + len) == std::vector<int>{10, 20, 30}));
    len = eraseAt(arr, len, 0);
    assert((std::vector<int>(arr, arr + len) == std::vector<int>{20, 30}));
    len = insertAt(arr, len, len, 40);
    assert((std::vector<int>(arr, arr + len) == std::vector<int>{20, 30, 40}));
}

static void letterFrequency() {
    auto cnt = letterCounts("banana");
    assert(cnt['a' - 'a'] == 3);
    assert(cnt['b' - 'a'] == 1);
    assert(cnt['n' - 'a'] == 2);
    assert(std::accumulate(cnt.begin(), cnt.end(), 0) == 6);
}

static void negativeValuesUseOffset() {
    auto cnt = valueCounts({-3, 0, 3, -3}, 3);
    assert(cnt.size() == 7);
    assert(cnt[-3 + 3] == 2);
    assert(cnt[0 + 3] == 1);
    assert(cnt[3 + 3] == 1);
}

int main() {
    insertAndErase();
    letterFrequency();
    negativeValuesUseOffset();
}
