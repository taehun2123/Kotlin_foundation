// brackets.hpp 검증
#include "template/brackets.hpp"

#include <cassert>

static void balancedStrings() {
    assert(isBalanced(""));
    assert(isBalanced("()"));
    assert(isBalanced("([]{})"));
    assert(isBalanced("a(b[c]d)e"));
}

static void unbalancedStrings() {
    assert(!isBalanced("(]"));    // 종류 불일치
    assert(!isBalanced("([)]"));  // 닫는 순서 불일치
    assert(!isBalanced(")("));    // 빈 스택에서 닫는 괄호
    assert(!isBalanced("(("));    // 남은 여는 괄호
}

static void nested100k() {
    std::string s = std::string(100'000, '(') + std::string(100'000, ')');
    assert(isBalanced(s));
    assert(!isBalanced(s + "("));
}

int main() {
    balancedStrings();
    unbalancedStrings();
    nested100k();
}
