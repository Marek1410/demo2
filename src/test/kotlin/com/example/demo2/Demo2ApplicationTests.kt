package com.example.demo2

import com.example.demo2.model.OHLCV
import com.example.demo2.service.MarketDataService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
class Demo2ApplicationTests {

	@Autowired
	private lateinit var mockMvc: MockMvc

	@MockBean
	private lateinit var marketDataService: MarketDataService

	@Autowired
	private lateinit var objectMapper: ObjectMapper

	@Test
	fun contextLoads() {
	}

	@Test
	fun `should start analysis and return task ID`() {
		// Given
		val sampleData = generateSampleOHLCV(100)
		whenever(marketDataService.fetchData(any(), any())).thenReturn(sampleData)

		// When & Then
		mockMvc.perform(
			post("/api/analysis/start")
				.param("symbol", "SPY")
				.param("period", "1")
		)
			.andExpect(status().isAccepted)
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.taskId").exists())
			.andExpect(jsonPath("$.status").value("PENDING"))
	}

	@Test
	fun `should return 400 for invalid symbol`() {
		// When & Then
		mockMvc.perform(
			post("/api/analysis/start")
				.param("symbol", "invalid@symbol")
				.param("period", "1")
		)
			.andExpect(status().isBadRequest)
	}

	@Test
	fun `should return 400 for invalid period`() {
		// When & Then
		mockMvc.perform(
			post("/api/analysis/start")
				.param("symbol", "SPY")
				.param("period", "10")
		)
			.andExpect(status().isBadRequest)
	}

	@Test
	fun `should return 404 for non-existent task`() {
		// When & Then
		mockMvc.perform(
			get("/api/analysis/status/00000000-0000-0000-0000-000000000000")
		)
			.andExpect(status().isNotFound)
	}

	private fun generateSampleOHLCV(size: Int): List<OHLCV> {
		return (0 until size).map { i ->
			val base = 100.0 + i * 0.5
			OHLCV(
				date = LocalDate.now().minusDays(size - i.toLong()),
				open = BigDecimal.valueOf(base),
				high = BigDecimal.valueOf(base + 2.0),
				low = BigDecimal.valueOf(base - 1.0),
				close = BigDecimal.valueOf(base + 1.0),
				volume = BigDecimal.valueOf(1000000.0)
			)
		}
	}
}
