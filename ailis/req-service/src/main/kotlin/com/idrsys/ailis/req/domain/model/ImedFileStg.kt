package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tst_scm.imed_file_stg")
class ImedFileStg(
    @Id
    @Column("stg_id")
    val stgId: String,

    @Column("tst_req_dt_no")
    val tstReqDtNo: String,

    @Column("transmission_id")
    val transmissionId: String,

    @Column("file_type_cd")
    val fileTypeCd: String,

    @Column("atch_grup_id")
    var atchGrupId: String,

    @Column("mapped_yn")
    var mappedYn: Boolean = false,

    @Column("creator")
    val creator: String,

    @Column("create_dtime")
    val createDtime: LocalDateTime
)
