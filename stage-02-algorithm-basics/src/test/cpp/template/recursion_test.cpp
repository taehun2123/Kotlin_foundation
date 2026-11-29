// recursion.hpp 검증
#include "template/recursion.hpp"

#include <cassert>
#include <random>
#include <stack>

static void powModValues() {
    assert(powMod(2, 10, 1000) == 24);
    long long exps[] = {0, 1, 2, 5, 10};
    long long expected[] = {1, 2, 4, 32, 24};
    for (int i = 0; i < 5; i++) assert(powMod(2, exps[i], 1000) == expected[i]);
    assert(powMod(5, 0, 1) == 0);
    assert(powMod(7, 0, 13) == 1);
}

// 반복 곱셈 결과와 1,000회 비교
static void powModMatchesLoop() {
    std::mt19937 rng(42);
    std::uniform_int_distribution<long long> big(1, 2'147'483'647), exp(0, 2000);
    for (int t = 0; t < 1000; t++) {
        long long a = big(rng), b = exp(rng), m = big(rng);
        long long naive = 1 % m;
        for (long long i = 0; i < b; i++) naive = naive * (a % m) % m;
        assert(powMod(a, b, m) == naive);
    }
}

static void hanoiMoves() {
    using Moves = std::vector<std::pair<int, int>>;
    assert((hanoi(1) == Moves{{1, 3}}));
    assert((hanoi(2) == Moves{{1, 2}, {1, 3}, {2, 3}}));
    assert((hanoi(3) == Moves{{1, 3}, {1, 2}, {3, 2}, {1, 3}, {2, 1}, {2, 3}, {1, 3}}));
    for (int n = 1; n <= 15; n++) assert(hanoi(n).size() == (1u << n) - 1);
}

// 큰 원판을 작은 원판 위에 올리지 않는지 검사
static void hanoiRule() {
    const int n = 10;
    std::stack<int> pegs[4];
    for (int disk = n; disk >= 1; disk--) pegs[1].push(disk);
    for (auto [from, to] : hanoi(n)) {
        int disk = pegs[from].top();
        pegs[from].pop();
        assert(pegs[to].empty() || pegs[to].top() > disk);
        pegs[to].push(disk);
    }
    assert(pegs[3].size() == n && pegs[1].empty() && pegs[2].empty());
}

int main() {
    powModValues();
    powModMatchesLoop();
    hanoiMoves();
    hanoiRule();
}
