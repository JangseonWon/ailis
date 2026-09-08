package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemUpsertInnerCommand
import com.idrsys.ailis.req.application.dto.response.RefItemInnerResponse
import com.idrsys.ailis.req.application.dto.response.RefItemUpsertResponse
import java.time.LocalDate

interface RefItemInnerUseCase {
    suspend fun getRefItemList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInnerResponse>
    suspend fun getLabsExtensions(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, custTstCd: String, custCd: String): List<RefItemInnerResponse>
    suspend fun upsertRefItems(tstReqDt: LocalDate, tstReqNo: Long, command: RefItemUpsertInnerCommand): RefItemUpsertResponse
}
