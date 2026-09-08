package com.idrsys.ailis.req.application.required.repository.geneTmplTst

interface GeneTmplTstCustomRepository {
    suspend fun findTmplCdByTstCd(tstCd: String): String?
}
