#include "lesson03/containers.hpp"

#include <cassert>
#include <numeric>
#include <stdexcept>
#include <unordered_map>

void mapAndSet() {
    auto counts = wordCounts({"b", "a", "b"});
    assert((counts == std::vector<std::pair<std::string, int>>{{"a", 1}, {"b", 2}}));
    // operator[]는 없는 키를 기본값으로 삽입, find는 삽입 없음
    std::map<std::string, int> m;
    assert(m["x"] == 0 && m.size() == 1);
    assert(m.find("y") == m.end() && m.size() == 1);
    std::set<int> s{10, 20, 30};
    assert(neighbors(s, 25) == std::make_pair(std::optional<int>(20), std::optional<int>(30)));
    assert(!neighbors(s, 10).first.has_value() && neighbors(s, 10).second == 10);
    assert(neighbors(s, 31).first == 30 && !neighbors(s, 31).second.has_value());
}

void priorityQueue() {
    assert((largestK({3, 1, 4, 1, 5}, 2) == std::vector<int>{5, 4}));
    assert((smallestK({3, 1, 4, 1, 5}, 2) == std::vector<int>{1, 1}));
    std::priority_queue<int> pq;
    for (int x : {3, 1, 2}) pq.push(x);
    assert(pq.top() == 3);
}

void eraseAndUnique() {
    std::vector<int> v{1, 2, 1, 3};
    auto newEnd = std::remove(v.begin(), v.end(), 1);
    assert(v.size() == 4 && newEnd - v.begin() == 2);
    std::vector<int> w{1, 2, 1, 3};
    eraseValue(w, 1);
    assert((w == std::vector<int>{2, 3}));
    std::vector<int> adjacent{1, 1, 2, 1};
    adjacent.erase(std::unique(adjacent.begin(), adjacent.end()), adjacent.end());
    assert((adjacent == std::vector<int>{1, 2, 1}));
    assert((sortedDistinct({3, 1, 3, 2}) == std::vector<int>{1, 2, 3}));
}

// at()은 범위 검사 후 out_of_range, operator[] 범위 밖 접근은 정의되지 않은 동작 (검사 대상 아님)
void boundsCheck() {
    std::vector<int> v{1, 2, 3};
    bool thrown = false;
    try {
        (void)v.at(3);
    } catch (const std::out_of_range&) {
        thrown = true;
    }
    assert(thrown);
}

// vector<int>는 값 연속 저장, accumulate 결과 타입은 초기값 타입
void algorithms() {
    std::vector<int> v{5, 1, 4};
    assert(&v[1] == &v[0] + 1);
    std::sort(v.begin(), v.end());
    assert((v == std::vector<int>{1, 4, 5}));
    assert(*std::max_element(v.begin(), v.end()) == 5);
    assert(std::count_if(v.begin(), v.end(), [](int x) { return x > 1; }) == 2);
    std::vector<double> halves{0.5, 0.5};
    assert(std::accumulate(halves.begin(), halves.end(), 0) == 0);
    assert(std::accumulate(halves.begin(), halves.end(), 0.0) == 1.0);
    std::vector<int> dup{1, 2, 2, 2, 3};
    assert(std::lower_bound(dup.begin(), dup.end(), 2) - dup.begin() == 1);
    assert(std::upper_bound(dup.begin(), dup.end(), 2) - dup.begin() == 4);
}

// unordered_map: 조회 결과만 검사, 순회 순서는 구현에 따라 다름
void hashMap() {
    std::unordered_map<std::string, int> h{{"a", 1}, {"b", 2}};
    assert(h.at("b") == 2 && h.count("c") == 0 && h.size() == 2);
}

int main() {
    mapAndSet();
    priorityQueue();
    eraseAndUnique();
    boundsCheck();
    algorithms();
    hashMap();
}
