package com.example.demo2.model

import java.time.LocalDateTime
import java.util.UUID

enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED
}

data class AnalysisTask(
    val taskId: UUID,
    val symbol: String,
    val period: Int,
    val parameters: AnalysisParameters,
    var status: TaskStatus,
    var result: AnalysisResult? = null,
    var error: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var completedAt: LocalDateTime? = null
)

