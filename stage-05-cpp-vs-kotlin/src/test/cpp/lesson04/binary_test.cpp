// 레슨 04: 컴파일 결과가 OS 실행 파일 형식인지 확인, sumTo 결과 확인
#include "lesson04/sum_to.cpp"

#include <cassert>
#include <fstream>

// 실행 파일 앞 4바이트: macOS Mach-O 64비트 CF FA ED FE, Linux ELF 7F 45 4C 46
void nativeExecutable(const char* self) {
    std::ifstream in(self, std::ios::binary);
    unsigned char magic[4]{};
    in.read(reinterpret_cast<char*>(magic), 4);
    bool macho = magic[0] == 0xCF && magic[1] == 0xFA && magic[2] == 0xED && magic[3] == 0xFE;
    bool elf = magic[0] == 0x7F && magic[1] == 'E' && magic[2] == 'L' && magic[3] == 'F';
    assert(macho || elf);
}

int main(int, char** argv) {
    nativeExecutable(argv[0]);
    assert(sumTo(0) == 0);
    assert(sumTo(100) == 5050);
    assert(sumTo(100'000) == 5'000'050'000LL);
}
