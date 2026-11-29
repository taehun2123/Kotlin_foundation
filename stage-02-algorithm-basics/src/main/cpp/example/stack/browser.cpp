#include <bits/stdc++.h>
using namespace std;

// 브라우저 방문 기록: 뒤로 가기 스택, 앞으로 가기 스택 2개
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int q;
    cin >> q;
    stack<string> back, forward;
    string cur = "home";
    while (q--) {
        string cmd;
        cin >> cmd;
        if (cmd == "VISIT") {
            back.push(cur);
            forward = stack<string>(); // std::stack에는 clear()가 없음
            cin >> cur;
        } else if (cmd == "BACK") {
            if (!back.empty()) { // 빈 스택의 top()은 정의되지 않은 동작
                forward.push(cur);
                cur = back.top();
                back.pop();
            }
        } else if (!forward.empty()) { // FORWARD
            back.push(cur);
            cur = forward.top();
            forward.pop();
        }
        cout << cur << '\n';
    }
}
