#include <bits/stdc++.h>
using namespace std;

// 초기 용량 C에서 원소 N개 추가 후 최종 용량과 누적 복사 횟수
int main() {
    long long n, capacity;
    cin >> n >> capacity;
    long long copies = 0;
    // 용량이 가득 찬 상태에서 추가하면 현재 원소 capacity개 복사 후 용량 2배
    while (capacity < n) {
        copies += capacity;
        capacity *= 2;
    }
    cout << capacity << ' ' << copies << '\n';
}
