package com.example.demo2.service

import com.example.demo2.model.LevelType
import com.example.demo2.model.OHLCV
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class SupportResistanceServiceTest {

    private val service = SupportResistanceService()

    @Test
    fun `should calculate support and resistance levels for uptrend data`() {
        // Given - uptrend data
        val data = generateUptrendData(100)
        val smaValues = listOf(
            BigDecimal.valueOf(100.0),
            BigDecimal.valueOf(105.0),
            BigDecimal.valueOf(110.0)
        )

        // When
        val levels = service.calculateLevels(data, smaValues)

        // Then
        assertThat(levels).isNotEmpty
        val supports = levels.filter { it.type == LevelType.SUPPORT }
        val resistances = levels.filter { it.type == LevelType.RESISTANCE }

        assertThat(supports).hasSizeLessThanOrEqualTo(5)
        assertThat(resistances).hasSizeLessThanOrEqualTo(5)

        // Verify supports are below resistances
        if (supports.isNotEmpty() && resistances.isNotEmpty()) {
            val maxSupport = supports.maxOf { it.price }
            val minResistance = resistances.minOf { it.price }
            assertThat(maxSupport).isLessThanOrEqualTo(minResistance)
        }
    }

    @Test
    fun `should calculate levels with valid sources`() {
        // Given
        val data = generateUptrendData(100)
        val smaValues = listOf(BigDecimal.valueOf(100.0))

        // When
        val levels = service.calculateLevels(data, smaValues)

        // Then
        levels.forEach { level ->
            assertThat(level.source).isNotBlank()
            assertThat(level.source).matches(Regex(".*(Pivot|Fibonacci|SMA|Local).*"))
        }
    }

    @Test
    fun `should assign strength between 0 and 2`() {
        // Given
        val data = generateUptrendData(100)
        val smaValues = listOf(BigDecimal.valueOf(100.0))

        // When
        val levels = service.calculateLevels(data, smaValues)

        // Then
        levels.forEach { level ->
            assertThat(level.strength).isBetween(0.0, 2.0)
        }
    }

    @Test
    fun `should return empty list for insufficient data`() {
        // Given
        val data = generateUptrendData(10) // Less than 20

        // When
        val levels = service.calculateLevels(data, emptyList())

        // Then
        assertThat(levels).isEmpty()
    }

    @Test
    fun `should cluster similar price levels`() {
        // Given - data with repeated price levels
        val data = generateDataWithRepeatedLevels()
        val smaValues = emptyList<BigDecimal>()

        // When
        val levels = service.calculateLevels(data, smaValues)

        // Then - should have clustered similar levels
        val supports = levels.filter { it.type == LevelType.SUPPORT }
        if (supports.size > 1) {
            // Check that no two support levels are too close (within 0.5%)
            for (i in 0 until supports.size - 1) {
                for (j in i + 1 until supports.size) {
                    val diff = (supports[i].price.subtract(supports[j].price).abs()
                        .divide(supports[i].price, 4, java.math.RoundingMode.HALF_UP))
                        .toDouble()
                    assertThat(diff).isGreaterThan(0.005)
                }
            }
        }
    }

    private fun generateUptrendData(size: Int): List<OHLCV> {
        return (0 until size).map { i ->
            val base = 100.0 + i * 0.5
            OHLCV(
                date = LocalDate.now().minusDays(size - i.toLong()),
                open = BigDecimal.valueOf(base),
                high = BigDecimal.valueOf(base + 2.0),
                low = BigDecimal.valueOf(base - 1.0),
                close = BigDecimal.valueOf(base + 1.0),
                volume = BigDecimal.valueOf(1000000.0)
            )
        }
    }

    private fun generateDataWithRepeatedLevels(): List<OHLCV> {
        return (0 until 50).map { i ->
            val base = if (i % 10 == 0) 100.0 else 100.0 + (i % 10) * 0.5
            OHLCV(
                date = LocalDate.now().minusDays(50 - i.toLong()),
                open = BigDecimal.valueOf(base),
                high = BigDecimal.valueOf(base + 2.0),
                low = BigDecimal.valueOf(base - 1.0),
                close = BigDecimal.valueOf(base + 1.0),
                volume = BigDecimal.valueOf(1000000.0)
            )
        }
    }
}

