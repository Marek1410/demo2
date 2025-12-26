package com.example.demo2.controller

import com.example.demo2.model.AnalysisParameters
import com.example.demo2.model.TaskStatus
import com.example.demo2.service.AnalysisTaskService
import com.example.demo2.service.ReportGeneratorService
import com.example.demo2.service.SymbolValidatorService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Positive
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@RestController
@RequestMapping("/api/analysis")
@Validated
@Tag(name = "Analysis", description = "Endpoints do analizy technicznej ETF")
class AnalysisController(
    private val symbolValidatorService: SymbolValidatorService,
    private val analysisTaskService: AnalysisTaskService,
    private val reportGeneratorService: ReportGeneratorService
) {

    @PostMapping("/start")
    @Operation(summary = "Rozpocznij analizę techniczną", description = "Tworzy nowe zadanie analizy i zwraca task ID")
    fun startAnalysis(
        @Parameter(description = "Symbol ETF (np. SPY, QQQ)", required = true)
        @RequestParam symbol: String,

        @Parameter(description = "Okres analizy w latach (1, 3, lub 5)", example = "1")
        @RequestParam(defaultValue = "1") @Min(1) @Max(5) period: Int,

        @Parameter(description = "RSI period (2-50)", example = "14")
        @RequestParam(required = false) @Min(2) @Max(50) rsiPeriod: Int?,

        @Parameter(description = "SMA 1 period (1-500)", example = "20")
        @RequestParam(required = false) @Positive @Max(500) sma1: Int?,

        @Parameter(description = "SMA 2 period (1-500)", example = "50")
        @RequestParam(required = false) @Positive @Max(500) sma2: Int?,

        @Parameter(description = "SMA 3 period (1-500)", example = "200")
        @RequestParam(required = false) @Positive @Max(500) sma3: Int?,

        @Parameter(description = "EMA 1 period (1-200)", example = "12")
        @RequestParam(required = false) @Positive @Max(200) ema1: Int?,

        @Parameter(description = "EMA 2 period (1-200)", example = "26")
        @RequestParam(required = false) @Positive @Max(200) ema2: Int?,

        @Parameter(description = "MACD fast period (1-100)", example = "12")
        @RequestParam(required = false) @Positive @Max(100) macdFast: Int?,

        @Parameter(description = "MACD slow period (1-100)", example = "26")
        @RequestParam(required = false) @Positive @Max(100) macdSlow: Int?,

        @Parameter(description = "MACD signal period (1-100)", example = "9")
        @RequestParam(required = false) @Positive @Max(100) macdSignal: Int?,

        @Parameter(description = "Bollinger Bands period (1-100)", example = "20")
        @RequestParam(required = false) @Positive @Max(100) bbPeriod: Int?,

        @Parameter(description = "Bollinger Bands multiplier", example = "2.0")
        @RequestParam(required = false) @Positive bbMultiplier: Double?,

        @Parameter(description = "Volume SMA period (1-100)", example = "20")
        @RequestParam(required = false) @Positive @Max(100) volumePeriod: Int?,

        @Parameter(description = "Momentum period (1-100)", example = "10")
        @RequestParam(required = false) @Positive @Max(100) momentumPeriod: Int?
    ): ResponseEntity<Map<String, Any>> {

        // Validate symbol
        val upperSymbol = symbol.uppercase().trim()
        symbolValidatorService.validate(upperSymbol)

        // Validate period
        if (period !in listOf(1, 3, 5)) {
            return ResponseEntity.badRequest().body(
                mapOf("error" to "Period must be 1, 3, or 5 years")
            )
        }

        // Create parameters with defaults or custom values
        val parameters = AnalysisParameters(
            rsiPeriod = rsiPeriod ?: 14,
            sma1 = sma1 ?: 20,
            sma2 = sma2 ?: 50,
            sma3 = sma3 ?: 200,
            ema1 = ema1 ?: 12,
            ema2 = ema2 ?: 26,
            macdFast = macdFast ?: 12,
            macdSlow = macdSlow ?: 26,
            macdSignal = macdSignal ?: 9,
            bbPeriod = bbPeriod ?: 20,
            bbMultiplier = bbMultiplier ?: 2.0,
            volumePeriod = volumePeriod ?: 20,
            momentumPeriod = momentumPeriod ?: 10
        )

        // Create task
        val taskId = analysisTaskService.createTask(upperSymbol, period, parameters)

        // Start async analysis
        analysisTaskService.performAnalysis(taskId)

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
            mapOf(
                "taskId" to taskId.toString(),
                "status" to "PENDING",
                "message" to "Analysis started. Use /api/analysis/status/{taskId} to check progress."
            )
        )
    }

    @GetMapping("/status/{taskId}")
    @Operation(summary = "Sprawdź status zadania", description = "Zwraca aktualny status zadania analizy")
    fun getTaskStatus(
        @Parameter(description = "UUID zadania", required = true)
        @PathVariable taskId: UUID
    ): ResponseEntity<Map<String, Any>> {
        val task = analysisTaskService.getTask(taskId)

        val response = mutableMapOf<String, Any>(
            "taskId" to task.taskId.toString(),
            "symbol" to task.symbol,
            "period" to task.period,
            "status" to task.status.toString(),
            "createdAt" to task.createdAt.toString()
        )

        task.completedAt?.let { response["completedAt"] = it.toString() }
        task.error?.let { response["error"] = it }

        return ResponseEntity.ok(response)
    }

    @GetMapping("/result/{taskId}", produces = ["text/html; charset=UTF-8"])
    @Operation(summary = "Pobierz wynik analizy", description = "Zwraca raport HTML gdy analiza jest zakończona")
    fun getResult(
        @Parameter(description = "UUID zadania", required = true)
        @PathVariable taskId: UUID
    ): ResponseEntity<String> {
        val task = analysisTaskService.getTask(taskId)

        return when (task.status) {
            TaskStatus.COMPLETED -> {
                val html = reportGeneratorService.generate(task.result!!)
                ResponseEntity.ok()
                    .contentType(MediaType.valueOf("text/html; charset=UTF-8"))
                    .body(html)
            }

            TaskStatus.FAILED -> {
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Analysis failed: ${task.error}")
            }

            else -> {
                ResponseEntity.status(425) // Too Early
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Analysis is still in progress. Current status: ${task.status}")
            }
        }
    }

    @GetMapping("/result/{taskId}/download", produces = ["text/html; charset=UTF-8"])
    @Operation(summary = "Pobierz raport jako plik", description = "Zwraca raport HTML jako plik do pobrania")
    fun downloadResult(
        @Parameter(description = "UUID zadania", required = true)
        @PathVariable taskId: UUID
    ): ResponseEntity<String> {
        val task = analysisTaskService.getTask(taskId)

        if (task.status != TaskStatus.COMPLETED) {
            return ResponseEntity.status(425)
                .contentType(MediaType.TEXT_PLAIN)
                .body("Analysis not completed yet. Current status: ${task.status}")
        }

        val html = reportGeneratorService.generate(task.result!!)
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val filename = "analysis_${task.symbol}_${timestamp}.html"

        return ResponseEntity.ok()
            .contentType(MediaType.valueOf("text/html; charset=UTF-8"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$filename\"")
            .body(html)
    }
}

