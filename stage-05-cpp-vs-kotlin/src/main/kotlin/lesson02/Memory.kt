package lesson02

// 레슨 02: 참조 의미론, 명시적 복사, use 블록 (C++ 대응: lesson02/memory.hpp)

// 배열 매개변수 수정: 같은 객체 참조이므로 호출부 배열 변경 (C++ setFirstRef와 같은 결과)
fun setFirst(a: IntArray, x: Int) {
    a[0] = x
}

// 원본 유지가 필요하면 명시적 복사 (C++ setFirstCopy와 같은 결과)
fun withFirst(a: IntArray, x: Int): IntArray = a.copyOf().also { it[0] = x }

// 가변 프로퍼티 객체: 대입은 참조 복사
data class Counter(var value: Int)

// AutoCloseable + use: 블록 종료 시 close 호출, 예외 발생 시에도 호출 (C++ Guard 소멸자 대응)
class Resource(private val log: MutableList<String>, private val name: String) : AutoCloseable {
    init {
        log += "open $name"
    }

    override fun close() {
        log += "close $name"
    }
}

// 값이 없을 수 있는 반환: Int? (C++ std::optional<int> 대응)
fun findIndex(values: List<Int>, x: Int): Int? = values.indexOf(x).takeIf { it >= 0 }
