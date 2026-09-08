package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.domain.model.TstItem
import com.idrsys.ailis.req.domain.model.TstItemHst
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface TstItemHstMapper {
    @Mappings(
        Mapping(target = "tstItemHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", constant = "LACD_DRAFT"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstTatDt", source = "tstItem.tstTatDt"),
        Mapping(target = "tstReqDt", source = "tstItem.tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstItem.tstReqNo"),
        Mapping(target = "tstCd", source = "tstItem.tstCd"),
        Mapping(target = "tstReqPathCd", source = "tstItem.tstReqPathCd"),
        Mapping(target = "tstReqDivCd", source = "tstItem.tstReqDivCd"),
        Mapping(target = "tstReqStatCd", source = "tstItem.tstReqStatCd"),
        Mapping(target = "spcmCd", source = "tstItem.spcmCd"),
        Mapping(target = "emerYn", source = "tstItem.emerYn"),
        Mapping(target = "retstNum", source = "tstItem.retstNum"),
        Mapping(target = "tstStat1Cd", source = "tstItem.tstStat1Cd"),
        Mapping(target = "tstStat2Cd", source = "tstItem.tstStat2Cd"),
        Mapping(target = "tstRstTypeId", source = "tstItem.tstRstTypeId"),
        Mapping(target = "insurePrice", source = "tstItem.insurePrice"),
        Mapping(target = "stndPrice", source = "tstItem.stndPrice"),
        Mapping(target = "crcyCd", source = "tstItem.crcyCd"),
        Mapping(target = "demandCharge", source = "tstItem.demandCharge"),
        Mapping(target = "supval", source = "tstItem.supval"),
        Mapping(target = "addtax", source = "tstItem.addtax"),
        Mapping(target = "demandPriceUpdateYn", source = "tstItem.demandPriceUpdateYn"),
        Mapping(target = "demandPriceUpdateDtime", source = "tstItem.demandPriceUpdateDtime"),
        Mapping(target = "closingCd", source = "tstItem.closingCd"),
        Mapping(target = "closingDtime", source = "tstItem.closingDtime"),
        Mapping(target = "exrtId", source = "tstItem.exrtId"),
        Mapping(target = "closingDemandCharge", source = "tstItem.closingDemandCharge"),
        Mapping(target = "closingSupval", source = "tstItem.closingSupval"),
        Mapping(target = "closingAddtax", source = "tstItem.closingAddtax"),
        Mapping(target = "chargeChangeCd", source = "tstItem.chargeChangeCd"),
        Mapping(target = "closingMemo", source = "tstItem.closingMemo"),
        Mapping(target = "closingUser", source = "tstItem.closingUser"),
        Mapping(target = "creator", source = "tstItem.creator"),
        Mapping(target = "createDtime", source = "tstItem.createDtime"),
        Mapping(target = "updater", source = "tstItem.updater"),
        Mapping(target = "updateDtime", source = "tstItem.updateDtime")
    )
    fun toHstDomain(
        tstItem: TstItem,
        hstCd: String,
        hstMemo: String? = null,
        worker: String,
        workDtime: LocalDateTime
    ): TstItemHst

    @Mappings(
        Mapping(target = "tstItemHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", constant = "LACD_DRAFT"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstTatDt", source = "tstItemInfo.tstTatDt"),
        Mapping(target = "tstReqDt", source = "tstItemInfo.tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstItemInfo.tstReqNo"),
        Mapping(target = "tstCd", source = "tstItemInfo.tstCd"),
        Mapping(target = "tstReqPathCd", source = "tstItemInfo.tstReqPathCd"),
        Mapping(target = "tstReqDivCd", source = "tstItemInfo.tstReqDivCd"),
        Mapping(target = "tstReqStatCd", source = "tstItemInfo.tstReqStatCd"),
        Mapping(target = "spcmCd", source = "tstItemInfo.spcmCd"),
        Mapping(target = "emerYn", source = "tstItemInfo.emerYn"),
        Mapping(target = "retstNum", source = "tstItemInfo.retstNum"),
        Mapping(target = "tstStat1Cd", source = "tstItemInfo.tstStat1Cd"),
        Mapping(target = "tstStat2Cd", source = "tstItemInfo.tstStat2Cd"),
        Mapping(target = "tstRstTypeId", source = "tstItemInfo.tstRstTypeId"),
        Mapping(target = "insurePrice", source = "tstItemInfo.insurePrice"),
        Mapping(target = "stndPrice", source = "tstItemInfo.stndPrice"),
        Mapping(target = "crcyCd", source = "tstItemInfo.crcyCd"),
        Mapping(target = "demandCharge", source = "tstItemInfo.demandCharge"),
        Mapping(target = "supval", source = "tstItemInfo.supval"),
        Mapping(target = "addtax", source = "tstItemInfo.addtax"),
        Mapping(target = "demandPriceUpdateYn", source = "tstItemInfo.demandPriceUpdateYn"),
        Mapping(target = "demandPriceUpdateDtime", source = "tstItemInfo.demandPriceUpdateDtime"),
        Mapping(target = "closingCd", source = "tstItemInfo.closingCd"),
        Mapping(target = "closingDtime", source = "tstItemInfo.closingDtime"),
        Mapping(target = "exrtId", source = "tstItemInfo.exrtId"),
        Mapping(target = "closingDemandCharge", source = "tstItemInfo.closingDemandCharge"),
        Mapping(target = "closingSupval", source = "tstItemInfo.closingSupval"),
        Mapping(target = "closingAddtax", source = "tstItemInfo.closingAddtax"),
        Mapping(target = "chargeChangeCd", source = "tstItemInfo.chargeChangeCd"),
        Mapping(target = "closingMemo", source = "tstItemInfo.closingMemo"),
        Mapping(target = "closingUser", source = "tstItemInfo.closingUser"),
        Mapping(target = "creator", source = "tstItemInfo.creator"),
        Mapping(target = "createDtime", source = "tstItemInfo.createDtime"),
        Mapping(target = "updater", source = "tstItemInfo.updater"),
        Mapping(target = "updateDtime", source = "tstItemInfo.updateDtime")
    )
    fun toHstDomainFromInfo(
        tstItemInfo: TstItemInfo,
        hstCd: String,
        hstMemo: String? = null,
        worker: String,
        workDtime: LocalDateTime
    ): TstItemHst

    @Mappings(
        Mapping(target = "tstItemHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyCd", source = "limsApplyCd"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstTatDt", source = "tstItemInfo.tstTatDt"),
        Mapping(target = "tstReqDt", source = "tstItemInfo.tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstItemInfo.tstReqNo"),
        Mapping(target = "tstCd", source = "tstItemInfo.tstCd"),
        Mapping(target = "tstReqPathCd", source = "tstItemInfo.tstReqPathCd"),
        Mapping(target = "tstReqDivCd", source = "tstItemInfo.tstReqDivCd"),
        Mapping(target = "tstReqStatCd", source = "tstItemInfo.tstReqStatCd"),
        Mapping(target = "spcmCd", source = "tstItemInfo.spcmCd"),
        Mapping(target = "emerYn", source = "tstItemInfo.emerYn"),
        Mapping(target = "retstNum", source = "tstItemInfo.retstNum"),
        Mapping(target = "tstStat1Cd", source = "tstItemInfo.tstStat1Cd"),
        Mapping(target = "tstStat2Cd", source = "tstItemInfo.tstStat2Cd"),
        Mapping(target = "tstRstTypeId", source = "tstItemInfo.tstRstTypeId"),
        Mapping(target = "insurePrice", source = "tstItemInfo.insurePrice"),
        Mapping(target = "stndPrice", source = "tstItemInfo.stndPrice"),
        Mapping(target = "crcyCd", source = "tstItemInfo.crcyCd"),
        Mapping(target = "demandCharge", source = "tstItemInfo.demandCharge"),
        Mapping(target = "supval", source = "tstItemInfo.supval"),
        Mapping(target = "addtax", source = "tstItemInfo.addtax"),
        Mapping(target = "demandPriceUpdateYn", source = "tstItemInfo.demandPriceUpdateYn"),
        Mapping(target = "demandPriceUpdateDtime", source = "tstItemInfo.demandPriceUpdateDtime"),
        Mapping(target = "closingCd", source = "tstItemInfo.closingCd"),
        Mapping(target = "closingDtime", source = "tstItemInfo.closingDtime"),
        Mapping(target = "exrtId", source = "tstItemInfo.exrtId"),
        Mapping(target = "closingDemandCharge", source = "tstItemInfo.closingDemandCharge"),
        Mapping(target = "closingSupval", source = "tstItemInfo.closingSupval"),
        Mapping(target = "closingAddtax", source = "tstItemInfo.closingAddtax"),
        Mapping(target = "chargeChangeCd", source = "tstItemInfo.chargeChangeCd"),
        Mapping(target = "closingMemo", source = "tstItemInfo.closingMemo"),
        Mapping(target = "closingUser", source = "tstItemInfo.closingUser"),
        Mapping(target = "creator", source = "tstItemInfo.creator"),
        Mapping(target = "createDtime", source = "tstItemInfo.createDtime"),
        Mapping(target = "updater", source = "tstItemInfo.updater"),
        Mapping(target = "updateDtime", source = "tstItemInfo.updateDtime")
    )
    fun toHstDomainFromInfoWithLimsApplyCd(
        tstItemInfo: TstItemInfo,
        hstCd: String,
        hstMemo: String? = null,
        worker: String,
        workDtime: LocalDateTime,
        limsApplyCd: String
    ): TstItemHst
}
