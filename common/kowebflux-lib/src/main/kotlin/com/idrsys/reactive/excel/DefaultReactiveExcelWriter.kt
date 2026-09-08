package com.idrsys.reactive.excel

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import org.springframework.core.io.buffer.DataBuffer
import kotlin.reflect.KClass

/**
 * Default implementation of ReactiveExcelWriter
 *
 * Uses StreamingExcelGenerator internally for actual Excel generation.
 *
 * Note: This class is not automatically registered as a Spring Bean.
 * To use it, enable reactive excel with @EnableReactiveExcel annotation.
 */
class DefaultReactiveExcelWriter(
    private val generator: StreamingExcelGenerator = StreamingExcelGenerator()
) : ReactiveExcelWriter {

    override suspend fun <T : Any> generateExcel(
        dataFlow: Flow<T>,
        clazz: KClass<T>,
        filename: String
    ): Flow<DataBuffer> {
        return generator.generate(dataFlow, clazz)
    }

    override suspend fun <T : Any> generateExcel(
        data: Collection<T>,
        clazz: KClass<T>,
        filename: String
    ): Flow<DataBuffer> {
        return generator.generate(data.asFlow(), clazz)
    }
}
