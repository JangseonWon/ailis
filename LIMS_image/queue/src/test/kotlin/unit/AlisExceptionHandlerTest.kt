package unit

import com.gcgenome.alis.errors.AlisConnectionException
import com.gcgenome.alis.models.Medium
import com.gcgenome.alis.models.OperationWithPageEnum
import com.gcgenome.alis.models.RequestBundle
import com.gcgenome.alis.service.AlisExceptionHandler
import com.gcgenome.alis.service.jandi.MessageHandler
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.*

internal class AlisExceptionHandlerTest{

    lateinit var handler : AlisExceptionHandler
    lateinit var messageHandler: MessageHandler
    lateinit var request : RequestBundle
    @BeforeEach
    fun initHandler(){
        request = mockk<RequestBundle> {
            every { publishModule } returns "test"
            every { publishRequest } returns mockk {
                every { requestDate } returns LocalDate.of(2022,12,12)
                every { requestNo } returns 9709090
                every { service } returns "N000"
                every { publishBy } returns "Tester"
                every { medium } returns Medium.KAFKA
            }
            every { requests } returns listOf(
                mockk{
                    every { operation } returns OperationWithPageEnum.CREATE_IMG_DIV
                }
            )
        }
        messageHandler = mockk()
        handler = spyk(AlisExceptionHandler(messageHandler), recordPrivateCalls = true)
    }

    @Test
    @DisplayName("MessageHandler으로 메시지 전달되는지 테스트")
    fun testMessageSending(){
        val exception = AlisConnectionException("Test Error", Exception())
        val uuid = UUID.randomUUID()
        every { request.identifier } returns uuid
        every { messageHandler.sendExceptionMessage("test", "요청 : 202212129709090/N000 ALIS 전송 실패.\nAlisConnectionException : Test Error") } returns Unit
        val response = handler.handleError(request, exception)
        verify(exactly = 1) { messageHandler.sendExceptionMessage("test", "요청 : 202212129709090/N000 ALIS 전송 실패.\nAlisConnectionException : Test Error") }
        assertEquals(uuid, response.identifier)
    }
}