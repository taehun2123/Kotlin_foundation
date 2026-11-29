#include <bits/stdc++.h>
using namespace std;

// 역순 쌍 개수: i < j, a[i] > a[j]인 쌍의 수, 병합 정렬 O(N log N)
long long count_inversions(vector<int>& arr, vector<int>& tmp, int st, int en) {
    if (en - st <= 1) return 0;
    int mid = (st + en) / 2;
    long long count = count_inversions(arr, tmp, st, mid) + count_inversions(arr, tmp, mid, en);
    int l = st, r = mid;
    for (int k = st; k < en; k++) {
        if (r == en || (l < mid && arr[l] <= arr[r])) {
            tmp[k] = arr[l++];
        } else {
            // 오른쪽 원소가 먼저 배치되면 왼쪽에 남은 mid - l개 원소가 모두 더 큰 값
            count += mid - l;
            tmp[k] = arr[r++];
        }
    }
    for (int k = st; k < en; k++) arr[k] = tmp[k];
    return count;
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int n;
    cin >> n;
    vector<int> arr(n), tmp(n);
    for (int& x : arr) cin >> x;
    cout << count_inversions(arr, tmp, 0, n) << '\n';
}
