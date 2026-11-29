// 응급실 대기열: {위험도, 도착 번호}를 다중 기준 비교자로 정렬
#include <bits/stdc++.h>
using namespace std;

// true이면 a가 b보다 나중에 진료: 위험도 낮은 환자, 같으면 늦게 도착한 환자
struct Order {
    bool operator()(const pair<int, int>& a, const pair<int, int>& b) const {
        if (a.first != b.first) return a.first < b.first;
        return a.second > b.second;
    }
};

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int q;
    cin >> q;
    priority_queue<pair<int, int>, vector<pair<int, int>>, Order> waiting;
    int arrived = 0;
    while (q--) {
        int op;
        cin >> op;
        if (op == 1) {
            int s;
            cin >> s;
            waiting.push({s, ++arrived});
        } else if (waiting.empty()) {
            cout << 0 << '\n';
        } else {
            cout << waiting.top().second << '\n';
            waiting.pop();
        }
    }
}
