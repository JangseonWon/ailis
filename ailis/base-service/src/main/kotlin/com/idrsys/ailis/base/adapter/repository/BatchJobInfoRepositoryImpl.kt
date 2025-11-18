package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoSearchParam
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultSearchParam
import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.application.required.repository.BatchJobInfoRepository
import com.idrsys.ailis.base.domain.model.BatchJobInfo
import com.idrsys.ailis.base.generated.jooq.Tables.CSY_BATCH_JOB_INFO
import com.idrsys.ailis.base.generated.jooq.Tables.CSY_BATCH_RUN_RSLT
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Record14
import org.jooq.SelectSeekStep1
import org.jooq.impl.DSL
import org.jooq.impl.DSL.noCondition
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.awaitSingle
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface BatchJobInfoDataRepository : CoroutineCrudRepository<BatchJobInfo, Long>

@Repository
class BatchJobInfoRepositoryImpl(
    private val batchJobInfoDataRepository: BatchJobInfoDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : BatchJobInfoRepository {

    override suspend fun save(batchJobInfo: BatchJobInfo): BatchJobInfo = batchJobInfoDataRepository.save(batchJobInfo)

    override suspend fun findById(batchJobId: Long): BatchJobInfo? = batchJobInfoDataRepository.findById(batchJobId)

    override suspend fun existsById(batchJobId: Long): Boolean = batchJobInfoDataRepository.existsById(batchJobId)

    override suspend fun searchBatchRunResultsPaged(param: BatchRunResultSearchParam, pageable: Pageable): Page<BatchRunResultResponse> {
        val condition = buildBatchRunResultCondition(param)

        val selectFields = listOf(
            CSY_BATCH_RUN_RSLT.BATCH_JOB_RUN_ID,
            CSY_BATCH_RUN_RSLT.BATCH_JOB_ID,
            CSY_BATCH_JOB_INFO.BATCH_JOB_NM.`as`("jobName"),
            CSY_BATCH_JOB_INFO.BZ_DIV_CD,
            CSY_BATCH_RUN_RSLT.BATCH_STAT_CD,
            CSY_BATCH_RUN_RSLT.START_DTIME,
            CSY_BATCH_RUN_RSLT.END_DTIME,
            CSY_BATCH_RUN_RSLT.PROC_CNT,
            CSY_BATCH_RUN_RSLT.BATCH_RUN_RSLT,
            CSY_BATCH_RUN_RSLT.CREATOR,
            CSY_BATCH_RUN_RSLT.CREATE_DTIME,
            CSY_BATCH_RUN_RSLT.UPDATER,
            CSY_BATCH_RUN_RSLT.UPDATE_DTIME
        )

        val query = dslContext.select(selectFields)
            .from(CSY_BATCH_JOB_INFO)
            .innerJoin(CSY_BATCH_RUN_RSLT).on(CSY_BATCH_JOB_INFO.BATCH_JOB_ID.eq(CSY_BATCH_RUN_RSLT.BATCH_JOB_ID))
            .where(condition)
            .orderBy(CSY_BATCH_RUN_RSLT.CREATE_DTIME.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        val content: List<BatchRunResultResponse> = statement.fetch()
            .all()
            .map { row -> toBatchRunResultResponse(row) }
            .asFlow()
            .toList()

        val totalElement = countBatchRunResults(param)

        return PageImpl(content, pageable, totalElement)
    }

    private suspend fun countBatchRunResults(searchParam: BatchRunResultSearchParam): Long {
        val countQuery = dslContext
            .selectCount()
            .from(CSY_BATCH_JOB_INFO)
            .innerJoin(CSY_BATCH_RUN_RSLT).on(CSY_BATCH_JOB_INFO.BATCH_JOB_ID.eq(CSY_BATCH_RUN_RSLT.BATCH_JOB_ID))
            .where(buildBatchRunResultCondition(searchParam))

        var bindQuery = databaseClient.sql(countQuery.sql)

        countQuery.bindValues.forEachIndexed { index, value ->
            bindQuery = bindQuery.bind(index, value)
        }

        return bindQuery
            .fetch()
            .awaitSingle()
            .get("count").toString().toLong()
    }

    private fun buildBatchRunResultCondition(searchParam: BatchRunResultSearchParam): Condition {
        var conditions: Condition = noCondition()

        searchParam.batchJobId?.let { batchJobId ->
            conditions =
                conditions.and(CSY_BATCH_RUN_RSLT.BATCH_JOB_ID.cast(String::class.java)
                    .like(DSL.inline("%%$batchJobId%%")))
        }

        searchParam.bzDivCd?.let { bzDivCd ->
            conditions = conditions.and(CSY_BATCH_JOB_INFO.BZ_DIV_CD.eq(DSL.param("bzDivCd", bzDivCd)))
        }

        searchParam.picId?.let { picId ->
            conditions = conditions.and(CSY_BATCH_JOB_INFO.PIC_ID.eq(DSL.param("picId", picId)))
        }

        searchParam.startDtime?.let { startDate ->
            val startDateTime = startDate.atStartOfDay()
            conditions = conditions.and(
                CSY_BATCH_RUN_RSLT.START_DTIME.greaterOrEqual(DSL.param("startTime", startDateTime))
            )
        }

        searchParam.endDtime?.let { endDate ->
            val adjustedEndDateTime = endDate.plusDays(1).atStartOfDay()
            conditions = conditions.and(
                CSY_BATCH_RUN_RSLT.START_DTIME.lessThan(DSL.param("endTime", adjustedEndDateTime))
            )
        }

        return conditions
    }

    override suspend fun searchBatchJobInfosPaged(searchParam: BatchJobInfoSearchParam, pageable: Pageable): Page<BatchJobInfo> {
        val totalElements = countBatchJobInfos(searchParam)
        val content = selectBatchJobInfos(searchParam, pageable).toList()

        return PageImpl(content, pageable, totalElements)
    }

    override suspend fun searchBatchJobInfos(searchParam: BatchJobInfoSearchParam): Flow<BatchJobInfo> =
        selectBatchJobInfos(searchParam)

    private suspend fun countBatchJobInfos(searchParam: BatchJobInfoSearchParam): Long {
        val countQuery = dslContext
            .selectCount()
            .from(CSY_BATCH_JOB_INFO)
            .where(buildCondition(searchParam))

        var bindQuery = databaseClient.sql(countQuery.sql)

        // 파라미터 바인딩
        searchParam.batchJobNm?.let { batchJobNm ->
            bindQuery = bindQuery.bind("batchJobNmKeyword", "%$batchJobNm%")
        }

        searchParam.bzDivCd?.let { bzDivCd ->
            bindQuery = bindQuery.bind("bzDivCd", bzDivCd)
        }

        searchParam.batchTypeCd?.let { batchTypeCd ->
            bindQuery = bindQuery.bind("batchTypeCd", batchTypeCd)
        }

        searchParam.useYn?.let { useYn ->
            bindQuery = bindQuery.bind("useYn", useYn)
        }

        return bindQuery
            .fetch()
            .awaitSingle()
            .get("count").toString().toLong()
    }

    private fun selectBatchJobInfos(searchParam: BatchJobInfoSearchParam, pageable: Pageable? = null): Flow<BatchJobInfo> {
        val query = if (pageable != null) {
            makeSelectQuery(searchParam)
                .limit(DSL.param("pageSize", pageable.pageSize))
                .offset(DSL.param("pageOffset", pageable.offset.toInt()))
        } else {
            makeSelectQuery(searchParam)
        }

        var bindQuery = databaseClient.sql(query.sql)

        // 파라미터 바인딩
        searchParam.batchJobNm?.let { batchJobNm ->
            bindQuery = bindQuery.bind("batchJobNmKeyword", "%$batchJobNm%")
        }

        searchParam.bzDivCd?.let { bzDivCd ->
            bindQuery = bindQuery.bind("bzDivCd", bzDivCd)
        }

        searchParam.batchTypeCd?.let { batchTypeCd ->
            bindQuery = bindQuery.bind("batchTypeCd", batchTypeCd)
        }

        searchParam.useYn?.let { useYn ->
            bindQuery = bindQuery.bind("useYn", useYn)
        }

        if (pageable != null) {
            bindQuery = bindQuery
                .bind("pageSize", pageable.pageSize)
                .bind("pageOffset", pageable.offset.toInt())
        }

        return bindQuery
            .fetch()
            .all()
            .map { row ->
                BatchJobInfo(
                    batchJobId = row["batch_job_id"] as Long?,
                    batchJobNm = row["batch_job_nm"] as String,
                    bzDivCd = row["bz_div_cd"] as String?,
                    batchJobDesc = row["batch_job_desc"] as String?,
                    jobId = row["job_id"] as String?,
                    batchTypeCd = row["batch_type_cd"] as String,
                    runSche = row["run_sche"] as String?,
                    picId = row["pic_id"] as String?,
                    dupRunYn = row["dup_run_yn"] as Boolean,
                    useYn = row["use_yn"] as Boolean,
                    creator = row["creator"] as String,
                    createDtime = (row["create_dtime"] as LocalDateTime),
                    updater = row["updater"] as String,
                    updateDtime = (row["update_dtime"] as LocalDateTime)
                )
            }
            .asFlow()
    }

    private fun makeSelectQuery(searchParam: BatchJobInfoSearchParam): SelectSeekStep1<Record14<Long?, String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, String?, LocalDateTime?, String?, LocalDateTime?>?, Long?> =
        dslContext
            .select(
                CSY_BATCH_JOB_INFO.BATCH_JOB_ID,
                CSY_BATCH_JOB_INFO.BATCH_JOB_NM,
                CSY_BATCH_JOB_INFO.BZ_DIV_CD,
                CSY_BATCH_JOB_INFO.BATCH_JOB_DESC,
                CSY_BATCH_JOB_INFO.JOB_ID,
                CSY_BATCH_JOB_INFO.BATCH_TYPE_CD,
                CSY_BATCH_JOB_INFO.RUN_SCHE,
                CSY_BATCH_JOB_INFO.PIC_ID,
                CSY_BATCH_JOB_INFO.DUP_RUN_YN,
                CSY_BATCH_JOB_INFO.USE_YN,
                CSY_BATCH_JOB_INFO.CREATOR,
                CSY_BATCH_JOB_INFO.CREATE_DTIME,
                CSY_BATCH_JOB_INFO.UPDATER,
                CSY_BATCH_JOB_INFO.UPDATE_DTIME
            )
            .from(CSY_BATCH_JOB_INFO)
            .where(buildCondition(searchParam))
            .orderBy(CSY_BATCH_JOB_INFO.BATCH_JOB_ID.asc())

    private fun buildCondition(searchParam: BatchJobInfoSearchParam): Condition {
        // 기본 조건 설정
        var conditions = noCondition()

        // 검색 조건 추가
        searchParam.batchJobNm?.let { batchJobNm ->
            conditions =
                conditions.and(CSY_BATCH_JOB_INFO.BATCH_JOB_NM.like(DSL.param("batchJobNmKeyword", "%$batchJobNm%")))
        }

        searchParam.bzDivCd?.let { bzDivCd ->
            conditions = conditions.and(CSY_BATCH_JOB_INFO.BZ_DIV_CD.eq(DSL.param("bzDivCd", bzDivCd)))
        }

        searchParam.batchTypeCd?.let { batchTypeCd ->
            conditions = conditions.and(CSY_BATCH_JOB_INFO.BATCH_TYPE_CD.eq(DSL.param("batchTypeCd", batchTypeCd)))
        }

        searchParam.useYn?.let { useYn ->
            conditions = conditions.and(CSY_BATCH_JOB_INFO.USE_YN.eq(DSL.param("useYn", useYn)))
        }
        return conditions
    }

    private fun toBatchRunResultResponse(row: Map<String, Any>): BatchRunResultResponse {
        return BatchRunResultResponse(
            batchJobRunId = (row["batch_job_run_id"] as Long),
            batchJobId = (row["batch_job_id"] as Long),
            jobName = (row["jobName"] as? String),
            bzDivCd = (row["bz_div_cd"] as? String),
            batchStatCd = (row["batch_stat_cd"] as String),
            startDtime = (row["start_dtime"] as? LocalDateTime),
            endDtime = (row["end_dtime"] as? LocalDateTime),
            procCnt = (row["proc_cnt"] as? Int),
            batchRunRslt = (row["batch_run_rslt"] as? String),
            creator = (row["creator"] as String),
            createDtime = (row["create_dtime"] as LocalDateTime),
            updater = (row["updater"] as String),
            updateDtime = (row["update_dtime"] as LocalDateTime)
        )
    }

}
