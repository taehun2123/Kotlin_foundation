// 우선순위 큐 비교자
// - std::priority_queue 기본 순서: 큰 값 우선(최대 힙)
// - 비교자 cmp(a, b)가 true이면 a가 b보다 나중에 추출
#pragma once
#include <functional>
#include <queue>
#include <utility>
#include <vector>

using MaxHeap = std::priority_queue<int>;
using MinHeap = std::priority_queue<int, std::vector<int>, std::greater<int>>;

// 원소 {우선순위, 도착 순서}: 우선순위 큰 값 우선, 같으면 도착 순서 작은 값 우선
struct TaskOrder {
    bool operator()(const std::pair<int, int>& a, const std::pair<int, int>& b) const {
        if (a.first != b.first) return a.first < b.first;
        return a.second > b.second;
    }
};

using TaskHeap = std::priority_queue<std::pair<int, int>, std::vector<std::pair<int, int>>, TaskOrder>;

// 큐를 비우며 추출 순서 반환, priority_queue는 반복자가 없으므로 top과 pop 반복
template <class PQ>
inline std::vector<typename PQ::value_type> drain(PQ pq) {
    std::vector<typename PQ::value_type> out;
    while (!pq.empty()) {
        out.push_back(pq.top());
        pq.pop();
    }
    return out;
}
