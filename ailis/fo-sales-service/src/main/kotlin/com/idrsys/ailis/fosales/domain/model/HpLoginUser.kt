package com.idrsys.ailis.fosales.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("sales_scm.scs_hp_login_user")
class HpLoginUser(
    hpLoginUserId: String? = null,
    custMstId: String,
    custCd: String,
    hpCustDiv: String?,
    loginId: String,
    loginPswd: String,
    loginNm: String?,
    loginPersonContact: String?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime,
) : Persistable<String> {

    @Id
    @Column("hp_login_user_id")
    val hpLoginUserId: String? = hpLoginUserId

    @Column("cust_mst_id")
    var custMstId: String = custMstId

    @Column("cust_cd")
    var custCd: String = custCd

    @Column("hp_cust_div")
    var hpCustDiv: String? = hpCustDiv

    @Column("login_id")
    var loginId: String = loginId

    @Column("login_pswd")
    var loginPswd: String = loginPswd

    @Column("login_nm")
    var loginNm: String? = loginNm

    @Column("login_person_contact")
    var loginPersonContact: String? = loginPersonContact

    @Column("use_yn")
    var useYn: Boolean = useYn

    @Column("creator")
    var creator: String = creator

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime

    @Column("updater")
    var updater: String = updater

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        _isNew = true
    }

    fun update(
        encodedPswd: String?,
        loginNm: String?,
        hpCustDiv: String?,
        loginPersonContact: String?,
        useYn: Boolean?,
        updater: String,
    ) {
        if (!encodedPswd.isNullOrBlank()) this.loginPswd = encodedPswd
        if (loginNm != null) this.loginNm = loginNm
        if (hpCustDiv != null) this.hpCustDiv = hpCustDiv
        if (loginPersonContact != null) this.loginPersonContact = loginPersonContact
        if (useYn != null) this.useYn = useYn
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    override fun getId(): String? = hpLoginUserId
    override fun isNew(): Boolean = _isNew
}
