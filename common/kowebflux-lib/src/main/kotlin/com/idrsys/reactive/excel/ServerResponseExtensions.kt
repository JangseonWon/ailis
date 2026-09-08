package com.idrsys.reactive.excel

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asPublisher
import kotlinx.coroutines.reactive.awaitSingle
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.server.ServerResponse
import kotlin.reflect.KClass

/**
 * Extension functions for ServerResponse to simplify Excel download response creation
 */

/**
 * Create Excel download response from Flow data
 *
 * @param dataFlow Flow of data items
 * @param clazz KClass of data type
 * @param filename Excel filename (without extension)
 * @param writer ReactiveExcelWriter instance
 * @return ServerResponse with Excel file
 */
suspend fun <T : Any> ServerResponse.BodyBuilder.excel(
    dataFlow: Flow<T>,
    clazz: KClass<T>,
    filename: String,
    writer: ReactiveExcelWriter
): ServerResponse {
    val excelDataFlow = writer.generateExcel(dataFlow, clazz, filename)
    val metadata = ExcelMetadata(filename)

    return this
        .contentType(MediaType.parseMediaType(metadata.contentType))
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"${metadata.filenameWithExtension}\"")
        .body(BodyInserters.fromPublisher(excelDataFlow.asPublisher(), DataBuffer::class.java))
        .awaitSingle()
}

/**
 * Create Excel download response from Collection
 *
 * @param data Collection of data items
 * @param clazz KClass of data type
 * @param filename Excel filename (without extension)
 * @param writer ReactiveExcelWriter instance
 * @return ServerResponse with Excel file
 */
suspend fun <T : Any> ServerResponse.BodyBuilder.excel(
    data: Collection<T>,
    clazz: KClass<T>,
    filename: String,
    writer: ReactiveExcelWriter
): ServerResponse {
    val excelDataFlow = writer.generateExcel(data, clazz, filename)
    val metadata = ExcelMetadata(filename)

    return this
        .contentType(MediaType.parseMediaType(metadata.contentType))
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"${metadata.filenameWithExtension}\"")
        .body(BodyInserters.fromPublisher(excelDataFlow.asPublisher(), DataBuffer::class.java))
        .awaitSingle()
}

/**
 * Simplified Excel response creation using ok() builder
 *
 * Example usage:
 * ```
 * ServerResponse.ok().excelOk(dataFlow, MyClass::class, "report", excelWriter)
 * ```
 */
suspend fun <T : Any> excelOk(
    dataFlow: Flow<T>,
    clazz: KClass<T>,
    filename: String,
    writer: ReactiveExcelWriter
): ServerResponse {
    return ServerResponse.ok().excel(dataFlow, clazz, filename, writer)
}

/**
 * Simplified Excel response creation from Collection
 */
suspend fun <T : Any> excelOk(
    data: Collection<T>,
    clazz: KClass<T>,
    filename: String,
    writer: ReactiveExcelWriter
): ServerResponse {
    return ServerResponse.ok().excel(data, clazz, filename, writer)
}
