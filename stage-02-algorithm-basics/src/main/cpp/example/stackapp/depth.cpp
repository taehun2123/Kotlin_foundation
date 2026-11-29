#include <bits/stdc++.h>
using namespace std;

// 괄호 깊이: 짝이 맞으면 최대 중첩 깊이, 맞지 않으면 -1
int maxDepth(const string& s) {
    stack<char> st;
    int best = 0;
    for (char ch : s) {
        if (ch == '(' || ch == '[' || ch == '{') {
            st.push(ch);
            best = max(best, (int)st.size()); // size()는 size_t, max 인자 타입 통일
            continue;
        }
        if (st.empty()) return -1;
        char expected = ch == ')' ? '(' : ch == ']' ? '[' : '{';
        if (st.top() != expected) return -1;
        st.pop();
    }
    return st.empty() ? best : -1;
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int t;
    cin >> t;
    while (t--) {
        string s;
        cin >> s;
        cout << maxDepth(s) << '\n';
    }
}
