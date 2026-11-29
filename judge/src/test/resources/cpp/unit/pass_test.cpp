#include <bits/stdc++.h>

int main() {
    std::vector<int> v{3, 1, 2};
    std::sort(v.begin(), v.end());
    assert(v.front() == 1);
}
