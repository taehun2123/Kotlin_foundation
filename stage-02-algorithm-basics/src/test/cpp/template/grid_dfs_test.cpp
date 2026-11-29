// grid_dfs.hpp 검증
#include "template/grid_bfs.hpp"
#include "template/grid_dfs.hpp"

#include <algorithm>
#include <cassert>

using Cells = std::vector<std::pair<int, int>>;

static const std::vector<std::string> board = {"...", ".#.", "..."};

static Cells sorted(Cells v) {
    std::sort(v.begin(), v.end());
    return v;
}

static void sameCellSetAsBfs() {
    Cells bfsCells;
    auto dist = gridBfs(board, {{0, 0}});
    for (int r = 0; r < 3; r++)
        for (int c = 0; c < 3; c++)
            if (dist[r][c] >= 0) bfsCells.push_back({r, c});
    assert(bfsCells.size() == 8);
    assert(sorted(dfsStackOrder(board, 0, 0)) == bfsCells);
    assert(sorted(dfsRecursiveOrder(board, 0, 0)) == bfsCells);
}

static void stackOrder() {
    Cells expected = {{0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 2}, {2, 1}, {2, 0}, {1, 0}};
    assert(dfsStackOrder(board, 0, 0) == expected);
}

static void recursiveOrder() {
    Cells expected = {{0, 0}, {1, 0}, {2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {0, 1}};
    assert(dfsRecursiveOrder(board, 0, 0) == expected);
}

static void stackAndRecursiveMayDiffer() {
    std::vector<std::string> grid = {"..", ".."};
    assert((dfsStackOrder(grid, 0, 0) == Cells{{0, 0}, {0, 1}, {1, 1}, {1, 0}}));
    assert((dfsRecursiveOrder(grid, 0, 0) == Cells{{0, 0}, {1, 0}, {1, 1}, {0, 1}}));
}

// 재귀 깊이 40,000: 기본 스택 8MB에서 정상 종료 (250 × 250은 macOS에서 비정상 종료 확인)
static void recursive200x200() {
    const int n = 200;
    auto order = dfsRecursiveOrder(std::vector<std::string>(n, std::string(n, '.')), 0, 0);
    assert(order.size() == n * n);
}

int main() {
    sameCellSetAsBfs();
    stackOrder();
    recursiveOrder();
    stackAndRecursiveMayDiffer();
    recursive200x200();
}
