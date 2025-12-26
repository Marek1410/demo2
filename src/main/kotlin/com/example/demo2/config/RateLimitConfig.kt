package com.example.demo2.config

import io.github.bucket4j.Bandwidth
import io.github.bucket4j.Bucket
import io.github.bucket4j.Refill
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
class RateLimitConfig {

    @Bean
    fun rateLimitBucket(): Bucket {
        val limit = Bandwidth.classic(1000, Refill.intervally(1000, Duration.ofHours(1)))
        return Bucket.builder()
            .addLimit(limit)
            .build()
    }
}

