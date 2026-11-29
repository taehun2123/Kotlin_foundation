#pragma once
#include <algorithm>
#include <string>
#include <tuple>
#include <vector>

struct Entry {
    std::string name;
    int solved;
    int penalty;
};

// 해결 수 내림차순, 벌점 오름차순, 이름 사전순
inline bool rank_less(const Entry& a, const Entry& b) {
    if (a.solved != b.solved) return a.solved > b.solved;
    if (a.penalty != b.penalty) return a.penalty < b.penalty;
    return a.name < b.name;
}

// 같은 기준의 tuple 사전순 비교: 내림차순 키는 a, b 위치 교환
inline bool rank_less_tie(const Entry& a, const Entry& b) {
    return std::tie(b.solved, a.penalty, a.name) < std::tie(a.solved, b.penalty, b.name);
}

inline std::vector<Entry> rank_entries(std::vector<Entry> entries) {
    std::sort(entries.begin(), entries.end(), rank_less);
    return entries;
}
