import java.util.PriorityQueue


fun main() {
    data class Point(val y: Int, val x: Int) {
        operator fun plus(other: Point) = Point(y + other.y, x + other.x)
    }

    val directions = listOf(Point(-1, 0), Point(1, 0), Point(0, -1), Point(0, 1))

    fun isOpen(map: List<String>, p: Point) =
        p.y in map.indices && p.x in map[p.y].indices && map[p.y][p.x] != '#'

    fun getPosition(map: List<String>, target: Char) = map.indices.flatMap { y ->
        map[y].indices.filter { x -> map[y][x] == target }.map { x -> Point(y, x) }
    }

    fun distances(map: List<String>, start: Point): Map<Point, Int> {
        val distances = mutableMapOf(start to 0)
        val queue = ArrayDeque(listOf(start))

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in directions.map { current + it }) {
                if (isOpen(map, next) && next !in distances) {
                    distances[next] = distances.getValue(current) + 1
                    queue.add(next)
                }
            }
        }
        return distances
    }

    fun nearestExit(map: List<String>, start: Point) =
        distances(map, start).entries.first { (point, _) -> map[point.y][point.x] == 'S' }

    fun shortestPath(map: List<String>, starts: List<Point>, goals: List<Point>): Int {
        data class Node(val state: List<Point>, val cost: Int, val estimate: Int)

        val toGoal = goals.map { distances(map, it) }

        fun node(state: List<Point>, cost: Int) =
            Node(state, cost, cost + state.indices.maxOf { toGoal[it].getValue(state[it]) })

        val queue = PriorityQueue(compareBy<Node> { it.estimate })
        queue.add(node(starts, 0))
        val seen = mutableSetOf<List<Point>>()

        while (queue.isNotEmpty()) {
            val (state, cost) = queue.poll()
            if (state == goals) return cost
            if (!seen.add(state)) continue

            for (direction in directions) {
                val next = state.map { if (isOpen(map, it + direction)) it + direction else it }
                if (next !in seen) queue.add(node(next, cost + 1))
            }
        }
        return 0
    }

    fun parseMaps(input: List<String>) =
        input.joinToString("\n").split("\n\n").map { it.lines() }

    fun part1(input: List<String>): Long {
        val maps = parseMaps(input)

        var answer = 1L

        for (map in maps) {
            val mapSum = getPosition(map, '@').sumOf { nearestExit(map, it).value }
            answer *= mapSum
        }
        return answer
    }

    fun part2(input: List<String>): Long {
        val maps = parseMaps(input)

        var answer = 1L

        for (map in maps) {
            val starts = getPosition(map = map, target = '@')
            val exits = starts.map { nearestExit(map, it).key }
            answer *= shortestPath(map, starts, exits)
        }

        return answer
    }
    
    val testInput = readInput("Day10_test")
    check(part2(testInput) == 11424L)
    
    
    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}
