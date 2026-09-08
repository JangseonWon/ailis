package com.idrsys.ailis.fobase.domain.model

import com.idrsys.ailis.fobase.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.fobase.domain.enums.UserStatEnum
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("base_scm.cco_user")
class User(
    userId: String,
    userNm: String,
    deptCd: String?,
    empNo: String?,
    langTypeCd: String?,
    natnCd: String?,
    userEngNm: String?,
    ofpoCd: String?,
    jbpoCd: String?,
    emailAddr: String?,
    bzMoblPhno: String?,
    moblPhno: String?,
    offcTelNo: String?,
    offcExtnTelNo: String?,
    emplDivCd: String,
    userStat: UserStatEnum,
    pswd: String?,
    pswdChngDtime: LocalDateTime?,
    pswdIntlYn: Boolean,
    loginFailNum: Int,
    lastLoginDtime: LocalDateTime?,
    ecnyDt: LocalDate,
    lcnyDt: LocalDate?,
    basicRoleCd: String,
    addRoleLst: String?,
    remark: String?,
    loginPossYn: Boolean,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {
    @Id
    @Column("user_id")
    val userId: String = userId

    @Column("user_nm")
    var userNm: String = userNm
        private set

    @Column("dept_cd")
    var deptCd: String? = deptCd
        private set

    @Column("emp_no")
    var empNo: String? = empNo
        private set

    @Column("lang_type_cd")
    var langTypeCd: String? = langTypeCd
        private set

    @Column("natn_cd")
    var natnCd: String? = natnCd
        private set

    @Column("user_eng_nm")
    var userEngNm: String? = userEngNm
        private set

    @Column("ofpo_cd")
    var ofpoCd: String? = ofpoCd
        private set

    @Column("jbpo_cd")
    var jbpoCd: String? = jbpoCd
        private set

    @Column("email_addr")
    var emailAddr: String? = emailAddr
        private set

    @Column("bz_mobl_phno")
    var bzMoblPhno: String? = bzMoblPhno
        private set

    @Column("mobl_phno")
    var moblPhno: String? = moblPhno
        private set

    @Column("offc_tel_no")
    var offcTelNo: String? = offcTelNo
        private set

    @Column("offc_extn_tel_no")
    var offcExtnTelNo: String? = offcExtnTelNo
        private set

    @Column("empl_div_cd")
    var emplDivCd: String = emplDivCd
        private set

    @Column("user_stat")
    var userStat: UserStatEnum = userStat
        private set

    @Column("pswd")
    var pswd: String? = pswd
        private set

    @Column("pswd_chng_dtime")
    var pswdChngDtime: LocalDateTime? = pswdChngDtime
        private set

    @Column("pswd_intl_yn")
    var pswdIntlYn: Boolean = pswdIntlYn
        private set

    @Column("login_fail_num")
    var loginFailNum: Int = loginFailNum
        private set

    @Column("last_login_dtime")
    var lastLoginDtime: LocalDateTime? = lastLoginDtime
        private set

    @Column("ecny_dt")
    var ecnyDt: LocalDate = ecnyDt
        private set

    @Column("lcny_dt")
    var lcnyDt: LocalDate? = lcnyDt
        private set

    @Column("basic_role_cd")
    var basicRoleCd: String = basicRoleCd
        private set

    @Column("add_role_lst")
    var addRoleLst: String? = addRoleLst
        private set

    @Column("remark")
    var remark: String? = remark
        private set

    @Column("login_poss_yn")
    var loginPossYn: Boolean = loginPossYn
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
    private var _isNew: Boolean = isNew

    override fun getId(): String = userId

    override fun isNew(): Boolean = _isNew

    fun setNew() {
        this._isNew = true
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun incrementLoginFailNum() {
        if (this.loginFailNum < 5)
            this.loginFailNum += 1
    }

    fun clearLoginFailNum() {
        this.loginFailNum = 0
    }
    fun update(command: UserUpdateCommand) {
        this.userNm = command.userNm
        this.deptCd = command.deptCd
        this.empNo = command.empNo
        this.langTypeCd = command.langTypeCd
        this.natnCd = command.natnCd
        this.userEngNm = command.userEngNm
        this.ofpoCd = command.ofpoCd
        this.jbpoCd = command.jbpoCd
        this.emailAddr = command.emailAddr
        this.bzMoblPhno = command.bzMoblPhno
        this.moblPhno = command.moblPhno
        this.offcTelNo = command.offcTelNo
        this.offcExtnTelNo = command.offcExtnTelNo
        this.emplDivCd = command.emplDivCd
        this.userStat = command.userStat
        this.ecnyDt = command.ecnyDt
        this.lcnyDt = command.lcnyDt
        this.basicRoleCd = command.basicRoleCd
        this.addRoleLst = command.addRoleLst
        this.remark = command.remark
        this.loginPossYn = command.loginPossYn
        this.useYn = command.useYn
    }
    fun resetPassword(encoded: String, now: LocalDateTime) {
        this.pswd = encoded
        this.pswdChngDtime = now
        this.pswdIntlYn = true
    }
    fun auditUpdate(updater: String, now: LocalDateTime) {
        this.updater = updater
        this.updateDtime = now
    }
}
