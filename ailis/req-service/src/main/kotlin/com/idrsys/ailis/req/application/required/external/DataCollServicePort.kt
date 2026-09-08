package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailRetryItem
import com.idrsys.ailis.req.application.dto.response.LimsRetryResult


interface DataCollServicePort {
    suspend fun retryLimsFail(items: List<LimsFailRetryItem>): LimsRetryResult
}
