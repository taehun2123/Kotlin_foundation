#include <bits/stdc++.h>
using namespace std;

// 범위 개수 질의: 정렬 후 upper_bound(hi) - lower_bound(lo), 질의당 O(log N)
int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<int> arr(n);
    for (int& x : arr) cin >> x;
    sort(arr.begin(), arr.end());
    int q;
    cin >> q;
    while (q--) {
        int lo, hi;
        cin >> lo >> hi;
        cout << upper_bound(arr.begin(), arr.end(), hi) - lower_bound(arr.begin(), arr.end(), lo) << '\n';
    }
}
