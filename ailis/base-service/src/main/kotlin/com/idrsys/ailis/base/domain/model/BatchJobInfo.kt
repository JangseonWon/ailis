package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_batch_job_info")
class BatchJobInfo(
    batchJobId: Long? = null,
    batchJobNm: String,
    bzDivCd: String?,
    batchJobDesc: String?,
    jobId: String?,
    batchTypeCd: String,
    runSche: String?,
    picId: String?,
    dupRunYn: Boolean = true,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<Long> {

    @Id
    @Column("batch_job_id")
    val batchJobId: Long? = batchJobId

    @Column("batch_job_nm")
    var batchJobNm: String = batchJobNm
        private set

    @Column("bz_div_cd")
    var bzDivCd: String? = bzDivCd
        private set

    @Column("batch_job_desc")
    var batchJobDesc: String? = batchJobDesc
        private set

    @Column("job_id")
    var jobId: String? = jobId
        private set

    @Column("batch_type_cd")
    var batchTypeCd: String = batchTypeCd
        private set

    @Column("run_sche")
    var runSche: String? = runSche
        private set

    @Column("pic_id")
    var picId: String? = picId
        private set

    @Column("dup_run_yn")
    var dupRunYn: Boolean = dupRunYn
        private set

    @Column("use_yn")
    var useYn: Boolean = useYn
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

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): Long? = batchJobId

    override fun isNew(): Boolean {
        return batchJobId == null || _isNew
    }

    fun update(command: BatchJobInfoUpdateCommand, updater: String) {
        this.batchJobNm = command.batchJobNm
        this.bzDivCd = command.bzDivCd
        this.batchJobDesc = command.batchJobDesc
        this.jobId = command.jobId
        this.batchTypeCd = command.batchTypeCd
        this.runSche = command.runSche
        this.picId = command.picId
        this.dupRunYn = command.dupRunYn
        this.useYn = command.useYn
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
