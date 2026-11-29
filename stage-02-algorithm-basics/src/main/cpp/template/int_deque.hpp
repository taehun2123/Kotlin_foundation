// 0x07 배열 기반 덱
// - 양쪽 push, pop: O(1)
// - capacity: 한쪽 방향 push 횟수 상한, head와 tail은 배열 가운데에서 시작
// - 빈 덱 pop, front, back: std::out_of_range 예외
#pragma once
#include <stdexcept>
#include <vector>

struct IntDeque {
    std::vector<int> dat;
    int head; // 맨 앞 원소 인덱스
    int tail; // 맨 뒤 원소 다음 인덱스

    explicit IntDeque(int capacity) : dat(2 * capacity + 1), head(capacity), tail(capacity) {}

    int size() const { return tail - head; }
    bool empty() const { return head == tail; }

    void pushFront(int x) { dat[--head] = x; }
    void pushBack(int x) { dat[tail++] = x; }

    int popFront() {
        if (empty()) throw std::out_of_range("빈 덱");
        return dat[head++];
    }

    int popBack() {
        if (empty()) throw std::out_of_range("빈 덱");
        return dat[--tail];
    }

    int front() const {
        if (empty()) throw std::out_of_range("빈 덱");
        return dat[head];
    }

    int back() const {
        if (empty()) throw std::out_of_range("빈 덱");
        return dat[tail - 1];
    }
};
