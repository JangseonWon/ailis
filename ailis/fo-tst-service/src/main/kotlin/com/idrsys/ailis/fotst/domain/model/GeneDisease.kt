package com.idrsys.ailis.fotst.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("tst_scm.gene_disease")
class GeneDisease(
    diseaseCd: String,
    diseaseNm: String?,
    useYn: Boolean,
    creator: String,
    createDtime: LocalDateTime,
) {
    @Id
    @Column("disease_cd")
    val diseaseCd: String = diseaseCd

    @Column("disease_nm")
    var diseaseNm: String? = diseaseNm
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
}
