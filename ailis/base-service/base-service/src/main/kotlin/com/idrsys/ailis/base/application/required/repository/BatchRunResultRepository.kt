package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.domain.model.BatchRunResult

interface BatchRunResultRepository {
    suspend fun save(batchRunResult: BatchRunResult): BatchRunResult
    suspend fun findById(batchJobRunId: Long): BatchRunResult?
}
