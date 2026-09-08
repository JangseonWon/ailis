package com.gcgenome.alis.service.http

import com.gcgenome.alis.errors.AlisConnectionException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import org.jsoup.Connection
import org.jsoup.Connection.Response
import org.jsoup.HttpStatusException
import org.jsoup.nodes.Document
import org.slf4j.LoggerFactory
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.math.min


class AlisRequestWorker(private val requestChannel: Channel<Pair<Connection, Channel<Document>>>, val id : Int, private val maxCount : Int) : RequestWorker {
    private val logger = LoggerFactory.getLogger(AlisRequestWorker::class.java)
    override suspend fun start(){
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
    override fun handleConnection(connection: Connection) : Document{
        var count = maxCount
        var response : Response? = null
        while (count >= 0){
            try {
                sleep(count)
                count--
                response = connection.timeout(1000 * 60 * 5).execute()
            }catch (e : SocketTimeoutException){
                logger.warn("소켓 타임 아웃", e)
                if (count < 0) throw AlisConnectionException("ALIS에서 응답 없음", e)
            }catch (e : HttpStatusException){
                logger.warn("HTTP 오류", e)
                if (count < 0) throw AlisConnectionException("ALIS에서 해당 요청 거부함", e)
            }catch (e : IOException){
                logger.warn("IO 오류", e)
                if (count < 0) throw AlisConnectionException("알 수 없는 IO 오류", e)
            }catch (e : Exception){
                // 여기에 들어가면 안됨.
                throw AlisConnectionException("비정상적 Exception. 코드 재검토 필요", e)
            }finally {
                if(response != null) break
            }
        }
        return response!!.parse()
    }
    private fun sleep(count : Int){
        val i = maxCount - count
        if(i != 0) Thread.sleep(getSleepTime(i) * 1000L)
    }
    private fun getSleepTime(i : Int): Int{
        return 1 shl (min(i-1, 2))
    }
}