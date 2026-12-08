fun main() {
    fun part1(input: List<String>): String {
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toInt()
        val length = input[2].split(": ")[1].toInt()

        var iteration = 0
        var password = seed
        while (password.length < start+length) {
            val toAdd = password.substring(iteration, iteration + iteration+1).reversed()
            password += toAdd
            iteration++
        }

        return password.substring(start-1, start + length-1)
    }

    fun getChar(i: Long, seed: String): Char {
        var target = i
        while(target >= seed.length) {
            val x = target - seed.length
            val n = (isqrt(8*x+1)+1) / 2
            val offset = x - n * (n-1) / 2
            target = 2*n-2-offset
        }
        return seed[target.toInt()]
    }
    
    fun part2(input: List<String>): String {
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toLong() + 100_000_000_000_000
        val length = input[2].split(": ")[1].toInt()
        var password = ""

        for(i in start-1..<start+length-1){
           password += getChar(i, seed)
        }
        return password


    }
    
    val testInput = readInput("Day08_test")
    check(part2(testInput) == "edebcaac")
    
    
    val input = readInput("Day08")
    part1(input).println()
    part2(input).println()
}
