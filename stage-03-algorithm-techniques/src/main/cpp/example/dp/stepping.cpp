#include <bits/stdc++.h>
using namespace std;

// 징검다리 최소 비용: d[i] = min(d[i-1], d[i-2]) + c[i]
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<long long> c(n), d(n);
    for (auto& x : c) cin >> x;
    d[0] = c[0];
    if (n > 1) d[1] = c[0] + c[1];
    for (int i = 2; i < n; i++) d[i] = min(d[i - 1], d[i - 2]) + c[i];
    cout << d[n - 1] << '\n';
}
