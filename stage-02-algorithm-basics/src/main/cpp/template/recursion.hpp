// 0x0B 재귀
// - powMod: a^b mod m, 깊이와 시간 O(log b)
// - hanoi: 하노이 탑 이동 목록, 길이 2^n - 1
#pragma once
#include <utility>
#include <vector>

// m ≤ 2^31 - 1: 나머지끼리의 곱이 long long 범위 안
inline long long powMod(long long a, long long b, long long m) {
    if (b == 0) return 1 % m; // m = 1이면 0
    long long half = powMod(a, b / 2, m);
    long long sq = half * half % m;
    return b % 2 == 0 ? sq : sq * (a % m) % m;
}

namespace recursion_detail {
inline void moveDisks(int from, int to, int k, std::vector<std::pair<int, int>>& moves) {
    if (k == 0) return;
    int via = 6 - from - to; // 기둥 번호 합 1 + 2 + 3 = 6
    moveDisks(from, via, k - 1, moves);
    moves.push_back({from, to});
    moveDisks(via, to, k - 1, moves);
}
}  // namespace recursion_detail

// 원판 n개를 1번 기둥에서 3번 기둥으로 이동, 원소 (from, to)는 맨 위 원판 1개 이동
inline std::vector<std::pair<int, int>> hanoi(int n) {
    std::vector<std::pair<int, int>> moves;
    recursion_detail::moveDisks(1, 3, n, moves);
    return moves;
}
