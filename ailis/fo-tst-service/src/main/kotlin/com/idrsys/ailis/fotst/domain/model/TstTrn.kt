package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_tst_trn")
class TstTrn(
    tstTrnId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstReqStatCd: String,
    patientHstId: String,
    creator: String,
    createDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "tstTrnId")
    @Column("tst_trn_id")
    val tstTrnId: String? = tstTrnId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_req_stat_cd")
    val tstReqStatCd: String = tstReqStatCd

    @Column("patient_hst_id")
    val patientHstId: String = patientHstId

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime
}
