// int_stack.hpp 검증
#include "template/int_stack.hpp"

#include <cassert>

static void lastInFirstOut() {
    IntStack st(5);
    st.push(1);
    st.push(2);
    st.push(3);
    assert(st.pop() == 3);
    st.push(4);
    assert(st.top() == 4);
    assert(st.size() == 3);
    assert(st.pop() == 4);
    assert(st.pop() == 2);
    assert(st.pop() == 1);
    assert(st.empty());
}

static void emptyStackThrows() {
    IntStack st(1);
    int thrown = 0;
    try { st.pop(); } catch (const std::out_of_range&) { thrown++; }
    try { st.top(); } catch (const std::out_of_range&) { thrown++; }
    assert(thrown == 2);
}

int main() {
    lastInFirstOut();
    emptyStackThrows();
}
