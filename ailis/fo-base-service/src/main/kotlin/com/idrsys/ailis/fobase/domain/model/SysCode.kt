package com.idrsys.ailis.fobase.domain.model

import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_system_code")
class SysCode(
    cd: String,
    cdNm: String,
    cdDesc: String?,
    cateCd: String?,
    depth: Int,
    upCd: String?,
    sortOrder: Int,
    etc1: String?,
    etc2: String?,
    etc3: String?,
    remark: String?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("cd")
    val cd: String = cd

    @Column("cd_nm")
    var cdNm: String = cdNm
        private set

    @Column("cd_desc")
    var cdDesc: String? = cdDesc
        private set

    @Column("cate_cd")
    var cateCd: String? = cateCd
        private set

    @Column("depth")
    var depth: Int = depth
        private set

    @Column("up_cd")
    var upCd: String? = upCd
        private set

    @Column("sort_order")
    var sortOrder: Int = sortOrder
        private set

    @Column("etc1")
    var etc1: String? = etc1
        private set

    @Column("etc2")
    var etc2: String? = etc2
        private set

    @Column("etc3")
    var etc3: String? = etc3
        private set

    @Column("remark")
    var remark: String? = remark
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

    override fun getId(): String = cd

    override fun isNew(): Boolean = _isNew

    fun update(command: SysCodeUpdateCommand, updater: String) {
        this.cdNm = command.cdNm
        this.cdDesc = command.cdDesc
        this.cateCd = command.cateCd
        this.depth = command.depth
        this.upCd = command.upCd
        this.sortOrder = command.sortOrder
        this.etc1 = command.etc1
        this.etc2 = command.etc2
        this.etc3 = command.etc3
        this.remark = command.remark
        this.useYn = command.useYn

        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}

