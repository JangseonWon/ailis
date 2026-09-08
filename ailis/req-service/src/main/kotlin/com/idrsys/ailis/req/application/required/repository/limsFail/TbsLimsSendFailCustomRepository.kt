package com.idrsys.ailis.req.application.required.repository.limsFail

import com.idrsys.ailis.req.application.dto.query.LimsFailLogInfo
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailLogSearchParam
import com.idrsys.ailis.req.application.dto.response.LimsFailLogResponse
import org.springframework.data.domain.Pageable

interface TbsLimsSendFailCustomRepository {
    suspend fun countLimsFailLogs(param: LimsFailLogSearchParam): Long
    suspend fun findLimsFailLogs(param: LimsFailLogSearchParam, pageable: Pageable): List<LimsFailLogResponse>
    suspend fun findLimsFailLogInfosByIds(limsFailIds: List<String>): List<LimsFailLogInfo>
    suspend fun findLimsFailLogInfosByReqDt(startReqDt: String, endReqDt: String): List<LimsFailLogInfo>
    suspend fun countUnresolvedByReqDt(startReqDt: String, endReqDt: String): Long
    suspend fun updateResolvedYn(limsFailIds: List<String>, resolvedYn: Boolean): Int
}
