package com.gcgenome.alis.service

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.gcgenome.alis.errors.*
import com.gcgenome.alis.models.*
import com.gcgenome.alis.models.OperationWithPageEnum.*
import com.gcgenome.alis.models.OperationWithoutPageEnum.*
import com.gcgenome.alis.models.SubOperationWithoutPageEnum.SEND_TEXT
import com.gcgenome.alis.models.SubOperationWithoutPageEnum.SEND_TEXT_SHORTER
import com.gcgenome.alis.report.template.FileType
import com.gcgenome.alis.report.template.SoapConstants
import com.gcgenome.alis.report.template.SoapConstants.Companion.API_DELETE_GENE_DATA_RESULT
import com.gcgenome.alis.report.template.SoapConstants.Companion.API_DELETE_LIST_GENERAL_FILE
import com.gcgenome.alis.report.template.SoapConstants.Companion.API_GET_LIST_GENERAL_FILE
import com.gcgenome.alis.report.template.SoapConstants.Companion.API_GET_LIST_GENE_DATA_RESULT
import com.gcgenome.alis.report.template.SoapConstants.Companion.API_SAVE_GENE_DATA_RESULT
import com.gcgenome.alis.report.template.SoapConstants.Companion.API_SET_LAB_REG_URL
import com.gcgenome.alis.service.configuration.AlisConfigParams
import com.gcgenome.alis.service.http.AlisRequestHandler
import com.gcgenome.alis.service.labs.RequestService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.withContext
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.jsoup.parser.Parser
import org.slf4j.LoggerFactory
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Service
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import javax.imageio.ImageIO

@Service
class Procedure(
    val limsDatabaseClient: DatabaseClient,
    val alisDatabaseClient: JdbcTemplate,
    val alisConfigParams: AlisConfigParams,
    jsoupConnectionBean: Connection,
    val alisRequestHandler: AlisRequestHandler,
    val labsRequestService: RequestService,
    val OM: ObjectMapper
) {
    val logger = LoggerFactory.getLogger(Procedure::class.java)
    val jsoupConnection = jsoupConnectionBean.maxBodySize(0)
        .method(Connection.Method.POST)
        .header("content-type", alisConfigParams.`content-type`)
        .parser(Parser.xmlParser())

    suspend fun state(bundle: RequestBundle, state: String) {
        val request = bundle.publishRequest
        var query = "exec Interface_SetPatientTestState ':1', :2, ':3', ':4', ':5', ':6', ':7'"
        query = query.replace(":1", request.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
            .replace(":2", request.requestNo.toString())
            .replace(":3", request.service)
            .replace(":4", request.service)
            .replace(":5", state)
            .replace(":6", bundle.publishBy)
            .replace(":7", bundle.machineId)
        val success = alisDatabaseClient.update(query)
        if (success != 1) {
            throw StateChangeException("Interface_SetPatientTestState 호출 실패")
        }
    }

    suspend fun checkFinalState(bundle: RequestBundle) {
        val request = bundle.publishRequest
        val ret = alisDatabaseClient.queryForList(
            "exec Interface_GetPatientTest ?, ?, ?, ?, ?",
            0,
            request.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
            request.requestNo,
            request.service,
            request.service
        ).firstOrNull() ?: throw StateChangeException("Interface_GetPatientTest 의뢰 찾는데 실패")
        if ((ret["TestStateCode"] as String).uppercase() == "F") throw StateChangeException("Interface_GetPatientTest 이미 최종상태입니다.")
    }

    suspend fun result(alisRequest: AlisRequest) {
        val queryResultList = alisRequest.results?.map { result ->
            val request = alisRequest.bundle.publishRequest
            var query = "exec Interface_SetPatientResult ':0', :1, ':2', ':3', ':4', ':5', ':6', ':7', ':8', ':9'"
            query = query.replace(":0", request.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
                .replace(":1", request.requestNo.toString())
                .replace(":2", request.service)
                .replace(":3", request.service)
                .replace(":4", result.subCode)
                .replace(":5", result.result1)
                .replace(":6", result.result2)
                .replace(":7", result.text)
                .replace(":8", alisRequest.bundle.publishBy)
                .replace(":9", alisRequest.bundle.machineId)
            alisDatabaseClient.update(query)
        }
        if (queryResultList != null && queryResultList.any { it != 1 }) {
            throw StateChangeException("Interface_SetPatientResult 호출 실패")
        }
    }

    // ALIS 간헐 실패(30초 내외, DB 부하 추정) 완화 — IMG_DIV/USER_FILE/CSV와 동일하게 3회 시도
    private suspend fun retry3(op: suspend () -> Boolean): Boolean {
        repeat(3) { if (op()) return true }
        return false
    }

    suspend fun sendPdf(alisRequest: AlisRequest) {
        if (!retry3 { sendToAlis(alisRequest, SEND_PDF) }) throw PdfException("PDF 전송 실패")
    }

    suspend fun sendUrl(request: AlisRequest) {
        coroutineScope {
            val urls = getUrls(request)
            urls.forEach { (sequence, name, extension) ->
                launch {
                    if (!retry3 { sendUrls(request, name, sequence, extension) }) throw FailedUploadException("URL 업로드 실패")
                }
            }
        }
    }

    suspend fun sendVariants(request: AlisRequest) {
        coroutineScope {
            val variants = getVariants(request.bundle.publishRequest)
            coroutineScope {
                variants.forEach {
                    launch {
                        deleteVariant(
                            request.bundle.publishRequest,
                            it
                        )
                    }
                }
            }
            request.variantResults!!.forEach {
                launch {
                    saveVariantValue(request.bundle.publishRequest, it)
                }
            }
        }
    }

    suspend fun sendGeneral(request: AlisRequest) {
        coroutineScope {
            val files = getGeneralFileList(request.bundle.publishRequest)
            coroutineScope {
                files.forEach {
                    launch {
                        deleteGeneralFile(it.getValue("LabRegFileID"))
                    }
                }
            }
            request.bundle
                .requests
                .filter { it.operation == PseudoOperation.GENERAL_FILE || it.operation == SEND_GENERAL }
                .forEachIndexed { index, file ->
                    launch {
                        if (!retry3 { sendToAlis(file, SEND_GENERAL, index) }) throw FailedUploadException("일반 파일 전송 실패")
                    }
                }
        }
    }

    suspend fun sendCSVFileForKangbukSamsung(request: AlisRequest) {
        if (request.payload == null) throw TextException("Payload에 의뢰정보가 없습니다.")
        val receiveBody = String(Base64.getDecoder().decode(request.payload!!), Charsets.UTF_8)
        logger.info("수신 body : $receiveBody")
        val bodyValues: List<String> = receiveBody.split("$")
        if (bodyValues.size != 7) throw TextException("데이터 개수가 부족합니다.")
        val stringBuilder = StringBuilder()
        val formatData = listOf(
            listOf("의뢰일자,병원등록번호,검체번호,환자명,검사코드,검사명,연속구분,검사결과"),
            listOf("${bodyValues[0]},${if(bodyValues[1]=="null") "등록번호 미기재" else bodyValues[1]},${bodyValues[2]},${bodyValues[3]},${bodyValues[4]},${bodyValues[5]},,${bodyValues[6]}")
        )

        for (row in formatData) {
            stringBuilder.append(row.joinToString(","))
            stringBuilder.append("\n")
        }
        val csvData = ("\uFEFF"+stringBuilder.toString()).toByteArray(StandardCharsets.UTF_8)
        var tries = 3
        while (tries > 0 && !sendToAlis(csvData, request, SEND_KANGBUK_SAMSUNG_CSV_FILE)){
            tries--
        }
        if (tries == 0) throw FailedUploadException("CSV 파일 업로드에 실패했습니다. 재전송을 필요로 합니다.")

    }

    suspend fun sendUserFile(request: AlisRequest) {
        val doc = PDDocument.load(request.data)
        val renderer = PDFRenderer(doc)
        for (page in 0 until doc.numberOfPages) {
            val image = renderer.renderImageWithDPI(page, 93f, ImageType.RGB) // Thread safety가 명확하지 않음. launch에서 제외
            val data = bufferedImageToBytes(image)
            var tries = 3
            while (tries > 0 && !sendToAlis(data, request, SEND_USER_FILE, page)) {
                tries--
            }
            if (tries == 0) throw ImgDivException("고객파일 $page 번째 전송 실패, 재전송이 필요합니다.")
        }
    }

    suspend fun getUrls(alisRequest: AlisRequest): List<List<String>> {
        val request = alisRequest.bundle.publishRequest
        val sample = request.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + request.requestNo
        val query = "SELECT sequence, name, extension FROM panel.file " +
                "where sample = $sample and service = '${request.service}' " +
                "ORDER BY sequence ASC"
        return limsDatabaseClient.sql(query).fetch().all()
            .map { it as Map<String, String> }
            .map { listOf(it["sequence"]!!, it["name"]!!, it["extension"]!!) }.asFlow().toList()
    }

    suspend fun createImgDiv(alisRequest: AlisRequest) {
        val doc = PDDocument.load(alisRequest.data)
        val renderer = PDFRenderer(doc)
        for (page in 0 until doc.numberOfPages) {
            val image = renderer.renderImageWithDPI(page, 93f, ImageType.RGB) // Thread safety가 명확하지 않음. launch에서 제외
            val data = bufferedImageToBytes(image)
            var tries = 3
            while (tries > 0 && !sendToAlis(data, alisRequest, CREATE_IMG_DIV, page)) {
                tries--
            }
            if (tries == 0) throw ImgDivException("imgDiv $page 번째 페이지 전송 실패")
        }
        doc.close()
        checkImgDuplicate(alisRequest.bundle.publishRequest)
    }


    suspend fun createImgDivParallel(alisRequest: AlisRequest) {
        val doc = PDDocument.load(alisRequest.data)
        val renderer = PDFRenderer(doc)
        withContext(Dispatchers.Default) {
            for (page in 0 until doc.numberOfPages) {
                val image = renderer.renderImageWithDPI(page, 93f, ImageType.RGB) // Thread safety가 명확하지 않음. launch에서 제외
                val data = bufferedImageToBytes(image)
                launch {
                    var tries = 3
                    while (tries > 0 && !sendToAlis(data, alisRequest, CREATE_IMG_DIV, page)) {
                        tries--
                    }
                    if (tries == 0) throw ImgDivException("imgDiv $page 번째 페이지 전송 실패")
                }
            }
        }
        doc.close()
        checkImgDuplicate(alisRequest.bundle.publishRequest)
    }

    suspend fun checkImgDuplicate(request: PublishRequest) {
        val queryResult = alisDatabaseClient.queryForList(
            "exec Interface_GetDuplicateImages ?, ?, ?",
            request.requestDate,
            request.requestNo,
            request.service
        )
        if (queryResult.isNotEmpty()) {
            throw ImgDivException("낱장 이미지 중복으로 보내진 경우 발견됨. 해당 요청 다시 전송 바람.")
        }
    }

    suspend fun createImgTotal(alisRequest: AlisRequest) {
        val doc = PDDocument.load(alisRequest.data)
        val renderer = PDFRenderer(doc)
        var height = 0
        var width = 0
        val cache = LinkedList<BufferedImage>()
        for (page in 0 until doc.numberOfPages) {
            val image = renderer.renderImageWithDPI(page, 93f, ImageType.RGB)
            cache.add(image)
            width = image.width.coerceAtLeast(width)
            height += image.height
        }
        doc.close()
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = image.graphics
        var cursor = 0
        for (image2 in cache) {
            g.drawImage(image2, 0, cursor, null)
            cursor += image2.height
        }
        alisRequest.data = bufferedImageToBytes(image)
        if (!retry3 { sendToAlis(alisRequest, CREATE_IMG_TOTAL) }) {
            throw ImgDivException("imgTotal 전송 실패 실패")
        }
    }

    suspend fun sendToAlisText(alisRequest: AlisRequest) {
        if (alisRequest.text == null) throw TextException("Request에 text가 없음")
        if (alisRequest.textShort == null) throw TextException("Request에 textShort가 없음")
        coroutineScope {
            launch {
                if (!retry3 { sendToAlis(alisRequest, SEND_TEXT) }) throw FailedUploadException("text 전송 실패")
            }
            launch {
                if (alisRequest.textShort!!.toByteArray().size > 4000)
                    alisRequest.textShort = "결과 내용이 본 포맷에 허용된 용량을 초과하였습니다. 결과지 또는 PDF, 웹페이지 등 다른 포맷의 결과를 참고해 주십시오."
                if (!retry3 { sendToAlis(alisRequest, SEND_TEXT_SHORTER) }) throw FailedUploadException("textShort 전송 실패")
            }
        }
    }

    suspend fun sendUrls(alisRequest: AlisRequest, fileName: String, sequence: String, extension: String): Boolean {
        val publishRequest = alisRequest.bundle.publishRequest
        val requestNumber =
            publishRequest.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + publishRequest.requestNo.toString()
        val url =
            "https://download.gcgenome.com/samples/$requestNumber/services/${publishRequest.service}/files/$fileName"
        var xml = API_SET_LAB_REG_URL.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", publishRequest.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
            .replace("{:reqno}", publishRequest.requestNo.toString())
            .replace("{:code}", publishRequest.service)
            .replace("{:code}", publishRequest.service)
            .replace("{:file-name}", fileName)
            .replace("{:file-name}", fileName)
            .replace("{:url}", url)
            .replace("{:url}", url)
            .replace("{:seq}", sequence)
            .replace("{:ext}", extension)
            .replace("{:member-id}", alisRequest.bundle.publishBy)
        val labsRequest = labsRequestService.getLabRequestOrBlank(requestNumber.toLong())
        xml = xml.replace("{:reqno2}", labsRequest)
            .replace(
                "{:code2}",
                if (labsRequest.isNotBlank()) labsRequestService.labsCode(publishRequest.service) else ""
            )

        return upload(xml, "SetLabRegUrlResult")
    }

    suspend fun cancel(
        request: PublishRequest
    ): Boolean {
        val xml = SoapConstants.API_SET_REPORT_PUBLISH_CANCEL.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", java.lang.String.valueOf(request.requestNo))
            .replace("{:code}", request.service)
        val response: Document = soapToAlis(xml)
        val values: String = response.select("ReportPublishCancelResult").text().replace("\"\"", "null")
        val result: Boolean = OM.readValue(values, Boolean::class.java)
        if (!result) {
            val msg: String = response.select("errorMsg").text().replace("\"\"", "null")
            throw CancelRequestException("삭제 요청 실패 : $msg")
        }
        return true
    }

    suspend fun deleteGeneralFile(fileId: String) {
        val xml: String = API_DELETE_LIST_GENERAL_FILE.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:fileId}", fileId)
        val (success, msg) = delete(xml, "DeleteLabRegFileResult")
        if (success != "true") throw FailedUploadException("파일 제거 실패. ALIS 실패 메시지 : $msg")
    }

    suspend fun deleteVariant(request: PublishRequest, row: Int) {
        val xml: String = API_DELETE_GENE_DATA_RESULT.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", request.requestNo.toString())
            .replace("{:code}", request.service)
            .replace("{:row}", row.toString());
        val (success, msg) = delete(xml, "DeleteGeneDataResultResult")
        if (success != "true") throw FailedUploadException("변이 정보 제거 실패. ALIS 실패 메시지 : $msg")
    }

    suspend fun uploadFile(
        alisRequest: AlisRequest,
        request: PublishRequest,
        file: ByteArray? = null,
        text: String = "",
        fileName: String = "",
        type: FileType,
        fileKind: String = "",
        create: LocalDate,
        desc: String = ""
    ): Boolean {

        val xml = SoapConstants.API_SET_UPLOAD_LAB_REGFILE_TEMPLATE.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", java.lang.String.valueOf(request.requestNo))
            .replace("{:code}", request.service)
            .replace("{:code}", request.service)
            .replace("{:file-name}", type.fileName(fileName))
            .replace("{:file-ext}", type.extension())
            .replace("{:file-size}", type.fileSize(file))
            .replace("{:file-type}", if(fileKind == "") type.ordinal.toString() else fileKind)
            .replace("{:file-date}", create.toString())
            .replace("{:file-desc}", desc)
            .replace("{:file-data}", type.fileData(file))
            .replace("{:text-report}", "<![CDATA[$text]]>")
            .replace("{:member-id}", alisRequest.bundle.publishBy)
        return upload(xml, "SetUploadLabRegFileResult")
    }
    suspend fun uploadTextFile(
        alisRequest: AlisRequest,
        request: PublishRequest,
        text: String = "",
        type: String = "6",
        create: LocalDate,
    ): Boolean {

        val xml = SoapConstants.API_SET_UPLOAD_LAB_REGFILE_TEMPLATE.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", java.lang.String.valueOf(request.requestNo))
            .replace("{:code}", request.service)
            .replace("{:code}", request.service)
            .replace("{:file-name}", "")
            .replace("{:file-ext}", "")
            .replace("{:file-size}", "50")
            .replace("{:file-type}", type)
            .replace("{:file-date}", create.toString())
            .replace("{:file-desc}", "")
            .replace("{:file-data}", "")
            .replace("{:text-report}", if(text.contains("<![CDATA[")) text else "<![CDATA[$text]]>")
            .replace("{:member-id}", alisRequest.bundle.publishBy)
        return upload(xml, "SetUploadLabRegFileResult")
    }

    suspend fun saveVariantValue(request: PublishRequest, variantResult: AlisVariantResult): Boolean {
        val xml = API_SAVE_GENE_DATA_RESULT.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", request.requestNo.toString())
            .replace("{:code}", request.service)
            .replace("{:row}", variantResult.row.toString())
            .replace("{:key}", variantResult.key)
            .replace("{:value}", variantResult.value)
        return upload(xml, "SaveGeneDataResultResult")
    }

    suspend fun getGeneralFileList(request: PublishRequest): List<Map<String, String>> {
        val xml: String = API_GET_LIST_GENERAL_FILE.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", request.requestNo.toString())
            .replace("{:code}", request.service)
            .replace("{:code}", request.service)
        return request(xml, "GetListLabRegFileResult")
    }

    suspend fun getVariants(request: PublishRequest): List<Int> {
        val xml: String = API_GET_LIST_GENE_DATA_RESULT.replace("{:username}", alisConfigParams.username)
            .replace("{:password}", alisConfigParams.password)
            .replace("{:date}", request.requestDate.toString())
            .replace("{:reqno}", request.requestNo.toString())
            .replace("{:code}", request.service)
        return request(xml, "GetListGeneDataResultResult").map { it["GeneDataRowSeq"]!!.toInt() }
    }

    private suspend fun delete(xml: String, resultTag: String): Pair<String, String> {
        val document = soapToAlis(xml)
        val result = document.select(resultTag).text()
        return result to document.select("errorMsg").text()
    }

    private suspend fun request(
        xml: String,
        returnTag: String
    ): List<Map<String, String>> {
        val response: Document = soapToAlis(xml)
        val values: String = response.select(returnTag).text().replace("\"\"", "null")
        if (values.isBlank() || values == "null") return listOf()
        return OM.readValue(values, object : TypeReference<List<Map<String, String>>>() {})
    }

    suspend fun soapToAlis(xml: String): Document {
        val connection = jsoupConnection.newRequest().requestBody(xml)
        return alisRequestHandler.submitToRequestQueueAndAwait(connection)
    }

    private suspend fun upload(
        xml: String,
        returnTag: String
    ): Boolean {
        val response: Document = soapToAlis(xml)
        val values: String = response.select(returnTag).text().replace("\"\"", "false")
        val result: Boolean = OM.readValue(values, Boolean::class.java)
        if (!result) logger.error("ALIS upload 실패. tag=$returnTag errorMsg=${response.select("errorMsg").text()}")
        return result
    }

    private suspend fun sendToAlis(alisRequest: AlisRequest, flg: WithoutPage): Boolean {
        return operationSwitch(alisRequest.data, alisRequest, flg)
    }

    private suspend fun sendToAlis(alisRequest: AlisRequest, flg: WithPage, page: Int): Boolean {
        return operationSwitch(alisRequest.data, alisRequest, flg, page.toString())
    }

    private suspend fun sendToAlis(data: ByteArray?, alisRequest: AlisRequest, flg: WithPage, page: Int): Boolean {
        return operationSwitch(data, alisRequest, flg, page.toString())
    }
    private suspend fun sendToAlis(data: ByteArray?, alisRequest: AlisRequest, flg: WithoutPage): Boolean {
        return operationSwitch(data, alisRequest, flg)
    }

    private suspend fun operationSwitch(
        data: ByteArray?,
        alisRequest: AlisRequest,
        flg: AnyOp,
        page: String = ""
    ): Boolean {
        val request = alisRequest.bundle.publishRequest
        val prefix = request.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val title = if(alisRequest.payload == null) "${prefix}_${request.requestNo}"
                    else setTitleByCustomerCode(alisRequest.payload!!, alisRequest.bundle.publishRequest)

        return when (flg) {
            CREATE_IMG_DIV -> {
                uploadFile(alisRequest, request, data, "", title + "_" + page, FileType.JPG_PER_PAGE, "", LocalDate.now())
            }

            SEND_GENERAL -> {
                uploadFile(alisRequest, request, data, "", "IMG$page", FileType.GENERAL, "", LocalDate.now())
            }

            SEND_PDF -> {
                uploadFile(alisRequest, request, data, "", title, FileType.PDF, "", LocalDate.now())
            }

            CREATE_IMG_TOTAL -> {
                uploadFile(alisRequest, request, data, "", title, FileType.JPG, "", LocalDate.now())
            }

            SEND_TEXT -> {
                uploadTextFile(alisRequest, request, alisRequest.text!!, "6", LocalDate.now())
            }

            SEND_TEXT_SHORTER -> {
                uploadTextFile(alisRequest, request, alisRequest.textShort!!, "5", LocalDate.now())
            }

            SEND_USER_FILE -> {
                uploadFile(alisRequest, request, data, "", "${title}_IMG$page", FileType.ETC, "", LocalDate.now())
            }

            SEND_KANGBUK_SAMSUNG_CSV_FILE -> {
                uploadFile(alisRequest, request, data, "", title, FileType.CSV, "4", LocalDate.now())
            }

            else -> {
                throw Exception("정의되지 않은 Operation입니다.") // 절대로 여기 오면 안됨
            }
        }
    }

    private fun bufferedImageToBytes(img: BufferedImage): ByteArray {
        val baos = ByteArrayOutputStream()
        ImageIO.write(img, "jpg", baos)
        baos.flush()
        baos.close()
        return baos.toByteArray()
    }

    private fun setTitleByCustomerCode(payload: String, request: PublishRequest): String {
        val receiveBody = String(Base64.getDecoder().decode(payload), Charsets.UTF_8)
        val bodyValues: List<String> = receiveBody.split("$") //원거래처코드(재단 수탁거래 시 customerCode2)$MRN -> 더 필요한 정보 필요 시 뒤에 추가
        val prefix = request.requestDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        println("PAYLOAD 감지 : $receiveBody")

        return when(bodyValues[0]) {
            "G043311" -> "${prefix}_${bodyValues[1]}_${bodyValues[2]}" //[날짜]_[MRN]_[수진자명]
            else -> "${prefix}_${request.requestNo}"
        }
    }
}


