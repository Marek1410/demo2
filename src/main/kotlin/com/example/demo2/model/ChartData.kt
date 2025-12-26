package com.example.demo2.model

data class ChartData(
    val mainChart: String,      // Base64 encoded PNG
    val rsiChart: String,       // Base64 encoded PNG
    val macdChart: String,      // Base64 encoded PNG
    val volumeChart: String     // Base64 encoded PNG
)

