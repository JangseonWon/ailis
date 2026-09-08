package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.req.domain.model.ExcelInfo
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
abstract class ExcelInfoMapper {
    abstract fun toResponse(excelInfo: ExcelInfo): ExcelInfoResponse
}
