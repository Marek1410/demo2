package com.example.demo2.model

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Positive

data class AnalysisParameters(
    @field:Min(2) @field:Max(50)
    val rsiPeriod: Int = 14,

    @field:Positive @field:Max(500)
    val sma1: Int = 20,

    @field:Positive @field:Max(500)
    val sma2: Int = 50,

    @field:Positive @field:Max(500)
    val sma3: Int = 200,

    @field:Positive @field:Max(200)
    val ema1: Int = 12,

    @field:Positive @field:Max(200)
    val ema2: Int = 26,

    @field:Positive @field:Max(100)
    val macdFast: Int = 12,

    @field:Positive @field:Max(100)
    val macdSlow: Int = 26,

    @field:Positive @field:Max(100)
    val macdSignal: Int = 9,

    @field:Positive @field:Max(100)
    val bbPeriod: Int = 20,

    @field:Positive
    val bbMultiplier: Double = 2.0,

    @field:Positive @field:Max(100)
    val volumePeriod: Int = 20,

    @field:Positive @field:Max(100)
    val momentumPeriod: Int = 10
)

