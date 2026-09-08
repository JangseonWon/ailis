package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.domain.model.lims.LimsFailRetryItem
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRetryResult

interface LimsFailRetryUseCase {
    suspend fun retryLimsRequests(items: List<LimsFailRetryItem>): LimsRetryResult
}
