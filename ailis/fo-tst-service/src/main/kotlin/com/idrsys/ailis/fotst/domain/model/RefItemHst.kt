package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_ref_item_hst")
class RefItemHst(
    refItemHstId: String? = null,
    hstCd: String,
    hstMemo: String? = null,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyCd: String,
    limsApplyDtime: LocalDateTime?,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    refCd: String,
    refCont: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "refItemHstId")
    @Column("ref_item_hst_id")
    val refItemHstId: String? = refItemHstId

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

    @Column("ref_cd")
    val refCd: String = refCd

    @Column("ref_cont")
    val refCont: String = refCont

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime

    companion object {
        fun from(refItem: RbsRefItem, hstCd: String, hstMemo: String?, worker: String, workDtime: LocalDateTime): RefItemHst {
            return RefItemHst(
                refItemHstId = null,
                hstCd = hstCd,
                hstMemo = hstMemo,
                worker = worker,
                workDtime = workDtime,
                limsApplyCd = "LACD_DRAFT",
                limsApplyDtime = null,
                tstReqDt = refItem.tstReqDt,
                tstReqNo = refItem.tstReqNo,
                refCd = refItem.refCd,
                refCont = refItem.refCont,
                creator = refItem.creator,
                createDtime = refItem.createDtime,
                updater = worker,
                updateDtime = workDtime
            )
        }
    }
}
