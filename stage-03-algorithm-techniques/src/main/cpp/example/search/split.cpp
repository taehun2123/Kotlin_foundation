#include <bits/stdc++.h>
using namespace std;

int n, k;
vector<long long> w;

// 구간 합 상한 cap일 때 필요한 구간 수 <= k 여부: cap 증가 시 false → true 단조
bool ok(long long cap) {
    int groups = 1;
    long long sum = 0;
    for (long long x : w) {
        if (sum + x > cap) {
            groups++;
            sum = 0;
        }
        sum += x;
    }
    return groups <= k;
}

// 연속 구간 K개 이하 분할의 최대 구간 합 최솟값: 정답 x에 대한 매개 변수 탐색
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    cin >> n >> k;
    w.assign(n, 0);
    for (auto& x : w) cin >> x;
    long long lo = *max_element(w.begin(), w.end());
    long long hi = accumulate(w.begin(), w.end(), 0LL);  // 초기값 0LL: int 0이면 int 합산
    while (lo < hi) {
        long long mid = lo + (hi - lo) / 2;
        if (ok(mid)) hi = mid;
        else lo = mid + 1;
    }
    cout << lo << '\n';
}
