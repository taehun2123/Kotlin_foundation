// int_queue.hpp 검증
#include "template/int_queue.hpp"

#include <cassert>

static void firstInFirstOut() {
    IntQueue q(10);
    q.push(1);
    q.push(2);
    q.push(3);
    assert(q.pop() == 1);
    q.push(4);
    assert(q.front() == 2);
    assert(q.back() == 4);
    assert(q.size() == 3);
    assert(q.pop() == 2);
    assert(q.pop() == 3);
    assert(q.pop() == 4);
    assert(q.empty());
}

static void emptyQueueThrows() {
    IntQueue q(1);
    int thrown = 0;
    try { q.pop(); } catch (const std::out_of_range&) { thrown++; }
    try { q.front(); } catch (const std::out_of_range&) { thrown++; }
    try { q.back(); } catch (const std::out_of_range&) { thrown++; }
    assert(thrown == 3);
}

int main() {
    firstInFirstOut();
    emptyQueueThrows();
}
