package com.example.demo2.model

import java.math.BigDecimal
import java.time.LocalDate

data class TechnicalIndicators(
    val sma: Map<Int, Map<LocalDate, BigDecimal>>,  // key: period (20, 50, 200), value: date -> value
    val ema: Map<Int, Map<LocalDate, BigDecimal>>,  // key: period (12, 26), value: date -> value
    val rsi: Map<LocalDate, BigDecimal>,
    val macd: Map<LocalDate, BigDecimal>,
    val macdSignal: Map<LocalDate, BigDecimal>,
    val macdHistogram: Map<LocalDate, BigDecimal>,
    val bollingerUpper: Map<LocalDate, BigDecimal>,
    val bollingerMiddle: Map<LocalDate, BigDecimal>,
    val bollingerLower: Map<LocalDate, BigDecimal>,
    val volumeSMA: Map<LocalDate, BigDecimal>,
    val momentum: Map<LocalDate, BigDecimal>
)

