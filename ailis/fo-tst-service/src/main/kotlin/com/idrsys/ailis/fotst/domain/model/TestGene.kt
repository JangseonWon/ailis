package com.idrsys.ailis.fotst.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tst_scm.bbs_gene")
class TestGene(
    geneCd: String,
    geneNm: String?,
    sortOrder: Int?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {
    @Id
    @Column("gene_cd")
    val geneCd: String = geneCd

    @Column("gene_nm")
    var geneNm: String? = geneNm
        private set

    @Column("sort_order")
    var sortOrder: Int? = sortOrder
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
}
