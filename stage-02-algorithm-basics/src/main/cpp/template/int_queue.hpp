// 0x06 배열 기반 큐
// - push, pop, front, back: O(1)
// - capacity: 전체 push 횟수 상한, pop한 칸은 재사용하지 않음
// - 빈 큐 pop, front, back: std::out_of_range 예외
#pragma once
#include <stdexcept>
#include <vector>

struct IntQueue {
    std::vector<int> dat;
    int head = 0; // 맨 앞 원소 인덱스
    int tail = 0; // 다음 원소를 넣을 인덱스

    explicit IntQueue(int capacity) : dat(capacity) {}

    int size() const { return tail - head; }
    bool empty() const { return head == tail; }

    void push(int x) { dat[tail++] = x; }

    int pop() {
        if (empty()) throw std::out_of_range("빈 큐");
        return dat[head++];
    }

    int front() const {
        if (empty()) throw std::out_of_range("빈 큐");
        return dat[head];
    }

    int back() const {
        if (empty()) throw std::out_of_range("빈 큐");
        return dat[tail - 1];
    }
};
