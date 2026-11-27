package lesson03

fun nameLength(name: String?): Int = name?.length ?: 0

fun parseOrDefault(text: String?, default: Int): Int = text?.trim()?.toIntOrNull() ?: default

// 스마트 캐스트: null 검사 이후에는 String으로 취급
fun shout(text: String?): String {
    if (text == null) return "(없음)"
    return text.uppercase()
}

// EOF까지 읽기: readlnOrNull()은 입력이 끝나면 null 반환
fun readAllLines(): List<String> = generateSequence(::readlnOrNull).toList()
