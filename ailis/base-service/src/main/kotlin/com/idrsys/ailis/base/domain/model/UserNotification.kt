package com.idrsys.ailis.base.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.cco_user_ntcn")
class UserNotification(
    userNtcnId: Long = 0L,
    userId: String,
    ntcnType: String,
    ntcnTitle: String,
    ntcnCont: String,
    ntcnLink: String?,
    readYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime,
    useYn: Boolean
) : Persistable<Long> {

    @Id
    @Column("user_ntcn_id")
    val userNtcnId: Long = userNtcnId

    @Column("user_id")
    var userId: String = userId
        private set

    @Column("ntcn_type")
    var ntcnType: String = ntcnType
        private set

    @Column("ntcn_title")
    var ntcnTitle: String = ntcnTitle
        private set

    @Column("ntcn_cont")
    var ntcnCont: String = ntcnCont
        private set

    @Column("ntcn_link")
    var ntcnLink: String? = ntcnLink
        private set

    @Column("read_yn")
    var readYn: Boolean = readYn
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

    @Column("use_yn")
    var useYn: Boolean = useYn
        private set

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): Long = userNtcnId

    override fun isNew(): Boolean = _isNew

    fun read() {
        this.readYn = true
        this.updater = "system"
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}