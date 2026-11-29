#include "template/bit_dp.hpp"

#include <cassert>

void figure12() {
    std::vector<std::vector<int>> cost{{0, 2, 9, 0}, {1, 0, 6, 4}, {0, 7, 0, 8}, {6, 3, 0, 0}};
    assert(tsp(cost) == 21);
}

void twoVertices() {
    assert(tsp({{0, 5}, {7, 0}}) == 12);
    assert(tsp({{0, 5}, {0, 0}}) == -1);  // 복귀 간선 없음
}

// 모든 간선 비용 1이면 순회 비용 = 정점 수
void sixteen() {
    std::vector<std::vector<int>> cost(16, std::vector<int>(16, 1));
    for (int i = 0; i < 16; i++) cost[i][i] = 0;
    assert(tsp(cost) == 16);
}

int main() {
    figure12();
    twoVertices();
    sixteen();
}
