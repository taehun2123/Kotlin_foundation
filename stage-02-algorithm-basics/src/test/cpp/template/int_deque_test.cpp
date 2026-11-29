// int_deque.hpp 검증
#include "template/int_deque.hpp"

#include <cassert>

static void pushPopBothEnds() {
    IntDeque dq(5);
    dq.pushBack(1);   // 1
    dq.pushFront(2);  // 2 1
    dq.pushBack(3);   // 2 1 3
    dq.pushFront(4);  // 4 2 1 3
    assert(dq.front() == 4);
    assert(dq.back() == 3);
    assert(dq.size() == 4);
    assert(dq.popBack() == 3);
    assert(dq.popFront() == 4);
    assert(dq.popFront() == 2);
    assert(dq.popFront() == 1);
    assert(dq.empty());
}

static void capacityPushesToOneSide() {
    IntDeque dq(3);
    for (int i = 0; i < 3; i++) dq.pushFront(i);
    for (int expected : {2, 1, 0}) assert(dq.popFront() == expected);
    for (int i = 0; i < 3; i++) dq.pushBack(i);
    for (int expected : {2, 1, 0}) assert(dq.popBack() == expected);
}

static void emptyDequeThrows() {
    IntDeque dq(1);
    int thrown = 0;
    try { dq.popFront(); } catch (const std::out_of_range&) { thrown++; }
    try { dq.popBack(); } catch (const std::out_of_range&) { thrown++; }
    assert(thrown == 2);
}

int main() {
    pushPopBothEnds();
    capacityPushesToOneSide();
    emptyDequeThrows();
}
