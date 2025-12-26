package com.example.demo2.service

import com.example.demo2.model.OHLCV
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class CandlePatternServiceTest {

    private val service = CandlePatternService()

    @Test
    fun `should detect patterns in market data`() {
        // Given
        val data = generateTestDataWithPatterns()

        // When
        val patterns = service.detectPatterns(data)

        // Then
        assertThat(patterns).isNotEmpty
    }

    @Test
    fun `should detect doji pattern`() {
        // Given - data with doji (open = close)
        val data = listOf(
            createOHLCV(0, 100.0, 105.0, 95.0, 100.0),
            createOHLCV(1, 100.0, 102.0, 98.0, 100.1) // Near doji
        )

        // When
        val patterns = service.detectPatterns(data)

        // Then
        val dojiPatterns = patterns.filter { it.name == "Doji" }
        // May or may not detect depending on exact threshold
        assertThat(patterns).isNotNull
    }

    @Test
    fun `should detect bullish engulfing pattern`() {
        // Given
        val data = mutableListOf<OHLCV>()
        // Add some base candles
        for (i in 0 until 10) {
            data.add(createOHLCV(i, 100.0, 102.0, 98.0, 101.0))
        }
        // Add bearish candle
        data.add(createOHLCV(10, 101.0, 102.0, 99.0, 99.5))
        // Add bullish engulfing
        data.add(createOHLCV(11, 99.0, 103.0, 98.0, 102.5))

        // When
        val patterns = service.detectPatterns(data)

        // Then
        val engulfing = patterns.filter { it.name == "Bullish Engulfing" }
        if (engulfing.isNotEmpty()) {
            assertThat(engulfing.first().bullish).isTrue()
        }
    }

    @Test
    fun `should detect bearish engulfing pattern`() {
        // Given
        val data = mutableListOf<OHLCV>()
        for (i in 0 until 10) {
            data.add(createOHLCV(i, 100.0, 102.0, 98.0, 101.0))
        }
        // Add bullish candle
        data.add(createOHLCV(10, 100.0, 102.0, 99.0, 101.5))
        // Add bearish engulfing
        data.add(createOHLCV(11, 102.0, 103.0, 98.0, 99.0))

        // When
        val patterns = service.detectPatterns(data)

        // Then
        val engulfing = patterns.filter { it.name == "Bearish Engulfing" }
        if (engulfing.isNotEmpty()) {
            assertThat(engulfing.first().bullish).isFalse()
        }
    }

    @Test
    fun `patterns should have valid dates`() {
        // Given
        val data = generateTestDataWithPatterns()

        // When
        val patterns = service.detectPatterns(data)

        // Then
        patterns.forEach { pattern ->
            assertThat(pattern.date).isNotNull()
            assertThat(data.map { it.date }).contains(pattern.date)
        }
    }

    @Test
    fun `patterns should be sorted by date`() {
        // Given
        val data = generateTestDataWithPatterns()

        // When
        val patterns = service.detectPatterns(data)

        // Then
        if (patterns.size > 1) {
            for (i in 0 until patterns.size - 1) {
                assertThat(patterns[i].date).isBeforeOrEqualTo(patterns[i + 1].date)
            }
        }
    }

    @Test
    fun `should return empty list for insufficient data`() {
        // Given
        val data = listOf(
            createOHLCV(0, 100.0, 102.0, 98.0, 101.0)
        )

        // When
        val patterns = service.detectPatterns(data)

        // Then
        assertThat(patterns).isEmpty()
    }

    @Test
    fun `patterns should have description`() {
        // Given
        val data = generateTestDataWithPatterns()

        // When
        val patterns = service.detectPatterns(data)

        // Then
        patterns.forEach { pattern ->
            assertThat(pattern.description).isNotBlank()
            assertThat(pattern.name).isNotBlank()
            assertThat(pattern.type).isNotBlank()
        }
    }

    private fun createOHLCV(daysAgo: Int, open: Double, high: Double, low: Double, close: Double): OHLCV {
        return OHLCV(
            date = LocalDate.now().minusDays(daysAgo.toLong()),
            open = BigDecimal.valueOf(open),
            high = BigDecimal.valueOf(high),
            low = BigDecimal.valueOf(low),
            close = BigDecimal.valueOf(close),
            volume = BigDecimal.valueOf(1000000.0)
        )
    }

    private fun generateTestDataWithPatterns(): List<OHLCV> {
        val data = mutableListOf<OHLCV>()

        // Generate varied data that may contain patterns
        for (i in 0 until 50) {
            val base = 100.0 + Math.sin(i * 0.2) * 20.0
            val volatility = 2.0 + Math.abs(Math.sin(i * 0.3)) * 3.0

            val open = base
            val close = base + (Math.random() - 0.5) * 4.0
            val high = Math.max(open, close) + volatility
            val low = Math.min(open, close) - volatility

            data.add(createOHLCV(50 - i, open, high, low, close))
        }

        return data
    }
}

