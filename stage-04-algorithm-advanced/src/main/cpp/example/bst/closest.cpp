// 가장 가까운 기록: 같은 값을 여러 번 저장하므로 multiset 사용
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int q;
    cin >> q;
    multiset<int> records;
    while (q--) {
        int op, x;
        cin >> op >> x;
        if (op == 1) {
            records.insert(x);
        } else if (op == 2) {
            auto it = records.find(x);
            if (it != records.end()) records.erase(it);  // erase(x)는 같은 값 전체 삭제
        } else if (records.empty()) {
            cout << "EMPTY\n";
        } else {
            auto hi = records.lower_bound(x);
            if (hi == records.end()) {
                cout << *prev(hi) << '\n';
            } else if (hi == records.begin()) {
                cout << *hi << '\n';
            } else {
                auto lo = prev(hi);
                // 차이는 long long: 값 차이 최대 2×10^9
                cout << (1LL * x - *lo <= 1LL * *hi - x ? *lo : *hi) << '\n';
            }
        }
    }
}
