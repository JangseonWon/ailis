package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.tbs_tst_report")
class TstReport(
    tstReportId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    memo: String? = null,
    limsRcvDtime: LocalDateTime? = null,
    rstShort: String? = null,
    rstTxt: String? = null,
    atchGrupId: String? = null,
    rstUrl: String? = null,
    deliveryYn: Boolean = false,
    deliveryCd: String? = null,
    deliveryDtime: LocalDateTime? = null,
    deliverer: String? = null,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "tstReportId")
    @Column("tst_report_id")
    val tstReportId: String? = tstReportId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("memo")
    var memo: String? = memo
        private set

    @Column("lims_rcv_dtime")
    var limsRcvDtime: LocalDateTime? = limsRcvDtime
        private set

    @Column("rst_short")
    var rstShort: String? = rstShort
        private set

    @Column("rst_txt")
    var rstTxt: String? = rstTxt
        private set

    @Column("atch_grup_id")
    var atchGrupId: String? = atchGrupId
        private set

    @Column("rst_url")
    var rstUrl: String? = rstUrl
        private set

    @Column("delivery_yn")
    var deliveryYn: Boolean = deliveryYn
        private set

    @Column("delivery_cd")
    var deliveryCd: String? = deliveryCd
        private set

    @Column("delivery_dtime")
    var deliveryDtime: LocalDateTime? = deliveryDtime
        private set

    @Column("deliverer")
    var deliverer: String? = deliverer
        private set

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    var updater: String = updater
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set
}
