package com.idrsys.ailis.base.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.cco_noti_target")
class NoticeTarget(
    notiTargetId: String,
    notiId: Long,
    notiTargetCd: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("noti_target_id")
    val notiTargetId: String = notiTargetId

    @Column("noti_id")
    val notiId: Long = notiId

    @Column("noti_target_cd")
    val notiTargetCd: String = notiTargetCd

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime

    @Transient
    private val _isNew: Boolean = true

    override fun getId(): String = notiTargetId
    override fun isNew(): Boolean = _isNew
}
