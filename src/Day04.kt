fun main() {
    fun shortestRepeatingLength(input: String): Int{

        val masks = IntArray(input.length) { i ->
            when (input[i]) {
                'r' -> 1 shl 0
                'o' -> 1 shl 1
                'y' -> 1 shl 2
                'g' -> 1 shl 3
                'b' -> 1 shl 4
                'v' -> 1 shl 5
                '?' -> 0
                else -> throw IllegalArgumentException("Invalid character: ${input[i]}")
            }
        }
        for(char in 1..input.length){
            var isValid = true
            for (offset in 0 ..<char){
                var mask = 0
                for(i in offset until input.length step char){
                    mask = mask or masks[i]
                }
                if((mask and (mask-1)) != 0){
                    isValid = false
                    break
                }
            }
            if (isValid){
                return char
            }
        }
        return input.length


    }
    fun part1(input: List<String>): Long {
        var total = 0L
        for(line in input){
            total += shortestRepeatingLength(line)
        }
        return total
    }
    
    fun part2(input: List<String>): Long {
        val newInput = input.joinToString("")
        return shortestRepeatingLength(newInput).toLong()
    }
    
    val testInput = readInput("Day04_test")
    check(part2(testInput) == 16L)
    
    
    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
