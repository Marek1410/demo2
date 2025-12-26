package com.example.demo2.model

import java.math.BigDecimal

enum class LevelType {
    SUPPORT,
    RESISTANCE
}

data class SupportResistanceLevel(
    val price: BigDecimal,
    val type: LevelType,
    val strength: Double,  // 0.0 - 1.0
    val source: String     // "Pivot Point", "Fibonacci 61.8%", "SMA 50", etc.
)

