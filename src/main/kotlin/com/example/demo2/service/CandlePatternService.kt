package com.example.demo2.service

import com.example.demo2.model.CandlePattern
import com.example.demo2.model.OHLCV
import org.springframework.stereotype.Service
import org.ta4j.core.BaseBarSeries
import org.ta4j.core.num.DecimalNum
import java.time.ZoneId
import java.time.ZonedDateTime

@Service
class CandlePatternService {

    fun detectPatterns(data: List<OHLCV>): List<CandlePattern> {
        if (data.size < 3) return emptyList()

        val series = BaseBarSeries("Market Data")

        data.forEach { ohlcv ->
            series.addBar(
                ZonedDateTime.of(ohlcv.date.atStartOfDay(), ZoneId.systemDefault()),
                DecimalNum.valueOf(ohlcv.open),
                DecimalNum.valueOf(ohlcv.high),
                DecimalNum.valueOf(ohlcv.low),
                DecimalNum.valueOf(ohlcv.close),
                DecimalNum.valueOf(ohlcv.volume)
            )
        }

        val patterns = mutableListOf<CandlePattern>()

        // Detect patterns using custom logic
        patterns.addAll(detectDoji(series, data))
        patterns.addAll(detectThreeWhiteSoldiers(series, data))
        patterns.addAll(detectThreeBlackCrows(series, data))
        patterns.addAll(detectHammer(series, data))
        patterns.addAll(detectHangingMan(series, data))
        patterns.addAll(detectInvertedHammer(series, data))
        patterns.addAll(detectShootingStar(series, data))
        patterns.addAll(detectBullishEngulfing(series, data))
        patterns.addAll(detectBearishEngulfing(series, data))

        return patterns.sortedBy { it.date }
    }

    private fun detectDoji(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 0 until series.barCount) {
            val bar = series.getBar(i)
            val body = (bar.closePrice - bar.openPrice).abs()
            val range = bar.highPrice - bar.lowPrice

            // Doji: body is very small compared to range
            if (body < range.multipliedBy(DecimalNum.valueOf(0.1))) {
                patterns.add(
                    CandlePattern(
                        date = data[i].date,
                        name = "Doji",
                        type = "Reversal",
                        description = "Formacja niezdecydowania - cena otwarcia i zamknięcia są prawie identyczne",
                        bullish = false
                    )
                )
            }
        }

        return patterns
    }

    private fun detectThreeWhiteSoldiers(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 2 until series.barCount) {
            val bar1 = series.getBar(i - 2)
            val bar2 = series.getBar(i - 1)
            val bar3 = series.getBar(i)

            // Three consecutive bullish candles with higher closes
            if (bar1.closePrice > bar1.openPrice &&
                bar2.closePrice > bar2.openPrice &&
                bar3.closePrice > bar3.openPrice &&
                bar2.closePrice > bar1.closePrice &&
                bar3.closePrice > bar2.closePrice) {
                patterns.add(
                    CandlePattern(
                        date = data[i].date,
                        name = "Three White Soldiers",
                        type = "Reversal",
                        description = "Trzy kolejne długie białe świece - silny sygnał wzrostowy",
                        bullish = true
                    )
                )
            }
        }

        return patterns
    }

    private fun detectThreeBlackCrows(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 2 until series.barCount) {
            val bar1 = series.getBar(i - 2)
            val bar2 = series.getBar(i - 1)
            val bar3 = series.getBar(i)

            // Three consecutive bearish candles with lower closes
            if (bar1.closePrice < bar1.openPrice &&
                bar2.closePrice < bar2.openPrice &&
                bar3.closePrice < bar3.openPrice &&
                bar2.closePrice < bar1.closePrice &&
                bar3.closePrice < bar2.closePrice) {
                patterns.add(
                    CandlePattern(
                        date = data[i].date,
                        name = "Three Black Crows",
                        type = "Reversal",
                        description = "Trzy kolejne długie czarne świece - silny sygnał spadkowy",
                        bullish = false
                    )
                )
            }
        }

        return patterns
    }

    private fun detectHammer(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 1 until series.barCount) {
            val bar = series.getBar(i)
            val body = (bar.closePrice - bar.openPrice).abs()
            val lowerShadow = bar.openPrice.min(bar.closePrice) - bar.lowPrice
            val upperShadow = bar.highPrice - bar.openPrice.max(bar.closePrice)

            if (lowerShadow > body.multipliedBy(DecimalNum.valueOf(2)) &&
                upperShadow < body.multipliedBy(DecimalNum.valueOf(0.3))) {
                patterns.add(
                    CandlePattern(
                        date = data[i].date,
                        name = "Hammer",
                        type = "Reversal",
                        description = "Młotek - długi dolny cień, potencjał odbicia w trendzie spadkowym",
                        bullish = true
                    )
                )
            }
        }

        return patterns
    }

    private fun detectHangingMan(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 1 until series.barCount) {
            val bar = series.getBar(i)
            val body = (bar.closePrice - bar.openPrice).abs()
            val lowerShadow = bar.openPrice.min(bar.closePrice) - bar.lowPrice
            val upperShadow = bar.highPrice - bar.openPrice.max(bar.closePrice)

            // Similar to hammer but appears in uptrend
            if (lowerShadow > body.multipliedBy(DecimalNum.valueOf(2)) &&
                upperShadow < body.multipliedBy(DecimalNum.valueOf(0.3)) &&
                i > 10) {
                // Check if in uptrend
                val prevClose = series.getBar(i - 5).closePrice
                if (bar.closePrice > prevClose) {
                    patterns.add(
                        CandlePattern(
                            date = data[i].date,
                            name = "Hanging Man",
                            type = "Reversal",
                            description = "Wisielec - ostrzeżenie przed spadkiem w trendzie wzrostowym",
                            bullish = false
                        )
                    )
                }
            }
        }

        return patterns
    }

    private fun detectInvertedHammer(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 1 until series.barCount) {
            val bar = series.getBar(i)
            val body = (bar.closePrice - bar.openPrice).abs()
            val upperShadow = bar.highPrice - bar.openPrice.max(bar.closePrice)
            val lowerShadow = bar.openPrice.min(bar.closePrice) - bar.lowPrice

            if (upperShadow > body.multipliedBy(DecimalNum.valueOf(2)) &&
                lowerShadow < body.multipliedBy(DecimalNum.valueOf(0.3))) {
                patterns.add(
                    CandlePattern(
                        date = data[i].date,
                        name = "Inverted Hammer",
                        type = "Reversal",
                        description = "Odwrócony młotek - długi górny cień, sygnał odbicia",
                        bullish = true
                    )
                )
            }
        }

        return patterns
    }

    private fun detectShootingStar(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 1 until series.barCount) {
            val bar = series.getBar(i)
            val body = (bar.closePrice - bar.openPrice).abs()
            val upperShadow = bar.highPrice - bar.openPrice.max(bar.closePrice)
            val lowerShadow = bar.openPrice.min(bar.closePrice) - bar.lowPrice

            if (upperShadow > body.multipliedBy(DecimalNum.valueOf(2)) &&
                lowerShadow < body.multipliedBy(DecimalNum.valueOf(0.3)) &&
                i > 10) {
                // Check if in uptrend
                val prevClose = series.getBar(i - 5).closePrice
                if (bar.closePrice > prevClose) {
                    patterns.add(
                        CandlePattern(
                            date = data[i].date,
                            name = "Shooting Star",
                            type = "Reversal",
                            description = "Spadająca gwiazda - sygnał odwrócenia trendu wzrostowego",
                            bullish = false
                        )
                    )
                }
            }
        }

        return patterns
    }

    private fun detectBullishEngulfing(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 1 until series.barCount) {
            val prev = series.getBar(i - 1)
            val curr = series.getBar(i)

            // Previous bar is bearish, current is bullish
            if (prev.closePrice < prev.openPrice && curr.closePrice > curr.openPrice) {
                // Current bar engulfs previous
                if (curr.openPrice < prev.closePrice && curr.closePrice > prev.openPrice) {
                    patterns.add(
                        CandlePattern(
                            date = data[i].date,
                            name = "Bullish Engulfing",
                            type = "Reversal",
                            description = "Objęcie bycze - silny sygnał wzrostowy",
                            bullish = true
                        )
                    )
                }
            }
        }

        return patterns
    }

    private fun detectBearishEngulfing(series: BaseBarSeries, data: List<OHLCV>): List<CandlePattern> {
        val patterns = mutableListOf<CandlePattern>()

        for (i in 1 until series.barCount) {
            val prev = series.getBar(i - 1)
            val curr = series.getBar(i)

            // Previous bar is bullish, current is bearish
            if (prev.closePrice > prev.openPrice && curr.closePrice < curr.openPrice) {
                // Current bar engulfs previous
                if (curr.openPrice > prev.closePrice && curr.closePrice < prev.openPrice) {
                    patterns.add(
                        CandlePattern(
                            date = data[i].date,
                            name = "Bearish Engulfing",
                            type = "Reversal",
                            description = "Objęcie niedźwiedzie - silny sygnał spadkowy",
                            bullish = false
                        )
                    )
                }
            }
        }

        return patterns
    }
}

