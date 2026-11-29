#include <cassert>
#include <stdexcept>

#include "template/dynamic_array.hpp"

int main() {
    // 2배 증가 용량과 복사 횟수
    IntDynamicArray a;
    for (int i = 0; i < 5; i++) a.push_back(i * 10);
    assert(a.size() == 5);
    assert(a.capacity() == 8);
    assert(a.copy_count() == 1 + 2 + 4);
    assert(a.at(4) == 40);

    // 2배 증가 분할 상환 O(1): 원소 100만 개, 용량 2^20, 복사 합계 2^20 - 1 < 2N
    const int n = 1000000;
    IntDynamicArray big;
    for (int i = 0; i < n; i++) big.push_back(i);
    assert(big.capacity() == (1u << 20));
    assert(big.copy_count() == (1LL << 20) - 1);
    assert(big.copy_count() < 2LL * n);

    // 1칸 증가 복사 횟수 N(N - 1) ÷ 2
    const int m = 1000;
    IntDynamicArray slow(1, [](std::size_t c) { return c + 1; });
    for (int i = 0; i < m; i++) slow.push_back(i);
    assert(slow.copy_count() == 1LL * m * (m - 1) / 2);

    // 범위 밖 접근과 빈 배열 삭제
    IntDynamicArray e;
    bool thrown = false;
    try {
        e.pop_back();
    } catch (const std::out_of_range&) {
        thrown = true;
    }
    assert(thrown);
    e.push_back(1);
    thrown = false;
    try {
        e.at(1);
    } catch (const std::out_of_range&) {
        thrown = true;
    }
    assert(thrown);
    assert(e.pop_back() == 1 && e.size() == 0);
    return 0;
}
