package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.doc.DocUpdateCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_doc")
class Doc(
    docId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    atchGrupId: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "docId")
    @Column("doc_id")
    val docId: String? = docId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("atch_grup_id")
    var atchGrupId: String = atchGrupId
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

    fun update(command: DocUpdateCommand, updater: String) {
        this.atchGrupId = command.atchGrupId
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
