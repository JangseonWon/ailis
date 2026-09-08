package com.idrsys.ailis.req.infrastructure.config

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.common.kor2dbc.config.EnableCommOnMstSlvDataSource
import com.idrsys.common.kor2dbc.datasource.CustomDatabaseProperties
import com.idrsys.common.kor2dbc.datasource.DatabaseProperties
import com.idrsys.common.kor2dbc.generator.UuidIdGeneratorCallback
import io.r2dbc.postgresql.codec.Json
import org.apache.poi.ss.formula.functions.T
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.data.convert.WritingConverter
import org.springframework.data.r2dbc.mapping.event.BeforeSaveCallback
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
@EnableCommOnMstSlvDataSource
@EnableR2dbcRepositories(
    basePackages = ["com.idrsys.ailis.req.adapter.repository"],
    entityOperationsRef = "r2dbcEntityTemplate"
)
class BaseConfig {

    @Bean
    @ConfigurationProperties(prefix = "spring.r2dbc")
    fun databaseProperties(): DatabaseProperties = DatabaseProperties()

    @Bean
    @ConfigurationProperties(prefix = "database")
    fun customDatabaseProperties(): CustomDatabaseProperties = CustomDatabaseProperties()

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        val encodingId = "bcrypt"
        val encoders = mapOf(
            encodingId to BCryptPasswordEncoder()
        )

        return DelegatingPasswordEncoder(encodingId, encoders)
    }

    @Bean
    fun beforeSaveCallback(): BeforeSaveCallback<T> = UuidIdGeneratorCallback() // UUID 저장시 필요

    @Bean
    fun pgJsonToMapStringConverter(om: ObjectMapper): Converter<Json, Map<String, String?>> =
        PgJsonToMapStringConverter(om)

    @Bean
    fun mapStringToPgJsonConverter(om: ObjectMapper): Converter<Map<String, String?>, Json> =
        MapStringToPgJsonConverter(om)

    @ReadingConverter
    class PgJsonToMapStringConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Json, Map<String, String?>> {
        override fun convert(source: Json): Map<String, String?>? =
            objectMapper.readValue(source.asString(), object : TypeReference<Map<String, String?>>() {})
    }

    @WritingConverter
    class MapStringToPgJsonConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Map<String, String?>, Json> {
        override fun convert(source: Map<String, String?>): Json =
            Json.of(objectMapper.writeValueAsString(source))
    }
}