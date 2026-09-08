package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_spcm_hst")
class SpcmHst(
    spcmHstId: String? = null,
    hstCd: String,
    hstMemo: String? = null,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyCd: String,
    limsApplyDtime: LocalDateTime?,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    spcmNo: Int,
    parentTstReqSpcmId: String?,
    spcmCd: String,
    spcmStatCd: String,
    spcmMemo: String?,
    spcmTakeDt: LocalDate?,
    spcmStrgDtime: LocalDateTime?,
    removeYn: Boolean,
    rackCd: String?,
    rackPositRow: Int?,
    rackPositCol: Int?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "spcmHstId")
    @Column("spcm_hst_id")
    val spcmHstId: String? = spcmHstId

    @Column("hst_cd")
    val hstCd: String = hstCd

    @Column("hst_memo")
    val hstMemo: String? = hstMemo

    @Column("worker")
    val worker: String = worker

    @Column("work_dtime")
    val workDtime: LocalDateTime = workDtime

    @Column("lims_apply_cd")
    val limsApplyCd: String = limsApplyCd

    @Column("lims_apply_dtime")
    val limsApplyDtime: LocalDateTime? = limsApplyDtime

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("spcm_no")
    val spcmNo: Int = spcmNo

    @Column("parent_tst_req_spcm_id")
    val parentTstReqSpcmId: String? = parentTstReqSpcmId

    @Column("spcm_cd")
    val spcmCd: String = spcmCd

    @Column("spcm_stat_cd")
    val spcmStatCd: String = spcmStatCd

    @Column("spcm_memo")
    val spcmMemo: String? = spcmMemo

    @Column("spcm_take_dt")
    val spcmTakeDt: LocalDate? = spcmTakeDt

    @Column("spcm_strg_dtime")
    val spcmStrgDtime: LocalDateTime? = spcmStrgDtime

    @Column("remove_yn")
    val removeYn: Boolean = removeYn

    @Column("rack_cd")
    val rackCd: String? = rackCd

    @Column("rack_posit_row")
    val rackPositRow: Int? = rackPositRow

    @Column("rack_posit_col")
    val rackPositCol: Int? = rackPositCol

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime

    companion object {
        fun from(spcm: RbsSpcm, hstCd: String, hstMemo: String?, worker: String, workDtime: LocalDateTime): SpcmHst {
            return SpcmHst(
                spcmHstId = null,
                hstCd = hstCd,
                hstMemo = hstMemo,
                worker = worker,
                workDtime = workDtime,
                limsApplyCd = "LACD_DRAFT",
                limsApplyDtime = null,
                tstReqDt = spcm.tstReqDt,
                tstReqNo = spcm.tstReqNo,
                spcmNo = spcm.spcmNo,
                parentTstReqSpcmId = spcm.parentTstReqSpcmId,
                spcmCd = spcm.spcmCd,
                spcmStatCd = spcm.spcmStatCd,
                spcmMemo = spcm.spcmMemo,
                spcmTakeDt = spcm.spcmTakeDt,
                spcmStrgDtime = spcm.spcmStrgDtime,
                removeYn = spcm.removeYn,
                rackCd = spcm.rackCd,
                rackPositRow = spcm.rackPositRow,
                rackPositCol = spcm.rackPositCol,
                creator = spcm.creator,
                createDtime = spcm.createDtime,
                updater = worker,
                updateDtime = workDtime
            )
        }
    }
}
