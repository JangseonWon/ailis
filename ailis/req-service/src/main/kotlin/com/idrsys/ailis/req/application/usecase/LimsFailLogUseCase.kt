package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.inner.LimsFailLogSaveCommand
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailLogSearchParam
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailRetryCommand
import com.idrsys.ailis.req.application.dto.response.LimsFailLogResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface LimsFailLogUseCase {
    suspend fun saveLimsFailLogs(commands: List<LimsFailLogSaveCommand>)
    suspend fun getLimsFailLogPage(param: LimsFailLogSearchParam, pageable: Pageable): Page<LimsFailLogResponse>
    suspend fun countUnresolvedByReqDt(startReqDt: String, endReqDt: String): Long
    suspend fun retryLimsFailLogs(command: LimsFailRetryCommand)
}
