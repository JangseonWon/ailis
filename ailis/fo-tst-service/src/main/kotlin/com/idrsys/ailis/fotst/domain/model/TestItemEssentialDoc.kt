package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tst_scm.bts_item_estl_doc")
class TestItemEssentialDoc(
    itemEstlDocId: String? = null,
    tstCd: String,
    docCd: String,
    creator: String,
    createDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "itemEstlDocId")
    @Column("item_estl_doc_id")
    val itemEstlDocId: String? = itemEstlDocId

    @Column("tst_cd")
    var tstCd: String = tstCd
        private set

    @Column("doc_cd")
    var docCd: String = docCd
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set
}
