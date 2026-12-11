data class Instruction(val add: Boolean, val x: Long, val cond: String?, val y: Long)


fun main() {
    fun part1(input: List<String>): Long {
        val program = mutableListOf<Instruction>()
        for (line in input) {
            val parts = line.split(" ")
            val add = parts[2] == "acc"
            val x = if (add) parts[4].toLong() else parts[2].toLong()
            val hasCond = parts.size > 5
            val cond = if (hasCond) parts[7] else null
            val y = if (hasCond) parts[8].toLong() else 0L
            program.add(Instruction(add, x, cond, y))
        }
        var acc = 2026L
        for (i in program) {
            if ((i.cond == "<" && acc >= i.y) || (i.cond == ">" && acc <= i.y)) {
                continue
            }
            acc = if (i.add) acc + i.x else i.x - acc
        }
        return acc
    }

    fun mergeRanges(ranges: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        val merged = mutableListOf<Pair<Long, Long>>()
        for ((a, b) in ranges.sortedWith(compareBy({ it.first }, { it.second }))) {
            if (merged.isNotEmpty() && a <= merged.last().second + 1) {
                val (start, end) = merged.last()
                merged[merged.lastIndex] = start to maxOf(b, end)
            } else {
                merged.add(a to b)
            }
        }
        return merged
    }

    fun part2(input: List<String>): Long {
        var ranges = listOf(2026L to 2026L)
        val program = mutableListOf<Instruction>()
        for (line in input) {
            val parts = line.split(" ")
            val add = parts[2] == "acc"
            val x = if (add) parts[4].toLong() else parts[2].toLong()
            val hasCond = parts.size > 5
            val cond = if (hasCond) parts[7] else null
            val y = if (hasCond) parts[8].toLong() else 0
            program.add(Instruction(add, x, cond, y))
        }

        for (i in program.reversed()) {
            var lowCond = Long.MIN_VALUE
            var highCond = Long.MAX_VALUE
            if (i.cond == "<") {
                highCond = i.y - 1L
            } else if (i.cond == ">") {
                lowCond = i.y + 1L
            }
            val found = mutableListOf<Pair<Long, Long>>()
            for ((a, b) in ranges) {
                val (prevA, prevB) = if (i.add) (a - i.x to b - i.x) else (i.x - b to i.x - a)
                val low = maxOf(prevA, lowCond)
                val high = minOf(prevB, highCond)
                if (low <= high) {
                    found.add(low to high)
                }

                if (i.cond == "<" && maxOf(a, i.y) <= b) {
                    found.add(maxOf(a, i.y) to b)
                }
                if (i.cond == ">" && a <= minOf(b, i.y)) {
                    found.add(a to minOf(b, i.y))
                }
            }
            ranges = mergeRanges(found)
        }
        return ranges.sumOf { (a, b) -> b - a + 1 }
    }

    val testInput = readInput("Day11_test")
    check(part2(testInput) == 40L)


    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}
