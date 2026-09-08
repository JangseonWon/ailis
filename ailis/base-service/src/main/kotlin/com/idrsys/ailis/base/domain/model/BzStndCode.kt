package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.cco_bz_stnd_cd")
class BzStndCode(
    cateCd: String,
    cateNm: String,
    bzDivCd: String,
    cateDesc: String?,
    confVal: List<BzStndConfType>?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("cate_cd")
    val cateCd: String = cateCd

    @Column("cate_nm")
    var cateNm: String = cateNm
        private set

    @Column("bz_div_cd")
    var bzDivCd: String = bzDivCd
        private set

    @Column("cate_desc")
    var cateDesc: String? = cateDesc
        private set

    @Column("conf_val")
    var confVal: List<BzStndConfType>? = confVal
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

    override fun getId(): String = cateCd

    override fun isNew(): Boolean = _isNew

    fun update(command: BzStndCodeUpdateCommand, updater: String) {
        this.cateNm = command.cateNm
        this.bzDivCd = command.bzDivCd
        this.cateDesc = command.cateDesc
        this.confVal = command.confVal
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}

data class BzStndConfType(
    val colName: String,
    val type: String,
    val size: Int,
    val useYn: Boolean,
    val requiredYn: Boolean,
    val searchable: Boolean,
    val orderNum: Int
)
