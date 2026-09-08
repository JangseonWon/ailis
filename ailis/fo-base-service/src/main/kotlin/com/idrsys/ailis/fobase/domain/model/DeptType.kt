package com.idrsys.ailis.fobase.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.cco_dept_type")
class DeptType(
    deptTypeId: String? = null,
    deptCd: String,
    deptTypeCd: String,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "deptTypeId")
    @Column("dept_type_id")
    val deptTypeId: String? = deptTypeId

    @Column("dept_cd")
    var deptCd: String = deptCd
        private set

    @Column("dept_type_cd")
    var deptTypeCd: String = deptTypeCd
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

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun reactivate(updater: String) {
        this.useYn = true
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
