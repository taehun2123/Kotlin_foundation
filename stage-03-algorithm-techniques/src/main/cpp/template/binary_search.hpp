#pragma once
#include <vector>

// 정렬된 arr에서 x 이상인 첫 위치, 없으면 arr.size()
inline int lower_bound_index(const std::vector<int>& arr, int x) {
    int lo = 0, hi = static_cast<int>(arr.size());
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (arr[mid] >= x) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

// 정렬된 arr에서 x 초과인 첫 위치, 없으면 arr.size()
inline int upper_bound_index(const std::vector<int>& arr, int x) {
    int lo = 0, hi = static_cast<int>(arr.size());
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (arr[mid] > x) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

// 매개 변수 탐색: [lo, hi]에서 ok(x)가 true인 최솟값, 없으면 hi + 1
// 조건: ok는 false 구간 뒤에 true 구간이 이어지는 단조 함수
template <class Pred>
long long first_true(long long lo, long long hi, Pred ok) {
    long long l = lo, r = hi + 1;
    while (l < r) {
        long long mid = l + (r - l) / 2;
        if (ok(mid)) r = mid;
        else l = mid + 1;
    }
    return l;
}

// 매개 변수 탐색: [lo, hi]에서 ok(x)가 true인 최댓값, 없으면 lo - 1
// 조건: ok는 true 구간 뒤에 false 구간이 이어지는 단조 함수
template <class Pred>
long long last_true(long long lo, long long hi, Pred ok) {
    return first_true(lo, hi, [&](long long x) { return !ok(x); }) - 1;
}
