// rotate.hpp 검증
#include "template/rotate.hpp"

#include <cassert>

using Board = std::vector<std::vector<int>>;

static void rotate2x3To3x2() {
    Board board = {{1, 2, 3}, {4, 5, 6}};
    assert((rotate90(board) == Board{{4, 1}, {5, 2}, {6, 3}}));
    assert((board == Board{{1, 2, 3}, {4, 5, 6}}));  // 원본 유지
}

static void fourRotationsIsIdentity() {
    Board board(3, std::vector<int>(4));
    for (int r = 0; r < 3; r++)
        for (int c = 0; c < 4; c++) board[r][c] = r * 4 + c;
    Board cur = board;
    for (int i = 0; i < 4; i++) cur = rotate90(cur);
    assert(cur == board);
}

static void twoRotationsIs180() {
    assert((rotate90(rotate90({{1, 2}, {3, 4}})) == Board{{4, 3}, {2, 1}}));
}

int main() {
    rotate2x3To3x2();
    fourRotationsIsIdentity();
    twoRotationsIs180();
}
