package com.idrsys.ailis.exgateway.application.usecase

import org.springframework.http.codec.multipart.FilePart

interface ImedDocumentUseCase {

    suspend fun uploadDocument(
        filePart: FilePart,
        fileTypeCd: String,
        tstReqDtNo: String,
        transmissionId: String,
        creator: String
    )
}
