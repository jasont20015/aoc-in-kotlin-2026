fun main() {
    fun part1(input: List<String>): Int {
        val order = "roygbvroygbv"
        var initialPos = 0
        var travelled = 0
        for(char in input[0]){
            val nextPos = order.indexOf(char, initialPos+1)
            travelled += nextPos - initialPos
            initialPos = nextPos
            initialPos %= 6
        }
        return travelled
    }
    
    fun part2(input: List<String>): Int {
        val count = input[0].length
        return count * 6 - 5
    }
    
    val testInput = readInput("Day02_test")
//    check(part2(testInput) == 103)
    
    
    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()
}
