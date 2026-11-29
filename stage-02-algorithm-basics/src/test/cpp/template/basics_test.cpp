// basics.hpp 검증
#include "template/basics.hpp"

#include <cassert>
#include <climits>

static void sumAllUsesLongLong() {
    std::vector<int> v(3, 1'000'000'000);
    assert(sumAll(v) == 3'000'000'000LL);
    assert(sumAll({INT_MAX, INT_MAX}) == 2LL * INT_MAX);
    assert(sumAll({}) == 0);
}

static void nearlyEqualWithEps() {
    assert(0.1 + 0.2 != 0.3);
    assert(nearlyEqual(0.1 + 0.2, 0.3));
    assert(!nearlyEqual(1.0, 1.001));
}

static void sortRecordsByScoreThenName() {
    std::vector<std::pair<int, std::string>> v = {{80, "kim"}, {95, "lee"}, {80, "ahn"}, {100, "park"}};
    sortRecords(v);
    std::vector<std::pair<int, std::string>> expected = {{100, "park"}, {95, "lee"}, {80, "ahn"}, {80, "kim"}};
    assert(v == expected);
}

int main() {
    sumAllUsesLongLong();
    nearlyEqualWithEps();
    sortRecordsByScoreThenName();
}
