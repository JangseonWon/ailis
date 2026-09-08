package com.gcgenome.alis.service.http

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@OptIn(DelicateCoroutinesApi::class)
@Service
class AlisRequestHandler(
    private val requestSender: Channel<Pair<Connection, Channel<Document>>>,
    private val workers: List<RequestWorker>
) {
    private val logger = LoggerFactory.getLogger(AlisRequestHandler::class.java)
    init {
        logger.info("Alis Request Pool Size : ${workers.size}")
        GlobalScope.launch {
            workers.forEach{
                launch {
                    it.start()
                }
            }
        }
    }
    suspend fun submitToRequestQueueAndAwait(connection: Connection) : Document{
        val channel = Channel<Document>(1)
        requestSender.send(connection to channel) // Pair(connection, channel)
        val ret = channel.receive() // suspend
        return ret
    }
}