package com.gcgenome.alis

import com.gcgenome.alis.service.cassandra.CassandraReportRepository
import com.gcgenome.alis.service.http.RequestWorker
import com.gcgenome.alis.test.TestCassandraRepo
import com.gcgenome.alis.test.TestRequestWorker
import kotlinx.coroutines.channels.Channel
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.slf4j.LoggerFactory
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.kafka.annotation.KafkaListener
import java.util.concurrent.atomic.AtomicInteger

@TestConfiguration
class TestConfigurations {
    private val logger = LoggerFactory.getLogger(TestConfigurations::class.java)
    val count = AtomicInteger(0)
    @Bean
    @Primary
    fun testWorkers(requestSender : Channel<Pair<Connection, Channel<Document>>>) : List<RequestWorker>{
        var id = 0
        return buildList{ repeat(20){ add(TestRequestWorker(requestSender, ++id)) } }
    }

    @Bean
    @Primary
    fun cassandraRepo() : CassandraReportRepository{
        return TestCassandraRepo()
    }

    @Bean
    fun consumerCounter() = count

    @KafkaListener(topics = ["alis-pdf-publisher-response"])
    fun consume(message : String){
        logger.info(message)
        logger.info(count.incrementAndGet().toString())
    }
}