package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_tst_amend")
class TstAmend(
    amendId: String? = null,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custCd: String,
    val custTstReqNo: String,
    custTstCd: String,
    amendStatCd: String = "AMST_PENDING",
    rejectReasonCd: String? = null,
    diffSignature: String? = null,
    contentSignature: String? = null,
    patchPayload: String,
    itemDiffSummary: String? = null,
    notiRequestedYn: Boolean = false,
    confirmUser: String? = null,
    confirmDtime: LocalDateTime? = null,
    confirmMemo: String? = null,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @UuidGeneratedId(idFieldName = "amendId")
    @Column("amend_id")
    var amendId: String? = amendId
        private set

    @Column("cust_tst_cd")
    var custTstCd: String = custTstCd
        private set

    @Column("amend_stat_cd")
    var amendStatCd: String = amendStatCd
        private set

    @Column("reject_reason_cd")
    var rejectReasonCd: String? = rejectReasonCd
        private set

    @Column("diff_signature")
    var diffSignature: String? = diffSignature
        private set

    @Column("content_signature")
    var contentSignature: String? = contentSignature
        private set

    @Column("patch_payload")
    var patchPayload: String = patchPayload
        private set

    @Column("item_diff_summary")
    var itemDiffSummary: String? = itemDiffSummary
        private set

    @Column("noti_requested_yn")
    var notiRequestedYn: Boolean = notiRequestedYn
        private set

    @Column("confirm_user")
    var confirmUser: String? = confirmUser
        private set

    @Column("confirm_dtime")
    var confirmDtime: LocalDateTime? = confirmDtime
        private set

    @Column("confirm_memo")
    var confirmMemo: String? = confirmMemo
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
    private var isNew = false

    override fun getId(): String? = amendId
    override fun isNew(): Boolean = isNew || amendId == null

    fun setNew() {
        this.isNew = true
    }

    fun reject(rejectReasonCd: String, userId: String, memo: String? = null) {
        this.amendStatCd = "AMST_REJECTED"
        this.rejectReasonCd = rejectReasonCd
        this.confirmUser = userId
        this.confirmDtime = LocalDateTime.now()
        this.confirmMemo = memo
        this.updater = userId
        this.updateDtime = LocalDateTime.now()
    }

    fun apply(userId: String, memo: String? = null) {
        this.amendStatCd = "AMST_APPLIED"
        this.confirmUser = userId
        this.confirmDtime = LocalDateTime.now()
        this.confirmMemo = memo
        this.updater = userId
        this.updateDtime = LocalDateTime.now()
    }

    fun updateDiffSummary(diffSummary: String, diffSig: String, updater: String) {
        this.itemDiffSummary = diffSummary
        this.diffSignature = diffSig
        this.notiRequestedYn = true
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun markNotiRequested() {
        this.notiRequestedYn = true
    }
}
