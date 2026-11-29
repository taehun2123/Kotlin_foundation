// 0x05 배열 기반 스택
// - push, pop, top: O(1)
// - 빈 스택 pop, top: std::out_of_range 예외 (std::stack은 정의되지 않은 동작)
#pragma once
#include <stdexcept>
#include <vector>

struct IntStack {
    std::vector<int> dat;
    int pos = 0; // 다음 원소를 넣을 인덱스 = 원소 수

    explicit IntStack(int capacity) : dat(capacity) {}

    int size() const { return pos; }
    bool empty() const { return pos == 0; }

    void push(int x) { dat[pos++] = x; }

    int pop() {
        if (pos == 0) throw std::out_of_range("빈 스택");
        return dat[--pos];
    }

    int top() const {
        if (pos == 0) throw std::out_of_range("빈 스택");
        return dat[pos - 1];
    }
};
