fun main() {
    fun part1(input: List<String>): Int {
        var squares = 0
        val trees = mutableSetOf<Pair<Int, Int>>()

        input.forEachIndexed { rownum, row ->
            row.forEachIndexed { colnum, column ->
                if(column == '#'){
                    trees.add(Pair(rownum, colnum))
                }
            }
        }
        for(tree in trees){
            val row = tree.first
            val column = tree.second

            for(width in 1..140){
                if((row+width to column in trees) && (row+width to column+width in trees) && (row to column+width in trees)){
                    squares++
                }
            }
        }
        return squares
    }
    
    fun part2(input: List<String>): Int {
        var squares = 0
        val trees = mutableListOf<Pair<Int, Int>>()

        input.forEachIndexed { rownum, row ->
            row.forEachIndexed { colnum, column ->
                if(column == '#'){
                    trees.add(Pair(rownum, colnum))
                }
            }
        }
        for (i in trees.indices) {
            for (j in trees.indices) {
                if (i == j) continue

                val (row1, col1) = trees[i]
                val (row2, col2) = trees[j]
                val rowdiff = row2 - row1
                val coldiff = col2 - col1

                if (rowdiff >= 0 &&
                    coldiff > 0 &&
                    trees.contains(Pair(row1 + coldiff, col1 - rowdiff)) &&
                    trees.contains(Pair(row2 + coldiff, col2 - rowdiff))
                ) {
                    squares++
                }
            }
        }
        return squares
    }
    
    val testInput = readInput("Day03_test")
    check(part2(testInput) == 196)
    
    
    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
