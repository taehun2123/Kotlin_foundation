#include <algorithm>
#include <cassert>
#include <string>
#include <vector>

#include "template/multi_key_sort.hpp"

int main() {
    std::vector<Entry> entries = {
        {"kim", 3, 50},
        {"lee", 4, 90},
        {"park", 3, 40},
        {"choi", 3, 50},
    };
    std::vector<Entry> ranked = rank_entries(entries);
    std::vector<std::string> names;
    for (const Entry& e : ranked) names.push_back(e.name);
    assert((names == std::vector<std::string>{"lee", "park", "choi", "kim"}));

    // tuple 비교자와 if 비교자는 모든 쌍에서 같은 결과
    for (const Entry& a : entries) {
        for (const Entry& b : entries) assert(rank_less(a, b) == rank_less_tie(a, b));
    }
    // 비교자는 같은 원소에 false 반환: strict weak ordering 조건
    for (const Entry& a : entries) assert(!rank_less(a, a));
    return 0;
}
