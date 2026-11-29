#include <cassert>
#include <string>
#include <vector>

#include "template/strings.hpp"

int main() {
    assert(is_palindrome("level"));
    assert(is_palindrome("abba"));
    assert(is_palindrome(""));
    assert(is_palindrome("a"));
    assert(!is_palindrome("ab"));

    auto cnt = letter_count("banana, BANANA");
    assert(cnt['a' - 'a'] == 3 && cnt['b' - 'a'] == 1 && cnt['n' - 'a'] == 2 && cnt['z' - 'a'] == 0);

    assert(run_length("aaabcc") == "a3b1c2");
    assert(run_length("") == "");
    assert(run_length("zzzzzzzzzzzz") == "z12");

    assert(count_occurrences("aaa", "aa") == 2);
    assert(count_occurrences("ababab", "aba") == 2);
    assert(count_occurrences("abc", "d") == 0);

    assert((split("a,,b", ',') == std::vector<std::string>{"a", "", "b"}));
    assert((split("", ',') == std::vector<std::string>{""}));
    assert((split("10:20:30", ':') == std::vector<std::string>{"10", "20", "30"}));
    return 0;
}
