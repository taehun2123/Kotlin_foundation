// lab/cpp/prefixsum.cpp의 입출력을 scanf, printf로 바꾼 측정용 버전 (알고리즘 동일)
// macOS libc++의 cin >> int 해석 시간을 제외하기 위한 비교 대상
#include <bits/stdc++.h>
using namespace std;

int main() {
    int n, m;
    scanf("%d %d", &n, &m);
    vector<long long> prefix(n + 1);
    for (int i = 1; i <= n; i++) {
        int x;
        scanf("%d", &x);
        prefix[i] = prefix[i - 1] + x;
    }
    while (m--) {
        int i, j;
        scanf("%d %d", &i, &j);
        printf("%lld\n", prefix[j] - prefix[i - 1]);
    }
}
