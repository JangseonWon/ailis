package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import io.r2dbc.postgresql.codec.Json
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.tbs_lims_send_fail")
class TbsLimsSendFail(
    limsFailId: String? = null,
    tstItemId: String,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    sendJson: String,
    errorResponse: String?,
    httpStatus: Int?,
    nullFields: Json?,
    resolvedYn: Boolean = false,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "limsFailId")
    @Column("lims_fail_id")
    val limsFailId: String? = limsFailId

    @Column("tst_item_id")
    val tstItemId: String = tstItemId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("send_json")
    val sendJson: String = sendJson

    @Column("error_response")
    val errorResponse: String? = errorResponse

    @Column("http_status")
    val httpStatus: Int? = httpStatus

    @Column("null_fields")
    val nullFields: Json? = nullFields

    @Column("resolved_yn")
    val resolvedYn: Boolean = resolvedYn

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime
}
