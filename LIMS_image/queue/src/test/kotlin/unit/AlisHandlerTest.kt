package unit

import com.gcgenome.alis.service.AlisMapper
import com.gcgenome.alis.service.configuration.JsonConfig
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
internal class AlisHandlerTest{
    private val objectMapper = JsonConfig().objectMapper()
    private val alisMapper = AlisMapper(objectMapper)
    @Disabled("코루틴 및 mockk capture 기능 오류로 인해 단위 테스트 정상적으로 실행 불가.")
    @Test
    @DisplayName("REST sync 호출이 제대로 flow 보내는지 테스트")
    fun testRestSyncProcess() = runTest(StandardTestDispatcher()) {
//        val testPublisher = MutableSharedFlow<AlisResponse>()
//        val testSubscriber = MutableSharedFlow<AlisRequest>()
//        val mockCassandra = mockk<CassandraReportRepository>()
//        val mockProcedure : Procedure = mockk()
//        val transactionHandler : TransactionHandler = mockk()
//        every { mockCassandra.findById(any()) } returns mockk {
//            every { get() } returns mockk{
//                every { data } returns ByteBuffer.allocate(100)
//            }
//        }
//        coEvery { mockProcedure.createImgDiv(any()) } returns Unit
//        coEvery { mockProcedure.state(any(), any()) } returns Unit
//        coEvery { mockProcedure.sendPdf(any()) } returns Unit
//        val request = slot<AlisRequest>()
//        val alisHandler = AlisHandler(alisMapper, mockProcedure, testPublisher, testSubscriber, mockCassandra, transactionHandler)
//        coEvery { transactionHandler.executeRequest(capture(request), any()) } coAnswers {alisHandler.process(request.captured)}
//        val sender = launch {
//            while (true) {
//                testSubscriber.emit(createRandomRequest())
//            }
//        }
//        val collecting = launch {
//            alisHandler.publishResponse().get().asFlow().collect()
//        }
//        val requests1 = buildList {
//            (0 until 10).forEach{add(createRandomRequest())}
//        }
//        val requests2 = buildList {
//            (0 until 10).forEach{add(createRandomRequest())}
//        }
//        println("1")
//        val responses1 = async {
//            alisHandler.restSyncProcess(flowOf(*requests1.toTypedArray()))
//        }
//        val responses2 = async {
//            alisHandler.restSyncProcess(flowOf(*requests2.toTypedArray()))
//        }
//        println("2")
//        awaitAll(responses1, responses2)
//        println("3")
//        collecting.cancelAndJoin()
////        sender.cancelAndJoin()
//        assertEquals(requests1.map { it.uuid }.toSet(), responses1.await().map { it.uuid }.toSet())
//        assertEquals(requests2.map { it.uuid }.toSet(), responses2.await().map { it.uuid }.toSet())
    }

}
