package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rup_link_info")
class LinkInfo(
    linkInfoId: String? = null,
    linkCd: String,
    reqdte: String,
    reqno: String,
    reqnoShort: String,
    patnm: String,
    hosno: String,
    idno: String,
    hosplc: String,
    scdev: String,
    sampcd: String,
    hosloc: String,
    urivol: String,
    reqtme: String,
    prgweek: String,
    mngno: String,
    advyn: String,
    emegyn: String,
    samdte: String,
    docnm: String,
    itemcd: String,
    canyn: String,
    cstcd: String,
    cstnm: String,
    busno: String,
    clicd: String,
    brccd: String,
    brcnm: String,
    empno: String,
    empnm: String,
    mobile: String,
    clabregdate: LocalDate,
    clabregno: Int,
    ccompcode: String,
    clogordercode: String,
    clogtestname: String,
    cisregistorder: Char,
    cisregistordertime: LocalDateTime,
    cregistmemberid: String,
    huploadtime: LocalDateTime,
    itmamt: BigDecimal,
    issyncregist: Char,
    labsservernotfind: Boolean,
    stepri: BigDecimal,
    sampleno: String,
    height: String,
    weight: String,
    digestMilk: String,
    deseaseObesity: String,
    deseaseDiabetes: String,
    deseaseHypertensive: String,
    deseaseHyperlipidemia: String,
    idxActivity: String,
    fetus: String,
    race: String,
    sonogramWeek: String,
    sonogramDay: String,
    ivf: String,
    sampnm: String,
    barcode: String,
    isretest: String,
    retestreqno: String,
    ultrasoundFeature: String,
    multipleMarker: String,
    nuchalTranslucency: String,
    sex: Char,
    age: Int,
    memo: String,
    nursingnumber: String,
    sampleid: String,
    registrationnumber: String,
    birthDay: String,
    creator: String,
    createDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "linkInfoId")
    @Column("link_info_id")
    val linkInfoId: String? = linkInfoId

    @Column("link_cd")
    var linkCd: String = linkCd
        private set

    @Column("reqdte")
    var reqdte: String = reqdte
        private set

    @Column("reqno")
    var reqno: String = reqno
        private set

    @Column("reqno_short")
    var reqnoShort: String = reqnoShort
        private set

    @Column("patnm")
    var patnm: String = patnm
        private set

    @Column("hosno")
    var hosno: String = hosno
        private set

    @Column("idno")
    var idno: String = idno
        private set

    @Column("hosplc")
    var hosplc: String = hosplc
        private set

    @Column("scdev")
    var scdev: String = scdev
        private set

    @Column("sampcd")
    var sampcd: String = sampcd
        private set

    @Column("hosloc")
    var hosloc: String = hosloc
        private set

    @Column("urivol")
    var urivol: String = urivol
        private set

    @Column("reqtme")
    var reqtme: String = reqtme
        private set

    @Column("prgweek")
    var prgweek: String = prgweek
        private set

    @Column("mngno")
    var mngno: String = mngno
        private set

    @Column("advyn")
    var advyn: String = advyn
        private set

    @Column("emegyn")
    var emegyn: String = emegyn
        private set

    @Column("samdte")
    var samdte: String = samdte
        private set

    @Column("docnm")
    var docnm: String = docnm
        private set

    @Column("itemcd")
    var itemcd: String = itemcd
        private set

    @Column("canyn")
    var canyn: String = canyn
        private set

    @Column("cstcd")
    var cstcd: String = cstcd
        private set

    @Column("cstnm")
    var cstnm: String = cstnm
        private set

    @Column("busno")
    var busno: String = busno
        private set

    @Column("clicd")
    var clicd: String = clicd
        private set

    @Column("brccd")
    var brccd: String = brccd
        private set

    @Column("brcnm")
    var brcnm: String = brcnm
        private set

    @Column("empno")
    var empno: String = empno
        private set

    @Column("empnm")
    var empnm: String = empnm
        private set

    @Column("mobile")
    var mobile: String = mobile
        private set

    @Column("clabregdate")
    var clabregdate: LocalDate = clabregdate
        private set

    @Column("clabregno")
    var clabregno: Int = clabregno
        private set

    @Column("ccompcode")
    var ccompcode: String = ccompcode
        private set

    @Column("clogordercode")
    var clogordercode: String = clogordercode
        private set

    @Column("clogtestname")
    var clogtestname: String = clogtestname
        private set

    @Column("cisregistorder")
    var cisregistorder: Char = cisregistorder
        private set

    @Column("cisregistordertime")
    var cisregistordertime: LocalDateTime = cisregistordertime
        private set

    @Column("cregistmemberid")
    var cregistmemberid: String = cregistmemberid
        private set

    @Column("huploadtime")
    var huploadtime: LocalDateTime = huploadtime
        private set

    @Column("itmamt")
    var itmamt: BigDecimal = itmamt
        private set

    @Column("issyncregist")
    var issyncregist: Char = issyncregist
        private set

    @Column("labsservernotfind")
    var labsservernotfind: Boolean = labsservernotfind
        private set

    @Column("stepri")
    var stepri: BigDecimal = stepri
        private set

    @Column("sampleno")
    var sampleno: String = sampleno
        private set

    @Column("height")
    var height: String = height
        private set

    @Column("weight")
    var weight: String = weight
        private set

    @Column("digest_milk")
    var digestMilk: String = digestMilk
        private set

    @Column("desease_obesity")
    var deseaseObesity: String = deseaseObesity
        private set

    @Column("desease_diabetes")
    var deseaseDiabetes: String = deseaseDiabetes
        private set

    @Column("desease_hypertensive")
    var deseaseHypertensive: String = deseaseHypertensive
        private set

    @Column("desease_hyperlipidemia")
    var deseaseHyperlipidemia: String = deseaseHyperlipidemia
        private set

    @Column("idx_activity")
    var idxActivity: String = idxActivity
        private set

    @Column("fetus")
    var fetus: String = fetus
        private set

    @Column("race")
    var race: String = race
        private set

    @Column("sonogram_week")
    var sonogramWeek: String = sonogramWeek
        private set

    @Column("sonogram_day")
    var sonogramDay: String = sonogramDay
        private set

    @Column("ivf")
    var ivf: String = ivf
        private set

    @Column("sampnm")
    var sampnm: String = sampnm
        private set

    @Column("barcode")
    var barcode: String = barcode
        private set

    @Column("isretest")
    var isretest: String = isretest
        private set

    @Column("retestreqno")
    var retestreqno: String = retestreqno
        private set

    @Column("ultrasound_feature")
    var ultrasoundFeature: String = ultrasoundFeature
        private set

    @Column("multiple_marker")
    var multipleMarker: String = multipleMarker
        private set

    @Column("nuchal_translucency")
    var nuchalTranslucency: String = nuchalTranslucency
        private set

    @Column("sex")
    var sex: Char = sex
        private set

    @Column("age")
    var age: Int = age
        private set

    @Column("memo")
    var memo: String = memo
        private set

    @Column("nursingnumber")
    var nursingnumber: String = nursingnumber
        private set

    @Column("sampleid")
    var sampleid: String = sampleid
        private set

    @Column("registrationnumber")
    var registrationnumber: String = registrationnumber
        private set

    @Column("birth_day")
    var birthDay: String = birthDay
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set
}
