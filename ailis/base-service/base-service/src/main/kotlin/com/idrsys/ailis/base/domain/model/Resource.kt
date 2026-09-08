package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.ResourceUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("base_scm.csy_resource")
class Resource(
    resourceId: Long? = null,
    resourceNm: String,
    resourceTypeCd: String,
    path: String,
    depth: Int,
    selector: String?,
    method: String?,
    authCd: String,
    useYn: Boolean = true,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @Column("resource_id")
    val resourceId: Long? = resourceId

    @Column("resource_nm")
    var resourceNm: String = resourceNm
        private set

    @Column("resource_type_cd")
    var resourceTypeCd: String = resourceTypeCd
        private set

    @Column("path")
    var path: String = path
        private set

    @Column("depth")
    var depth: Int = depth
        private set

    @Column("selector")
    var selector: String? = selector
        private set

    @Column("method")
    var method: String? = method
        private set

    @Column("auth_cd")
    var authCd: String = authCd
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

    fun update(command: ResourceUpdateCommand) {
        this.resourceNm = command.resourceNm
        this.resourceTypeCd = command.resourceTypeCd
        this.path = command.path
        this.depth = command.depth
        this.selector = command.selector
        this.method = command.method
        this.authCd = command.authCd
        this.useYn = command.useYn
    }

    fun auditUpdate(updater: String, now: LocalDateTime) {
        this.updater = updater
        this.updateDtime = now
    }
}
