package com.example.demo2.service

import com.example.demo2.exception.TaskNotFoundException
import com.example.demo2.model.*
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class AnalysisTaskService(
    private val marketDataService: MarketDataService,
    private val technicalIndicatorService: TechnicalIndicatorService,
    private val supportResistanceService: SupportResistanceService,
    private val candlePatternService: CandlePatternService,
    private val chartGeneratorService: ChartGeneratorService,
    private val reportGeneratorService: ReportGeneratorService
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val tasks = ConcurrentHashMap<UUID, AnalysisTask>()

    fun createTask(symbol: String, period: Int, parameters: AnalysisParameters): UUID {
        val taskId = UUID.randomUUID()
        val task = AnalysisTask(
            taskId = taskId,
            symbol = symbol,
            period = period,
            parameters = parameters,
            status = TaskStatus.PENDING
        )
        tasks[taskId] = task
        logger.info("Created analysis task: $taskId for symbol: $symbol")

        // Cleanup old tasks (older than 2 hours)
        cleanupOldTasks()

        return taskId
    }

    @Async("taskExecutor")
    fun performAnalysis(taskId: UUID) {
        val task = tasks[taskId] ?: return

        try {
            logger.info("Starting analysis for task: $taskId")
            task.status = TaskStatus.IN_PROGRESS

            // Step 1: Fetch market data
            val data = marketDataService.fetchData(task.symbol, task.period)
            logger.debug("Fetched ${data.size} data points for ${task.symbol}")

            // Step 2: Calculate technical indicators
            val indicators = technicalIndicatorService.calculate(data, task.parameters)
            logger.debug("Calculated technical indicators")

            // Step 3: Calculate support and resistance levels
            val smaValues = listOf(
                indicators.sma[task.parameters.sma1]?.values?.lastOrNull() ?: BigDecimal.ZERO,
                indicators.sma[task.parameters.sma2]?.values?.lastOrNull() ?: BigDecimal.ZERO,
                indicators.sma[task.parameters.sma3]?.values?.lastOrNull() ?: BigDecimal.ZERO
            )
            val allLevels = supportResistanceService.calculateLevels(data, smaValues)
            val supportLevels = allLevels.filter { it.type == LevelType.SUPPORT }
            val resistanceLevels = allLevels.filter { it.type == LevelType.RESISTANCE }
            logger.debug("Calculated ${supportLevels.size} support and ${resistanceLevels.size} resistance levels")

            // Step 4: Detect candle patterns
            val patterns = candlePatternService.detectPatterns(data)
            logger.debug("Detected ${patterns.size} candle patterns")

            // Step 5: Generate charts
            val charts = chartGeneratorService.generateCharts(
                data, indicators, supportLevels, resistanceLevels, patterns
            )
            logger.debug("Generated charts")

            // Step 6: Create analysis result
            val result = AnalysisResult(
                symbol = task.symbol,
                period = task.period,
                parameters = task.parameters,
                data = data,
                indicators = indicators,
                supportLevels = supportLevels,
                resistanceLevels = resistanceLevels,
                patterns = patterns,
                charts = charts
            )

            // Update task
            task.result = result
            task.status = TaskStatus.COMPLETED
            task.completedAt = LocalDateTime.now()

            logger.info("Completed analysis for task: $taskId")

        } catch (e: Exception) {
            logger.error("Failed to complete analysis for task: $taskId", e)
            task.status = TaskStatus.FAILED
            task.error = e.message ?: "Unknown error occurred"
            task.completedAt = LocalDateTime.now()
        }
    }

    fun getTask(taskId: UUID): AnalysisTask {
        return tasks[taskId] ?: throw TaskNotFoundException(taskId.toString())
    }

    private fun cleanupOldTasks() {
        val twoHoursAgo = LocalDateTime.now().minusHours(2)
        val oldTasks = tasks.filter { (_, task) ->
            task.createdAt.isBefore(twoHoursAgo)
        }
        oldTasks.keys.forEach { tasks.remove(it) }
        if (oldTasks.isNotEmpty()) {
            logger.info("Cleaned up ${oldTasks.size} old tasks")
        }
    }
}

