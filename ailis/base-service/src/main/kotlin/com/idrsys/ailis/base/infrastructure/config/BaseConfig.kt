package com.idrsys.ailis.base.infrastructure.config

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.base.domain.model.BzStndConfType
import com.idrsys.common.kor2dbc.config.EnableCommOnMstSlvDataSource
import com.idrsys.common.kor2dbc.datasource.CustomDatabaseProperties
import com.idrsys.common.kor2dbc.datasource.DatabaseProperties
import com.idrsys.common.kor2dbc.generator.UuidIdGeneratorCallback
import com.idrsys.event.config.EnableCommOnKafkaProducer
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
@EnableCommOnKafkaProducer
@EnableR2dbcRepositories(
    basePackages = ["com.idrsys.ailis.base.adapter.repository"],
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

//    @Bean
//    fun beforeConvertCallback(): BeforeConvertCallback<User> {
//        return BeforeConvertCallback { entity: User, _: org.springframework.data.relational.core.sql.SqlIdentifier? ->
//            if (entity.userId == null) {
//                // 예: UUID, Snowflake, 커스텀 생성 로직
//                Mono.just<User>(
////                    entity.withId(
////                        UUID.randomUUID().toString()
////                    )
//                    entity
//                )
//            } else Mono.just<User>(entity)
//        }
//    }

    @Bean
    fun beforeSaveCallback(): BeforeSaveCallback<T> = UuidIdGeneratorCallback()

    @Bean
    fun pgJsonToListBzStndConfTypeConverter(om: ObjectMapper): Converter<Json, List<BzStndConfType>> =
        PgJsonToListBzStndConfTypeConverter(om)

    @Bean
    fun listBzStndConfTypeToPgJsonConverter(om: ObjectMapper): Converter<List<BzStndConfType>, Json> =
        ListBzStndConfTypeToPgJsonConverter(om)

    @Bean
    fun pgJsonToMapBatchRunRsltExecParamConverter(om: ObjectMapper): Converter<Json, Map<String, Any>> =
        PgJsonToMapBatchRunRsltExecParamConverter(om)

    @Bean
    fun mapBatchRunRsltExecParamToPgJsonConverter(om: ObjectMapper): Converter<Map<String, Any>, Json> =
        MapBatchRunRsltExecParamToPgJsonConverter(om)

    /**
     * PostgreSQL JSONB → 객체 변환
     *
     * TypeReference를 사용하여 List<T>, Map<K,V> 같은 복잡한 제네릭 타입 지원
     */
    @ReadingConverter
    class PgJsonToListBzStndConfTypeConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Json, List<BzStndConfType>> {
        override fun convert(source: Json): List<BzStndConfType>? =
            if (source != null) objectMapper.readValue(source.asString(), object : TypeReference<List<BzStndConfType>>() {}) else null
    }

    /**
     * 객체 → PostgreSQL JSONB 변환
     *
     * 모든 타입의 객체를 JSON 문자열로 직렬화
     */
    @WritingConverter
    class ListBzStndConfTypeToPgJsonConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<List<BzStndConfType>, Json> {
        override fun convert(source: List<BzStndConfType>): Json? =
            if (source != null) Json.of(objectMapper.writeValueAsString(source)) else null
    }

    /**
     * PostgreSQL JSONB → 객체 변환
     *
     * TypeReference를 사용하여 List<T>, Map<K,V> 같은 복잡한 제네릭 타입 지원
     */
    @ReadingConverter
    class PgJsonToMapBatchRunRsltExecParamConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Json, Map<String, Any>> {
        override fun convert(source: Json): Map<String, Any>? =
            if (source != null) objectMapper.readValue(source.asString(), object : TypeReference<Map<String, Any>>() {}) else null
    }

    /**
     * 객체 → PostgreSQL JSONB 변환
     *
     * 모든 타입의 객체를 JSON 문자열로 직렬화
     */
    @WritingConverter
    class MapBatchRunRsltExecParamToPgJsonConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Map<String, Any>, Json> {
        override fun convert(source: Map<String, Any>): Json? =
            if (source != null) Json.of(objectMapper.writeValueAsString(source)) else null
    }
}
