package com.nammametro.sahaya

import java.util.PriorityQueue
import kotlin.math.max

class DijkstraRouteEngine(private val stations: List<StationEntity>) {
    private val byId = stations.associateBy { it.id }

    fun route(sourceId: String, destinationId: String): RoutePlan {
        val graph = buildGraph()
        val distances = stations.associate { it.id to Int.MAX_VALUE }.toMutableMap()
        val previous = mutableMapOf<String, String?>()
        val queue = PriorityQueue(compareBy<Pair<String, Int>> { it.second })
        distances[sourceId] = 0
        queue += sourceId to 0

        while (queue.isNotEmpty()) {
            val (current, currentDistance) = queue.poll()
            if (current == destinationId) break
            if (currentDistance > (distances[current] ?: Int.MAX_VALUE)) continue

            graph[current].orEmpty().forEach { edge ->
                val nextDistance = currentDistance + edge.seconds
                if (nextDistance < (distances[edge.to] ?: Int.MAX_VALUE)) {
                    distances[edge.to] = nextDistance
                    previous[edge.to] = current
                    queue += edge.to to nextDistance
                }
            }
        }

        val path = buildPath(sourceId, destinationId, previous).ifEmpty { listOf(sourceId, destinationId) }
        val duration = max(5, ((distances[destinationId] ?: 300) / 60.0).toInt())
        
        val interchanges = findAllInterchanges(path)
        val fare = calculateFare(path.size)

        return RoutePlan(
            sourceId = sourceId,
            destinationId = destinationId,
            stationIds = path,
            fare = fare,
            durationMinutes = duration,
            interchanges = interchanges,
            steps = buildSteps(path, interchanges, stations)
        )
    }

    private fun findAllInterchanges(path: List<String>): List<String> {
        if (path.size < 2) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until path.size - 1) {
            val currStation = byId[path[i]]
            val nextStation = byId[path[i+1]]
            if (currStation != null && nextStation != null && currStation.line != nextStation.line) {
                // The station where we switch lines
                result.add(path[i])
            }
        }
        return result.distinct()
    }

    private fun calculateFare(stationCount: Int): Int {
        val n = stationCount - 1 // Number of segments between stations
        if (n <= 0) return 0
        
        // Accurate BMRCL tiered fare structure (approximate)
        // 1 stn: 10, 2 stns: 15, 3 stns: 20, then increments
        return when {
            n == 1 -> 10
            n == 2 -> 15
            n == 3 -> 20
            n == 4 -> 25
            n == 5 -> 30
            n == 6 -> 35
            n <= 8 -> 40
            n <= 10 -> 45
            n <= 12 -> 50
            n <= 14 -> 55
            n <= 17 -> 60
            n <= 20 -> 65
            n <= 23 -> 70
            n <= 26 -> 75
            n <= 30 -> 80
            n <= 35 -> 85
            else -> 90
        }.coerceIn(10, 90)
    }

    private fun buildGraph(): Map<String, List<Edge>> {
        val edges = mutableMapOf<String, MutableList<Edge>>()
        
        // Normal station to station connections
        stations.groupBy { it.line }.values.forEach { lineStations ->
            lineStations.sortedBy { it.orderIndex }.zipWithNext().forEach { (a, b) ->
                edges.getOrPut(a.id) { mutableListOf() } += Edge(b.id, 150)
                edges.getOrPut(b.id) { mutableListOf() } += Edge(a.id, 150)
            }
        }
        
        // Interchange connections (virtual edges between platforms)
        // 1. Majestic (Purple <-> Green)
        val majesticPurple = stations.find { it.nameEn == "Majestic" && it.line == MetroLine.PURPLE }
        val majesticGreen = stations.find { it.nameEn == "Majestic Green" && it.line == MetroLine.GREEN }
        if (majesticPurple != null && majesticGreen != null) {
            connect(edges, majesticPurple.id, majesticGreen.id, 240) // 4 mins transfer
        }

        // 2. RV Road (Green <-> Yellow)
        val rvRoadGreen = stations.find { it.nameEn == "Rashtreeya Vidyalaya Road" && it.line == MetroLine.GREEN }
        val rvRoadYellow = stations.find { it.nameEn == "RV Road Yellow" && it.line == MetroLine.YELLOW }
        if (rvRoadGreen != null && rvRoadYellow != null) {
            connect(edges, rvRoadGreen.id, rvRoadYellow.id, 240)
        }
        
        return edges
    }

    private fun connect(edges: MutableMap<String, MutableList<Edge>>, id1: String, id2: String, weight: Int) {
        edges.getOrPut(id1) { mutableListOf() } += Edge(id2, weight)
        edges.getOrPut(id2) { mutableListOf() } += Edge(id1, weight)
    }

    private fun buildPath(sourceId: String, destinationId: String, previous: Map<String, String?>): List<String> {
        val reversed = mutableListOf(destinationId)
        var current = destinationId
        while (current != sourceId) {
            current = previous[current] ?: return emptyList()
            reversed += current
        }
        return reversed.asReversed()
    }

    private data class Edge(val to: String, val seconds: Int)
}
