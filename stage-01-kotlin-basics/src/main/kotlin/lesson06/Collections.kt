package lesson06

fun pipeline(numbers: List<Int>): List<Int> =
    numbers.filter { it > 2 }.map { it * 10 }.sorted().take(2)

fun wordFrequency(text: String): Map<String, Int> =
    text.split(" ").filter { it.isNotBlank() }.groupingBy { it }.eachCount()

data class Student(val name: String, val score: Int)

// 점수 내림차순, 같은 점수면 이름 오름차순
fun ranking(students: List<Student>): List<String> =
    students.sortedWith(compareByDescending<Student> { it.score }.thenBy { it.name }).map { it.name }

// 2차원 배열: n행 m열, 0으로 초기화
fun grid(n: Int, m: Int): Array<IntArray> = Array(n) { IntArray(m) }

fun countByFirstChar(words: List<String>): Map<Char, Int> {
    val counts = mutableMapOf<Char, Int>()
    for (word in words) {
        counts[word.first()] = counts.getOrDefault(word.first(), 0) + 1
    }
    return counts
}
