package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.BatchRunResultInsertResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultUpdateResponse
import com.idrsys.ailis.base.domain.model.BatchRunResult
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
interface BatchRunResultMapper {

    fun toResponse(batchRunResult: BatchRunResult): BatchRunResultResponse

    fun toInsertResponse(batchRunResult: BatchRunResult): BatchRunResultInsertResponse

    fun toUpdateResponse(batchRunResult: BatchRunResult): BatchRunResultUpdateResponse
}