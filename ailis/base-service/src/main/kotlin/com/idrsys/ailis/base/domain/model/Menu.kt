package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.menu.MenuUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_menu")
class Menu(
    menuId: Long,
    menuNm: String,
    siteCd: String?,
    upMenuId: Long?,
    menuDesc: String?,
    depth: Int,
    sortOrder: Int,
    menuType: String,
    menuIcon: String?,
    resourceId: Long?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<Long> {
    @Id
    @Column("menu_id")
    val menuId: Long = menuId

    @Column("menu_nm")
    var menuNm: String = menuNm
        private set

    @Column("site_cd")
    var siteCd: String? = siteCd
        private set

    @Column("up_menu_id")
    var upMenuId: Long? = upMenuId
        private set

    @Column("menu_desc")
    var menuDesc: String? = menuDesc
        private set

    @Column("depth")
    var depth: Int = depth
        private set

    @Column("sort_order")
    var sortOrder: Int = sortOrder
        private set

    @Column("menu_type")
    var menuType: String = menuType
        private set

    @Column("menu_icon")
    var menuIcon: String? = menuIcon
        private set

    @Column("resource_id")
    var resourceId: Long? = resourceId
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

    override fun getId(): Long = menuId

    override fun isNew(): Boolean = _isNew

    fun update(command: MenuUpdateCommand, updater: String) {
        this.menuNm = command.menuNm
        this.siteCd = command.siteCd
        this.upMenuId = command.upMenuId
        this.menuDesc = command.menuDesc
        this.depth = command.depth
        this.sortOrder = command.sortOrder
        this.menuType = command.menuType
        this.menuIcon = command.menuIcon
        this.resourceId = command.resourceId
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
