package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tst_scm.bts_item_gene")
class TestItemGene(
    itemGeneId: String? = null,
    tstCd: String,
    geneCd: String,
    creator: String,
    createDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "itemGeneId")
    @Column("item_gene_id")
    val itemGeneId: String? = itemGeneId

    @Column("tst_cd")
    var tstCd: String = tstCd
        private set

    @Column("gene_cd")
    var geneCd: String = geneCd
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set
}
