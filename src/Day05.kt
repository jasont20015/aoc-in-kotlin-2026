typealias Op = (Int) -> Int
fun main() {
    fun action(button: String): Op = when {
        button == "[bksp]" -> { n -> n / 10 }
        button == "[oct]" -> { n -> n.toString(8).toInt() }
        button[1] == '*' -> button[2].digitToInt().let { k -> { n -> n * k } }
        button[1] == '/' -> button[2].digitToInt().let { k -> { n -> n / k } }
        button.length == 3 -> button[1].digitToInt().let { d -> { n -> 10 * n + d } }
        else -> {
            val a = button[1]
            val b = button[4];
            { n -> n.toString().replace(a, b).toInt() }
        }
    }

    fun withMaxLimit(action: Op, max: Int = 9999): Op = { n ->
        action(n).takeIf { it <= max } ?: n
    }
    fun parseRaw(raw: String): List<Op> {
        val buttons = raw.split(' ').filter { it.isNotEmpty() }
        return buttons.map { withMaxLimit(action(it)) }
    }

    fun part1(input: List<String>): Long {
        val data = parseRaw(input[0])

        val reachable = mutableSetOf<Int>()
        val stk = ArrayDeque<Pair<Int, Int>>()
        stk.add(0 to 0)
        while (stk.isNotEmpty()) {
            val (cur, steps) = stk.removeLast()
            reachable.add(cur)
            for (button in data) {
                if (steps == 2) {
                    reachable.add(button(cur))
                } else {
                    stk.add(button(cur) to steps + 1)
                }
            }
        }
        return reachable.sumOf { it.toLong() }
    }
    
    fun part2(input: List<String>): Long {
        val data = parseRaw(input[0])
        val reachable = mutableSetOf<Int>()
        val stk = ArrayDeque<Int>()
        stk.add(0)
        while (stk.isNotEmpty()) {
            val cur = stk.removeLast()
            if (!reachable.add(cur)) continue
            for (button in data) {
                val res = button(cur)
                if (res in reachable) continue
                stk.add(res)
            }
        }
        return reachable.sumOf { it.toLong() }
    }

    
    val testInput = readInput("Day05_test")
    check(part2(testInput) == 35332647L)
    
    
    val input = readInput("Day05")
    part1(input).println()
    part2(input).println()
}
