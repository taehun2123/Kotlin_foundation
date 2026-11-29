#include <bits/stdc++.h>
using namespace std;

// 순환 처리: 맨 앞 작업을 1단위 처리하고 남은 작업은 맨 뒤로 이동
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<int> left(n + 1);
    queue<int> q;
    for (int i = 1; i <= n; i++) {
        cin >> left[i];
        q.push(i);
    }
    bool first = true;
    while (!q.empty()) {
        int job = q.front();
        q.pop(); // pop()은 반환값이 없으므로 front()로 먼저 조회
        if (--left[job] > 0) {
            q.push(job);
        } else {
            if (!first) cout << ' ';
            cout << job;
            first = false;
        }
    }
    cout << '\n';
}
