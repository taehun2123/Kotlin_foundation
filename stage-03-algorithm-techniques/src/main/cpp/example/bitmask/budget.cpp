#include <bits/stdc++.h>
using namespace std;

// 예산 내 최대 만족도: 부분집합 2^N개 전체 탐색, O(2^N × N)
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    long long budget;
    cin >> n >> budget;
    vector<long long> cost(n), value(n);
    for (int i = 0; i < n; i++) cin >> cost[i] >> value[i];
    long long best = 0;
    for (int mask = 0; mask < (1 << n); mask++) {
        long long c = 0, v = 0;
        for (int i = 0; i < n; i++) {
            if (mask & (1 << i)) {
                c += cost[i];
                v += value[i];
            }
        }
        if (c <= budget) best = max(best, v);
    }
    cout << best << '\n';
}
