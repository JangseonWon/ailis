package com.idrsys.ailis.fotst.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.bts_stnd_charge")
class StandardCharge(
    stndChargeId: String? = null,
    tstCd: String,
    applyStartDt: LocalDate,
    applyEndDt: LocalDate,
    insuCd: String?,
    insuCateNo: String?,
    relatValuePoint: BigDecimal?,
    insurePrice: BigDecimal,
    qladCharge: BigDecimal,
    stndPrice: BigDecimal,
    lowestCharge: BigDecimal,
    qladCd: String?,
    relatValueQladPoint: BigDecimal,
    outputInsuCd: String?,
    totalQladCharge: BigDecimal,
    supval: BigDecimal,
    addtax: BigDecimal,
    creator: String,
    createDtime: LocalDateTime
) {
    @Id
    @UuidGeneratedId(idFieldName = "stndChargeId")
    @Column("stnd_charge_id")
    val stndChargeId: String? = stndChargeId

    @Column("tst_cd")
    var tstCd: String = tstCd
        private set

    @Column("apply_start_dt")
    var applyStartDt: LocalDate = applyStartDt
        private set

    @Column("apply_end_dt")
    var applyEndDt: LocalDate = applyEndDt
        private set

    @Column("insu_cd")
    var insuCd: String? = insuCd
        private set

    @Column("insu_cate_no")
    var insuCateNo: String? = insuCateNo
        private set

    @Column("relat_value_point")
    var relatValuePoint: BigDecimal? = relatValuePoint
        private set

    @Column("insure_price")
    var insurePrice: BigDecimal = insurePrice
        private set

    @Column("qlad_charge")
    var qladCharge: BigDecimal = qladCharge
        private set

    @Column("stnd_price")
    var stndPrice: BigDecimal = stndPrice
        private set

    @Column("lowest_charge")
    var lowestCharge: BigDecimal = lowestCharge
        private set

    @Column("qlad_cd")
    var qladCd: String? = qladCd
        private set

    @Column("relat_value_qlad_point")
    var relatValueQladPoint: BigDecimal = relatValueQladPoint
        private set

    @Column("output_insu_cd")
    var outputInsuCd: String? = outputInsuCd
        private set

    @Column("total_qlad_charge")
    var totalQladCharge: BigDecimal = totalQladCharge
        private set

    @Column("supval")
    var supval: BigDecimal = supval
        private set

    @Column("addtax")
    var addtax: BigDecimal = addtax
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set
}
