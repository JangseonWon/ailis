package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.payload.ExternalRequestCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Table("tst_scm.rup_api_req_stg")
class ExternalRequestInfo(
    apiReqStgId: String? = null,
    directAcctCd: String,
    custCd: String,
    custNm: String,
    bizrno: String? = null,
    careInstNo: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    custTstReqNo: String,
    custTstReqNoShort: String? = null,
    patNm: String,
    hospChartNo: String? = null,
    mediSbjtNm: String? = null,
    sikRoom: String? = null,
    drNm: String? = null,
    memo: String? = null,
    patGenderCd: String? = null,
    patAge: Int? = null,
    patBday: LocalDate? = null,
    tstCd: String,
    custTstCd: String,
    spcmCd: String,
    spcmTakeDt: LocalDate? = null,
    registDtime: LocalDateTime? = null,
    rawReqBody: Any? = null,
    registBy: String? = null,
    createDtime: LocalDateTime,
    updateDtime: LocalDateTime,
    rgstCd: String,
    labsPrice: Long? = null,
    genomePrice: Long? = null,
) : Persistable<String> {
    @Id
    @UuidGeneratedId(idFieldName = "apiReqStgId")
    @Column("api_req_stg_id")
    var apiReqStgId: String? = apiReqStgId
        private set

    @Column("direct_acct_cd")
    var directAcctCd: String = directAcctCd
        private set

    @Column("cust_cd")
    var custCd: String = custCd
        private set

    @Column("cust_nm")
    var custNm: String = custNm
        private set

    @Column("bizrno")
    var bizrno: String? = bizrno
        private set

    @Column("care_inst_no")
    var careInstNo: String? = careInstNo
        private set

    @Column("tst_req_dt")
    var tstReqDt: LocalDate = tstReqDt
        private set

    @Column("tst_req_no")
    var tstReqNo: Long = tstReqNo
        private set

    @Column("cust_tst_req_no")
    var custTstReqNo: String = custTstReqNo
        private set

    @Column("cust_tst_req_no_short")
    var custTstReqNoShort: String? = custTstReqNoShort
        private set

    @Column("pat_nm")
    var patNm: String = patNm
        private set

    @Column("hosp_chart_no")
    var hospChartNo: String? = hospChartNo
        private set

    @Column("medi_sbjt_nm")
    var mediSbjtNm: String? = mediSbjtNm
        private set

    @Column("sik_room")
    var sikRoom: String? = sikRoom
        private set

    @Column("dr_nm")
    var drNm: String? = drNm
        private set

    @Column("memo")
    var memo: String? = memo
        private set

    @Column("pat_gender_cd")
    var patGenderCd: String? = patGenderCd
        private set

    @Column("pat_age")
    var patAge: Int? = patAge
        private set

    @Column("pat_bday")
    var patBday: LocalDate? = patBday
        private set

    @Column("tst_cd")
    var tstCd: String = tstCd
        private set

    @Column("cust_tst_cd")
    var custTstCd: String = custTstCd
        private set

    @Column("spcm_cd")
    var spcmCd: String = spcmCd
        private set

    @Column("spcm_take_dt")
    var spcmTakeDt: LocalDate? = spcmTakeDt
        private set

    @Column("regist_dtime")
    var registDtime: LocalDateTime? = registDtime
        private set

    @Column("raw_req_body")
    var rawReqBody: Any? = rawReqBody
        private set

    @Column("regist_by")
    var registBy: String? = registBy
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set

    @Column("rgst_cd")
    var rgstCd: String = rgstCd
        private set

    @Column("labs_price")
    var labsPrice: Long? = labsPrice
        private set

    @Column("genome_price")
    var genomePrice: Long? = genomePrice
        private set

    @Transient
    private var isNew = false

    override fun getId(): String? = apiReqStgId

    override fun isNew(): Boolean = isNew || apiReqStgId == null

    fun setNew() {
        this.isNew = true
    }

    fun update(source: ExternalRequestCommand, rawReqBody: Any?): ExternalRequestInfo {
        this.directAcctCd = source.directAcctCd!!
        this.custCd = source.custCd
        this.custNm = source.custNm
        this.bizrno = source.bizrno
        this.careInstNo = source.careInstNo
        // tstReqDt / tstReqNo 는 생성 시 서버가 부여하는 자동채번 식별자이므로 update 시 덮어쓰지 않음
        this.custTstReqNo = source.custTstReqNo
        this.custTstReqNoShort = source.custTstReqNoShort
        this.patNm = source.patNm
        this.hospChartNo = source.hospChartNo
        this.mediSbjtNm = source.mediSbjtNm
        this.sikRoom = source.sikRoom
        this.drNm = source.drNm
        this.memo = source.memo
        this.patGenderCd = source.patGenderCd
        this.patAge = source.patAge
        this.patBday = source.patBday
        this.tstCd = source.tstCd
        this.custTstCd = source.custTstCd
        this.spcmCd = source.spcmCd
        this.spcmTakeDt = source.spcmTakeDt
        this.registDtime = source.registDtime
        this.rawReqBody = rawReqBody
        this.rgstCd = source.rgstCd
        this.labsPrice = source.labsPrice
        this.genomePrice = source.genomePrice
        this.updateDtime = LocalDateTime.now()
        return this
    }

    fun markAsCompleted(now: LocalDateTime) {
        this.rgstCd = "RGST_CM"
        this.registDtime = now
        this.updateDtime = now
    }

    companion object {
        fun create(source: ExternalRequestCommand, rawReqBody: Any?, registBy: String): ExternalRequestInfo {
            return ExternalRequestInfo(
                apiReqStgId = UUID.randomUUID().toString(),
                directAcctCd = source.directAcctCd!!,
                custCd = source.custCd,
                custNm = source.custNm,
                bizrno = source.bizrno,
                careInstNo = source.careInstNo,
                tstReqDt = source.tstReqDt,
                tstReqNo = source.tstReqNo,
                custTstReqNo = source.custTstReqNo,
                custTstReqNoShort = source.custTstReqNoShort,
                patNm = source.patNm,
                hospChartNo = source.hospChartNo,
                mediSbjtNm = source.mediSbjtNm,
                sikRoom = source.sikRoom,
                drNm = source.drNm,
                memo = source.memo,
                patGenderCd = source.patGenderCd,
                patAge = source.patAge,
                patBday = source.patBday,
                tstCd = source.tstCd,
                custTstCd = source.custTstCd,
                spcmCd = source.spcmCd,
                spcmTakeDt = source.spcmTakeDt,
                registDtime = source.registDtime,
                rawReqBody = rawReqBody,
                registBy = registBy,
                createDtime = LocalDateTime.now(),
                updateDtime = LocalDateTime.now(),
                rgstCd = source.rgstCd,
                labsPrice = source.labsPrice,
                genomePrice = source.genomePrice
            )
        }
    }
}
