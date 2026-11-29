#include <bits/stdc++.h>
using namespace std;

// 차이가 D 이하인 쌍의 개수: 정렬 후 투 포인터, O(N log N)
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    long long d;
    cin >> n >> d;
    vector<long long> a(n);
    for (auto& x : a) cin >> x;
    sort(a.begin(), a.end());
    // 쌍 개수 최대 약 5 × 10^9: int 범위 초과
    long long count = 0;
    for (int l = 0, r = 0; r < n; r++) {
        while (a[r] - a[l] > d) l++;
        count += r - l;
    }
    cout << count << '\n';
}
