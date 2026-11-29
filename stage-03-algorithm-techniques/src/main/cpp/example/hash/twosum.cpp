#include <bits/stdc++.h>
using namespace std;

// 합이 K인 쌍의 개수: 앞에서 본 값의 빈도를 unordered_map에 기록, 평균 O(N)
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    long long k;
    cin >> n >> k;
    unordered_map<long long, int> seen;
    seen.reserve(n * 2);
    long long count = 0;
    for (int i = 0; i < n; i++) {
        long long x;
        cin >> x;
        // find로 조회: operator[]는 없는 키 k - x를 추가하여 메모리 증가
        auto it = seen.find(k - x);
        if (it != seen.end()) count += it->second;
        seen[x]++;
    }
    cout << count << '\n';
}
