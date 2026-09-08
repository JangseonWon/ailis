package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.tbs_tst_link_rst")
class TstLinkRst(
    tstLinkRstId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    url: String,
    fileNm: String? = null,
    fileExt: String? = null,
    fileSize: Long? = null,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "tstLinkRstId")
    @Column("tst_link_rst_id")
    val tstLinkRstId: String? = tstLinkRstId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("url")
    val url: String = url

    @Column("file_nm")
    var fileNm: String? = fileNm
        private set

    @Column("file_ext")
    var fileExt: String? = fileExt
        private set

    @Column("file_size")
    var fileSize: Long? = fileSize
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
