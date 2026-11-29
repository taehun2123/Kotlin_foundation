#include "template/set_neighbors.hpp"

#include <cassert>
#include <string>
#include <vector>

// 그림 01 이웃 키 조회
void figure01() {
    std::set<int> s{50, 30, 70, 20, 40, 60, 80};
    assert(floorKey(s, 65) == 60);
    assert(ceilingKey(s, 65) == 70);
    assert(lowerKey(s, 60) == 50);
    assert(higherKey(s, 65) == 70);
    assert(lowerKey(s, 65) == 60);
    assert(higherKey(s, 60) == 70);
    assert(!higherKey(s, 80));
    assert(!lowerKey(s, 20));
    assert(std::vector<int>(s.begin(), s.end()) == (std::vector<int>{20, 30, 40, 50, 60, 70, 80}));

    std::multiset<int> ms(s.begin(), s.end());
    assert(closestKey(ms, 65) == 60);  // 차이 5로 같으면 작은 값
    assert(closestKey(ms, 100) == 80);
    assert(closestKey(ms, -5) == 20);
}

// map 키 조회
void mapKeys() {
    std::map<std::string, int> m{{"apple", 1}, {"melon", 2}, {"peach", 3}};
    assert(ceilingKey(m, std::string("banana")) == "melon");
    assert(floorKey(m, std::string("banana")) == "apple");
    assert(!lowerKey(m, std::string("apple")));
}

// multiset 1개 제거와 전체 제거
void eraseCount() {
    std::multiset<int> ms{5, 5, 7};
    assert(ms.count(5) == 2);
    assert(eraseOne(ms, 5));
    assert(ms.count(5) == 1);
    assert(eraseOne(ms, 5));
    assert(!eraseOne(ms, 5));
    assert(*ms.begin() == 7);

    std::multiset<int> all{5, 5, 5};
    assert(all.erase(5) == 3);
    assert(all.empty());
}

// 빈 컨테이너와 값 범위 경계
void boundary() {
    std::multiset<int> empty;
    assert(!closestKey(empty, 0));
    std::multiset<int> ms{-1'000'000'000, 1'000'000'000};
    assert(closestKey(ms, 0) == -1'000'000'000);
    assert(closestKey(ms, 1) == 1'000'000'000);
    std::multiset<int> wide{-2'000'000'000, 2'000'000'000};
    assert(closestKey(wide, 1'999'999'999) == 2'000'000'000);
}

int main() {
    figure01();
    mapKeys();
    eraseCount();
    boundary();
}
