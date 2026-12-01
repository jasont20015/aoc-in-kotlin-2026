fun main() {
    fun part1(input: List<String>): Long {
        val occurenceHashMap = mutableMapOf<Long, Long>()
        for (line in input) {
            occurenceHashMap[line.trim().toLong()] = occurenceHashMap.getOrDefault(line.trim().toLong(), 0L) + 1
        }
        val valueList = occurenceHashMap.toList().sortedByDescending { it.second }
        return valueList[0].first * valueList[1].first * valueList[2].first
    }

    fun part2(input: List<String>): Long {
        val occurenceHashMap = mutableMapOf<Long, Long>()
        for (line in input) {
            occurenceHashMap[line.trim().toLong()] = occurenceHashMap.getOrDefault(line.trim().toLong(), 0L) + 1
        }
        val valueList = occurenceHashMap.toList().sortedBy { it.second }
        return valueList[0].first * valueList[1].first * valueList[2].first
    }

    val testInput = readInput("Day01_test")
    check(part2(testInput) == 193050L)


    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
