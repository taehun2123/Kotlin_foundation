#include <bitset>
#include <cassert>
#include <vector>

#include "template/bitmask.hpp"

int main() {
    // 0b1011 = {0, 1, 3}
    assert((members_of(0b1011, 4) == std::vector<int>{0, 1, 3}));
    assert(members_of(0, 3).empty());

    std::vector<long long> sums = subset_sums({1, 2, 4});
    assert(sums.size() == 8);
    for (int mask = 0; mask < 8; mask++) assert(sums[mask] == mask);  // 원소가 2의 거듭제곱이면 합 = 마스크
    assert(subset_sums({}).size() == 1);

    // 부분 마스크: 0b101의 부분 마스크 4개를 큰 값부터
    assert((submasks(0b101) == std::vector<int>{0b101, 0b100, 0b001, 0}));
    assert((submasks(0) == std::vector<int>{0}));
    // 비트 k개인 마스크의 부분 마스크는 2^k개
    assert(submasks(0b110110).size() == 16);

    // 켜진 비트 수: 표준 std::bitset, GCC와 Clang 내장 함수 결과 일치
    assert(std::bitset<32>(0b1011).count() == 3);
    assert(__builtin_popcount(0b1011) == 3);
    return 0;
}
