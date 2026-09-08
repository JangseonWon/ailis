package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtCommand
import com.idrsys.ailis.base.application.dto.response.SmsEmailTmplMgmtResponse
import com.idrsys.ailis.base.domain.model.SmsEmailTmplMgmt
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface SmsEmailTmplMgmtMapper {

    @Mappings(
        Mapping(target = "tmplId", constant = "0L"),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    fun toDomain(command: SmsEmailTmplMgmtCommand, creator: String, now: LocalDateTime): SmsEmailTmplMgmt

    fun toResponse(model: SmsEmailTmplMgmt): SmsEmailTmplMgmtResponse
}
