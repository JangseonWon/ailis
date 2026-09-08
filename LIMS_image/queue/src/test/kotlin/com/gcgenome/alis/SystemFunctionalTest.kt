package com.gcgenome.alis

import com.fasterxml.jackson.databind.ObjectMapper
import com.gcgenome.alis.models.AlisResponse
import com.gcgenome.alis.models.RequestBundle
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.reactive.server.WebTestClient
import reactor.core.publisher.Flux
import java.util.*
import java.util.concurrent.atomic.AtomicInteger


//@Disabled("오래 걸림. 실제 빌드때 검증할 테스트에 부적합")
@SpringBootTest
@DirtiesContext
@AutoConfigureWebTestClient(timeout = "PT10M")
@Import(TestConfigurations::class)
@EmbeddedKafka(brokerProperties = ["listeners=PLAINTEXT://localhost:9092", "port=9092"], partitions = 1)
class SystemFunctionalTest {
    @Autowired
    lateinit var template : KafkaTemplate<String, ByteArray>

    @Autowired
    lateinit var client : WebTestClient

    @Autowired
    lateinit var counter : AtomicInteger

    @MockkBean
    lateinit var alisMockConnection: JdbcTemplate

    @Autowired
    lateinit var objectMapper : ObjectMapper

    private val actualRequests = setOf(cmaRequest, panelRequest)
    private val logger = LoggerFactory.getLogger(SystemFunctionalTest::class.java)

    @BeforeEach
    fun init(){
        every { alisMockConnection.update(any<String>()) } returns 1
        every { alisMockConnection.queryForList("exec Interface_GetPatientTest ?, ?, ?, ?, ?", *anyVararg()) } returns listOf(mapOf("TestStateCode" to "T"))
        every { alisMockConnection.queryForList("exec Interface_GetDuplicateImages ?, ?, ?", *anyVararg()) } returns listOf()
    }
    fun messages(): Flow<RequestBundle> {
        Flux.fromIterable(listOf("")).asFlow()
        return flow {
            repeat(10) {
                delay(100)
                emit(
                    actualRequests.random()
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun testSendingMessages() = runTest {
        withContext(Dispatchers.IO){
            launch {
                messages().collect{
                    template.send("alis-pdf-publisher", objectMapper.writeValueAsBytes(it))
                }
            }
            (1..5).forEach {
                launch {
                    client.post()
                        .uri("/sync")
                        .body(
                            Flux.fromIterable(
                                listOf(
                                    actualRequests.random(),
                                    actualRequests.random(),
                                    actualRequests.random()
                                )
                            ), RequestBundle::class.java
                        )
                        .exchange()
                        .expectBodyList(AlisResponse::class.java)
                        .hasSize(3)
                    logger.info("REST request #$it Finished")
                }
            }
        }
        while (counter.get() < 10){
            delay(1000)
        }
    }

}
