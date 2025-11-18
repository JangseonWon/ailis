package com.idrsys.ailis.base.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_batch_run_rslt")
class BatchRunResult(
    batchJobRunId: Long? = null,
    batchJobId: Long,
    batchStatCd: String,
    startDtime: LocalDateTime? = null,
    endDtime: LocalDateTime? = null,
    procCnt: Int? = null,
    batchRunRslt: String? = null,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @Column("batch_job_run_id")
    val batchJobRunId: Long? = batchJobRunId

    @Column("batch_job_id")
    var batchJobId: Long = batchJobId
        private set

    @Column("batch_stat_cd")
    var batchStatCd: String = batchStatCd
        private set

    @Column("start_dtime")
    var startDtime: LocalDateTime? = startDtime
        private set

    @Column("end_dtime")
    var endDtime: LocalDateTime? = endDtime
        private set

    @Column("proc_cnt")
    var procCnt: Int? = procCnt
        private set

    @Column("batch_run_rslt")
    var batchRunRslt: String? = batchRunRslt
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("updater")
    var updater: String = updater
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set

}
