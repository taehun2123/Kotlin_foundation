// backtracking.hpp 검증
#include "template/backtracking.hpp"

#include <algorithm>
#include <cassert>

using Lists = std::vector<std::vector<int>>;

static void permutationsLexicographic() {
    assert((permutations(3, 2) == Lists{{1, 2}, {1, 3}, {2, 1}, {2, 3}, {3, 1}, {3, 2}}));
}

static long long fact(int k) { return k <= 1 ? 1 : k * fact(k - 1); }

static void permutationCount() {
    for (int n = 1; n <= 7; n++)
        for (int m = 1; m <= n; m++) assert(permutations(n, m).size() == fact(n) / fact(n - m));
}

// n = m이면 std::next_permutation의 생성 순서와 같음
static void matchesNextPermutation() {
    std::vector<int> a = {1, 2, 3, 4};
    Lists expected;
    do expected.push_back(a);
    while (std::next_permutation(a.begin(), a.end()));
    assert(expected.size() == 24);
    assert(permutations(4, 4) == expected);
}

static void combinationsLexicographic() {
    assert((combinations(4, 2) == Lists{{1, 2}, {1, 3}, {1, 4}, {2, 3}, {2, 4}, {3, 4}}));
}

static long long choose(int n, int m) { return m == 0 || m == n ? 1 : choose(n - 1, m - 1) + choose(n - 1, m); }

static void combinationCount() {
    for (int n = 1; n <= 10; n++)
        for (int m = 1; m <= n; m++) assert(combinations(n, m).size() == choose(n, m));
}

int main() {
    permutationsLexicographic();
    permutationCount();
    matchesNextPermutation();
    combinationsLexicographic();
    combinationCount();
}
