package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import com.idrsys.ailis.req.domain.model.RefItemHst
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface RefItemHstMapper {
    @Mappings(
        Mapping(target = "refItemHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", constant = "LACD_DRAFT"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "refItemInfo.tstReqDt"),
        Mapping(target = "tstReqNo", source = "refItemInfo.tstReqNo"),
        Mapping(target = "refCd", source = "refItemInfo.refCd"),
        Mapping(target = "refCont", source = "refItemInfo.refCont"),
        Mapping(target = "creator", source = "refItemInfo.creator"),
        Mapping(target = "createDtime", source = "refItemInfo.createDtime"),
        Mapping(target = "updater", source = "refItemInfo.updater"),
        Mapping(target = "updateDtime", source = "refItemInfo.updateDtime")
    )
    fun toHstDomainFromInfo(
        refItemInfo: RefItemInfo,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        workDtime: LocalDateTime
    ): RefItemHst

    @Mappings(
        Mapping(target = "refItemHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", source = "limsApplyCd"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "refItemInfo.tstReqDt"),
        Mapping(target = "tstReqNo", source = "refItemInfo.tstReqNo"),
        Mapping(target = "refCd", source = "refItemInfo.refCd"),
        Mapping(target = "refCont", source = "refItemInfo.refCont"),
        Mapping(target = "creator", source = "refItemInfo.creator"),
        Mapping(target = "createDtime", source = "refItemInfo.createDtime"),
        Mapping(target = "updater", source = "refItemInfo.updater"),
        Mapping(target = "updateDtime", source = "refItemInfo.updateDtime")
    )
    fun toHstDomainFromInfoWithApplyCd(
        refItemInfo: RefItemInfo,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        workDtime: LocalDateTime,
        limsApplyCd: String
    ): RefItemHst
}
