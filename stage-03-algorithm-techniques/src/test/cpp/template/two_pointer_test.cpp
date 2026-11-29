#include <algorithm>
#include <cassert>
#include <random>
#include <set>
#include <vector>

#include "template/two_pointer.hpp"

// O(N^2) 완전 탐색 비교 기준
static int brute_sum(const std::vector<int>& a, long long limit) {
    int best = 0;
    for (int l = 0; l < static_cast<int>(a.size()); l++) {
        long long s = 0;
        for (int r = l; r < static_cast<int>(a.size()); r++) {
            s += a[r];
            if (s <= limit) best = std::max(best, r - l + 1);
        }
    }
    return best;
}

static int brute_distinct(const std::vector<int>& a) {
    int best = 0;
    for (int l = 0; l < static_cast<int>(a.size()); l++) {
        std::set<int> seen;
        for (int r = l; r < static_cast<int>(a.size()) && seen.insert(a[r]).second; r++) best = std::max(best, r - l + 1);
    }
    return best;
}

int main() {
    assert(longest_with_sum_at_most({2, 1, 3, 1, 1, 5}, 5) == 3);
    assert(longest_with_sum_at_most({}, 5) == 0);
    assert(longest_with_sum_at_most({1, 2}, -1) == 0);
    assert(longest_distinct({1, 2, 1, 3, 4, 3}) == 4);
    assert(longest_distinct({}) == 0);

    std::mt19937 rng(5);
    for (int t = 0; t < 300; t++) {
        std::vector<int> a(rng() % 20);
        for (int& x : a) x = static_cast<int>(rng() % 6);
        long long limit = static_cast<long long>(rng() % 15);
        assert(longest_with_sum_at_most(a, limit) == brute_sum(a, limit));
        assert(longest_distinct(a) == brute_distinct(a));
    }
    return 0;
}
