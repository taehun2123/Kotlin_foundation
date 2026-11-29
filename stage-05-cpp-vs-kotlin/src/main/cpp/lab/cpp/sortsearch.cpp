// 정렬 후 탐색: 질의 값 x의 개수 = upper_bound(x) - lower_bound(x), 질의마다 O(log N)
// 입력: N, 정수 N개, M, 질의 정수 M개 (절댓값 10,000,000 이하)
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<int> a(n);
    for (auto& x : a) cin >> x;
    sort(a.begin(), a.end());
    int m;
    cin >> m;
    for (int q = 0; q < m; q++) {
        int x;
        cin >> x;
        auto count = upper_bound(a.begin(), a.end(), x) - lower_bound(a.begin(), a.end(), x);
        cout << count << (q + 1 == m ? '\n' : ' ');
    }
}
