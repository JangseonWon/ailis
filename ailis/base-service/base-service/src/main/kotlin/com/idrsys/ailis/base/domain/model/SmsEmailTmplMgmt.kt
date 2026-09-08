package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_sms_email_tmpl_mgmt")
class SmsEmailTmplMgmt(
    tmplId: Long,
    tmplDivCd: String?,
    tmplTitle: String?,
    tmplCont: String?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<Long> {

    @Id
    @Column("tmpl_id")
    val tmplId: Long = tmplId

    @Column("tmpl_div_cd")
    var tmplDivCd: String? = tmplDivCd
        private set

    @Column("tmpl_title")
    var tmplTitle: String? = tmplTitle
        private set

    @Column("tmpl_cont")
    var tmplCont: String? = tmplCont
        private set

    @Column("use_yn")
    var useYn: Boolean = useYn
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
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): Long = tmplId

    override fun isNew(): Boolean = _isNew

    fun update(command: SmsEmailTmplMgmtUpdateCommand, updater: String) {
        this.tmplDivCd = command.tmplDivCd
        this.tmplTitle = command.tmplTitle
        this.tmplCont = command.tmplCont
        this.useYn = command.useYn
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
