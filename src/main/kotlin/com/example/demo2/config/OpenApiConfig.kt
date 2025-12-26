package com.example.demo2.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.Contact
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun customOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("ETF Technical Analysis API")
                    .version("1.0.0")
                    .description("API do analizy technicznej ETF-ów z wskaźnikami technicznymi, liniami wsparcia/oporu i formacjami świecowymi")
                    .contact(
                        Contact()
                            .name("Technical Analysis Service")
                    )
            )
    }
}

