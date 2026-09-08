package com.idrsys.ailis.req.application.required.repository.imedFileStg

import com.idrsys.ailis.req.application.dto.response.ImedFileStgResponse

interface ImedFileStgCustomRepository {
    suspend fun findBySession(tstReqDtNo: String, transmissionId: String): ImedFileStgResponse?
}
