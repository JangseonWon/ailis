package com.idrsys.ailis.exgateway.application.service

import com.idrsys.ailis.exgateway.application.dto.inner.ImedFileStgSaveCommand
import com.idrsys.ailis.exgateway.application.required.external.BaseServicePort
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.application.usecase.ImedDocumentUseCase
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.codec.multipart.FilePart
import org.springframework.stereotype.Service

private val logger = KotlinLogging.logger {}

@Service
class ImedDocumentService(
    private val baseServicePort: BaseServicePort,
    private val reqServicePort: ReqServicePort
) : ImedDocumentUseCase {

    override suspend fun uploadDocument(
        filePart: FilePart,
        fileTypeCd: String,
        tstReqDtNo: String,
        transmissionId: String,
        creator: String
    ) {
        val normalizedReqDtNo = tstReqDtNo.replace("-", "")

        val existingStg = reqServicePort.getImedFileStg(normalizedReqDtNo, transmissionId)

        val fileInfo = baseServicePort.uploadFileToStorageWithPathParams(fileTypeCd, filePart, mapOf("reqNo" to normalizedReqDtNo))
        val atchGrupId = baseServicePort.createOrAddToFileGroup(
            existingStg?.atchGrupId,
            fileInfo,
            fileTypeCd,
            creator
        )

        reqServicePort.saveImedFileStg(
            ImedFileStgSaveCommand(
                tstReqDtNo = normalizedReqDtNo,
                transmissionId = transmissionId,
                fileTypeCd = fileTypeCd,
                atchGrupId = atchGrupId,
                creator = creator
            )
        )

        logger.info { "[IMED] uploadDocument: tstReqDtNo=$normalizedReqDtNo fileTypeCd=$fileTypeCd transmissionId=$transmissionId atchGrupId=$atchGrupId" }
    }
}
