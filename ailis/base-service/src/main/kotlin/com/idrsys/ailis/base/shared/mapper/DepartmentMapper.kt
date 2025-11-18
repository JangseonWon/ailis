package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.base.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentResponse
import com.idrsys.ailis.base.domain.model.Department
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface DepartmentMapper {

    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now"),
        Mapping(target = "locDivCd", expression = "java(null)")
    )
    fun toDomain(command: DepartmentRegisterCommand, creator: String, now: LocalDateTime): Department

    fun toDetailResponse(department: Department): DepartmentDetailResponse

    fun toResponse(department: Department): DepartmentResponse
}
