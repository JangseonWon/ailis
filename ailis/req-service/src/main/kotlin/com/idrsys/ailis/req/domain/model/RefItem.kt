package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemUpdateCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_ref_item")
class RefItem(
    refItemId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    refCd: String,
    refCont: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "refItemId")
    @Column("ref_item_id")
    val refItemId: String? = refItemId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("ref_cd")
    val refCd: String = refCd

    @Column("ref_cont")
    var refCont: String = refCont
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

    fun update(command: RefItemUpdateCommand, updater: String) {
        this.refCont = command.refCont
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
