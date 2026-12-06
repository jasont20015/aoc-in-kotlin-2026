import kotlin.math.sqrt

data class Point(val x: Int, val y: Int)

fun main() {

    fun buildGraph(input: List<String>): MutableMap<Int, MutableList<Int>> {
        val connections = mutableMapOf<Int, MutableList<Int>>()
        for (line in input) {
            val current = line.split("-")[0].toInt()
            val connectedTo = line.split("-")[1].split(",").map { it.toInt() }
            var currentConnections = connections.getOrDefault(current, mutableListOf())
            currentConnections = currentConnections.toMutableList()
            currentConnections.addAll(connectedTo)
            connections[current] = currentConnections
            connectedTo.forEach { connectedTo ->
                val newVal = connections.getOrDefault(connectedTo, mutableListOf()).toMutableList()
                newVal.add(current)
                connections[connectedTo] = newVal
            }
        }
        return connections
    }

    fun findCenter(input: Map<Int, MutableList<Int>>): Int? {
        val graph = input.toMutableMap()
        if (graph.size <= 1)
            return graph.keys.firstOrNull()

        while (graph.size > 1) {
            val outer = graph.filterValues { it.size <= 3 }.keys.toList()
            for (node in outer) {
                val neighbours = graph.remove(node) ?: continue
                for (neighbour in neighbours) {
                    graph[neighbour]?.remove(node)
                }
            }
        }
        return graph.keys.firstOrNull()
    }

    fun part1(input: List<String>): Long {
        val graph = buildGraph(input)
        val center = findCenter(graph)
        if (center != null) {
            return center.toLong()
        }
        throw Exception()
    }


    fun shortestPath(graph: Map<Int, List<Int>>, start: Int, goal: Int): List<Int> {
        if (start == goal) return listOf(start)

        val parent = mutableMapOf<Int, Int?>(start to null)
        val queue = ArrayDeque<Int>()
        queue.add(start)


        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            if (node == goal) break
            for (neighbour in graph[node]!!) {
                if (neighbour !in parent) {
                    parent[neighbour] = node
                    queue.add(neighbour)
                }
            }
        }

        val path = mutableListOf<Int>()
        var current: Int? = goal
        while (current != null) {
            path.add(current)
            current = parent[current]
        }
        return path.reversed()
    }

    fun matchesAnchors(
        anchors: Map<Int, Point>,
        positions: Map<Int, Point>,
        transform: (Point) -> Point
    ): Boolean {
        for ((id, real) in anchors) {
            val gridPoint = positions[id] ?: return false
            if (transform(gridPoint) != real) {
                return false
            }
        }
        return true
    }

    fun findCoordinate(graph: Map<Int, List<Int>>, anchors: Map<Int, Point>, targetId: Int): Point? {
        val sideLength = sqrt(graph.size.toDouble()).toInt()

        val corners = graph.filterValues { it.size == 2 }.keys.toList()
        val firstCorner = corners[0]
        val sideCorners =
            corners.filter { it != firstCorner && shortestPath(graph, firstCorner, it).size == sideLength }
        val oppositeCorner =
            corners.first { it != firstCorner && shortestPath(graph, firstCorner, it).size == 2 * sideLength - 1 }

        val topPath = shortestPath(graph, firstCorner, sideCorners[0])
        val botPath = shortestPath(graph, sideCorners[1], oppositeCorner)

        val grid = topPath.zip(botPath).map { (x, y) -> shortestPath(graph, x, y) }

        val positions = mutableMapOf<Int, Point>()
        for (row in grid.indices) {
            for (column in grid[row].indices) {
                positions[grid[row][column]] = Point(row, column)
            }
        }

        val targetPos = positions[targetId]!!

        for (offsetX in -100..100) {
            for (offsetY in -100..100) {
                for (flipX in listOf(-1, 1)) {
                    for (flipY in listOf(-1, 1)) {
                        val normal = { p: Point -> Point(p.x * flipX + offsetX, p.y * flipY + offsetY) }
                        if (matchesAnchors(anchors, positions, normal)) {
                            return normal(targetPos)
                        }

                        val swapped = { p: Point -> Point(p.y * flipX + offsetX, p.x * flipY + offsetY) }
                        if (matchesAnchors(anchors, positions, swapped)) {
                            return swapped(targetPos)
                        }
                    }
                }
            }
        }

        return null
    }


    fun part2(input: List<String>): Point? {
        val graph = buildGraph(input)

        val anchors = mapOf(
            1 to Point(47, 30),
            2 to Point(29, 59),
            3 to Point(56, 35)
        )
        val targetId = 2026
        return findCoordinate(graph, anchors, targetId)
    }

    val testInput = readInput("Day06_test")
    check(part1(testInput) == 6L)


    val input = readInput("Day06")
    part1(input).println()
    part2(input).println()
}
