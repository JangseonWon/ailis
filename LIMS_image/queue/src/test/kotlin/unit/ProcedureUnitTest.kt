package unit

import com.gcgenome.alis.errors.FailedUploadException
import com.gcgenome.alis.errors.ImgDivException
import com.gcgenome.alis.errors.PdfException
import com.gcgenome.alis.longText
import com.gcgenome.alis.models.*
import com.gcgenome.alis.models.OperationWithPageEnum.*
import com.gcgenome.alis.models.OperationWithoutPageEnum.*
import com.gcgenome.alis.report.template.FileType
import com.gcgenome.alis.service.Procedure
import com.gcgenome.alis.service.configuration.AlisConfigParams
import com.gcgenome.alis.service.configuration.JsonConfig
import com.gcgenome.alis.service.http.AlisRequestHandler
import com.gcgenome.alis.service.labs.RequestService
import com.gcgenome.alis.shortText
import com.gcgenome.alis.tooLongShortText
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.FetchSpec
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.LocalDate
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
internal class ProcedureUnitTest { // 원래 클래스당 테스트 클래스도 하나입니다. 이미 얘도 Procedure 클래스라 그냥 재활용 가능할듯하네요

    lateinit var procedure: Procedure
    lateinit var jsoupClientMock : Connection
    lateinit var alisConfigParamsMock : AlisConfigParams
    lateinit var alisMockDBClient : JdbcTemplate
    lateinit var limsMockDBClient : DatabaseClient
    lateinit var mockRequestHandler : AlisRequestHandler
    lateinit var labsRequestServiceMock: RequestService
    lateinit var flowMock : Flow<AlisRequest>
    val request = PublishRequest(LocalDate.of(2022,12,31), 9712345, "N000")
    val operations = setOf<Operation>(SEND_PDF, CREATE_IMG_DIV)
    val bundle = RequestBundle(UUID.randomUUID(), listOf(AlisRequest(fileId = UUID.randomUUID().toString(), operation = operations.random(), text = "Some Text", textShort = "Short Text")), "Test Sender", "test module", request, machineId = "LIMS")

    private fun initClientMock(){
        every { alisConfigParamsMock.username } returns "alis ID"
        every { alisConfigParamsMock.`content-type` } returns "application/soap+xml; charset=utf-8"
        every { alisConfigParamsMock.password } returns "alis PW"
        every { jsoupClientMock.maxBodySize(0) } returns jsoupClientMock
        every { jsoupClientMock.method(any()) } returns jsoupClientMock
        every { jsoupClientMock.header(any(), any()) } returns jsoupClientMock
        every { jsoupClientMock.parser(any()) } returns jsoupClientMock
        every { jsoupClientMock.newRequest() } returns jsoupClientMock
        every { jsoupClientMock.requestBody(any()) } returns jsoupClientMock
    }
    private fun initUploadMocks(response : String) : CapturingSlot<String>{
        val soupCall = slot<String>()
        val document = mockk<Document>()
        every { alisMockDBClient.queryForList("exec Interface_GetDuplicateImages ?, ?, ?", *anyVararg()) } returns listOf()
        every { jsoupClientMock.requestBody(capture(soupCall)) } returns jsoupClientMock
        coEvery { mockRequestHandler.submitToRequestQueueAndAwait(any()) } returns document
        every { document.select(any<String>()) } returns mockk {
            every { text() } returns response
        }
        return soupCall
    }

    private fun initMocksWithMultipleSlots(vararg inOuts : Pair<String, String>) : List<String>{
        val soupCall = mutableListOf<String>()
        val document = mockk<Document>()
        every { jsoupClientMock.requestBody(capture(soupCall)) } returns jsoupClientMock
        coEvery { mockRequestHandler.submitToRequestQueueAndAwait(any()) } returns document
        inOuts.forEach {(type, response) ->
            every { document.select(type) } returns mockk {
                every { text() } returns response
            }
        }
        return soupCall
    }

    private fun initCancelMocks(soupCall : CapturingSlot<String>, mockDocument: Document) : Procedure{
        every { alisConfigParamsMock.username } returns "alis ID"
        every { alisConfigParamsMock.`content-type` } returns "application/soap+xml; charset=utf-8"
        every { alisConfigParamsMock.password } returns "alis PW"
        every { mockDocument.select(any<String>()) } returns mockk{
            every { text() } returns "true"
        }
        val procedure = spyk(procedure)
        coEvery { procedure.soapToAlis(capture(soupCall)) } returns mockDocument
        return procedure
    }
    @BeforeEach // 이 함수는 테스트 시작하기 전에 실행되는 함수로, 테스트마다 새로운 Procedure 오브젝트 생성되는걸 확인 가능하죠?
    fun initMockAndTestClass(){
        bundle.requests.forEach{ it.bundle = bundle }
        mockkStatic(DatabaseClient::class)
        alisMockDBClient = mockk()
        limsMockDBClient = mockk()
        jsoupClientMock = mockk()
        alisConfigParamsMock = mockk()
        flowMock = mockk()
        mockRequestHandler = mockk()
        initClientMock()
        labsRequestServiceMock = mockk()
        procedure = Procedure(limsMockDBClient, alisMockDBClient, alisConfigParamsMock, jsoupClientMock, mockRequestHandler, labsRequestServiceMock, JsonConfig().objectMapper())
    }

    @Test
    @DisplayName("ALIS DB 상태변경 퀴리 테스트")
    fun state() = runTest {
        val slot = slot<String>()
        val mockFetchSpec = mockk<FetchSpec<Map<String, Any>>>()
        val mockGenericExecuteSpec = mockk<DatabaseClient.GenericExecuteSpec>()
        every { mockGenericExecuteSpec.fetch() } returns mockFetchSpec
        every { mockFetchSpec.first() } returns Mono.just(mapOf("something" to 1))
        every { alisMockDBClient.update(capture(slot)) } returns 1
        procedure.state(bundle, "F")
        assertEquals("exec Interface_SetPatientTestState '20221231', 9712345, 'N000', 'N000', 'F', 'Test Sender', 'LIMS'", slot.captured)
    }

    @Test
    @DisplayName("Cancel 요청 테스트")
    fun cancelTest() = runTest {
        val soupCall = slot<String>()
        val document = mockk<Document>()
        val procedure = initCancelMocks(soupCall, document)
        procedure.cancel(
            request = request
        )
        assertEquals(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\"><soap12:Header><AuthenticationHeader xmlns=\"http://tempuri.org/\"><UserName>alis ID</UserName><Password>alis PW</Password></AuthenticationHeader></soap12:Header><soap12:Body><ReportPublishCancel xmlns=\"http://tempuri.org/\"><labRegDate>2022-12-31</labRegDate><labRegNo>9712345</labRegNo><reportCode>N000</reportCode><errorMsg></errorMsg></ReportPublishCancel></soap12:Body></soap12:Envelope>",
            soupCall.captured
        )
    }
    @Test
    @DisplayName("PDF upload")
    fun fileUploadTest() = runTest{
        val soupCall = initUploadMocks("false")
        procedure.uploadFile(
            alisRequest = bundle.requests.first(),
            request = request,
            file = "테스트 내용".toByteArray(),
            fileName = "파일 이름",
            type = FileType.PDF,
            create = LocalDate.of(2023,1,1),
        )
        val xml = soupCall.captured
        assertNotNull(Regex("Test Sender").find(xml))
        assertNotNull(Regex("<LabRegDate>2022-12-31</LabRegDate>").find(xml))
        assertNotNull(Regex("<FileDisplayName>파일 이름</FileDisplayName>").find(xml))
        assertNotNull(Regex("<LabRegNo>9712345</LabRegNo>").find(xml))
        assertNotNull(Regex("<FileBuffer>7YWM7Iqk7Yq4IOuCtOyaqQ==</FileBuffer>").find(xml))
    }

    @Test
    @DisplayName("text upload")
    fun textUploadTest() = runTest{
        val soupCall = initUploadMocks("false")
        procedure.uploadFile(
            alisRequest = bundle.requests.first(),
            request = request,
            file = "테스트 내용".toByteArray(), // 없는게 맞지만 일부러 넣어봄
            fileName = "파일 이름", // 없는게 맞지만 일부러 넣어봄
            text = "서술형 텍스트라고 했었나 이게?",
            type = FileType.TEXT,
            create = LocalDate.of(2023,1,1),
            desc = "이건 아직도 뭔지 잘 모르겠다"
        )
        val xml = soupCall.captured
        assertNotNull(Regex("<FileDisplayName></FileDisplayName>").find(xml)) // 명세서에 따르면 5,6,7은 입력 안함이 총 4개 항목이 필요함
        assertNotNull(Regex("<FileExt></FileExt>").find(xml))
        assertNotNull(Regex("<FileSize></FileSize>").find(xml))
        assertNotNull(Regex("<FileBuffer></FileBuffer>").find(xml))
        assertNotNull(Regex("<FileDescription>이건 아직도 뭔지 잘 모르겠다</FileDescription>").find(xml))
        assertNotNull(Regex("<TextReport>서술형 텍스트라고 했었나 이게\\?</TextReport>").find(xml))
    }

    @Test
    @DisplayName("file DB 퀴리 정상 생성")
    fun testGetFiles() = runTest {
        val sqlCall = slot<String>()
        every { limsMockDBClient.sql(capture(sqlCall)) } returns mockk()
        try {
            procedure.getUrls(bundle.requests.first())
        }catch (_ : Exception){}
        assertEquals("SELECT sequence, name, extension FROM panel.file where sample = 202212319712345 and service = 'N000' ORDER BY sequence ASC", sqlCall.captured)
    }

    @Test
    @DisplayName("ALIS DB 결과 반영 퀴리 테스트")
    fun testSetResult() = runTest {
        val slot = slot<String>()
        val mockFetchSpec = mockk<FetchSpec<Map<String, Any>>>()
        val mockGenericExecuteSpec = mockk<DatabaseClient.GenericExecuteSpec>()
        val alisRequest = spyk(bundle.requests.first())
        every { alisRequest.results } returns listOf(AlisResult("123", "N001", "N002", "F" ))
        every { mockGenericExecuteSpec.fetch() } returns mockFetchSpec
        every { mockFetchSpec.one() } returns Mono.just(mapOf("something" to 1))
        every { alisMockDBClient.update(capture(slot)) } returns 1
        procedure.result(alisRequest)
        println(slot.captured)
        assertEquals("exec Interface_SetPatientResult '20221231', 9712345, 'N000', 'N000', '123', 'N001', 'N002', 'F', 'Test Sender', 'LIMS'", slot.captured)
    }

    @Test
    @DisplayName("SendPdf 메소드 실패시 PdfException 던짐")
    fun testSendPdfUnhappyPath() = runTest {
        initUploadMocks("false")
        val alisRequest = AlisRequest(
            operation = SEND_PDF
        ).apply {
            data = ByteArray(100)
            bundle = this@ProcedureUnitTest.bundle
        }
        assertThrows(PdfException::class.java){
            runBlocking {
                procedure.sendPdf(alisRequest)
            }
        }
    }

    @Test
    @DisplayName("SendPdf 메소드 body 검증")
    fun testSendPdfRequestBody() = runTest {
        val body = initUploadMocks("true")
        val expectedResponse = "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\"><soap12:Header><AuthenticationHeader xmlns=\"http://tempuri.org/\"><UserName>alis ID</UserName><Password>alis PW</Password></AuthenticationHeader></soap12:Header><soap12:Body><SetUploadLabRegFile xmlns=\"http://tempuri.org/\"><req><LabRegDate>2022-12-31</LabRegDate><LabRegNo>9712345</LabRegNo><ReportCode>N000</ReportCode><TestCode>N000</TestCode><FileDisplayName>20221231_9712345</FileDisplayName><FileExt>pdf</FileExt><FileSize>100</FileSize><FileKind>1</FileKind><FileBuffer>AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA==</FileBuffer><FileCreateTime>${LocalDate.now()}</FileCreateTime><FileDescription></FileDescription><TextReport></TextReport><MemberID>Test Sender</MemberID></req></SetUploadLabRegFile></soap12:Body></soap12:Envelope>"
        val alisRequest = AlisRequest(
            operation = SEND_PDF
        ).apply {
            data = ByteArray(100)
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.sendPdf(alisRequest)
        assertEquals(expectedResponse, body.captured)
    }

    @Test
    @DisplayName("createImgDiv 전송 테스트")
    fun testCreateImgDiv() = runTest {
        initUploadMocks("true")
        val pdfData = ProcedureUnitTest::class.java.classLoader.getResourceAsStream("테스트용도.pdf").readAllBytes()
        val alisRequest = AlisRequest(
            operation = CREATE_IMG_DIV,
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
            data = pdfData
        }
        procedure.createImgDiv(alisRequest)
        coVerify(exactly = 2) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("createImgDiv 전송 실패 테스트")
    fun testCreateImgDivUnhappy() = runTest {
        initUploadMocks("false")
        val pdfData = ProcedureUnitTest::class.java.classLoader.getResourceAsStream("테스트용도.pdf").readAllBytes()
        val alisRequest = AlisRequest(
            operation = CREATE_IMG_DIV,
        ).apply {
            data = pdfData
            bundle = this@ProcedureUnitTest.bundle
        }
        assertThrows(ImgDivException::class.java){
            runBlocking {
                procedure.createImgDiv(alisRequest)
            }
        }
    }

    @Test
    @DisplayName("sendGeneralTest 전송 테스트")
    fun testGeneralFile() = runTest {
        val mockGetFileResponse = "[{\"LabRegFileID\": \"9e605881-3022-4b3e-b46b-56c5653fdf9c\", \"LabRegDate\": \"2021-05-10\", \"LabRegNo\": \"1715024\", \"ReportCode\": \"M002\", \"TestCode\": \"M002\", \"FileSeqNo\": \"0\", \"FileDisplayName\": \"IMG0\", \"FileCreateTime\": \"2022-02-24 오전 12:00:00\", \"FileExt\": \"jpg\", \"FileSize\": \"202578\", \"FileDescription\": \"\"}, {\"LabRegFileID\": \"efd906eb-b165-443f-b6d0-2672f081876d\", \"LabRegDate\": \"2021-05-10\", \"LabRegNo\": \"1715024\", \"ReportCode\": \"M002\", \"TestCode\": \"M002\", \"FileSeqNo\": \"1\", \"FileDisplayName\": \"IMG1\", \"FileCreateTime\": \"2022-02-24 오전 12:00:00\", \"FileExt\": \"jpg\", \"FileSize\": \"219108\", \"FileDescription\": \"\"}, {\"LabRegFileID\": \"baa5f520-6672-4128-a369-ce2c0d21fc7a\", \"LabRegDate\": \"2021-05-10\", \"LabRegNo\": \"1715024\", \"ReportCode\": \"M002\", \"TestCode\": \"M002\", \"FileSeqNo\": \"2\", \"FileDisplayName\": \"IMG2\", \"FileCreateTime\": \"2022-02-24 오전 12:00:00\", \"FileExt\": \"jpg\", \"FileSize\": \"217923\", \"FileDescription\": \"\"}]"
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "true", "GetListLabRegFileResult" to mockGetFileResponse, "DeleteLabRegFileResult" to "true", "errorMsg" to "")
        val requests = listOf(
            AlisRequest(operation = SEND_GENERAL, text = "Some Text", textShort = "Short Text").apply { data = ByteArray(100) },
            AlisRequest(operation = PseudoOperation.GENERAL_FILE, text = "Some Text", textShort = "Short Text").apply { data = ByteArray(100) },
            AlisRequest(operation = PseudoOperation.GENERAL_FILE, text = "Some Text", textShort = "Short Text").apply { data = ByteArray(100) }
        )
        val testBundle = RequestBundle(UUID.randomUUID(), requests, "Test Sender", "test module", request, machineId = "LIMS")
        requests.forEach { it.bundle = testBundle }
        procedure.sendGeneral(requests.first())
        coVerify(exactly = 7) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }


    @Test
    @DisplayName("sendGeneralTest 전송 실패 테스트")
    fun testGeneralFileUnhappy() = runTest {
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "false", "GetListLabRegFileResult" to "", "DeleteLabRegFileResult" to "0")
        val requests = listOf(
            AlisRequest(operation = SEND_GENERAL, text = "Some Text", textShort = "Short Text").apply { data = ByteArray(100) },
            AlisRequest(operation = PseudoOperation.GENERAL_FILE, text = "Some Text", textShort = "Short Text").apply { data = ByteArray(100) },
            AlisRequest(operation = PseudoOperation.GENERAL_FILE, text = "Some Text", textShort = "Short Text").apply { data = ByteArray(100) }
        )
        val testBundle = RequestBundle(UUID.randomUUID(), requests, "Test Sender", "test module", request, machineId = "LIMS")
        requests.forEach { it.bundle = testBundle }
        assertThrows(FailedUploadException::class.java){
            runBlocking {
                procedure.sendGeneral(requests.first())
            }
        }
        coVerify(exactly = 2) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("createImgTotal 전송 테스트")
    fun testCreateImgTotal() = runTest {
        val slots = initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "true")
        val pdfData = ProcedureUnitTest::class.java.classLoader.getResourceAsStream("테스트용도.pdf").readAllBytes()
        val alisRequest = AlisRequest(
            operation = CREATE_IMG_TOTAL,
        ).apply {
            data = pdfData
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.createImgTotal(alisRequest)
        coVerify(exactly = 1) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
        println(slots.first())
    }

    @Test
    @DisplayName("createImgTotal 전송 실패 테스트")
    fun testCreateImgTotalUnhappy() = runTest {
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "false")
        val pdfData = ProcedureUnitTest::class.java.classLoader.getResourceAsStream("테스트용도.pdf").readAllBytes()
        val alisRequest = AlisRequest(
            operation = CREATE_IMG_TOTAL,
        ).apply {
            data = pdfData
            bundle = this@ProcedureUnitTest.bundle
        }
        assertThrows(ImgDivException::class.java){
            runBlocking {
                procedure.createImgTotal(alisRequest)
            }
        }
        coVerify(exactly = 1) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("SendInterpretation 전송 테스트")
    fun testSendInterpretation() = runTest {
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "true")
        val alisRequest = AlisRequest(
            operation = SEND_INTERPRETATION,
            text = longText,
            textShort = shortText
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.sendToAlisText(alisRequest)
        coVerify(exactly = 2) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("SendInterpretation shortText가 길면 메시지 변환 테스트")
    fun testSendInterpretationShortTextReplacement() = runTest {
        val slots = initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "true")
        val alisRequest = AlisRequest(
            operation = SEND_INTERPRETATION,
            text = longText,
            textShort = tooLongShortText
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.sendToAlisText(alisRequest)
        coVerify(exactly = 2) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
        val replacement = "결과 내용이 본 포맷에 허용된 용량을 초과하였습니다. 결과지 또는 PDF, 웹페이지 등 다른 포맷의 결과를 참고해 주십시오."
        assert(slots.any { it.contains(replacement) })
    }

    @Test
    @DisplayName("SendInterpretation 전송 실패 테스트")
    fun testSendInterpretationUnhappy() = runTest {
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "false")
        val alisRequest = AlisRequest(
            operation = SEND_INTERPRETATION,
            text = String(ByteArray(9999)),
            textShort = String(ByteArray(999))
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
        }
        assertThrows(FailedUploadException::class.java){
            runBlocking {
                procedure.sendToAlisText(alisRequest)
            }
        }
        coVerify(exactly = 1) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("SendUrl 전송 테스트")
    fun testSendUrl() = runTest {
        every { limsMockDBClient.sql(any<String>()) } returns mockk {
            every { fetch() } returns mockk {
                every { all() } returns Flux.fromIterable(createFileMockData())
            }
        }
        coEvery { labsRequestServiceMock.getLabRequestOrBlank(any()) } returns ""
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "true", "SetLabRegUrlResult" to "true")
        val alisRequest = AlisRequest(
            operation = SEND_URL
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.sendUrl(alisRequest)
        coVerify(exactly = 4) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("SendUrl 전송 실패 테스트")
    fun testSendUrlUnhappy() = runTest {
        every { limsMockDBClient.sql(any<String>()) } returns mockk {
            every { fetch() } returns mockk {
                every { all() } returns Flux.fromIterable(createFileMockData())
            }
        }
        coEvery { labsRequestServiceMock.getLabRequestOrBlank(any()) } returns ""
        initMocksWithMultipleSlots("SetUploadLabRegFileResult" to "true", "SetLabRegUrlResult" to "true")
        val alisRequest = AlisRequest(
            operation = SEND_URL
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.sendUrl(alisRequest)
        coVerify(exactly = 4) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }

    @Test
    @DisplayName("SendVariants 전송 테스트")
    fun testSendVariants() = runTest {
        val mockGetVariants = "[{\"LabRegDate\": \"2022-11-15\", \"LabRegNo\": \"1715067\", \"OrderCode\": \"M001\", \"TestCode\": \"M001\", \"GeneDataRowID\": \"b1c1ff73-c463-49dc-8462-96ffc58e855d\", \"GeneDataTemplateID\": \"TYPE005\", \"GeneDataRowSeq\": \"0\", \"ISCN\": \"arr 2q31.1(176,343,303-176,824,302) X 3\", \"Type\": \"Gain\", \"Size\": \"481 kb\", \"Classification\": \"LB\"}, {\"LabRegDate\": \"2022-11-15\", \"LabRegNo\": \"1715067\", \"OrderCode\": \"M001\", \"TestCode\": \"M001\", \"GeneDataRowID\": \"9ce0df13-b419-4007-939b-130d3d826187\", \"GeneDataTemplateID\": \"TYPE005\", \"GeneDataRowSeq\": \"1\", \"ISCN\": \"arr 8p23.2(3,686,943-5,950,458) X 3\", \"Type\": \"Gain\", \"Size\": \"2.3 Mb\", \"Classification\": \"LB\"}]"
        coEvery { labsRequestServiceMock.getLabRequestOrBlank(any()) } returns ""
        initMocksWithMultipleSlots("GetListGeneDataResultResult" to mockGetVariants, "SaveGeneDataResultResult" to "true", "DeleteGeneDataResultResult" to "true", "errorMsg" to "")
        val alisRequest = AlisRequest(
            operation = SEND_URL,
            variantResults = listOf(AlisVariantResult(1, "testKey1", "testValue1"),AlisVariantResult(2, "testKey2", "testValue2"))
        ).apply {
            bundle = this@ProcedureUnitTest.bundle
        }
        procedure.sendVariants(alisRequest)
        coVerify(exactly = 5) { mockRequestHandler.submitToRequestQueueAndAwait(any()) }
    }


    private fun createFileMockData() : List<Map<String, String>>{
        return listOf(
            mapOf("sequence" to "1", "name" to "TMBR_67-2_Kang_Junseok_v1_TMBR_67-2_Kang_Junseok_RNA_v1_Filtered_2021-07-12_16_OR.pdf", "extension" to "pdf"),
            mapOf("sequence" to "2", "name" to "TMBR_68-1_Jeong_Hasoon_v1_TMBR_68-1_Jeong_Hasoon_RNA_v1_Filtered_2021-07-11_20_OR.pdf", "extension" to "pdf"),
            mapOf("sequence" to "3", "name" to "TMBR_68-3_Choi_Younghee_v1_TMBR_68-3_Choi_Younghee_RNA_v1_Filtered_2021-07-11_20_OR.pdf", "extension" to "pdf"),
            mapOf("sequence" to "4", "name" to "TMBR_68-4_Im_Soah_v1_TMBR_68-4_Im_Soah_RNA_v1_Filtered_2021-07-11_20_OR.pdf", "extension" to "pdf"),
        )
    }
}

