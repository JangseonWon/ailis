package com.idrsys.ailis.req.application.required.repository.spcm

import com.idrsys.ailis.req.domain.model.Spcm

interface SpcmRepository {
    suspend fun save(spcm: Spcm): Spcm
    suspend fun saveAll(spcms: List<Spcm>): List<Spcm>
}
