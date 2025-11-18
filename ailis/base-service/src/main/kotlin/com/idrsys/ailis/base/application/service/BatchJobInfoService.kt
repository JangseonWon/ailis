package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoCreateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoSearchParam
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoUpdateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultSearchParam
import com.idrsys.ailis.base.application.dto.response.BatchJobInfoResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.application.required.repository.BatchJobInfoRepository
import com.idrsys.ailis.base.application.usecase.BatchJobInfoUseCase
import com.idrsys.ailis.base.domain.model.BatchJobInfo
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.BatchJobInfoMapper
import com.idrsys.ailis.base.shared.mapper.BatchRunResultMapper
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class BatchJobInfoService(
    private val batchJobInfoRepository: BatchJobInfoRepository,
    private val batchJobInfoMapper: BatchJobInfoMapper,
) : BatchJobInfoUseCase {
    private val log = KotlinLogging.logger {}

    override suspend fun getBatchJobInfo(batchJobId: Long): BatchJobInfoResponse? {
        return batchJobInfoRepository.findById(batchJobId)?.let { batchJobInfo ->
            batchJobInfoMapper.toResponse(batchJobInfo)
        }
    }

    override suspend fun searchBatchJobInfosPaged(searchParam: BatchJobInfoSearchParam, pageable: Pageable): Page<BatchJobInfoResponse> {
        val pagedResult = batchJobInfoRepository.searchBatchJobInfosPaged(searchParam, pageable)
        return pagedResult.map { batchJobInfo ->
            batchJobInfoMapper.toResponse(batchJobInfo)
        }
    }

    override suspend fun searchBatchJobResultsPaged(param: BatchRunResultSearchParam, pageable: Pageable): Page<BatchRunResultResponse> {
        val pagedResult: Page<BatchRunResultResponse> = batchJobInfoRepository.searchBatchRunResultsPaged(param, pageable)
        return pagedResult // No further mapping needed here as repository now returns DTO
    }

    override suspend fun searchBatchJobInfos(searchParam: BatchJobInfoSearchParam): Flow<BatchJobInfoResponse> =
        batchJobInfoRepository.searchBatchJobInfos(searchParam)
            .map { batchJobInfo ->
                batchJobInfoMapper.toResponse(batchJobInfo)
            }

    @Transactional(readOnly = false)
    override suspend fun createBatchJobInfo(command: BatchJobInfoCreateCommand, creator: String): BatchJobInfo {
        val batchJobInfo = batchJobInfoMapper.toDomain(command, creator, LocalDateTime.now()).apply { setAsNew() }
        return batchJobInfoRepository.save(batchJobInfo).also {
            log.debug { "BatchJobInfo created: ${it.batchJobId}, ${it.batchJobNm}" }
        }
    }

    @Transactional(readOnly = false)
    override suspend fun updateBatchJobInfo(jobId: Long, command: BatchJobInfoUpdateCommand, updater: String): BatchJobInfo {
        val batchJob = batchJobInfoRepository.findById(jobId) ?: throw NotFoundException(jobId.toString())
        batchJob.update(command, updater)
        val updateBatchJob = batchJobInfoRepository.save(batchJob)
        return updateBatchJob
    }
}
