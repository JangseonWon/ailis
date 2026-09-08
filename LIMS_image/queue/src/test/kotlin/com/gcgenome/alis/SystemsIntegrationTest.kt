package com.gcgenome.alis


import com.gcgenome.alis.models.AlisRequest
import com.gcgenome.alis.service.AlisMapper
import com.gcgenome.alis.service.cassandra.CassandraReportRepository
import com.gcgenome.alis.service.cassandra.S3FileService
import com.gcgenome.alis.service.labs.RequestService
import com.gcgenome.alis.service.lims1.Lims1FileService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.r2dbc.spi.ConnectionFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.support.TransactionTemplate
import java.time.LocalDate
import java.util.*
import javax.sql.DataSource
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest
@EmbeddedKafka(brokerProperties = ["listeners=PLAINTEXT://localhost:9092", "port=9092" ], partitions = 1)
internal class SystemsIntegrationTest{
    @MockkBean
    lateinit var subscriber : MutableSharedFlow<AlisRequest>

    @MockkBean
    lateinit var alisMapper: AlisMapper

    @Autowired
    lateinit var template : KafkaTemplate<String, ByteArray>

    @Autowired
    lateinit var lims1FileService: Lims1FileService

    @Autowired
    lateinit var s3FileService: S3FileService

    @Autowired
    lateinit var alisJdbcTemplate: JdbcTemplate

    @Test
    @DisplayName("subscriber가 정상적으로 consume하는지 테스트")
    fun kafkaConsumeTest(){
        every { subscriber.tryEmit(any()) } returns true
        every { alisMapper.toBundle(any()) } returns mockk()
        val payload = "원래 json들어가겠지만 일단 귀찮기 때문에"
        template.send("alis-pdf-publisher", payload.toByteArray())
        Thread.sleep(3000)
        verify(atLeast = 1) { alisMapper.toBundle(payload) }
    }


    @Autowired
    lateinit var cassandraReportRepository: CassandraReportRepository
    @Autowired
    @Qualifier("limsFactory")
    lateinit var limsConnectionFactory: ConnectionFactory
    @Autowired
    lateinit var labsRequestService: RequestService

    @Test
    @DisplayName("Cassandra 연결이 정상적인지 확인")
    fun testCassandraConnection(){
        val reportOptional = cassandraReportRepository.findById(UUID.fromString("9e4a48f9-5fa6-42d9-bc75-47e0539cd8a4"))
        assert(reportOptional.isPresent)
        val report = reportOptional.get()
        assertEquals(report.size!!, report.data!!.array().size.toLong())
    }

    @Test
    @DisplayName("ALIS DB 연결 확인")
    fun testAlisConnection(){
        assertEquals(1, alisJdbcTemplate.queryForObject("select 1", Int::class.java))
    }

    @Test
    @DisplayName("ALIS 최종상태 확인 함수 작동 확인")
    fun testAlisGetPatientTestCheck(){
        val arr = alisJdbcTemplate.queryForList(
            "exec Interface_GetPatientTest ?, ?, ?, ?, ?",
            0,
            "20220805",
            9710001,
            "N127",
            "N127")
        assertEquals("F", arr.first()["TestStateCode"])
    }

    @Test
    @DisplayName("ALIS imgDiv 중복 확인")
    fun testAlisImgDivDuplicateCheck(){
        val queryResult = alisJdbcTemplate.queryForList(
            "execute Interface_GetDuplicateImages ?, ?, ?",
            LocalDate.of(2023, 2, 11), 9175001, "N163"
        )
        println(queryResult)
        assertNotNull(queryResult)
    }

    @Test
    @DisplayName("LIMS DB 연결 확인")
    fun testLimsConnection(){
        val dbClient = DatabaseClient.create(limsConnectionFactory)
        val list = dbClient.sql("select 1").fetch().first().block()!!.values
        assertEquals("1", list.first().toString())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    @DisplayName("재단 의뢰 번호 요청 정상 테스트")
    fun testLabsIdHappyPath()= runTest {
        val response = labsRequestService.getLabRequestOrBlank(202009091715295)
        assertEquals("202009092130071", response)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    @DisplayName("의뢰번호가 잘못 된 경우")
    fun testLabsIdNullPath()= runTest {
        val response = labsRequestService.getLabRequestOrBlank(302009091715295)
        assertEquals("", response)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    @DisplayName("재단 의뢰 번호 요청 없는 경우 테스트")
    fun testLabsIdUnHappyPath() = runTest {
        val response = labsRequestService.getLabRequestOrBlank(202009099183999)
        assertEquals("", response)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    @DisplayName("LIMS1에서 pdf 가져오기")
    fun testLims1FileFetch() = runTest {
        val pdf = lims1FileService.getFile("http://172.19.210.215/api2/batch/70741ae8-8bb3-4042-a528-038956607145/119/analysis/1/eed9dcff-46d1-4925-855e-90a318becd58/3c516e81-36e8-4675-a530-79325a42ef54")
        assert(pdf.size > 100)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    @DisplayName("S3에서 파일 가져오기")
    fun testS3FileFetch() = runTest {
        assert(s3FileService.isS3Key("s3://file-bucket-223c5d7d-6a4c-4463-919a-826da91dcc0f/reports/alloseq/202307041710003-2023-08-01T15:12:44.231789500"))
        val pdf = s3FileService.getFile("s3://file-bucket-223c5d7d-6a4c-4463-919a-826da91dcc0f/reports/alloseq/202307041710003-2023-08-01T15:12:44.231789500")
        assert(pdf.size > 10)
    }



    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun testTransaction() = runTest {
        val dataSourceBuilder = DataSourceBuilder.create()
        dataSourceBuilder.driverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver")
        dataSourceBuilder.url("jdbc:sqlserver://172.19.208.202:14032;database=LC32_GCGENOME")
        dataSourceBuilder.username("sa")
        dataSourceBuilder.password("pmc1004!")
        val datasource = dataSourceBuilder.build()
        val alisDatabaseClient = JdbcTemplate(datasource)
        val oldCount = alisDatabaseClient.queryForObject("select count(*) from LabOrderPrice_20210105", Int::class.java)
        try {
            withContext(Dispatchers.IO) {
                testInsert(alisDatabaseClient, datasource)
            }
        }catch (_ : Exception){}
        val count = alisDatabaseClient.queryForObject("select count(*) from LabOrderPrice_20210105", Int::class.java)
        Assertions.assertEquals(oldCount, count)
    }

    fun testInsert(alisDatabaseClient : JdbcTemplate, dataSource: DataSource){
        val transactionManager = DataSourceTransactionManager(dataSource)
        val transactionTemplate = TransactionTemplate(transactionManager)
        transactionTemplate.propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRES_NEW
        transactionTemplate.execute {
            runBlocking {
                val insertQuery = "INSERT INTO LC32_GCGENOME.dbo.LabOrderPrice_20210105 (OrderPriceID, OrderCode, OrderPriceBeginDate, OrderPriceEndDate, OrderPriceGroupCode, InsureCode, InsureClassNo, InsurePoint, InsurePrice, AdditivePrice, OrderDefaultPrice, OrderLimitPrice, OrderCost, OrderPriceDescription, EditTime, EditorMemberID, AdditiveCode, AdditivePoint, InsurePrintCode, OrderAdditivePrice, OrderSupplyPrice, OrderAdditionalTax, OrderDefaultPriceKind) VALUES (N'e5632529-cc9a-45a4-be9c-3406c2514bbb', N'Z964', N'2020-01-01', N'9999-12-31', N'1', N'C5809026', N'나580', 0.00, 0.0000, 0.0000, 622560.0000, 0.0000, 0.0000, N'', N'2020-07-29 14:34:04.253', N'Admin', N'', 0.00, N'', 0.0000, 565963.0000, 56597.0000, 1)"
                assertEquals(1, alisDatabaseClient.update(insertQuery))
                throw Exception()
            }
        }
    }
}