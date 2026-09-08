package com.idrsys.ailis.datacoll.adapter.web

import com.idrsys.ailis.datacoll.application.usecase.LimsFailRetryUseCase
import com.idrsys.ailis.datacoll.domain.model.lims.LimsFailRetryItem
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRetryResult
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/lims")
@Tag(name = "LimsFailRetryInnerController", description = "LIMS 실패건 재전송 Inner API (for req-service)")
class LimsFailRetryInnerController(
    private val limsFailRetryUseCase: LimsFailRetryUseCase
) {

    @PostMapping("/fail-retry")
    suspend fun retryLimsRequests(
        @RequestBody items: List<LimsFailRetryItem>
    ): LimsRetryResult {
        return limsFailRetryUseCase.retryLimsRequests(items)
    }
}
