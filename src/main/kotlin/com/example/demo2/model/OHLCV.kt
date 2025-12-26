package com.example.demo2.model

import java.math.BigDecimal
import java.time.LocalDate

data class OHLCV(
    val date: LocalDate,
    val open: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val close: BigDecimal,
    val volume: BigDecimal
)

