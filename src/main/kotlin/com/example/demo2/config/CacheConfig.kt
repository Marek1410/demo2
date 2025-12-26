package com.example.demo2.config

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.TimeUnit

@Configuration
@EnableCaching
class CacheConfig {

    @Bean
    fun cacheManager(): CacheManager {
        val cacheManager = CaffeineCacheManager("marketData", "analysisTasks")
        cacheManager.setCaffeine(
            Caffeine.newBuilder()
                .maximumSize(300)
                .expireAfterWrite(60, TimeUnit.MINUTES)
        )
        return cacheManager
    }
}

