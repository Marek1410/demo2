package com.example.demo2.service

import com.example.demo2.model.AnalysisResult
import org.springframework.stereotype.Service
import org.thymeleaf.context.Context
import org.thymeleaf.spring6.SpringTemplateEngine

@Service
class ReportGeneratorService(
    private val templateEngine: SpringTemplateEngine
) {

    fun generate(result: AnalysisResult): String {
        val context = Context()
        context.setVariable("symbol", result.symbol)
        context.setVariable("period", result.period)
        context.setVariable("parameters", result.parameters)
        context.setVariable("generatedAt", result.generatedAt)
        context.setVariable("charts", result.charts)
        context.setVariable("supportLevels", result.supportLevels)
        context.setVariable("resistanceLevels", result.resistanceLevels)
        context.setVariable("patterns", result.patterns)

        return templateEngine.process("analysis-report", context)
    }
}

