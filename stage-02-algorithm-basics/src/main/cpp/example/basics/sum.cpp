#include <bits/stdc++.h>
using namespace std;

// 정수 합: 합의 최댓값 10^6 × 10^9 = 10^15이므로 long long 누적
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    long long sum = 0;
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        sum += x;
    }
    cout << sum << '\n';
}
