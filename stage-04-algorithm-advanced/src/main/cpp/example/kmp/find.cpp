// 패턴 위치: 등장 횟수, 첫 위치, 마지막 위치(1 기준)
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    string t, p;
    cin >> t >> p;
    const int m = p.size();
    vector<int> f(m);
    for (int i = 1, j = 0; i < m; i++) {
        while (j > 0 && p[i] != p[j]) j = f[j - 1];
        if (p[i] == p[j]) j++;
        f[i] = j;
    }
    int count = 0, first = -1, last = -1;
    for (int i = 0, j = 0; i < (int)t.size(); i++) {
        while (j > 0 && t[i] != p[j]) j = f[j - 1];
        if (t[i] == p[j]) j++;
        if (j == m) {
            int pos = i - m + 2;  // 1 기준 시작 위치
            if (count++ == 0) first = pos;
            last = pos;
            j = f[j - 1];
        }
    }
    if (count == 0) cout << 0 << '\n';
    else cout << count << ' ' << first << ' ' << last << '\n';
}
