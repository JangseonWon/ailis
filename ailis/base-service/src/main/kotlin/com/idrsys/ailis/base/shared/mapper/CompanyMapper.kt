
package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.company.CompanyRegisterCommand
import com.idrsys.ailis.base.application.dto.response.CompanyResponse
import com.idrsys.ailis.base.domain.model.Company
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface CompanyMapper {

    @Mappings(
        Mapping(target = "compCd", expression = "java(0L)"),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    fun toDomain(command: CompanyRegisterCommand, creator: String, now: LocalDateTime): Company

    fun toResponse(company: Company): CompanyResponse
}
