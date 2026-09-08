package com.idrsys.ailis.req.adapter.repository.excelReqInfo

import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.req.domain.model.ExcelInfo
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ExcelInfoDataRepository : CoroutineCrudRepository<ExcelInfo, String>

@Repository
class ExcelInfoRepositoryImpl(
    private val excelInfoDataRepository: ExcelInfoDataRepository
) : ExcelInfoRepository {

    override suspend fun save(excelInfo: ExcelInfo): ExcelInfo {
        return excelInfoDataRepository.save(excelInfo)
    }

    override suspend fun findById(id: String): ExcelInfo? {
        return excelInfoDataRepository.findById(id)
    }

    override suspend fun deleteById(id: String) {
        return excelInfoDataRepository.deleteById(id)
    }
}
