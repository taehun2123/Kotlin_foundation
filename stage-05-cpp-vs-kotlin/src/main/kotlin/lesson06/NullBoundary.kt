package lesson06

// 레슨 06: Java와 Kotlin 경계의 null 처리

// 매개변수 타입 String: Java에서 null을 전달하면 함수 시작 지점에서 NullPointerException
fun greet(name: String): String = "hi, $name"

// 플랫폼 타입 반환값을 String으로 반환: 컴파일러가 null 검사 코드를 삽입, null이면 NullPointerException
fun legacyName(id: Int): String = LegacyNames.find(id)

// 플랫폼 타입 반환값을 String?로 받아 기본값 처리
fun legacyNameLength(id: Int): Int {
    val name: String? = LegacyNames.find(id)
    return name?.length ?: 0
}

// @Nullable 반환값은 String?이므로 컴파일러가 null 처리를 요구
fun markedNameLength(id: Int): Int = MarkedNames.find(id)?.length ?: 0
