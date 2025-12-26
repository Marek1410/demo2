package com.example.demo2.service

import com.example.demo2.model.*
import org.knowm.xchart.*
import org.knowm.xchart.style.Styler
import org.knowm.xchart.style.markers.SeriesMarkers
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Service
class ChartGeneratorService {

    fun generateCharts(
        data: List<OHLCV>,
        indicators: TechnicalIndicators,
        supportLevels: List<SupportResistanceLevel>,
        resistanceLevels: List<SupportResistanceLevel>,
        patterns: List<CandlePattern>
    ): ChartData {
        val mainChart = generateMainChart(data, indicators, supportLevels, resistanceLevels, patterns)
        val rsiChart = generateRSIChart(data, indicators)
        val macdChart = generateMACDChart(data, indicators)
        val volumeChart = generateVolumeChart(data, indicators)

        return ChartData(
            mainChart = encodeToBase64(mainChart),
            rsiChart = encodeToBase64(rsiChart),
            macdChart = encodeToBase64(macdChart),
            volumeChart = encodeToBase64(volumeChart)
        )
    }

    private fun generateMainChart(
        data: List<OHLCV>,
        indicators: TechnicalIndicators,
        supports: List<SupportResistanceLevel>,
        resistances: List<SupportResistanceLevel>,
        patterns: List<CandlePattern>
    ): OHLCChart {
        val chart = OHLCChartBuilder()
            .width(1200)
            .height(600)
            .title("Analiza Techniczna - Wykres Świecowy")
            .xAxisTitle("Data")
            .yAxisTitle("Cena")
            .build()

        chart.styler.defaultSeriesRenderStyle = OHLCSeries.OHLCSeriesRenderStyle.Candle
        chart.styler.isToolTipsEnabled = false

        // OHLC data
        val dates = data.map { Date.from(it.date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()) }
        val opens = data.map { it.open.toDouble() }
        val highs = data.map { it.high.toDouble() }
        val lows = data.map { it.low.toDouble() }
        val closes = data.map { it.close.toDouble() }

        chart.addSeries("OHLC", dates, opens, highs, lows, closes)

        // Add SMA lines
        indicators.sma.forEach { (period, values) ->
            val smaData = data.mapNotNull { values[it.date]?.toDouble() }
            if (smaData.isNotEmpty()) {
                val series = chart.addSeries("SMA $period", dates, smaData)
                (series as? XYSeries)?.let {
                    it.xySeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Line
                    it.marker = SeriesMarkers.NONE
                    it.lineColor = when (period) {
                        20 -> Color.BLUE
                        50 -> Color.ORANGE
                        else -> Color.RED
                    }
                }
            }
        }

        // Add EMA lines
        indicators.ema.forEach { (period, values) ->
            val emaData = data.mapNotNull { values[it.date]?.toDouble() }
            if (emaData.isNotEmpty()) {
                val series = chart.addSeries("EMA $period", dates, emaData)
                (series as? XYSeries)?.let {
                    it.xySeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Line
                    it.marker = SeriesMarkers.NONE
                    it.lineColor = if (period == 12) Color.GREEN else Color.MAGENTA
                }
            }
        }

        // Add Bollinger Bands
        val bbUpper = data.mapNotNull { indicators.bollingerUpper[it.date]?.toDouble() }
        val bbLower = data.mapNotNull { indicators.bollingerLower[it.date]?.toDouble() }

        if (bbUpper.isNotEmpty() && bbLower.isNotEmpty()) {
            val upperSeries = chart.addSeries("BB Upper", dates, bbUpper) as? XYSeries
            upperSeries?.let {
                it.xySeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Line
                it.marker = SeriesMarkers.NONE
                it.lineColor = Color.GRAY
                it.lineStyle = org.knowm.xchart.style.lines.SeriesLines.DASH_DASH
            }

            val lowerSeries = chart.addSeries("BB Lower", dates, bbLower) as? XYSeries
            lowerSeries?.let {
                it.xySeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Line
                it.marker = SeriesMarkers.NONE
                it.lineColor = Color.GRAY
                it.lineStyle = org.knowm.xchart.style.lines.SeriesLines.DASH_DASH
            }
        }

        return chart
    }

    private fun generateRSIChart(data: List<OHLCV>, indicators: TechnicalIndicators): XYChart {
        val chart = XYChartBuilder()
            .width(1200)
            .height(300)
            .title("RSI (Relative Strength Index)")
            .xAxisTitle("Data")
            .yAxisTitle("RSI")
            .build()

        chart.styler.defaultSeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Line
        chart.styler.isToolTipsEnabled = false
        chart.styler.yAxisMin = 0.0
        chart.styler.yAxisMax = 100.0

        val dates = data.map { Date.from(it.date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()) }
        val rsiData = data.mapNotNull { indicators.rsi[it.date]?.toDouble() }

        if (rsiData.isNotEmpty()) {
            val series = chart.addSeries("RSI", dates, rsiData)
            series.marker = SeriesMarkers.NONE
            series.lineColor = Color.BLUE

            // Add 30/70 reference lines
            val overbought = List(dates.size) { 70.0 }
            val oversold = List(dates.size) { 30.0 }
            val middle = List(dates.size) { 50.0 }

            val ob = chart.addSeries("Overbought", dates, overbought)
            ob.marker = SeriesMarkers.NONE
            ob.lineColor = Color.RED
            ob.lineStyle = org.knowm.xchart.style.lines.SeriesLines.DOT_DOT

            val os = chart.addSeries("Oversold", dates, oversold)
            os.marker = SeriesMarkers.NONE
            os.lineColor = Color.GREEN
            os.lineStyle = org.knowm.xchart.style.lines.SeriesLines.DOT_DOT

            val mid = chart.addSeries("Middle", dates, middle)
            mid.marker = SeriesMarkers.NONE
            mid.lineColor = Color.GRAY
            mid.lineStyle = org.knowm.xchart.style.lines.SeriesLines.DOT_DOT
        }

        return chart
    }

    private fun generateMACDChart(data: List<OHLCV>, indicators: TechnicalIndicators): XYChart {
        val chart = XYChartBuilder()
            .width(1200)
            .height(300)
            .title("MACD (Moving Average Convergence Divergence)")
            .xAxisTitle("Data")
            .yAxisTitle("Wartość")
            .build()

        chart.styler.defaultSeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Line
        chart.styler.isToolTipsEnabled = false

        val dates = data.map { Date.from(it.date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()) }
        val macdData = data.mapNotNull { indicators.macd[it.date]?.toDouble() }
        val signalData = data.mapNotNull { indicators.macdSignal[it.date]?.toDouble() }
        val histogramData = data.mapNotNull { indicators.macdHistogram[it.date]?.toDouble() }

        if (macdData.isNotEmpty()) {
            val macdSeries = chart.addSeries("MACD", dates, macdData)
            macdSeries.marker = SeriesMarkers.NONE
            macdSeries.lineColor = Color.BLUE

            val signalSeries = chart.addSeries("Signal", dates, signalData)
            signalSeries.marker = SeriesMarkers.NONE
            signalSeries.lineColor = Color.RED

            // Histogram as bar chart overlay would require CategoryChart, so we use line for simplicity
            val histSeries = chart.addSeries("Histogram", dates, histogramData)
            histSeries.xySeriesRenderStyle = XYSeries.XYSeriesRenderStyle.Area
            histSeries.marker = SeriesMarkers.NONE
            histSeries.fillColor = Color(128, 128, 128, 100)
        }

        return chart
    }

    private fun generateVolumeChart(data: List<OHLCV>, indicators: TechnicalIndicators): CategoryChart {
        val chart = CategoryChartBuilder()
            .width(1200)
            .height(300)
            .title("Wolumen")
            .xAxisTitle("Data")
            .yAxisTitle("Wolumen")
            .build()

        chart.styler.defaultSeriesRenderStyle = CategorySeries.CategorySeriesRenderStyle.Bar
        chart.styler.isToolTipsEnabled = false

        val dates = data.map { it.date.toString() }
        val volumes = data.map { it.volume.toDouble() }

        chart.addSeries("Wolumen", dates, volumes).apply {
            fillColor = Color(100, 149, 237, 150)
        }

        return chart
    }

    private fun encodeToBase64(chart: org.knowm.xchart.internal.chartpart.Chart<*, *>): String {
        val outputStream = ByteArrayOutputStream()
        BitmapEncoder.saveBitmap(chart, outputStream, BitmapEncoder.BitmapFormat.PNG)
        return Base64.getEncoder().encodeToString(outputStream.toByteArray())
    }
}

