package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tst_scm.bts_ref_item")
class TestItemRefItem(
    refItemId: String? = null,
    tstCd: String,
    refCd: String,
    estlYn: Boolean,
    sortOrder: Int,
    creator: String,
    createDtime: LocalDateTime,
    updater: String?,
    updateDtime: LocalDateTime?
) {
    @Id
    @UuidGeneratedId(idFieldName = "refItemId")
    @Column("ref_item_id")
    val refItemId: String? = refItemId

    @Column("tst_cd")
    var tstCd: String = tstCd
        private set

    @Column("ref_cd")
    var refCd: String = refCd
        private set

    @Column("estl_yn")
    var estlYn: Boolean = estlYn
        private set

    @Column("sort_order")
    var sortOrder: Int = sortOrder
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("updater")
    var updater: String? = updater
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime? = updateDtime
        private set
}
