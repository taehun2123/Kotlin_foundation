// 구간 합: prefix[i] = a[1] + ... + a[i], 질의마다 prefix[j] - prefix[i - 1]
// 입력: N M, 정수 N개(0~1000), 질의 M줄 (1 <= i <= j <= N)
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, m;
    cin >> n >> m;
    vector<long long> prefix(n + 1);
    for (int i = 1; i <= n; i++) {
        int x;
        cin >> x;
        prefix[i] = prefix[i - 1] + x;
    }
    while (m--) {
        int i, j;
        cin >> i >> j;
        cout << prefix[j] - prefix[i - 1] << '\n';
    }
}
