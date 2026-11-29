#include <bits/stdc++.h>
using namespace std;

// 카이사르 복호화: 소문자를 k칸 앞으로 되돌림, 공백 유지
int main() {
    long long k;
    cin >> k;
    string text;
    getline(cin >> ws, text);  // ws: 숫자 뒤 줄바꿈 제거
    int shift = static_cast<int>(k % 26);
    for (char& c : text) {
        // c - 'a' - shift는 음수 가능: 26을 더한 뒤 나머지 연산
        if ('a' <= c && c <= 'z') c = static_cast<char>('a' + (c - 'a' - shift + 26) % 26);
    }
    cout << text << '\n';
}
