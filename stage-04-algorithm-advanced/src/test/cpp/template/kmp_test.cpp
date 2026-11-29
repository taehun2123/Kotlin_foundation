#include "template/kmp.hpp"

#include <cassert>

void figure10() {
    assert(failure("ABABAC") == (std::vector<int>{0, 0, 1, 2, 3, 0}));
    assert(kmpSearch("ABABABAC", "ABABAC") == (std::vector<int>{2}));
}

void overlap() {
    assert(kmpSearch("aaaa", "aa") == (std::vector<int>{0, 1, 2}));
    assert(kmpSearch("abc", "abcd").empty());
}

// 단순 비교 최악 형태, 텍스트 100만 글자
void worstCase() {
    std::string text = std::string(999'999, 'a') + "b";
    std::string pattern = std::string(499'999, 'a') + "b";
    assert(kmpSearch(text, pattern) == (std::vector<int>{500'000}));
    assert(kmpSearch(std::string(1'000'000, 'a'), std::string(500'000, 'a')).size() == 500'001);
}

int main() {
    figure10();
    overlap();
    worstCase();
}
