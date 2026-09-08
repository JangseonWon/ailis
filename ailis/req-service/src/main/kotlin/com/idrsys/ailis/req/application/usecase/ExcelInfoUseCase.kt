package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoDeleteCommand
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelProcessUploadCommand
import com.idrsys.ailis.req.application.dto.response.ExcelInfoDeleteResponse
import com.idrsys.ailis.req.application.dto.response.ExcelInfoListResponse
import com.idrsys.ailis.req.application.dto.response.ExcelProcessUploadResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExcelInfoUseCase {
    suspend fun getExcelInfoPage(searchParam: ExcelInfoSearchParam, pageable: Pageable): Page<ExcelInfoListResponse>
    suspend fun processUpload(command: ExcelProcessUploadCommand, userId: String): ExcelProcessUploadResponse
    suspend fun deleteExcelInfos(command: ExcelInfoDeleteCommand): ExcelInfoDeleteResponse
}
