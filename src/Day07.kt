import kotlin.math.abs

fun main(){
    fun parsePoint(text: String): Point {
        val (x, y) = text.split(",").map { it.trim().toInt() }
        return Point(x, y)
    }

    fun parseEquation(line: String): MutableMap<String, Int> {
        val words = line.split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when (words.size) {
            4 -> {
                val (x, y) = parsePoint(words[3])
                mutableMapOf(words[0] to 1, "#x" to x, "#y" to y)
            }
            5 -> {
                val (x, y) = parsePoint(words[2])
                mutableMapOf(words[0] to 1, words[4] to -1, "#x" to x, "#y" to y)
            }
            6 -> {
                mutableMapOf(words[0] to 2, words[3] to -1, words[5] to -1, "#x" to 0, "#y" to 0)
            }
            else -> throw IllegalArgumentException("Unrecognized line: $line")
        }
    }

    fun gcd(a: Int, b: Int): Int = if (b == 0) abs(a) else gcd(b, a % b)

    fun eliminate(target: MutableMap<String, Int>, pivotRow: Map<String, Int>, name: String) {
        val f = target[name] ?: return
        if (f == 0) return
        val p = pivotRow.getValue(name)

        for (key in target.keys + pivotRow.keys) {
            target[key] = (target[key] ?: 0) * p - (pivotRow[key] ?: 0) * f
        }

        val g = target.values.fold(0) { acc, v -> gcd(acc, v) }
        if (g > 1) {
            for (key in target.keys) target[key] = target.getValue(key) / g
        }
    }

    fun part1(input: List<String>): String {
        val solved = mutableMapOf<String, MutableMap<String, Int>>()
        for (line in input) {
            val equation = parseEquation(line)

            for ((solvedName, row) in solved) eliminate(equation, row, solvedName)

            val pivot = equation.entries.firstOrNull {
                it.key != "#x" && it.key != "#y" && it.value != 0
            }?.key ?: continue

            for (row in solved.values) eliminate(row, equation, pivot)
            solved[pivot] = equation
        }
        val row = solved.getValue("SHOVEL")
        val k = row.getValue("SHOVEL")
        return "${row.getValue("#x") / k},${row.getValue("#y") / k}"
    }

    fun part2(input: List<String>): String {
        val solved = mutableMapOf<String, MutableMap<String, Int>>()
        for (line in input) {
            val equation = parseEquation(line)

            for ((solvedName, row) in solved) eliminate(equation, row, solvedName)

            val pivot = equation.entries.firstOrNull {
                it.key != "#x" && it.key != "#y" && it.value != 0
            }?.key ?: continue

            for (row in solved.values) eliminate(row, equation, pivot)
            solved[pivot] = equation
        }

        val row = solved.getValue("X")
        val k = row.getValue("X")
        return "${row.getValue("#x") / k},${row.getValue("#y") / k}"
    }
    
    val testInput = readInput("Day07_test")
    check(part1(testInput) == "10185,13797")
    
    
    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}
