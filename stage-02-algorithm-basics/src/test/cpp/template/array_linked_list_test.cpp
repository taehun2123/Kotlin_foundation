// array_linked_list.hpp 검증
#include "template/array_linked_list.hpp"

#include <cassert>

static void insertEraseTraverse() {
    ArrayLinkedList list(10);
    int a = list.insert(0, 1);  // 1
    int b = list.insert(a, 2);  // 1 2
    list.insert(b, 3);          // 1 2 3
    list.insert(a, 4);          // 1 4 2 3
    assert((list.values() == std::vector<int>{1, 4, 2, 3}));
    list.erase(b);
    assert((list.values() == std::vector<int>{1, 4, 3}));
    list.erase(a);
    assert((list.values() == std::vector<int>{4, 3}));
}

static void insertAfterDummyIsPushFront() {
    ArrayLinkedList list(5);
    for (int i = 0; i < 3; i++) list.insert(0, i);
    assert((list.values() == std::vector<int>{2, 1, 0}));
}

static void eraseLastThenInsert() {
    ArrayLinkedList list(5);
    int a = list.insert(0, 1);
    int b = list.insert(a, 2);
    list.erase(b);
    list.insert(a, 3);
    assert((list.values() == std::vector<int>{1, 3}));
    assert(list.nxt[list.unused - 1] == -1);
}

static void erasedAddressNotReused() {
    ArrayLinkedList list(10);
    std::vector<int> addrs;
    for (int i = 1; i <= 5; i++) addrs.push_back(list.insert(0, i));
    for (int i = 0; i < 3; i++) list.erase(addrs[i]);
    assert(list.unused == 6);
    assert((list.values() == std::vector<int>{5, 4}));
}

static void pushFront100k() {
    const int n = 100'000;
    ArrayLinkedList list(n);
    for (int i = 1; i <= n; i++) list.insert(0, i);
    auto values = list.values();
    assert(values.size() == n);
    assert(values.front() == n);
    assert(values.back() == 1);
}

int main() {
    insertEraseTraverse();
    insertAfterDummyIsPushFront();
    eraseLastThenInsert();
    erasedAddressNotReused();
    pushFront100k();
}
