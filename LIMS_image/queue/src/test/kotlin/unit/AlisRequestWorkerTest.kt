package unit

import com.gcgenome.alis.errors.AlisConnectionException
import com.gcgenome.alis.service.http.AlisRequestWorker
import io.mockk.every
import io.mockk.mockk
import org.jsoup.Connection
import org.jsoup.HttpStatusException
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.system.measureTimeMillis

internal class AlisRequestWorkerTest{
    private val worker = AlisRequestWorker(mockk(), 0, 10)

    @Test
    fun testIOError(){
        val connectionMock : Connection = mockk{
            every { timeout(any()) } returns this
            every { execute() } throws IOException()
        }
        val time = measureTimeMillis {
            assertThrows(AlisConnectionException::class.java){
                worker.handleConnection(connectionMock)
            }
        }
        assert(time > 7000)
    }

    @Test
    fun testTimeoutError(){
        val connectionMock : Connection = mockk{
            every { timeout(any()) } returns this
            every { execute() } throws SocketTimeoutException()
        }
        val time = measureTimeMillis {
            assertThrows(AlisConnectionException::class.java){
                worker.handleConnection(connectionMock)
            }
        }
        assert(time > 7000)
    }

    @Test
    fun testDeniedError(){
        val connectionMock : Connection = mockk{
            every { timeout(any()) } returns this
            every { execute() } throws HttpStatusException("", 400, "localhost")
        }
        val time = measureTimeMillis {
            assertThrows(AlisConnectionException::class.java){
                worker.handleConnection(connectionMock)
            }
        }
        assert(time > 7000)
    }
}