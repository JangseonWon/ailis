
package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.company.CompanyUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.cco_company")
class Company(
    compCd: Long,
    compNm: String,
    engCompNm: String?,
    rprsNm: String?,
    compDivCd: String?,
    compTypeCd: String?,
    bzseNm: String?,
    bztpNm: String?,
    telNo: String?,
    faxNo: String?,
    zipcd: String?,
    addr1: String?,
    addr2: String?,
    engAddr1: String?,
    engAddr2: String?,
    bizrno: String?,
    compLogoImgPath: String?,
    hpUrl: String?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<Long> {
    @Id
    @Column("comp_cd")
    val compCd: Long = compCd

    @Column("comp_nm")
    var compNm: String = compNm
        private set

    @Column("eng_comp_nm")
    var engCompNm: String? = engCompNm
        private set

    @Column("rprs_nm")
    var rprsNm: String? = rprsNm
        private set

    @Column("comp_div_cd")
    var compDivCd: String? = compDivCd
        private set

    @Column("comp_type_cd")
    var compTypeCd: String? = compTypeCd
        private set

    @Column("bzse_nm")
    var bzseNm: String? = bzseNm
        private set

    @Column("bztp_nm")
    var bztpNm: String? = bztpNm
        private set

    @Column("tel_no")
    var telNo: String? = telNo
        private set

    @Column("fax_no")
    var faxNo: String? = faxNo
        private set

    @Column("zipcd")
    var zipcd: String? = zipcd
        private set

    @Column("addr1")
    var addr1: String? = addr1
        private set

    @Column("addr2")
    var addr2: String? = addr2
        private set

    @Column("eng_addr1")
    var engAddr1: String? = engAddr1
        private set

    @Column("eng_addr2")
    var engAddr2: String? = engAddr2
        private set

    @Column("bizrno")
    var bizrno: String? = bizrno
        private set

    @Column("comp_logo_img_path")
    var compLogoImgPath: String? = compLogoImgPath
        private set

    @Column("hp_url")
    var hpUrl: String? = hpUrl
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

    override fun getId(): Long = compCd

    override fun isNew(): Boolean = _isNew

    fun update(command: CompanyUpdateCommand, updater: String) {
        this.compNm = command.compNm
        this.engCompNm = command.engCompNm
        this.rprsNm = command.rprsNm
        this.compDivCd = command.compDivCd
        this.compTypeCd = command.compTypeCd
        this.bzseNm = command.bzseNm
        this.bztpNm = command.bztpNm
        this.telNo = command.telNo
        this.faxNo = command.faxNo
        this.zipcd = command.zipcd
        this.addr1 = command.addr1
        this.addr2 = command.addr2
        this.engAddr1 = command.engAddr1
        this.engAddr2 = command.engAddr2
        this.bizrno = command.bizrno
        this.compLogoImgPath = command.compLogoImgPath
        this.hpUrl = command.hpUrl
        this.useYn = command.useYn
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
