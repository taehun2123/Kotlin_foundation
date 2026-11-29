// 레슨 00 C++ 기초 함수
// - sumAll: int 값의 합을 long long으로 누적
// - nearlyEqual: 실수 비교에 허용 오차 사용
// - sortRecords: 점수 내림차순, 같으면 이름 오름차순
#pragma once
#include <algorithm>
#include <cmath>
#include <string>
#include <utility>
#include <vector>

// const 참조 전달: 벡터 복사 없음
inline long long sumAll(const std::vector<int>& values) {
    long long sum = 0;
    for (int x : values) sum += x;
    return sum;
}

inline bool nearlyEqual(double a, double b, double eps = 1e-9) {
    return std::fabs(a - b) < eps;
}

// 참조 전달: 호출한 쪽의 벡터를 직접 정렬
inline void sortRecords(std::vector<std::pair<int, std::string>>& records) {
    std::sort(records.begin(), records.end(), [](const auto& a, const auto& b) {
        if (a.first != b.first) return a.first > b.first;
        return a.second < b.second;
    });
}
