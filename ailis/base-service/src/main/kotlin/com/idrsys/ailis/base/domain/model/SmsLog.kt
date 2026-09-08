package com.idrsys.ailis.base.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("base_scm.cco_sms_log")
data class SmsLog(
    @Id
    @UuidGeneratedId(idFieldName = "smLogId")
    @Column("sm_log_id")
    val smLogId: String? = null,

    @Column("sms_send_no")
    val smsSendNo: String,

    @Column("sms_recv_no")
    val smsRecvNo: String,

    @Column("sms_msg")
    val smsMsg: String?,

    @Column("tst_req_dt")
    val tstReqDt: LocalDate?,

    @Column("tst_req_no")
    val tstReqNo: Long?,

    @Column("pat_nm")
    val patNm: String?,

    @Column("cust_cd")
    val custCd: String?,

    @Column("cust_nm")
    val custNm: String?,

    @Column("send_succ_yn")
    val sendSuccYn: Boolean,

    @Column("err_msg")
    val errMsg: String?,

    @Column("user_key")
    val userKey: String?,

    @Column("atch_file_grup_id")
    val atchFileGrupId: String? = null,

    @Column("creator")
    val creator: String,

    @Column("create_dtime")
    val createDtime: LocalDateTime,

    @Column("updater")
    val updater: String,

    @Column("update_dtime")
    val updateDtime: LocalDateTime
)
