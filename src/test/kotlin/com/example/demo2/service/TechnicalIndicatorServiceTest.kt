package com.example.demo2.service

import com.example.demo2.model.AnalysisParameters
import com.example.demo2.model.OHLCV
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class TechnicalIndicatorServiceTest {

    private val service = TechnicalIndicatorService()

    @Test
    fun `should calculate technical indicators with default parameters`() {
        // Given
        val data = generateTestData(100)
        val parameters = AnalysisParameters()

        // When
        val indicators = service.calculate(data, parameters)

        // Then
        assertThat(indicators.sma).containsKeys(20, 50, 200)
        assertThat(indicators.ema).containsKeys(12, 26)
        assertThat(indicators.rsi).isNotEmpty
        assertThat(indicators.macd).isNotEmpty
        assertThat(indicators.macdSignal).isNotEmpty
        assertThat(indicators.macdHistogram).isNotEmpty
        assertThat(indicators.bollingerUpper).isNotEmpty
        assertThat(indicators.bollingerMiddle).isNotEmpty
        assertThat(indicators.bollingerLower).isNotEmpty
        assertThat(indicators.volumeSMA).isNotEmpty
        assertThat(indicators.momentum).isNotEmpty
    }

    @Test
    fun `RSI values should be between 0 and 100`() {
        // Given
        val data = generateTestData(100)
        val parameters = AnalysisParameters()

        // When
        val indicators = service.calculate(data, parameters)

        // Then
        indicators.rsi.values.forEach { rsi ->
            assertThat(rsi.toDouble()).isBetween(0.0, 100.0)
        }
    }

    @Test
    fun `SMA values should be reasonable`() {
        // Given - data with known average
        val data = generateConstantPriceData(50, 100.0)
        val parameters = AnalysisParameters()

        // When
        val indicators = service.calculate(data, parameters)

        // Then - SMA should be close to the constant price
        val sma20Map = indicators.sma[20]
        if (sma20Map != null && sma20Map.isNotEmpty()) {
            val sma20Values = sma20Map.values.toList().takeLast(10)
            sma20Values.forEach { sma ->
                assertThat(sma.toDouble()).isCloseTo(100.0, org.assertj.core.data.Offset.offset(1.0))
            }
        }
    }

    @Test
    fun `Bollinger Upper should be greater than Lower`() {
        // Given
        val data = generateTestData(100)
        val parameters = AnalysisParameters()

        // When
        val indicators = service.calculate(data, parameters)

        // Then
        data.forEach { ohlcv ->
            val upper = indicators.bollingerUpper[ohlcv.date]
            val lower = indicators.bollingerLower[ohlcv.date]
            if (upper != null && lower != null) {
                assertThat(upper).isGreaterThan(lower)
            }
        }
    }

    @Test
    fun `MACD histogram should be difference between MACD and signal`() {
        // Given
        val data = generateTestData(100)
        val parameters = AnalysisParameters()

        // When
        val indicators = service.calculate(data, parameters)

        // Then
        data.forEach { ohlcv ->
            val macd = indicators.macd[ohlcv.date]
            val signal = indicators.macdSignal[ohlcv.date]
            val histogram = indicators.macdHistogram[ohlcv.date]

            if (macd != null && signal != null && histogram != null) {
                val expected = macd.subtract(signal)
                assertThat(histogram.toDouble()).isCloseTo(
                    expected.toDouble(),
                    org.assertj.core.data.Offset.offset(0.001)
                )
            }
        }
    }

    @Test
    fun `should handle custom parameters`() {
        // Given
        val data = generateTestData(100)
        val parameters = AnalysisParameters(
            rsiPeriod = 10,
            sma1 = 10,
            sma2 = 30,
            sma3 = 100,
            ema1 = 8,
            ema2 = 20
        )

        // When
        val indicators = service.calculate(data, parameters)

        // Then
        assertThat(indicators.sma).containsKeys(10, 30, 100)
        assertThat(indicators.ema).containsKeys(8, 20)
    }

    private fun generateTestData(size: Int): List<OHLCV> {
        return (0 until size).map { i ->
            val base = 100.0 + Math.sin(i * 0.1) * 10.0
            OHLCV(
                date = LocalDate.now().minusDays(size - i.toLong()),
                open = BigDecimal.valueOf(base),
                high = BigDecimal.valueOf(base + 2.0),
                low = BigDecimal.valueOf(base - 2.0),
                close = BigDecimal.valueOf(base + 1.0),
                volume = BigDecimal.valueOf(1000000.0 + i * 1000.0)
            )
        }
    }

    private fun generateConstantPriceData(size: Int, price: Double): List<OHLCV> {
        return (0 until size).map { i ->
            OHLCV(
                date = LocalDate.now().minusDays(size - i.toLong()),
                open = BigDecimal.valueOf(price),
                high = BigDecimal.valueOf(price + 0.5),
                low = BigDecimal.valueOf(price - 0.5),
                close = BigDecimal.valueOf(price),
                volume = BigDecimal.valueOf(1000000.0)
            )
        }
    }
}

