#include <bits/stdc++.h>
using namespace std;

const int MAX = 1000000;

// 구간 소수 개수 질의: 체 1회 O(N log log N), 누적 합으로 질의당 O(1)
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    vector<bool> is_prime(MAX + 1, true);
    is_prime[0] = is_prime[1] = false;
    for (int i = 2; i * i <= MAX; i++) {
        if (!is_prime[i]) continue;
        for (int j = i * i; j <= MAX; j += i) is_prime[j] = false;
    }
    // prefix[x] = 1..x 범위 소수 개수
    vector<int> prefix(MAX + 1);
    for (int x = 1; x <= MAX; x++) prefix[x] = prefix[x - 1] + (is_prime[x] ? 1 : 0);
    int q;
    cin >> q;
    while (q--) {
        int l, r;
        cin >> l >> r;
        cout << prefix[r] - prefix[l - 1] << '\n';
    }
}
