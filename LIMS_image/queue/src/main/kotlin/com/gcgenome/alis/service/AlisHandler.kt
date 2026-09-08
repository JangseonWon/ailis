package com.gcgenome.alis.service

import com.gcgenome.alis.errors.BaseException
import com.gcgenome.alis.errors.IllegalRequestException
import com.gcgenome.alis.models.*
import com.gcgenome.alis.models.OperationWithPageEnum.*
import com.gcgenome.alis.models.OperationWithoutPageEnum.*
import com.gcgenome.alis.models.PseudoOperation.*
import com.gcgenome.alis.service.cassandra.CassandraFileService
import com.gcgenome.alis.service.cassandra.S3FileService
import com.gcgenome.alis.service.lims1.Lims1FileService
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.reactor.asFlux
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.Message
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import reactor.core.publisher.Flux
import java.util.*
import java.util.function.Consumer
import java.util.function.Supplier

@Service
class AlisHandler(
    private val mapper: AlisMapper,
    private val procedure: Procedure,
    private val arisProcedure: ProcedureAris,
    private val publisher: MutableSharedFlow<AlisResponse>,
    private val subscriber: MutableSharedFlow<RequestBundle>,
    private val cassandraFileService: CassandraFileService,
    private val lims1FileService: Lims1FileService,
    private val transactionTemplate: TransactionTemplate,
    private val exceptionHandler: AlisExceptionHandler,
    private val queueSerializer: QueueSerializer,
    private val s3FileService: S3FileService
) {
    private val logger = LoggerFactory.getLogger(AlisHandler::class.java)
    private val preFinalOperations = setOf(SEND_VARIANTS, SEND_URL, SEND_INTERPRETATION, SEND_GENERAL)
    private val preFinalOperationsAris = setOf(SEND_VARIANTS_ARIS, SEND_URL_ARIS, SEND_INTERPRETATION_ARIS, SEND_GENERAL_ARIS)
    private val transactionalOperations = setOf(SEND_RESULT)
    private val transactionalOperationsAris = setOf(SEND_RESULT_ARIS)
    private val postFinalOperations = setOf(CREATE_IMG_TOTAL, CREATE_IMG_DIV, SEND_PDF, CREATE_IMG_DIV_PAR, SEND_USER_FILE, SEND_KANGBUK_SAMSUNG_CSV_FILE)
    private val postFinalOperationsAris = setOf(CREATE_IMG_TOTAL_ARIS, CREATE_IMG_DIV_ARIS, SEND_PDF_ARIS, CREATE_IMG_DIV_PAR_ARIS, SEND_USER_FILE_ARIS)
    private val opsWithData = setOf(CREATE_IMG_DIV, SEND_PDF, SEND_GENERAL, CREATE_IMG_TOTAL, GENERAL_FILE, SEND_USER_FILE, SEND_KANGBUK_SAMSUNG_CSV_FILE,)
    private val opsWithDataAris = setOf(CREATE_IMG_DIV_ARIS, SEND_PDF, SEND_GENERAL_ARIS, CREATE_IMG_TOTAL_ARIS, GENERAL_FILE, SEND_USER_FILE_ARIS)
    private val queue = mutableMapOf<UUID, Pair<Int, Long>>()

    init {
        CoroutineScope(Dispatchers.Default).launch {
            kafkaMessageProcess().collect()
        }
    }

    @Bean("publishing-response")
    fun publishResponse(): Supplier<Flux<AlisResponse>> {
        return Supplier {
            publisher.filter { it.medium == Medium.KAFKA }
                .onEach { logger.info(it.requestString() + "결과 : ${it.outcome}") }
                .asFlux()
        }
    }

    @Bean("consuming-request")
    fun broadcastRequests(): Consumer<Message<String>> {
        return Consumer { m: Message<String> ->
            val offset = m.headers[KafkaHeaders.OFFSET] as Long
            val partition = m.headers[KafkaHeaders.RECEIVED_PARTITION] as Int
            val bundle = mapper.toBundle(m.payload).apply { medium = Medium.KAFKA; kafkaInfo = partition to offset }
            queue[bundle.identifier] = bundle.kafkaInfo
            queueSerializer.writeQueue(queue.values.toList())
            while (!subscriber.tryEmit(bundle)) { // Flow
                logger.warn("Kafka 요청을 대기열 입력하는데 실패함. 1초후 재시도")
                Thread.sleep(1000)
            }
        }
    }

    fun subscribe(): Flow<RequestBundle> = subscriber.asSharedFlow()

    suspend fun restSyncProcess(requestFlow: Flow<RequestBundle>): List<AlisResponse> {
        return coroutineScope {
            val deferredRequests = requestFlow.toList().map { bundle ->
                val collected = async {
                    publisher.filter {
                        it.identifier == bundle.identifier
                    }.first()
                }
                launch {
                    subscriber.emit(bundle)
                }
                collected
            }
            deferredRequests.awaitAll()
        }
    }

    suspend fun restAsyncProcess(requestFlow: Flow<RequestBundle>) {
        requestFlow.collect {
            subscriber.emit(it)
        }
    }

    fun kafkaMessageProcess(): Flow<Any> {
        return subscribe().buffer(100, BufferOverflow.DROP_OLDEST)
            .onEach { logger.info(it.requestString() + "Medium : ${it.medium}") }
            .concurrentMap(Dispatchers.IO, 1, ::processWithTransactionAndErrorHandling)
            .onEach { queue.remove(it.identifier); queueSerializer.writeQueue(queue.values.toList()) }
            .onEach(publisher::emit)
    }

    suspend fun processWithTransactionAndErrorHandling(bundle: RequestBundle): AlisResponse { // @Transactional
        return try {
            transactionTemplate.execute {
                runBlocking {
                    process(bundle)
                }
            }!!
        } catch (e: BaseException) {
            exceptionHandler.handleError(bundle, e)
        } catch (e: CancellationException) {
            logger.info("Coroutine Closing due to cancellation")
            val operations = bundle.requests.map { it.operation }.toSet()
            bundle.run {
                AlisResponse(
                    bundle.identifier,
                    operations,
                    publishBy,
                    publishModule,
                    "FAILURE",
                    "Coroutine Failure! 전체적인 시스템 오류",
                    publishRequest,
                    medium
                )
            }
        } catch (e: Exception) {
            exceptionHandler.handleUnknownError(bundle, e)
        }
    }

    suspend fun process(bundle: RequestBundle): AlisResponse {
        initRequestsAndValidate(bundle)
        withContext(Dispatchers.IO) {
            coroutineScope {
                bundle.requests.forEach {
                    if (it.payload != null) {
                        launch { it.data = Base64.getDecoder().decode(it.payload) }
                    }
                }
            }
            coroutineScope {
                bundle.requests
                    .filter { it.fileId != null }
                    .groupBy { it.fileId!! }
                    .forEach { (fileId, requests) ->
                        val file = if (fileId.validateUUID()) {
                            cassandraFileService.getFile(fileId.toUUID())
                        } else if (fileId.validateLims1Url()) {
                            lims1FileService.getFile(fileId)
                        } else if (fileId.validateIsS3()) {
                            s3FileService.getFile(fileId)
                        } else {
                            throw IllegalArgumentException("fileId 항목에 이상한 값이 있음")
                        }
                        requests.forEach {
                            it.data = file
                        }
                    }
            }
            preFinal(bundle)
            transactionalOps(bundle)
            postFinal(bundle)

            val transId = UUID.randomUUID().toString()

            preFinalAris(bundle, transId)
            transactionalOpsAris(bundle, transId)
            postFinalAris(bundle, transId)
        }

        val response = bundle.run {
            val operations = requests.map { it.operation }.toSet()
            AlisResponse(
                identifier,
                operations,
                publishBy,
                publishModule,
                "SUCCESS",
                medium = medium,
                publishRequest = publishRequest,
            )
        }
        return response
    }

    private suspend fun transactionalOps(bundle: RequestBundle) {
        coroutineScope {
            bundle.requests
                .filter { transactionalOperations.contains(it.operation) }
                .forEach { operations(it) }
            procedure.state(bundle, "F")
        }
    }

    private fun initRequestsAndValidate(bundle: RequestBundle) {
        bundle.requests
            .onEach { it.bundle = bundle }
            .filter { opsWithData.contains(it.operation) }
            .filter { opsWithDataAris.contains(it.operation) }
            .forEach { if (it.fileId == null && it.payload == null) throw IllegalRequestException("요청에 데이터가 없는 항목이 있습니다. fileId, data 항목중 하나는 값이 있어야합니다!") }
    }

    suspend fun preFinal(bundle: RequestBundle) {
        procedure.checkFinalState(bundle)
        withContext(Dispatchers.Default) {
            coroutineScope {
                procedure.cancel(bundle.publishRequest)
            }
            bundle.requests
                .filter { preFinalOperations.contains(it.operation) }
                .forEach { launch { operations(it) } }
        }
    }

    suspend fun postFinal(bundle: RequestBundle) {
        withContext(Dispatchers.Default) {
            bundle.requests
                .filter { postFinalOperations.contains(it.operation) }
                .forEach { launch { operations(it) } }
        }
    }

    private suspend fun transactionalOpsAris(bundle: RequestBundle, transId: String) {
        coroutineScope {
            bundle.requests
                .filter { transactionalOperationsAris.contains(it.operation) }
                .forEach { operationsAris(it, transId) }
        }
    }

    suspend fun preFinalAris(bundle: RequestBundle, transId: String) {
        arisProcedure.checkArisState(bundle)
        withContext(Dispatchers.Default) {
            bundle.requests
                .filter { preFinalOperationsAris.contains(it.operation) }
                .forEach { launch { operationsAris(it, transId)}}
        }
    }

    suspend fun postFinalAris(bundle: RequestBundle, transId: String) {
        withContext(Dispatchers.Default) {
            bundle.requests
                .filter { postFinalOperationsAris.contains(it.operation) }
                .map { request -> async { operationsAris(request, transId) } }
                .awaitAll()

            arisProcedure.changeArisStatus(bundle)
        }
    }
    suspend fun operations(request: AlisRequest) {
        coroutineScope {
            logger.info(request.bundle.requestString() + "수행 : ${request.operation}")
            when (request.operation) {
                SEND_PDF -> procedure.sendPdf(request)
                CREATE_IMG_DIV -> procedure.createImgDiv(request)
                CREATE_IMG_DIV_PAR -> procedure.createImgDivParallel(request)
                CREATE_IMG_TOTAL -> procedure.createImgTotal(request)
                SEND_RESULT -> procedure.result(request)
                SEND_INTERPRETATION -> procedure.sendToAlisText(request)
                SEND_URL -> procedure.sendUrl(request)
                SEND_VARIANTS -> procedure.sendVariants(request)
                SEND_GENERAL -> procedure.sendGeneral(request)
                SEND_USER_FILE -> procedure.sendUserFile(request)
                SEND_KANGBUK_SAMSUNG_CSV_FILE -> procedure.sendCSVFileForKangbukSamsung(request)
                else -> throw Exception()
            }
        }
    }

    suspend fun operationsAris(request: AlisRequest, transId: String) {
        coroutineScope {
            logger.info("ARIS Ops : ${request.bundle.requestString()} 수행 : ${request.operation}")
            when (request.operation) {
                SEND_PDF_ARIS -> arisProcedure.sendPdfAris(request, transId)
                CREATE_IMG_DIV_ARIS -> arisProcedure.createImgDivAris(request, transId)
                CREATE_IMG_TOTAL_ARIS -> arisProcedure.createImgTotalAris(request, transId)
                SEND_RESULT_ARIS -> arisProcedure.resultAris(request, transId)
                else -> throw Exception()
            }
        }
    }

    private fun String.validateIsS3(): Boolean{
        return s3FileService.isS3Key(this)
    }
}

@OptIn(FlowPreview::class)
private fun <T, R> Flow<T>.concurrentMap(
    dispatcher: CoroutineDispatcher,
    concurrencyLevel: Int,
    transform: suspend (T) -> R,
): Flow<R> {
    return flatMapMerge(concurrencyLevel) { value ->
        flow { emit(transform(value)) }
    }.flowOn(dispatcher)
}

private fun String.toUUID(): UUID {
    return UUID.fromString(this)
}

private fun String.validateLims1Url(): Boolean {
    return this.startsWith("http://172.19.210.215/api2")
}

private fun String.validateUUID(): Boolean {
    try {
        UUID.fromString(this)
    } catch (error: IllegalArgumentException) {
        return false
    }
    return true
}
