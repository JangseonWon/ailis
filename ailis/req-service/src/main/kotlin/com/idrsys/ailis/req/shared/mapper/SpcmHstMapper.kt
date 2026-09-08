package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import com.idrsys.ailis.req.domain.model.Spcm
import com.idrsys.ailis.req.domain.model.SpcmHst
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface SpcmHstMapper {
    @Mappings(
        Mapping(target = "spcmHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", constant = "LACD_DRAFT"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "spcm.tstReqDt"),
        Mapping(target = "tstReqNo", source = "spcm.tstReqNo"),
        Mapping(target = "spcmNo", source = "spcm.spcmNo"),
        Mapping(target = "parentTstReqSpcmId", source = "spcm.parentTstReqSpcmId"),
        Mapping(target = "spcmCd", source = "spcm.spcmCd"),
        Mapping(target = "spcmStatCd", source = "spcm.spcmStatCd"),
        Mapping(target = "spcmMemo", source = "spcm.spcmMemo"),
        Mapping(target = "spcmTakeDt", source = "spcm.spcmTakeDt"),
        Mapping(target = "spcmStrgDtime", source = "spcm.spcmStrgDtime"),
        Mapping(target = "removeYn", source = "spcm.removeYn"),
        Mapping(target = "rackCd", source = "spcm.rackCd"),
        Mapping(target = "rackPositRow", source = "spcm.rackPositRow"),
        Mapping(target = "rackPositCol", source = "spcm.rackPositCol"),
        Mapping(target = "creator", source = "spcm.creator"),
        Mapping(target = "createDtime", source = "spcm.createDtime"),
        Mapping(target = "updater", source = "spcm.updater"),
        Mapping(target = "updateDtime", source = "spcm.updateDtime")
    )
    fun toHstDomain(
        spcm: Spcm,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        workDtime: LocalDateTime
    ): SpcmHst

    @Mappings(
        Mapping(target = "spcmHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", constant = "LACD_DRAFT"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "spcmInfo.tstReqDt"),
        Mapping(target = "tstReqNo", source = "spcmInfo.tstReqNo"),
        Mapping(target = "spcmNo", source = "spcmInfo.spcmNo"),
        Mapping(target = "parentTstReqSpcmId", source = "spcmInfo.parentTstReqSpcmId"),
        Mapping(target = "spcmCd", source = "spcmInfo.spcmCd"),
        Mapping(target = "spcmStatCd", source = "spcmInfo.spcmStatCd"),
        Mapping(target = "spcmMemo", source = "spcmInfo.spcmMemo"),
        Mapping(target = "spcmTakeDt", source = "spcmInfo.spcmTakeDt"),
        Mapping(target = "spcmStrgDtime", source = "spcmInfo.spcmStrgDtime"),
        Mapping(target = "removeYn", source = "spcmInfo.removeYn"),
        Mapping(target = "rackCd", source = "spcmInfo.rackCd"),
        Mapping(target = "rackPositRow", source = "spcmInfo.rackPositRow"),
        Mapping(target = "rackPositCol", source = "spcmInfo.rackPositCol"),
        Mapping(target = "creator", source = "spcmInfo.creator"),
        Mapping(target = "createDtime", source = "spcmInfo.createDtime"),
        Mapping(target = "updater", source = "spcmInfo.updater"),
        Mapping(target = "updateDtime", source = "spcmInfo.updateDtime")
    )
    fun toHstDomainFromInfo(
        spcmInfo: SpcmInfo,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        workDtime: LocalDateTime
    ): SpcmHst
}
