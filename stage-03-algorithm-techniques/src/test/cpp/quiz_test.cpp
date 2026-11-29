// 레슨 문서의 요약 표 수치, 퀴즈 정답, 흔한 실수 표 동작 검증
// - 정의되지 않은 동작은 검증 대상에서 제외하고 문서에만 기록
#include <algorithm>
#include <bitset>
#include <cassert>
#include <cctype>
#include <climits>
#include <cmath>
#include <cstring>
#include <deque>
#include <functional>
#include <iomanip>
#include <map>
#include <numeric>
#include <queue>
#include <set>
#include <sstream>
#include <stdexcept>
#include <string>
#include <type_traits>
#include <unordered_map>
#include <unordered_set>
#include <utility>
#include <vector>

#include "template/counting_sort.hpp"
#include "template/dp.hpp"
#include "template/dynamic_array.hpp"
#include "template/greedy.hpp"
#include "template/merge_sort.hpp"
#include "template/number_theory.hpp"
#include "template/two_pointer.hpp"

using namespace std;

// 병합 1회: strict가 true이면 비교 조건 <, false이면 <=
static vector<pair<int, char>> merge_by_key(const vector<pair<int, char>>& a, const vector<pair<int, char>>& b,
                                            bool strict) {
    vector<pair<int, char>> out;
    size_t i = 0, j = 0;
    while (i < a.size() || j < b.size()) {
        bool take_left = j == b.size() ||
                         (i < a.size() && (strict ? a[i].first < b[j].first : a[i].first <= b[j].first));
        out.push_back(take_left ? a[i++] : b[j++]);
    }
    return out;
}

// 첫 원소 피벗 퀵 정렬(Lomuto 분할), 비교 횟수 누적
static void first_pivot_sort(vector<int>& a, int lo, int hi, long long& cmp) {
    if (lo >= hi) return;
    int pivot = a[lo], p = lo;
    for (int i = lo + 1; i <= hi; i++) {
        cmp++;
        if (a[i] < pivot) swap(a[++p], a[i]);
    }
    swap(a[lo], a[p]);
    first_pivot_sort(a, lo, p - 1, cmp);
    first_pivot_sort(a, p + 1, hi, cmp);
}

// 분할 조건 arr[l] <= pivot으로 l 이동하는 퀵 정렬, 비교 횟수 누적
static void less_equal_sort(vector<int>& a, int st, int en, long long& cmp) {
    if (en - st <= 1) return;
    int pivot = a[st], l = st + 1, r = en - 1;
    while (true) {
        while (l <= r && (cmp++, a[l] <= pivot)) l++;
        while (l <= r && (cmp++, a[r] >= pivot)) r--;
        if (l > r) break;
        swap(a[l], a[r]);
    }
    swap(a[st], a[r]);
    less_equal_sort(a, st, r, cmp);
    less_equal_sort(a, r + 1, en, cmp);
}

static void sort_in_copy(vector<int> v) { sort(v.begin(), v.end()); }

static void lesson01() {
    // 요약 표: 원소 8개 복사 24회, 선택 정렬 비교 28회
    vector<int> eight = {5, 2, 7, 1, 6, 3, 8, 4};
    assert(merge_sort(eight) == 24);
    assert(8 * 7 / 2 == 28);
    // Q1: < 조건은 오른쪽 같은 값을 먼저 배치
    vector<pair<int, char>> left = {{1, 'a'}}, right = {{1, 'b'}};
    assert(merge_by_key(left, right, false)[0].second == 'a');
    assert(merge_by_key(left, right, true)[0].second == 'b');
    // Q2: 원소 16개 4단계, 복사 64회
    vector<int> sixteen(16);
    iota(sixteen.begin(), sixteen.end(), 0);
    assert(merge_sort(sixteen) == 64);
    // Q3: 정렬된 1,000개, 첫 원소 피벗 비교 499,500회
    vector<int> sorted(1000);
    iota(sorted.begin(), sorted.end(), 0);
    long long cmp = 0;
    first_pivot_sort(sorted, 0, 999, cmp);
    assert(cmp == 499500);
    // STL 표: std::merge, stable_sort는 같은 값의 입력 순서 유지
    vector<pair<int, char>> merged(2);
    merge(left.begin(), left.end(), right.begin(), right.end(), merged.begin(),
          [](const auto& x, const auto& y) { return x.first < y.first; });
    assert(merged[0].second == 'a' && merged[1].second == 'b');
    vector<pair<int, char>> ages = {{20, 'a'}, {19, 'b'}, {20, 'c'}};
    stable_sort(ages.begin(), ages.end(), [](const auto& x, const auto& y) { return x.first < y.first; });
    assert(ages[1].second == 'a' && ages[2].second == 'c');
    vector<int> desc = {3, 1, 2};
    sort(desc.begin(), desc.end(), greater<int>());
    assert((desc == vector<int>{3, 2, 1}));
    // 흔한 실수: 값 전달 함수 안의 정렬은 호출한 쪽 배열 미변경
    vector<int> v = {3, 1, 2};
    sort_in_copy(v);
    assert((v == vector<int>{3, 1, 2}));
    // 흔한 실수: <= 분할은 같은 값 1,000개에서 비교 499,500회
    vector<int> same(1000, 7);
    cmp = 0;
    less_equal_sort(same, 0, 1000, cmp);
    assert(cmp == 499500);
}

static void lesson02() {
    // Q1: stable_sort는 키 3의 a, c 입력 순서 유지
    vector<pair<int, char>> v = {{3, 'a'}, {1, 'b'}, {3, 'c'}};
    stable_sort(v.begin(), v.end(), [](const auto& x, const auto& y) { return x.first < y.first; });
    assert(v[0].second == 'b' && v[1].second == 'a' && v[2].second == 'c');
    // Q2: <= 비교 함수는 같은 값에 true 반환, strict weak ordering 위반
    auto le = [](int x, int y) { return x <= y; };
    assert(le(5, 5));
    // Q3: 값 범위 0~10^9 개수 배열 4,000,000,004바이트
    static_assert(sizeof(int) == 4, "int 4바이트 가정");
    assert(1000000001LL * static_cast<long long>(sizeof(int)) == 4000000004LL);
    // pair, tuple 기본 비교: 첫 원소, 다음 원소 순서
    vector<pair<int, int>> pts = {{2, 1}, {1, 5}, {1, 2}};
    sort(pts.begin(), pts.end());
    assert((pts == vector<pair<int, int>>{{1, 2}, {1, 5}, {2, 1}}));
    // 흔한 실수: 오름차순 stable_sort 후 reverse는 같은 키 순서도 역전
    vector<pair<int, char>> w = {{1, 'a'}, {2, 'b'}, {1, 'c'}};
    stable_sort(w.begin(), w.end(), [](const auto& x, const auto& y) { return x.first < y.first; });
    reverse(w.begin(), w.end());
    assert(w[1].second == 'c' && w[2].second == 'a');
    vector<pair<int, char>> w2 = {{1, 'a'}, {2, 'b'}, {1, 'c'}};
    stable_sort(w2.begin(), w2.end(), [](const auto& x, const auto& y) { return x.first > y.first; });
    assert(w2[1].second == 'a' && w2[2].second == 'c');
    // 흔한 실수: 기수 정렬을 앞에서부터 배치하면 같은 자릿값 순서 역전, 결과 오류
    vector<int> cur = {52, 17, 35, 12, 57, 31};
    for (int exp = 1; exp <= 10; exp *= 10) {
        int cnt[10] = {};
        for (int x : cur) cnt[x / exp % 10]++;
        for (int d = 1; d < 10; d++) cnt[d] += cnt[d - 1];
        vector<int> next(cur.size());
        for (size_t i = 0; i < cur.size(); i++) next[--cnt[cur[i] / exp % 10]] = cur[i];
        cur = next;
    }
    assert((cur == vector<int>{17, 12, 35, 31, 57, 52}));
    assert((radix_sort({52, 17, 35, 12, 57, 31}) == vector<int>{12, 17, 31, 35, 52, 57}));
}

static void lesson03() {
    // Q1: char + int는 int, 출력하면 99
    static_assert(is_same<decltype('a' + 2), int>::value, "char + int = int");
    ostringstream out;
    out << 'a' + 2 << ' ' << char('a' + 2) << ' ' << 'c' - 'a' << ' ' << '7' - '0';
    assert(out.str() == "99 c 2 7");
    // Q2: substr(pos, len)은 길이 인자
    assert(string("hello").substr(1, 3) == "ell");
    // Q3: s = s + c 10^5회 복사 합계
    assert(100000LL * 99999 / 2 == 4999950000LL);
    // s += c는 같은 객체에 추가, s + c는 새 객체 생성 후 대입
    string s = "ab";
    string t = s + 'c';
    assert(s == "ab" && t == "abc");
    s += 'c';
    assert(s == "abc");
    // 흔한 실수: cin >> n 뒤 getline은 남은 줄바꿈만 읽어 빈 문자열
    istringstream in("3\nhello world\n");
    int n;
    string line;
    in >> n;
    getline(in, line);
    assert(n == 3 && line.empty());
    getline(in, line);
    assert(line == "hello world");
    istringstream in2("3\nhello world\n");
    in2 >> n;
    getline(in2 >> ws, line);
    assert(line == "hello world");
    // 흔한 실수: substr 시작 위치가 길이 초과이면 out_of_range 예외
    bool thrown = false;
    try {
        (void)string("abc").substr(4);
    } catch (const out_of_range&) {
        thrown = true;
    }
    assert(thrown);
    assert(string("abc").substr(3).empty());  // 시작 위치 = 길이는 빈 문자열
    // 흔한 실수: to_string(double)은 소수점 6자리 고정
    assert(to_string(3.5) == "3.500000");
    ostringstream fx;
    fx << fixed << setprecision(1) << 3.5;
    assert(fx.str() == "3.5");
    // 흔한 실수: cin.ignore()로 줄바꿈 1문자 제거
    istringstream in3("3\nhello\n");
    in3 >> n;
    in3.ignore();
    getline(in3, line);
    assert(line == "hello");
    // 1절 표: toupper는 int 반환
    static_assert(is_same<decltype(toupper('b')), int>::value, "toupper 반환 int");
    assert(toupper('b') == 66 && char(toupper('b')) == 'B');
    // find 실패 반환값, 겹침 미허용 검색은 찾은 위치 + 패턴 길이부터 재검색
    assert(string("abc").find('z') == string::npos);
    int non_overlap = 0;
    string text = "aaa", pat = "aa";
    for (size_t pos = text.find(pat); pos != string::npos; pos = text.find(pat, pos + pat.size())) non_overlap++;
    assert(non_overlap == 1);
}

static void lesson04() {
    // Q1: 초기 용량 1, 원소 9개: 용량 16, 복사 15회
    IntDynamicArray a;
    for (int i = 0; i < 9; i++) a.push_back(i);
    assert(a.capacity() == 16 && a.copy_count() == 15);
    // 요약 표: 원소 1,000개 2배 증가 1,023회, 1칸 증가 499,500회
    IntDynamicArray thousand;
    for (int i = 0; i < 1000; i++) thousand.push_back(i);
    assert(thousand.copy_count() == 1023);
    // Q2: 1칸 증가 10^5개 복사 4,999,950,000회, 2배 증가 131,071회
    assert(100000LL * 99999 / 2 == 4999950000LL);
    IntDynamicArray b;
    for (int i = 0; i < 100000; i++) b.push_back(i);
    assert(b.copy_count() == 131071);
    // Q3: reserve는 용량만 확보, 크기 0, at(0)은 out_of_range 예외
    vector<int> v;
    v.reserve(100);
    assert(v.size() == 0 && v.capacity() >= 100);
    bool thrown = false;
    try {
        (void)v.at(0);
    } catch (const out_of_range&) {
        thrown = true;
    }
    assert(thrown);
    // resize, 크기 지정 생성은 크기 n, 값 0
    vector<int> w(5);
    assert(w.size() == 5 && w[4] == 0);
    w.resize(7);
    assert(w.size() == 7 && w[6] == 0);
    // 흔한 실수: 용량 초과 push_back 후 내부 주소 변경, 이전 포인터와 참조 무효
    vector<int> grow;
    grow.reserve(1);
    grow.push_back(1);
    const int* before = grow.data();
    grow.push_back(2);
    assert(grow.data() != before);
    // 흔한 실수: 순회 중 erase 대신 remove_if + erase
    vector<int> odd = {1, 2, 3, 4, 5};
    odd.erase(remove_if(odd.begin(), odd.end(), [](int x) { return x % 2 == 0; }), odd.end());
    assert((odd == vector<int>{1, 3, 5}));
    // 앞쪽 삽입: deque::push_front
    deque<int> dq = {2, 3};
    dq.push_front(1);
    assert(dq.front() == 1 && dq.size() == 3);
}

static long long calls = 0;

static long long fib_plain(int n) {
    calls++;
    return n <= 1 ? n : fib_plain(n - 1) + fib_plain(n - 2);
}

static long long fib_memo(int n, vector<long long>& memo) {
    calls++;
    if (n <= 1) return n;
    if (memo[n] != -1) return memo[n];
    return memo[n] = fib_memo(n - 1, memo) + fib_memo(n - 2, memo);
}

// 결과가 항상 0인 재귀: 미계산 표시가 0이면 저장값을 재사용하지 못함
static int zero_memo(int n, vector<int>& memo, int sentinel) {
    calls++;
    if (n <= 1) return 0;
    if (memo[n] != sentinel) return memo[n];
    return memo[n] = zero_memo(n - 1, memo, sentinel) + zero_memo(n - 2, memo, sentinel);
}

static void lesson05() {
    // Q1: fib(30) 호출 횟수
    calls = 0;
    assert(fib_plain(30) == 832040 && calls == 2692537);
    vector<long long> memo(31, -1);
    calls = 0;
    assert(fib_memo(30, memo) == 832040 && calls == 59);
    // Q2: MOD - 1 세 값의 합은 INT_MAX 초과
    const long long mod = 1000000007;
    assert(2 * (mod - 1) <= INT_MAX);
    assert(3 * (mod - 1) > INT_MAX);
    int t1 = 1000000006, t2 = 1000000006, t3 = 1000000006;
    assert((0LL + t1 + t2 + t3) % mod == 1000000004);
    // 5절 표: 1e9 + 7의 int 변환, min({...})
    const int MOD_FROM_DOUBLE = 1e9 + 7;
    assert(MOD_FROM_DOUBLE == 1000000007);
    assert(min({3, 1, 2}) == 1 && max({3, 1, 2}) == 3);
    // Q3: 동전 {1, 3, 4}, 금액 6: 큰 동전 우선 3개, DP 2개
    int rest = 6, greedy = 0;
    for (int coin : {4, 3, 1}) {
        greedy += rest / coin;
        rest %= coin;
    }
    assert(greedy == 3 && min_coins({1, 3, 4}, 6)->size() == 2);
    // 흔한 실수: 미계산 표시 0이면 n = 20에서 호출 21,891회, -1이면 39회
    vector<int> zero(21, 0);
    calls = 0;
    zero_memo(20, zero, 0);
    assert(calls == 21891);
    vector<int> minus(21, -1);
    calls = 0;
    zero_memo(20, minus, -1);
    assert(calls == 39);
    // 흔한 실수: 뺄셈 후 % 결과 음수
    assert((3 - 5) % 7 == -2);
    assert((3 - 5 + 7) % 7 == 5);
    // 흔한 실수: memset은 바이트 단위, 1로 채우면 16,843,009
    int d[3];
    memset(d, 1, sizeof d);
    assert(d[0] == 16843009);
    memset(d, -1, sizeof d);
    assert(d[0] == -1);
    // 무한대 0x3f3f3f3f: 2배도 int 범위 이내
    assert(0x3f3f3f3f == 1061109567);
    assert(2LL * 0x3f3f3f3f <= INT_MAX);
    // 예제 격자 20 × 20: C(38, 19) = 35,345,263,800
    long long c = 1;
    for (int i = 1; i <= 19; i++) c = c * (19 + i) / i;
    assert(c == 35345263800LL && c % mod == 345263555);
    // 요약 표: 격자 1,000 × 1,000 경로 칸 1,999개 × 10^9는 int 범위 초과
    assert(1999LL * 1000000000 > INT_MAX);
}

static void lesson06() {
    // Q1: 0b1011의 비트 2는 0, 켜진 비트 3개
    int mask = 0b1011;
    assert((mask & (1 << 2)) == 0);
    assert(__builtin_popcount(mask) == 3 && bitset<32>(mask).count() == 3);
    // Q2: & 보다 != 먼저 계산: mask & ((1 << 2) != 0) = 0b110 & 1 = 0
    int m2 = 0b110, i = 2;
    assert((m2 & (1 << i) != 0) == 0);  // 우선순위 검증용 괄호 생략
    assert((m2 & (1 << i)) != 0);
    // Q3: 덧셈, 뺄셈이 시프트보다 먼저 계산
    int n = 4;
    assert((1 << n - 1) == 8);  // 우선순위 검증용 괄호 생략
    assert((1 << n) - 1 == 15);
    // 요약 표, 흔한 실수: 원소 20개 부분집합 수, 32비트 이상은 long long
    assert((1 << 20) == 1048576);
    assert((1LL << 32) == 4294967296LL);
    // 흔한 실수: 순회 조건 <= 사용 시 마스크 2^n + 1개 방문
    int visited = 0;
    for (int m = 0; m <= (1 << 3); m++) visited++;
    assert(visited == 9);
    // 흔한 실수: ~mask는 상위 비트까지 1, n비트 여집합은 마스크로 제한
    assert(~0b1101 < 0);
    assert((~0b1101 & ((1 << 4) - 1)) == 0b0010);
    // 흔한 실수: __builtin_popcount에 long long 전달 시 하위 32비트만 집계
    long long big = (1LL << 40) | 1;
    assert(__builtin_popcount(static_cast<unsigned>(big)) == 1);
    assert(__builtin_popcountll(big) == 2);
    // 2-2: x & -x는 가장 낮은 1비트
    assert((12 & -12) == 4);
    // 2절 표: mask = 0b1101 연산 결과
    int s = 0b1101;
    assert((s | (1 << 1)) == 0b1111);
    assert((s & ~(1 << 2)) == 0b1001);
    assert((s & (1 << 1)) == 0);
    assert((s ^ (1 << 0)) == 0b1100);
    assert(__builtin_popcount(s) == 3 && (s & -s) == 1);
    assert((~s & ((1 << 4) - 1)) == 0b0010);
    // 4절 표: bitset 표준 방식
    assert(bitset<64>(big).count() == 2);
    assert(bitset<4>(s).to_string() == "1101");
    // 요약 표: 원소 30개 부분집합 약 10.7억 개
    assert((1 << 30) == 1073741824);
}

// 처리 순서대로 실행한 최대 지연
static long long max_lateness(const vector<pair<long long, long long>>& order) {
    long long time = 0, worst = 0;
    for (auto [duration, deadline] : order) {
        time += duration;
        worst = max(worst, time - deadline);
    }
    return worst;
}

static void lesson07() {
    // Q1: 동전 {10, 50, 100, 500}은 금액 10~2,000에서 그리디 = DP, {1, 3, 4}는 금액 6에서 다름
    for (int amount = 10; amount <= 2000; amount += 10) {
        int rest = amount, greedy = 0;
        for (int coin : {500, 100, 50, 10}) {
            greedy += rest / coin;
            rest %= coin;
        }
        assert(static_cast<int>(min_coins({10, 50, 100, 500}, amount)->size()) == greedy);
    }
    assert(min_coins({1, 3, 4}, 6)->size() == 2);
    // Q2: (처리 1, 마감 100), (처리 10, 마감 10)
    assert(max_lateness({{1, 100}, {10, 10}}) == 1);
    assert(max_lateness({{10, 10}, {1, 100}}) == 0);
    // Q3: priority_queue 기본은 최대 힙
    priority_queue<int> pq;
    for (int x : {3, 1, 2}) pq.push(x);
    assert(pq.top() == 3);
    priority_queue<int, vector<int>, greater<int>> minpq;
    for (int x : {3, 1, 2}) minpq.push(x);
    assert(minpq.top() == 1);
    // 흔한 실수: 시작점 기준 정렬은 [1, 10], [2, 3], [4, 5]에서 점 1개로 판정
    vector<pair<int, int>> iv = {{1, 10}, {2, 3}, {4, 5}};
    sort(iv.begin(), iv.end());
    int count = 0;
    long long last = LLONG_MIN;
    for (auto [s, e] : iv) {
        if (s > last) {
            count++;
            last = e;
        }
    }
    assert(count == 1 && min_stabbing_points(iv) == 2);
    // 그림 예시 구간 5개: 점 2개
    assert(min_stabbing_points({{1, 4}, {2, 5}, {5, 7}, {6, 8}, {7, 9}}) == 2);
    // 흔한 실수: accumulate 초기값 0은 int 누적, 0LL은 long long 누적
    vector<int> big = {1000000000, 1000000000, 1000000000};
    static_assert(is_same<decltype(accumulate(big.begin(), big.end(), 0)), int>::value, "초기값 타입으로 누적");
    assert(accumulate(big.begin(), big.end(), 0LL) == 3000000000LL);
    // 4절 표: next_permutation은 정렬된 시작에서 순열 3! = 6개 방문
    vector<int> perm = {1, 2, 3};
    int perms = 0;
    do perms++;
    while (next_permutation(perm.begin(), perm.end()));
    assert(perms == 6);
    // 6절 예제 2번 케이스: (처리 5, 마감 3) 지연 2
    assert(max_lateness({{5, 3}}) == 2);
}

// 레슨 08 3-3 코드와 같은 구현
// x ≡ a (mod m), x ≡ b (mod n)인 최소 0 이상 x, 없으면 -1
long long crt(long long a, long long m, long long b, long long n) {
    long long x = a;
    for (int k = 1; k <= n; k++) {
        if (x % n == b) return x;
        x += m;
    }
    return -1;
}

static void lesson08() {
    // Q1: C++ %는 왼쪽 값의 부호, 0 이상 보정은 (a % m + m) % m
    assert(-7 % 3 == -1);
    assert((-7 % 3 + 3) % 3 == 2);
    // Q2: 곱 4 × 10^9 × 6 × 10^9는 long long 범위 초과, 나누기 먼저 계산
    long long a = 4000000000LL, b = 6000000000LL;
    assert(a > LLONG_MAX / b);
    assert(gcd_ll(a, b) == 2000000000LL);
    assert(lcm_ll(a, b) == 12000000000LL);
    assert(std::lcm(a, b) == 12000000000LL);
    // Q3: x ≡ 2 (mod 3), x ≡ 3 (mod 5): 후보 2, 5, 8 중 3번째
    assert(crt(2, 3, 3, 5) == 8);
    assert((8 - 2) / 3 + 1 == 3);  // 후보 2, 5, 8 중 3번째
    assert(crt(0, 2, 1, 4) == -1);  // 짝수는 4로 나눈 나머지 1 불가
    // 요약 표: 10^6 이하 소수 78,498개, 50 이하 15개
    vector<bool> p = sieve(1000000);
    assert(count(p.begin(), p.end(), true) == 78498);
    assert(count(p.begin(), p.begin() + 51, true) == 15);
    // 흔한 실수: sqrt(10^18 - 1)의 double 결과는 10^9, 실제 정수 제곱근은 999,999,999
    long long big = 1000000000000000000LL - 1;
    assert(static_cast<long long>(sqrt(static_cast<double>(big))) == 1000000000LL);
    assert(999999999LL * 999999999LL <= big && 1000000000LL * 1000000000LL > big);
    // 흔한 실수: pow(3, 39)는 double 오차
    long long exact = 1;
    for (int i = 0; i < 39; i++) exact *= 3;
    assert(exact == 4052555153018976267LL);
    assert(static_cast<long long>(pow(3, 39)) != exact);
    // 흔한 실수: 1e18 + 1은 double 상수, +1 소실
    assert(static_cast<long long>(1e18 + 1) == 1000000000000000000LL);
    // 1-3: 46,341^2은 int 범위 초과
    assert(46341LL * 46341 > INT_MAX && 46340LL * 46340 <= INT_MAX);
    // 4-2: 20!은 long long 범위 이내, 21!은 초과
    long long f = 1;
    for (int i = 2; i <= 20; i++) f *= i;
    assert(f == 2432902008176640000LL && f > LLONG_MAX / 21);
    // 역원: 페르마 소정리 a^(p-2)
    assert(3 * mod_pow(3, 1000000005, 1000000007) % 1000000007 == 1);
}

static void lesson09() {
    // Q1: binary_search는 존재 여부만 반환, lower_bound 위치 2
    vector<int> v = {1, 3, 5};
    assert(!binary_search(v.begin(), v.end(), 4));
    assert(lower_bound(v.begin(), v.end(), 4) - v.begin() == 2);
    // Q2: [1, 3, 3, 3, 7]: lower 1, upper 4, 개수 3
    vector<int> arr = {1, 3, 3, 3, 7};
    auto [lo_it, hi_it] = equal_range(arr.begin(), arr.end(), 3);
    assert(lo_it - arr.begin() == 1 && hi_it - arr.begin() == 4 && hi_it - lo_it == 3);
    // Q3: lo = 0, hi = 1, 내림 mid와 lo = mid 갱신은 상태 변화 없음
    int lo = 0, hi = 1;
    int mid = (lo + hi) / 2;
    int next_lo = mid;  // ok(mid)가 항상 true
    assert(next_lo == lo && hi == 1);
    int up = (lo + hi + 1) / 2;
    assert(up == 1);  // 올림 mid는 lo = 1로 종료
    // 요약 표: N = 10^6 비교 약 20회
    assert(static_cast<int>(ceil(log2(1000000.0))) == 20);
    // 흔한 실수: lower_bound 결과가 end()인지 확인 후 역참조
    assert(lower_bound(v.begin(), v.end(), 9) == v.end());
    // 흔한 실수: 정렬 없이 unique는 인접 중복만 제거
    vector<int> u = {1, 2, 1};
    u.erase(unique(u.begin(), u.end()), u.end());
    assert((u == vector<int>{1, 2, 1}));
    vector<int> s = {1, 2, 1};
    sort(s.begin(), s.end());
    s.erase(unique(s.begin(), s.end()), s.end());
    assert((s == vector<int>{1, 2}));
    // 4절 표: set 멤버 함수 lower_bound
    set<int> st = {1, 3, 5};
    assert(*st.lower_bound(4) == 5 && st.lower_bound(6) == st.end());
}

static void lesson10() {
    // Q1: [2, 1, 3, 4, 1, 1], 합 6 이하 최장 길이 3
    assert(longest_with_sum_at_most({2, 1, 3, 4, 1, 1}, 6) == 3);
    // Q2: 음수 포함 [5, -5, 0], 합 0 이하: 투 포인터 2, 실제 3
    assert(longest_with_sum_at_most({5, -5, 0}, 0) == 2);
    assert(5 + -5 + 0 <= 0);
    // Q3, 그림: 포인터 이동 r 6회, l 3회, 합계 9 <= 2N
    vector<int> a = {2, 1, 3, 4, 1, 1};
    int l = 0, moves_l = 0, moves_r = 0;
    long long sum = 0;
    for (int r = 0; r < 6; r++) {
        moves_r++;
        sum += a[r];
        while (sum > 6 && l <= r) {
            sum -= a[l++];
            moves_l++;
        }
    }
    assert(moves_r == 6 && moves_l == 3 && moves_r + moves_l <= 12);
    assert(6 * 7 / 2 == 21);
    // 흔한 실수: 정렬 없이 쌍 투 포인터 적용 [5, 1, 3], D = 1에서 결과 3, 정답 0
    vector<long long> b = {5, 1, 3};
    long long cnt = 0;
    for (int ll = 0, r = 0; r < 3; r++) {
        while (b[r] - b[ll] > 1) ll++;
        cnt += r - ll;
    }
    assert(cnt == 3);
    // 쌍 개수 최대 N(N - 1) / 2는 int 범위 초과
    assert(100000LL * 99999 / 2 > INT_MAX);
}

static void lesson11() {
    // Q1: operator[]는 없는 키를 값 0으로 추가, at은 out_of_range 예외
    unordered_map<string, int> m;
    assert(m["a"] == 0 && m.size() == 1);
    bool thrown = false;
    try {
        (void)m.at("b");
    } catch (const out_of_range&) {
        thrown = true;
    }
    assert(thrown && m.size() == 1);
    // Q2: map은 키 오름차순 순회
    map<string, int> sorted_map;
    sorted_map["b"] = 1;
    sorted_map["a"] = 2;
    assert(sorted_map.begin()->first == "a");
    // Q3: pair 키는 set 사용 가능 (unordered_set<pair<int, int>>은 컴파일 오류)
    set<pair<int, int>> ps;
    ps.insert({1, 2});
    ps.insert({1, 2});
    assert(ps.size() == 1);
    // 흔한 실수: if (m[key])로 존재 확인 시 키 추가
    unordered_map<int, int> cnt;
    if (cnt[7]) assert(false);
    assert(cnt.size() == 1 && cnt.count(8) == 0 && cnt.size() == 1);
    assert(cnt.find(9) == cnt.end() && cnt.size() == 1);
    // 흔한 실수: 순회 중 삭제는 erase 반환 반복자 사용
    unordered_map<int, int> h = {{1, 1}, {2, 2}, {3, 3}, {4, 4}};
    for (auto it = h.begin(); it != h.end();) {
        if (it->first % 2 == 0) it = h.erase(it);
        else ++it;
    }
    assert(h.size() == 2 && h.count(1) && h.count(3));
    // pair를 long long 1개로 변환한 키
    auto key = [](long long x, long long y) { return x * 1000000001LL + y; };
    unordered_map<long long, int> enc;
    enc[key(1, 2)]++;
    enc[key(2, 1)]++;
    assert(enc.size() == 2);
    // 1-4: 기본 최대 부하율 1.0, 부하율이 최대 부하율 이하로 유지
    unordered_map<int, int> lf;
    assert(lf.max_load_factor() == 1.0f);
    for (int k = 0; k < 1000; k++) lf[k] = k;
    assert(lf.load_factor() <= lf.max_load_factor());
    assert(lf.bucket(500) < lf.bucket_count());
    // 4절 표: insert().second, try_emplace 반환값
    unordered_set<int> us;
    assert(us.insert(3).second && !us.insert(3).second);
    auto [it2, added] = lf.try_emplace(5, 100);
    assert(!added && it2->second == 5);
}

int main() {
    lesson01();
    lesson02();
    lesson03();
    lesson04();
    lesson05();
    lesson06();
    lesson07();
    lesson08();
    lesson09();
    lesson10();
    lesson11();
    return 0;
}
