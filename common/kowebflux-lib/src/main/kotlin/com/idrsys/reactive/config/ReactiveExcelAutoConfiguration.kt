package com.idrsys.reactive.config

import com.idrsys.reactive.excel.DefaultReactiveExcelWriter
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.reactive.excel.StreamingExcelGenerator
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Reactive Excel 기능 설정 속성
 */
@ConfigurationProperties(prefix = "comm-on.reactive.excel")
data class ReactiveExcelProperties(
    var enabled: Boolean = true
)

/**
 * Auto-configuration for Reactive Excel functionality.
 *
 * This configuration is automatically loaded via AutoConfiguration.imports.
 * It registers the necessary beans for Excel generation in a reactive environment.
 *
 * Registered Beans:
 * - StreamingExcelGenerator: Core Excel generation logic
 * - ReactiveExcelWriter: Main API for Excel file creation
 */
@Configuration
@EnableConfigurationProperties(ReactiveExcelProperties::class)
@ConditionalOnProperty(
    prefix = "comm-on.reactive.excel",
    name = ["enabled"],
    havingValue = "true"
)
class ReactiveExcelAutoConfiguration {

    /**
     * Register StreamingExcelGenerator bean.
     * Uses SXSSFWorkbook for memory-efficient streaming Excel generation.
     */
    @Bean
    @ConditionalOnMissingBean
    fun streamingExcelGenerator(): StreamingExcelGenerator {
        return StreamingExcelGenerator()
    }

    /**
     * Register ReactiveExcelWriter bean.
     * Provides suspend function-based API for Excel generation.
     */
    @Bean
    @ConditionalOnMissingBean
    fun reactiveExcelWriter(generator: StreamingExcelGenerator): ReactiveExcelWriter {
        return DefaultReactiveExcelWriter(generator)
    }
}
