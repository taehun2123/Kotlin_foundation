#include <bits/stdc++.h>
using namespace std;

// 원점 거리 오름차순, x 오름차순, y 오름차순
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    // tuple (거리 제곱, x, y)의 기본 비교가 3단계 기준과 같은 순서
    vector<tuple<long long, int, int>> pts(n);
    for (auto& [d, x, y] : pts) {
        cin >> x >> y;
        // |x|, |y| <= 10^9이면 제곱 합 최대 2 × 10^18: long long 필요
        d = 1LL * x * x + 1LL * y * y;
    }
    sort(pts.begin(), pts.end());
    for (auto& [d, x, y] : pts) cout << x << ' ' << y << '\n';
}
