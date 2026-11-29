// grid_bfs.hpp 검증
#include "template/grid_bfs.hpp"

#include <cassert>

using Grid = std::vector<std::vector<int>>;

static void singleStart() {
    auto dist = gridBfs({"...", ".#.", "..."}, {{0, 0}});
    assert((dist == Grid{{0, 1, 2}, {1, -1, 3}, {2, 3, 4}}));
}

static void lessonFigureGrid() {
    auto dist = gridBfs({"...#.", "##.#.", ".....", ".###."}, {{0, 0}});
    assert((dist == Grid{{0, 1, 2, -1, 8}, {-1, -1, 3, -1, 7}, {6, 5, 4, 5, 6}, {7, -1, -1, -1, 7}}));
}

static void unreachableIsMinusOne() {
    auto dist = gridBfs({".#."}, {{0, 0}});
    assert((dist == Grid{{0, -1, -1}}));
}

static void multipleStarts() {
    auto dist = gridBfs({"....."}, {{0, 0}, {0, 4}});
    assert((dist == Grid{{0, 1, 2, 1, 0}}));
}

static void emptyGrid1000() {
    const int n = 1000;
    auto dist = gridBfs(std::vector<std::string>(n, std::string(n, '.')), {{0, 0}});
    assert(dist[n - 1][n - 1] == 2 * (n - 1));
}

int main() {
    singleStart();
    lessonFigureGrid();
    unreachableIsMinusOne();
    multipleStarts();
    emptyGrid1000();
}
