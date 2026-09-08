package com.idrsys.ailis.fotst.shared.mapper

import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
abstract class ExcelInfoMapper {
    abstract fun toResponse(excelInfo: ExcelInfo): ExcelInfoResponse
}
