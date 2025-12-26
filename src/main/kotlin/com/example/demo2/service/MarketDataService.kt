package com.example.demo2.service

import com.example.demo2.exception.RateLimitExceededException
import com.example.demo2.exception.SymbolNotFoundException
import com.example.demo2.model.OHLCV
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import io.github.bucket4j.Bucket
import okhttp3.OkHttpClient
import okhttp3.Request
import org.slf4j.LoggerFactory
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit

@Service
class MarketDataService(
    private val rateLimitBucket: Bucket,
    private val objectMapper: ObjectMapper
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    @Cacheable("marketData", key = "#symbol + '_' + #period")
    fun fetchData(symbol: String, period: Int): List<OHLCV> {
        logger.debug("Fetching market data for symbol: $symbol, period: $period years")

        // Check rate limit
        if (!rateLimitBucket.tryConsume(1)) {
            val availableTokens = rateLimitBucket.availableTokens
            val retryAfter = 3600L // 1 hour in seconds
            throw RateLimitExceededException(retryAfter)
        }

        val url = "https://query1.finance.yahoo.com/v8/finance/chart/$symbol?interval=1d&range=${period}y"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0")
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                when (response.code) {
                    404 -> throw SymbolNotFoundException(symbol)
                    429 -> throw RateLimitExceededException(3600)
                    else -> throw RuntimeException("Failed to fetch data: ${response.code}")
                }
            }

            val body = response.body?.string() ?: throw RuntimeException("Empty response body")
            return parseYahooFinanceResponse(body)
        }
    }

    private fun parseYahooFinanceResponse(json: String): List<OHLCV> {
        val root = objectMapper.readTree(json)
        val result = root.path("chart").path("result").firstOrNull()
            ?: throw RuntimeException("Invalid response format")

        val timestamps = result.path("timestamp").map { it.asLong() }
        val quote = result.path("indicators").path("quote").firstOrNull()
            ?: throw RuntimeException("No quote data")

        val opens = quote.path("open").map { it.takeIf { !it.isNull }?.asDouble() }
        val highs = quote.path("high").map { it.takeIf { !it.isNull }?.asDouble() }
        val lows = quote.path("low").map { it.takeIf { !it.isNull }?.asDouble() }
        val closes = quote.path("close").map { it.takeIf { !it.isNull }?.asDouble() }
        val volumes = quote.path("volume").map { it.takeIf { !it.isNull }?.asLong() }

        return timestamps.indices.mapNotNull { i ->
            val open = opens.getOrNull(i) ?: return@mapNotNull null
            val high = highs.getOrNull(i) ?: return@mapNotNull null
            val low = lows.getOrNull(i) ?: return@mapNotNull null
            val close = closes.getOrNull(i) ?: return@mapNotNull null
            val volume = volumes.getOrNull(i) ?: return@mapNotNull null

            if (open == null || high == null || low == null || close == null || volume == null) {
                return@mapNotNull null
            }

            OHLCV(
                date = Instant.ofEpochSecond(timestamps[i])
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate(),
                open = BigDecimal.valueOf(open),
                high = BigDecimal.valueOf(high),
                low = BigDecimal.valueOf(low),
                close = BigDecimal.valueOf(close),
                volume = BigDecimal.valueOf(volume.toDouble())
            )
        }
    }
}

