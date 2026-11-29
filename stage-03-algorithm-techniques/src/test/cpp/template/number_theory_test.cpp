#include <algorithm>
#include <cassert>
#include <numeric>
#include <vector>

#include "template/number_theory.hpp"

int main() {
    assert(!is_prime(1));
    assert(is_prime(2));
    assert(!is_prime(91));  // 7 × 13
    assert(is_prime(1000000007));

    std::vector<bool> p = sieve(1000000);
    assert(std::count(p.begin(), p.end(), true) == 78498);
    std::vector<int> small;
    for (int i = 0; i <= 10; i++) {
        if (p[i]) small.push_back(i);
    }
    assert((small == std::vector<int>{2, 3, 5, 7}));
    std::vector<bool> one = sieve(1);
    assert(std::count(one.begin(), one.end(), true) == 0);

    assert((prime_factors(60) == std::vector<long long>{2, 2, 3, 5}));
    assert((prime_factors(999999937) == std::vector<long long>{999999937}));
    assert(prime_factors(1).empty());

    assert(gcd_ll(12, 18) == 6);
    assert(gcd_ll(0, 7) == 7);
    assert(lcm_ll(12, 18) == 36);
    // 10^9 × (10^9 - 1)은 int 범위 초과, long long 범위 이내
    assert(lcm_ll(1000000000, 999999999) == 999999999000000000LL);
    // C++17 표준 std::gcd, std::lcm과 같은 결과
    for (long long a = 0; a <= 60; a++) {
        for (long long b = 1; b <= 60; b++) {
            assert(gcd_ll(a, b) == std::gcd(a, b));
            assert(lcm_ll(a, b) == std::lcm(a, b));
        }
    }

    assert(mod_pow(2, 10, 1000) == 24);
    assert(mod_pow(5, 0, 7) == 1);
    assert(mod_pow(5, 0, 1) == 0);
    assert(mod_pow(-3, 3, 31) == 4);  // -27 mod 31 = 4
    // 페르마 소정리: a^(p-1) mod p = 1
    assert(mod_pow(123456789, 1000000006, 1000000007) == 1);

    auto c = binomial_table(5, 1000000007);
    assert((c[5] == std::vector<int>{1, 5, 10, 10, 5, 1}));
    // C(30, 15) = 155,117,520, 나머지 연산 결과 155,117,520 mod 1,000 = 520
    assert(binomial_table(30, 1000)[30][15] == 520);
    return 0;
}
