package lesson01

fun greeting(name: String): String = "Hello, $name!"

// raw string: 백슬래시를 이스케이프 없이 그대로 출력
fun asciiCat(): String = """
    /\_/\
   ( o.o )
    > ^ <
""".trimIndent()

fun main() {
    println(greeting("Kotlin"))
    println(asciiCat())
}
