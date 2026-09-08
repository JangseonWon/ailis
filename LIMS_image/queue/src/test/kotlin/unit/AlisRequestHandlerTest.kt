package unit

import com.gcgenome.alis.service.http.AlisRequestHandler
import com.gcgenome.alis.service.http.AlisRequestWorker
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AlisRequestHandlerTest {

    @Test
    @DisplayName("Alis HTTP 전송의 병렬성이 pool size와 동일한지 테스트")
    fun testConcurrency() = runTest {
        val channel = Channel<Pair<Connection, Channel<Document>>>()
        val workingWorkers = AtomicInteger(0)
        val maxWorkersTotal = AtomicInteger(0)
        val mockConnection : Connection = mockk()
        var id = 0
        val workers = buildList{
            repeat(30) {
                add(spyk(AlisRequestWorker(channel, ++id, 10)) {
                    every { handleConnection(any()) } answers {
                        println("Worker #${this@spyk.id} starts working")
                        if (workingWorkers.addAndGet(1) > maxWorkersTotal.get()) maxWorkersTotal.set(workingWorkers.get())
                        Thread.sleep(200) //
                        workingWorkers.decrementAndGet()
                        println("Worker #${this@spyk.id} done")
                        mockk()
                    }
                })
            }
        }

        val handler = AlisRequestHandler(channel, workers)
        var count = 0
        withContext(coroutineContext){
            while (count++ < 300) {
                println("Send Request #$count")
                launch {
                    handler.submitToRequestQueueAndAwait(mockConnection)
                }
            }
        }
        assertEquals(workers.size, maxWorkersTotal.get())
    }
}