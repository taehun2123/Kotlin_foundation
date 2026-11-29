#include <cassert>
#include <string>
#include <vector>

#include "template/hash_count.hpp"

int main() {
    auto cnt = frequency(std::vector<std::string>{"a", "b", "a", "c", "a"});
    assert(cnt.size() == 3);
    assert(cnt["a"] == 3 && cnt["b"] == 1 && cnt["c"] == 1);
    // count는 키를 추가하지 않음, operator[]는 없는 키를 0으로 추가
    assert(cnt.count("z") == 0 && cnt.size() == 3);
    assert(cnt["z"] == 0 && cnt.size() == 4);

    assert(first_repeated(std::vector<int>{3, 1, 4, 1, 5, 3}) == 1);
    assert(!first_repeated(std::vector<int>{1, 2, 3}).has_value());

    auto groups = group_anagrams({"eat", "tea", "tan", "ate", "nat", "bat"});
    assert((groups == std::vector<std::vector<std::string>>{{"eat", "tea", "ate"}, {"tan", "nat"}, {"bat"}}));
    assert(group_anagrams({}).empty());
    return 0;
}
