package com.idrsys.ailis.fobase.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("base_scm.csy_holy_year")
data class HolyYear(
    @Id
    @Column("holy_id")
    val holyId: Long,

    @Column("holy_nm")
    val holyNm: String,

    @Column("holy_dt")
    val holyDt: LocalDate,

    @Column("apply_year")
    val applyYear: String,

    @Column("use_yn")
    val useYn: Boolean,

    @Column("creator")
    val creator: String,

    @Column("create_dtime")
    val createDtime: LocalDateTime,

    @Column("updater")
    val updater: String,

    @Column("update_dtime")
    val updateDtime: LocalDateTime
)
