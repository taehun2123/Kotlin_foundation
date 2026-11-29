// lab/cpp/sortsearch.cpp의 입출력을 scanf, printf로 바꾼 측정용 버전 (알고리즘 동일)
// macOS libc++의 cin >> int 해석 시간을 제외하기 위한 비교 대상
#include <bits/stdc++.h>
using namespace std;

int main() {
    int n;
    scanf("%d", &n);
    vector<int> a(n);
    for (auto& x : a) scanf("%d", &x);
    sort(a.begin(), a.end());
    int m;
    scanf("%d", &m);
    for (int q = 0; q < m; q++) {
        int x;
        scanf("%d", &x);
        auto count = upper_bound(a.begin(), a.end(), x) - lower_bound(a.begin(), a.end(), x);
        printf("%ld%c", (long)count, q + 1 == m ? '\n' : ' ');
    }
}
