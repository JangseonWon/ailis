package com.idrsys.ailis.req.application.required.repository.imedFileStg

interface ImedFileStgRepository {
    suspend fun upsert(
        stgId: String,
        tstReqDtNo: String,
        transmissionId: String,
        fileTypeCd: String,
        atchGrupId: String,
        creator: String
    )
    suspend fun updateMappedYn(tstReqDtNo: String, transmissionId: String, mappedYn: Boolean)
}
