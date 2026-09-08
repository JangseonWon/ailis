package com.idrsys.ailis.base.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_role_auth_mpg")
class RoleAuthMapping(
    roleAuthMpgId: Long?,
    roleCd: String,
    roleDivCd: String?,
    roleTypeCd: String,
    authCdLst: String?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<Long> {

    @Id
    @Column("role_auth_mpg_id")
    val roleAuthMpgId: Long? = roleAuthMpgId

    @Column("role_cd")
    var roleCd: String = roleCd
        private set

    @Column("role_div_cd")
    var roleDivCd: String? = roleDivCd
        private set

    @Column("role_type_cd")
    var roleTypeCd: String = roleTypeCd
        private set

    @Column("auth_cd_lst")
    var authCdLst: String? = authCdLst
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
    private var _isNew: Boolean = (roleAuthMpgId == null)

    fun setAsNew() { _isNew = true }

    override fun getId(): Long? = roleAuthMpgId
    override fun isNew(): Boolean = _isNew || roleAuthMpgId == null
}