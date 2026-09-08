package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.PatientHstListInfo
import com.idrsys.ailis.req.application.dto.response.PatientHstListResponse
import com.idrsys.ailis.req.domain.model.Patient
import com.idrsys.ailis.req.domain.model.PatientHst
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface PatientHstMapper {
    @Mappings(
        Mapping(target = "patientHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", constant = "LACD_DRAFT"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "patient.tstReqDt"),
        Mapping(target = "tstReqNo", source = "patient.tstReqNo"),
        Mapping(target = "tstReqPathCd", source = "patient.tstReqPathCd"),
        Mapping(target = "tstReqDivCd", source = "patient.tstReqDivCd"),
        Mapping(target = "tstReqStatCd", source = "patient.tstReqStatCd"),
        Mapping(target = "patNm", source = "patient.patNm"),
        Mapping(target = "patRrn1", source = "patient.patRrn1"),
        Mapping(target = "patRrn2", source = "patient.patRrn2"),
        Mapping(target = "patGenderCd", source = "patient.patGenderCd"),
        Mapping(target = "patBday", source = "patient.patBday"),
        Mapping(target = "patAge", source = "patient.patAge"),
        Mapping(target = "patEmail", source = "patient.patEmail"),
        Mapping(target = "directAcctCd", source = "patient.directAcctCd"),
        Mapping(target = "directAcctBar", source = "patient.directAcctBar"),
        Mapping(target = "custCd", source = "patient.custCd"),
        Mapping(target = "hospChartNo", source = "patient.hospChartNo"),
        Mapping(target = "memo", source = "patient.memo"),
        Mapping(target = "reportLanCd", source = "patient.reportLanCd"),
        Mapping(target = "remark", source = "patient.remark"),
        Mapping(target = "reqRegYn", source = "patient.reqRegYn"),
        Mapping(target = "agmtRegYn", source = "patient.agmtRegYn"),
        Mapping(target = "mediSbjtNm", source = "patient.mediSbjtNm"),
        Mapping(target = "drNm", source = "patient.drNm"),
        Mapping(target = "sikRoom", source = "patient.sikRoom"),
        Mapping(target = "spcmTakeDt", source = "patient.spcmTakeDt"),
        Mapping(target = "spcmCnt", source = "patient.spcmCnt"),
        Mapping(target = "useYn", source = "patient.useYn"),
        Mapping(target = "atchFileGrupId", source = "patient.atchFileGrupId"),
        Mapping(target = "creator", source = "patient.creator"),
        Mapping(target = "createDtime", source = "patient.createDtime"),
        Mapping(target = "updater", source = "patient.updater"),
        Mapping(target = "updateDtime", source = "patient.updateDtime")
    )
    fun toHstDomain(
        patient: Patient,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        workDtime: LocalDateTime
    ): PatientHst

    fun toHstListResponse(patientHstListInfo: PatientHstListInfo): PatientHstListResponse
}
