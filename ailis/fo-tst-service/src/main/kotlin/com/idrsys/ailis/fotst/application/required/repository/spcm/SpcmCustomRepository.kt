package com.idrsys.ailis.fotst.application.required.repository.spcm

interface SpcmCustomRepository {
    suspend fun findRepresentativeSpcmCdByTstCd(tstCd: String): String?
}
