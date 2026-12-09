enum class PossibleDirection {
    YES,
    NO,
    MAYBE
}

fun main() {
    fun wouldFormIncompleteLoop(grid: List<String>, numberTraces: Int, rowIndex: Int, colIndex: Int, dRow: Int, dCol: Int, dRow2: Int, dCol2: Int): Boolean {
        var stepRow = dRow
        var stepCol = dCol
        var currentRow = rowIndex + dRow
        var currentCol = colIndex + dCol
        var numberCells = 2

        while (true) {
            if (currentRow == rowIndex + dRow2 && currentCol == colIndex + dCol2) {
                break
            }
            val cell = grid[currentRow][currentCol]
            if (cell == '.') {
                break
            }
            numberCells += 1
            if (cell in "|LJ" && stepRow != 1) {
                stepRow = -1
                stepCol = 0
                currentRow += stepRow
                currentCol += stepCol
                continue
            }
            if (cell in "|F7" && stepRow != -1) {
                stepRow = 1
                stepCol = 0
                currentRow += stepRow
                currentCol += stepCol
                continue
            }
            if (cell in "-7J" && stepCol != 1) {
                stepRow = 0
                stepCol = -1
                currentRow += stepRow
                currentCol += stepCol
                continue
            }
            if (cell in "-FL" && stepCol != -1) {
                stepRow = 0
                stepCol = 1
                currentRow += stepRow
                currentCol += stepCol
                continue
            }
        }
        return currentRow == rowIndex + dRow2 && currentCol == colIndex + dCol2 && numberCells < numberTraces
    }

    fun getConUp(grid: List<String>, rowIndex: Int, colIndex: Int): PossibleDirection {
        if (rowIndex == 0) {
            return PossibleDirection.NO
        }
        if (grid[rowIndex - 1][colIndex] in "#-LJ") {
            return PossibleDirection.NO
        }
        if (grid[rowIndex - 1][colIndex] in "|F7") {
            return PossibleDirection.YES
        }
        return PossibleDirection.MAYBE
    }

    fun getConDown(grid: List<String>, rowIndex: Int, colIndex: Int): PossibleDirection {
        if (rowIndex == grid.size - 1) {
            return PossibleDirection.NO
        }
        if (grid[rowIndex + 1][colIndex] in "#-F7") {
            return PossibleDirection.NO
        }
        if (grid[rowIndex + 1][colIndex] in "|LJ") {
            return PossibleDirection.YES
        }
        return PossibleDirection.MAYBE
    }

    fun getConLeft(grid: List<String>, rowIndex: Int, colIndex: Int): PossibleDirection {
        if (colIndex == 0) {
            return PossibleDirection.NO
        }
        if (grid[rowIndex][colIndex - 1] in "#|7J") {
            return PossibleDirection.NO
        }
        if (grid[rowIndex][colIndex - 1] in "-FL") {
            return PossibleDirection.YES
        }
        return PossibleDirection.MAYBE
    }

    fun getConRight(grid: List<String>, rowIndex: Int, colIndex: Int): PossibleDirection {
        if (colIndex == grid[0].length - 1) {
            return PossibleDirection.NO
        }
        if (grid[rowIndex][colIndex + 1] in "#|FL") {
            return PossibleDirection.NO
        }
        if (grid[rowIndex][colIndex + 1] in "-7J") {
            return PossibleDirection.YES
        }
        return PossibleDirection.MAYBE
    }

    fun part1(input: List<String>): Long {
        val grid = input.toMutableList()
        val baseCosts = mapOf(
            '|' to 2,
            '-' to 3,
            'F' to 5,
            '7' to 7,
            'L' to 11,
            'J' to 13,
        )
        var keepChecking = true

        while (keepChecking) {
            keepChecking = false
            for (rowIndex in grid.indices) {
                for (colIndex in grid[rowIndex].indices) {
                    if (grid[rowIndex][colIndex] != '.') continue

                    val up = getConUp(grid, rowIndex, colIndex)
                    val down = getConDown(grid, rowIndex, colIndex)
                    val left = getConLeft(grid, rowIndex, colIndex)
                    val right = getConRight(grid, rowIndex, colIndex)

                    val replacement = when {
                        (up == PossibleDirection.YES && down == PossibleDirection.YES) ||
                                (left == PossibleDirection.NO && right == PossibleDirection.NO) -> '|'

                        (left == PossibleDirection.YES && right == PossibleDirection.YES) ||
                                (up == PossibleDirection.NO && down == PossibleDirection.NO) -> '-'

                        (right == PossibleDirection.YES && down == PossibleDirection.YES) ||
                                (up == PossibleDirection.NO && left == PossibleDirection.NO) -> 'F'

                        (left == PossibleDirection.YES && down == PossibleDirection.YES) ||
                                (up == PossibleDirection.NO && right == PossibleDirection.NO) -> '7'

                        (right == PossibleDirection.YES && up == PossibleDirection.YES) ||
                                (down == PossibleDirection.NO && left == PossibleDirection.NO) -> 'L'

                        (left == PossibleDirection.YES && up == PossibleDirection.YES) ||
                                (down == PossibleDirection.NO && right == PossibleDirection.NO) -> 'J'

                        else -> null
                    }

                    if (replacement != null) {
                        grid[rowIndex] = grid[rowIndex].replaceRange(colIndex..colIndex, replacement.toString())
                        keepChecking = true
                    }
                }
            }
        }
        var sum = 0L
        grid.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { colIndex, column ->
                if (column in baseCosts) {
                    sum += baseCosts[column]!!.times((1 + rowIndex + 1000 * colIndex))
                }
            }
        }
        return sum
    }

    fun part2(input: List<String>): Long {
        val grid = input.toMutableList()
        var numberTraces = 0
        for(line in input){
            for(char in line){
                if(char != '#'){
                    numberTraces++
                }
            }
        }

        val baseCosts = mapOf(
            '|' to 2,
            '-' to 3,
            'F' to 5,
            '7' to 7,
            'L' to 11,
            'J' to 13,
        )
        var keepChecking = true

        while (keepChecking) {
            keepChecking = false
            for (rowIndex in grid.indices) {
                for (colIndex in grid[rowIndex].indices) {
                    if (grid[rowIndex][colIndex] != '.') continue

                    var up = getConUp(grid, rowIndex, colIndex)
                    var down = getConDown(grid, rowIndex, colIndex)
                    var left = getConLeft(grid, rowIndex, colIndex)
                    var right = getConRight(grid, rowIndex, colIndex)

                    if (up == PossibleDirection.YES) {
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, -1, 0, 0, -1)) {
                            left = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, -1, 0, 0, 1)) {
                            right = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, -1, 0, 1, 0)) {
                            down = PossibleDirection.NO
                        }
                    }
                    if (down == PossibleDirection.YES) {
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 1, 0, 0, -1)) {
                            left = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 1, 0, 0, 1)) {
                            right = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 1, 0, -1, 0)) {
                            up = PossibleDirection.NO
                        }
                    }
                    if (left == PossibleDirection.YES) {
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 0, -1, -1, 0)) {
                            up = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 0, -1, 1, 0)) {
                            down = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 0, -1, 0, 1)) {
                            right = PossibleDirection.NO
                        }
                    }
                    if (right == PossibleDirection.YES) {
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 0, 1, -1, 0)) {
                            up = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 0, 1, 1, 0)) {
                            down = PossibleDirection.NO
                        }
                        if (wouldFormIncompleteLoop(grid, numberTraces, rowIndex, colIndex, 0, 1, 0, -1)) {
                            left = PossibleDirection.NO
                        }
                    }

                    val replacement = when {
                        (up == PossibleDirection.YES && down == PossibleDirection.YES) ||
                                (left == PossibleDirection.NO && right == PossibleDirection.NO) -> '|'

                        (left == PossibleDirection.YES && right == PossibleDirection.YES) ||
                                (up == PossibleDirection.NO && down == PossibleDirection.NO) -> '-'

                        (right == PossibleDirection.YES && down == PossibleDirection.YES) ||
                                (up == PossibleDirection.NO && left == PossibleDirection.NO) -> 'F'

                        (left == PossibleDirection.YES && down == PossibleDirection.YES) ||
                                (up == PossibleDirection.NO && right == PossibleDirection.NO) -> '7'

                        (right == PossibleDirection.YES && up == PossibleDirection.YES) ||
                                (down == PossibleDirection.NO && left == PossibleDirection.NO) -> 'L'

                        (left == PossibleDirection.YES && up == PossibleDirection.YES) ||
                                (down == PossibleDirection.NO && right == PossibleDirection.NO) -> 'J'

                        else -> null
                    }

                    if (replacement != null) {
                        grid[rowIndex] = grid[rowIndex].replaceRange(colIndex..colIndex, replacement.toString())
                        keepChecking = true
                    }
                }
            }
        }

        var sum = 0L
        grid.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { colIndex, column ->
                if (column in baseCosts) {
                    sum += baseCosts[column]!!.times((1 + rowIndex + 1000 * colIndex))
                }
            }
        }
        return sum
    }

    val testInput = readInput("Day09_test")
    check(part2(testInput) == 2663193L)


    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}
