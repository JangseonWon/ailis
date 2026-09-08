package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.required.repository.BatchRunResultRepository
import com.idrsys.ailis.base.domain.model.BatchRunResult
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface BatchRunResultDataRepository : CoroutineCrudRepository<BatchRunResult, Long>

@Repository
class BatchRunResultRepositoryImpl(
    private val batchRunResultDataRepository: BatchRunResultDataRepository
) : BatchRunResultRepository {

    override suspend fun save(batchRunResult: BatchRunResult): BatchRunResult {
        return batchRunResultDataRepository.save(batchRunResult)
    }

    override suspend fun findById(batchJobRunId: Long): BatchRunResult? {
        return batchRunResultDataRepository.findById(batchJobRunId)
    }
}
