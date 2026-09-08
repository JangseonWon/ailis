package com.gcgenome.alis.test

import com.gcgenome.alis.service.http.RequestWorker
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import org.jsoup.Connection
import org.jsoup.nodes.Document

class TestRequestWorker(private val requestChannel: Channel<Pair<Connection, Channel<Document>>>, val id : Int) : RequestWorker {
    override suspend fun start() {
        withContext(Dispatchers.IO){
            while (true){
                val (connection, channel) = requestChannel.receive()
                try {
                    val document = handleConnection(connection)
                    channel.send(document)
                    channel.close()
                }catch (e : Exception){
                    channel.close(e) // 실패하면 무조건 worker가 아닌 Channel 제공자가 해결하도록.
                }
            }
        }
    }

    override fun handleConnection(connection: Connection): Document {
        if(connection.request().requestBody()!!.contains("GetListLabReg") || connection.request().requestBody()!!.contains("GetListGeneData"))
            return connection.execute().parse()
        return mockk {
            every { select(any<String>()) } returns mockk {
                every { text() } returns "true"
            }
        }
    }
}