package com.idrsys.reactive.excel

import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import kotlin.reflect.KClass

/**
 * Reactive Excel Writer Interface
 *
 * Provides suspend function-based API for generating Excel files in reactive environment.
 * Uses Kotlin Coroutines and Flow for non-blocking data processing.
 */
interface ReactiveExcelWriter {

    /**
     * Generate Excel file from Flow data source
     *
     * @param dataFlow Flow of data items to be written to Excel
     * @param clazz KClass of the data type (must have @ExcelColumn annotations)
     * @param filename Excel file name (without extension)
     * @return Flow of DataBuffer for streaming response
     */
    suspend fun <T : Any> generateExcel(
        dataFlow: Flow<T>,
        clazz: KClass<T>,
        filename: String
    ): Flow<DataBuffer>

    /**
     * Generate Excel file from collection
     *
     * @param data Collection of data items to be written to Excel
     * @param clazz KClass of the data type (must have @ExcelColumn annotations)
     * @param filename Excel file name (without extension)
     * @return Flow of DataBuffer for streaming response
     */
    suspend fun <T : Any> generateExcel(
        data: Collection<T>,
        clazz: KClass<T>,
        filename: String
    ): Flow<DataBuffer>
}
