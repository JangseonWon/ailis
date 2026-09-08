package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.query.DepartmentQuery
import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.base.application.dto.request.department.DepartmentUpdateCommand
import com.idrsys.ailis.base.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentListSimpleResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentResponse
import com.idrsys.ailis.base.domain.model.Department
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
abstract class DepartmentMapper {

    /**
     * Command → DepartmentQuery (조회용 DTO)
     * Repository JOIN 결과를 담을 때 사용
     */
    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now"),
        Mapping(target = "locDivCd", expression = "java(null)")
    )
    abstract fun toDomain(command: DepartmentRegisterCommand, creator: String, now: LocalDateTime): DepartmentQuery

    /**
     * Command → Department (등록용)
     */
    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now"),
        Mapping(target = "locDivCd", expression = "java(null)")
    )
    abstract fun commandToDomain(command: DepartmentRegisterCommand, creator: String, now: LocalDateTime): Department

    abstract fun toUpdateCommand(command: DepartmentRegisterCommand): DepartmentUpdateCommand

    abstract fun toDetailResponse(department: Department): DepartmentDetailResponse

    @Mapping(target = "deptTypes", ignore = true)
    abstract fun queryToDetailResponse(departmentQuery: DepartmentQuery): DepartmentDetailResponse

    abstract fun toResponse(department: Department): DepartmentResponse

    abstract fun toSimpleResponse(department: Department): DepartmentListSimpleResponse
}
