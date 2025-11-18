package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.domain.model.BatchRunResult
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface BatchRunResultMapper {

    fun toResponse(batchRunResult: BatchRunResult): BatchRunResultResponse
}