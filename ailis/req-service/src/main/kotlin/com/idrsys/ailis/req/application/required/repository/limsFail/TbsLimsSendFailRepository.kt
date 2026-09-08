package com.idrsys.ailis.req.application.required.repository.limsFail

import com.idrsys.ailis.req.domain.model.TbsLimsSendFail

interface TbsLimsSendFailRepository {
    suspend fun saveAll(fails: List<TbsLimsSendFail>)
}
