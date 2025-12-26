package com.example.demo2.model

import java.time.LocalDateTime

data class AnalysisResult(
    val symbol: String,
    val period: Int,
    val parameters: AnalysisParameters,
    val data: List<OHLCV>,
    val indicators: TechnicalIndicators,
    val supportLevels: List<SupportResistanceLevel>,
    val resistanceLevels: List<SupportResistanceLevel>,
    val patterns: List<CandlePattern>,
    val charts: ChartData,
    val generatedAt: LocalDateTime = LocalDateTime.now()
)

