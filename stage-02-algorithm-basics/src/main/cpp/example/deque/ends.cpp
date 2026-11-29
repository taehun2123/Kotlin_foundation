#include <bits/stdc++.h>
using namespace std;

// 양 끝 선택: 매 차례 양 끝 중 큰 값 선택, 같으면 왼쪽
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n, k;
    cin >> n >> k;
    deque<int> dq(n);
    for (int& x : dq) cin >> x;
    long long sum = 0; // 최대 10^5 × 10^9 = 10^14, int 범위 초과
    string sides;
    while (k--) {
        if (dq.front() >= dq.back()) {
            sum += dq.front();
            dq.pop_front();
            sides += 'L';
        } else {
            sum += dq.back();
            dq.pop_back();
            sides += 'R';
        }
    }
    cout << sum << '\n' << sides << '\n';
}
