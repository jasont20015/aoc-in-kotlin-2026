import java.util.PriorityQueue
import kotlin.math.sqrt

data class Pos(val x: Int, val y: Int) {
    operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)
}
data class Room(val layout: Map<Pos, Char>, val floor: Set<Pos>)

data class State(val dist: Long, val pos: Pos, val side: Int)
fun main() {
    val moves = listOf(Pos(0, -1), Pos(1, 0), Pos(0, 1), Pos(-1, 0))

    fun bfs(start: Pos, floor: Set<Pos>): Map<Pos, Long> {
        val seen = hashMapOf(start to 0L)
        val queue = ArrayDeque(listOf(start to 0L))

        while (queue.isNotEmpty()) {
            val (pos, dist) = queue.removeFirst()
            for (move in moves) {
                val next = pos + move
                if (next in floor && seen.putIfAbsent(next, dist + 1) == null) {
                    queue.add(next to dist + 1)
                }
            }
        }
        return seen
    }

    fun dijkstra(
        sources: List<Pair<Pos, Int>>,
        layout: Map<Pos, Char>,
        tables: Map<Char, List<List<Long>>>,
    ): Map<Pair<Pos, Int>, Long> {
        val inf = Long.MAX_VALUE
        val dist = HashMap<Pair<Pos, Int>, Long>()
        val queue = PriorityQueue<State>(compareBy { it.dist })
        sources.forEach { (pos, side) -> queue.add(State(0, pos, side)) }

        while (queue.isNotEmpty()) {
            val (d, pos, side) = queue.poll()
            val key = pos to side
            if (key in dist) continue
            dist[key] = d

            tables.getValue(layout.getValue(pos))[side].forEachIndexed { other, step ->
                if (step < inf) queue.add(State(d + step, pos, other))
            }

            val next = pos + moves[side]
            if (next in layout) queue.add(State(d + 1, next, (side + 2) % 4))
        }
        return dist
    }

    fun part1(input: List<String>): Long {
        val inf = Long.MAX_VALUE
        val blocks = input.joinToString("\n")
            .trim()
            .split("\n\n")
            .map { it.trim().lines() }

        val data = blocks.chunked(3).associate { (header, recursive, mundane) ->
            val name = header.first().split('"')[1].single()
            val layout = mutableMapOf<Pos, Char>()
            val floor = mutableSetOf<Pos>()

            recursive.zip(mundane).forEachIndexed { r, (names, cells) ->
                names.zip(cells).forEachIndexed { c, (ch, cell) ->
                    val pos = Pos(c, r)
                    layout[pos] = ch
                    if (cell == '.') floor.add(pos)
                }
            }
            name to Room(layout, floor)
        }

        val size = sqrt(data.getValue('T').layout.size.toDouble()).toInt()
        val half = size / 2
        val doors = moves.map { Pos(half + half * it.x, half + half * it.y) }

        var tables: Map<Char, List<List<Long>>> = data.mapValues { (_, room) ->
            doors.map { door ->
                val seen = bfs(door, room.floor)
                doors.map { seen[it] ?: inf }
            }
        }

        val doorStarts = doors.mapIndexed { side, door -> listOf(door to side) }
        val leftEdge = List(size) { r -> Pos(0, r) to 3 }
        val starts = doorStarts + listOf(leftEdge)

        var result = inf

        repeat(9) {
            tables = data.mapValues { (name, room) ->
                val distances = starts.map { dijkstra(it, room.layout, tables) }

                if (name == 'T') {
                    result = (0 until size).minOf { r ->
                        distances.last()[Pos(size - 1, r) to 1] ?: inf
                    }
                }

                distances.map { dist ->
                    doors.mapIndexed { side, door -> dist[door to side] ?: inf }
                }
            }
        }

        return result
    }


    val testInput = readInput("Day12_test")
    check(part1(testInput) == 19472200L)


    val input = readInput("Day12")
    part1(input).println()
//    part2(input).println()
}
