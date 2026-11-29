#include "template/priority_queues.hpp"

#include <cassert>

// 내부 배열 조회용: priority_queue의 protected 멤버 c 접근
struct InspectMinHeap : MinHeap {
    const std::vector<int>& raw() const { return c; }
};

// 그림 02 최소 힙 배열 상태 5단계
void figure02() {
    InspectMinHeap pq;
    std::vector<std::vector<int>> states;
    for (int x : {5, 1, 4, 2, 3}) {
        pq.push(x);
        states.push_back(pq.raw());
    }
    std::vector<std::vector<int>> expected{{5}, {1, 5}, {1, 5, 4}, {1, 2, 4, 5}, {1, 2, 4, 5, 3}};
    assert(states == expected);
    assert(drain(static_cast<MinHeap&>(pq)) == (std::vector<int>{1, 2, 3, 4, 5}));
}

// 기본 생성자는 최대 힙
void maxHeap() {
    MaxHeap pq;
    for (int x : {10, 2, 5, 9, -3}) pq.push(x);
    assert(pq.top() == 10);
    assert(drain(pq) == (std::vector<int>{10, 9, 5, 2, -3}));
}

// 다중 기준: 우선순위 내림차순, 같으면 도착 순서 오름차순
void multiKey() {
    TaskHeap pq;
    pq.push({3, 1});
    pq.push({5, 2});
    pq.push({3, 3});
    pq.push({5, 4});
    std::vector<int> order;
    for (auto [priority, arrival] : drain(pq)) order.push_back(arrival);
    assert(order == (std::vector<int>{2, 4, 1, 3}));
}

int main() {
    figure02();
    maxHeap();
    multiKey();
}
