package com.idrsys.ailis.base.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.cco_bz_val")
class BzVal(
    bzValId: String? = null,
    cateCd: String,
    itemVal01: String?,
    itemVal02: String?,
    itemVal03: String?,
    itemVal04: String?,
    itemVal05: String?,
    itemVal06: String?,
    itemVal07: String?,
    itemVal08: String?,
    itemVal09: String?,
    itemVal10: String?,
    useYn: Boolean = true,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "bzValId")
    @Column("bz_val_id")
    val bzValId: String? = bzValId

    @Column("cate_cd")
    var cateCd: String = cateCd
        private set

    @Column("item_val01")
    var itemVal01: String? = itemVal01
        private set

    @Column("item_val02")
    var itemVal02: String? = itemVal02
        private set

    @Column("item_val03")
    var itemVal03: String? = itemVal03
        private set

    @Column("item_val04")
    var itemVal04: String? = itemVal04
        private set

    @Column("item_val05")
    var itemVal05: String? = itemVal05
        private set

    @Column("item_val06")
    var itemVal06: String? = itemVal06
        private set

    @Column("item_val07")
    var itemVal07: String? = itemVal07
        private set

    @Column("item_val08")
    var itemVal08: String? = itemVal08
        private set

    @Column("item_val09")
    var itemVal09: String? = itemVal09
        private set

    @Column("item_val10")
    var itemVal10: String? = itemVal10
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

    fun update(
        cateCd: String,
        itemVal01: String?,
        itemVal02: String?,
        itemVal03: String?,
        itemVal04: String?,
        itemVal05: String?,
        itemVal06: String?,
        itemVal07: String?,
        itemVal08: String?,
        itemVal09: String?,
        itemVal10: String?,
        updater: String
    ) {
        this.cateCd = cateCd
        this.itemVal01 = itemVal01
        this.itemVal02 = itemVal02
        this.itemVal03 = itemVal03
        this.itemVal04 = itemVal04
        this.itemVal05 = itemVal05
        this.itemVal06 = itemVal06
        this.itemVal07 = itemVal07
        this.itemVal08 = itemVal08
        this.itemVal09 = itemVal09
        this.itemVal10 = itemVal10
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(updater: String) {
        this.useYn = false
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
