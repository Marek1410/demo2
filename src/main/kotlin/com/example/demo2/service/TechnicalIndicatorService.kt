package com.example.demo2.service

import com.example.demo2.model.AnalysisParameters
import com.example.demo2.model.OHLCV
import com.example.demo2.model.TechnicalIndicators
import org.springframework.stereotype.Service
import org.ta4j.core.BaseBarSeries
import org.ta4j.core.indicators.*
import org.ta4j.core.indicators.bollinger.BollingerBandsLowerIndicator
import org.ta4j.core.indicators.bollinger.BollingerBandsMiddleIndicator
import org.ta4j.core.indicators.bollinger.BollingerBandsUpperIndicator
import org.ta4j.core.indicators.helpers.ClosePriceIndicator
import org.ta4j.core.indicators.helpers.VolumeIndicator
import org.ta4j.core.num.DecimalNum
import java.math.BigDecimal
import java.time.ZoneId
import java.time.ZonedDateTime

@Service
class TechnicalIndicatorService {

    fun calculate(data: List<OHLCV>, params: AnalysisParameters): TechnicalIndicators {
        val series = BaseBarSeries("Market Data")

        // Convert OHLCV to BarSeries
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

        val closePrice = ClosePriceIndicator(series)
        val volume = VolumeIndicator(series)

        // Calculate SMA
        val sma1 = SMAIndicator(closePrice, params.sma1)
        val sma2 = SMAIndicator(closePrice, params.sma2)
        val sma3 = SMAIndicator(closePrice, params.sma3)

        // Calculate EMA
        val ema1 = EMAIndicator(closePrice, params.ema1)
        val ema2 = EMAIndicator(closePrice, params.ema2)

        // Calculate RSI
        val rsi = RSIIndicator(closePrice, params.rsiPeriod)

        // Calculate MACD
        val macd = MACDIndicator(closePrice, params.macdFast, params.macdSlow)
        val macdSignal = EMAIndicator(macd, params.macdSignal)

        // Calculate Bollinger Bands
        val bbMiddle = BollingerBandsMiddleIndicator(SMAIndicator(closePrice, params.bbPeriod))
        val stdDev = org.ta4j.core.indicators.statistics.StandardDeviationIndicator(closePrice, params.bbPeriod)
        val bbUpper = BollingerBandsUpperIndicator(bbMiddle, stdDev, DecimalNum.valueOf(params.bbMultiplier))
        val bbLower = BollingerBandsLowerIndicator(bbMiddle, stdDev, DecimalNum.valueOf(params.bbMultiplier))

        // Calculate Volume SMA
        val volumeSMA = SMAIndicator(volume, params.volumePeriod)

        // Calculate simple momentum (close price change)
        val momentum = object : org.ta4j.core.indicators.CachedIndicator<org.ta4j.core.num.Num>(series) {
            override fun calculate(index: Int): org.ta4j.core.num.Num {
                if (index < params.momentumPeriod) {
                    return series.numOf(0)
                }
                return closePrice.getValue(index).minus(closePrice.getValue(index - params.momentumPeriod))
            }
        }

        // Convert to maps
        val smaMap = mapOf(
            params.sma1 to extractIndicatorValues(sma1, data),
            params.sma2 to extractIndicatorValues(sma2, data),
            params.sma3 to extractIndicatorValues(sma3, data)
        )

        val emaMap = mapOf(
            params.ema1 to extractIndicatorValues(ema1, data),
            params.ema2 to extractIndicatorValues(ema2, data)
        )

        val rsiMap = extractIndicatorValues(rsi, data)
        val macdMap = extractIndicatorValues(macd, data)
        val macdSignalMap = extractIndicatorValues(macdSignal, data)

        // Calculate MACD histogram
        val macdHistogramMap = data.indices.associate { i ->
            val date = data[i].date
            val macdValue = macdMap[date] ?: BigDecimal.ZERO
            val signalValue = macdSignalMap[date] ?: BigDecimal.ZERO
            date to macdValue.subtract(signalValue)
        }

        val bbUpperMap = extractIndicatorValues(bbUpper, data)
        val bbMiddleMap = extractIndicatorValues(bbMiddle, data)
        val bbLowerMap = extractIndicatorValues(bbLower, data)
        val volumeSMAMap = extractIndicatorValues(volumeSMA, data)
        val momentumMap = extractIndicatorValues(momentum, data)

        return TechnicalIndicators(
            sma = smaMap,
            ema = emaMap,
            rsi = rsiMap,
            macd = macdMap,
            macdSignal = macdSignalMap,
            macdHistogram = macdHistogramMap,
            bollingerUpper = bbUpperMap,
            bollingerMiddle = bbMiddleMap,
            bollingerLower = bbLowerMap,
            volumeSMA = volumeSMAMap,
            momentum = momentumMap
        )
    }

    private fun extractIndicatorValues(
        indicator: org.ta4j.core.Indicator<org.ta4j.core.num.Num>,
        data: List<OHLCV>
    ): Map<java.time.LocalDate, BigDecimal> {
        return data.indices.associate { i ->
            data[i].date to BigDecimal.valueOf(indicator.getValue(i).doubleValue())
        }
    }
}

