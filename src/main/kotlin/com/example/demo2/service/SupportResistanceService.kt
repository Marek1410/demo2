package com.example.demo2.service

import com.example.demo2.model.LevelType
import com.example.demo2.model.OHLCV
import com.example.demo2.model.SupportResistanceLevel
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

@Service
class SupportResistanceService {

    fun calculateLevels(data: List<OHLCV>, smaValues: List<BigDecimal>): List<SupportResistanceLevel> {
        if (data.size < 20) return emptyList()

        val allLevels = mutableListOf<SupportResistanceLevel>()

        // 1. Pivot Points
        allLevels.addAll(findPivotPoints(data))

        // 2. Local Extrema
        allLevels.addAll(findLocalExtrema(data))

        // 3. SMA Levels
        allLevels.addAll(findSMALevels(data, smaValues))

        // 4. Fibonacci Levels
        allLevels.addAll(calculateFibonacciLevels(data))

        // 5. Cluster similar levels
        val clustered = clusterLevels(allLevels)

        // 6. Score and select top 5 each
        val supports = clustered.filter { it.type == LevelType.SUPPORT }
            .sortedByDescending { it.strength }
            .take(5)

        val resistances = clustered.filter { it.type == LevelType.RESISTANCE }
            .sortedByDescending { it.strength }
            .take(5)

        return supports + resistances
    }

    private fun findPivotPoints(data: List<OHLCV>, window: Int = 5): List<SupportResistanceLevel> {
        val levels = mutableListOf<SupportResistanceLevel>()

        for (i in window until data.size - window) {
            val current = data[i]

            // Check for resistance (high pivot)
            val isResistance = (i - window until i).all { data[it].high < current.high } &&
                              (i + 1..i + window).all { data[it].high < current.high }

            if (isResistance) {
                levels.add(
                    SupportResistanceLevel(
                        price = current.high,
                        type = LevelType.RESISTANCE,
                        strength = calculateRecencyWeight(i, data.size),
                        source = "Pivot Point"
                    )
                )
            }

            // Check for support (low pivot)
            val isSupport = (i - window until i).all { data[it].low > current.low } &&
                           (i + 1..i + window).all { data[it].low > current.low }

            if (isSupport) {
                levels.add(
                    SupportResistanceLevel(
                        price = current.low,
                        type = LevelType.SUPPORT,
                        strength = calculateRecencyWeight(i, data.size),
                        source = "Pivot Point"
                    )
                )
            }
        }

        return levels
    }

    private fun findLocalExtrema(data: List<OHLCV>, window: Int = 10): List<SupportResistanceLevel> {
        val levels = mutableListOf<SupportResistanceLevel>()

        for (i in window until data.size - window) {
            val windowData = data.subList(i - window, i + window + 1)
            val current = data[i]

            // Local maximum
            if (current.high == windowData.maxOf { it.high }) {
                levels.add(
                    SupportResistanceLevel(
                        price = current.high,
                        type = LevelType.RESISTANCE,
                        strength = calculateRecencyWeight(i, data.size) * 0.8,
                        source = "Local Maximum"
                    )
                )
            }

            // Local minimum
            if (current.low == windowData.minOf { it.low }) {
                levels.add(
                    SupportResistanceLevel(
                        price = current.low,
                        type = LevelType.SUPPORT,
                        strength = calculateRecencyWeight(i, data.size) * 0.8,
                        source = "Local Minimum"
                    )
                )
            }
        }

        return levels
    }

    private fun findSMALevels(data: List<OHLCV>, smaValues: List<BigDecimal>): List<SupportResistanceLevel> {
        if (data.isEmpty() || smaValues.isEmpty()) return emptyList()

        val currentPrice = data.last().close

        return smaValues.mapIndexed { index, smaValue ->
            val type = if (smaValue < currentPrice) LevelType.SUPPORT else LevelType.RESISTANCE
            SupportResistanceLevel(
                price = smaValue,
                type = type,
                strength = 0.7,
                source = "SMA ${if (index == 0) "20" else if (index == 1) "50" else "200"}"
            )
        }
    }

    private fun calculateFibonacciLevels(data: List<OHLCV>): List<SupportResistanceLevel> {
        val high = data.maxOf { it.high }
        val low = data.minOf { it.low }
        val range = high.subtract(low)
        val currentPrice = data.last().close

        val fibLevels = listOf(0.236, 0.382, 0.5, 0.618, 0.786)

        return fibLevels.map { fib ->
            val level = low.add(range.multiply(BigDecimal.valueOf(fib)))
            val type = if (level < currentPrice) LevelType.SUPPORT else LevelType.RESISTANCE

            SupportResistanceLevel(
                price = level,
                type = type,
                strength = 0.9,
                source = "Fibonacci ${(fib * 100).toInt()}%"
            )
        }
    }

    private fun clusterLevels(levels: List<SupportResistanceLevel>): List<SupportResistanceLevel> {
        if (levels.isEmpty()) return emptyList()

        val clustered = mutableListOf<SupportResistanceLevel>()
        val used = mutableSetOf<Int>()

        for (i in levels.indices) {
            if (i in used) continue

            val cluster = mutableListOf(levels[i])
            used.add(i)

            for (j in i + 1 until levels.size) {
                if (j in used) continue

                val priceDiff = abs(
                    levels[i].price.subtract(levels[j].price).toDouble() /
                    levels[i].price.toDouble()
                )

                if (priceDiff < 0.005 && levels[i].type == levels[j].type) {
                    cluster.add(levels[j])
                    used.add(j)
                }
            }

            val avgPrice = cluster.map { it.price }.reduce { acc, price -> acc.add(price) }
                .divide(BigDecimal.valueOf(cluster.size.toLong()), 2, RoundingMode.HALF_UP)

            val combinedStrength = cluster.sumOf { it.strength } / cluster.size
            val sources = cluster.map { it.source }.distinct().joinToString(", ")

            clustered.add(
                SupportResistanceLevel(
                    price = avgPrice,
                    type = cluster.first().type,
                    strength = combinedStrength * (1 + cluster.size * 0.1),
                    source = sources
                )
            )
        }

        return clustered
    }

    private fun calculateRecencyWeight(index: Int, totalSize: Int): Double {
        return 0.5 + (index.toDouble() / totalSize) * 0.5
    }
}

