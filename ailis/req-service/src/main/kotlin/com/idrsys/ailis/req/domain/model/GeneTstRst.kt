package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Table("tst_scm.gene_tst_rst")
class GeneTstRst(
    geneTstRstId: UUID? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    tmplCd: String,
    rowSeq: Short,
    rstData: Map<String, String?>,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @Column("gene_tst_rst_id")
    val geneTstRstId: UUID? = geneTstRstId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("tmpl_cd")
    val tmplCd: String = tmplCd

    @Column("row_seq")
    var rowSeq: Short = rowSeq
        private set

    @Column("rst_data")
    var rstData: Map<String, String?> = rstData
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
