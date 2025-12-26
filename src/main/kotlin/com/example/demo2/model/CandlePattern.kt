package com.example.demo2.model

import java.time.LocalDate

data class CandlePattern(
    val date: LocalDate,
    val name: String,           // "Doji", "Hammer", "Bullish Engulfing", etc.
    val type: String,           // "Reversal", "Continuation"
    val description: String,
    val bullish: Boolean        // true for bullish patterns, false for bearish
)

