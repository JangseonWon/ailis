package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.imedFileStg.ImedFileStgSaveCommand
import com.idrsys.ailis.req.application.dto.response.ImedFileStgResponse

interface ImedFileStgInnerUseCase {
    suspend fun findBySession(tstReqDtNo: String, transmissionId: String): ImedFileStgResponse?
    suspend fun save(command: ImedFileStgSaveCommand)
}
