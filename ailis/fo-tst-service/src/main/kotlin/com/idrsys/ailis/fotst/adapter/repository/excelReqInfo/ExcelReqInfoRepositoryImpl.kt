package com.idrsys.ailis.fotst.adapter.repository.excelReqInfo

import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.fotst.domain.model.ExcelReqInfo
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ExcelReqInfoDataRepository : CoroutineCrudRepository<ExcelReqInfo, String> {
    suspend fun deleteByExcelInfoId(excelInfoId: String): Int
}

@Repository
class ExcelReqInfoRepositoryImpl(
    private val excelReqInfoDataRepository: ExcelReqInfoDataRepository
) : ExcelReqInfoRepository {

    override suspend fun save(excelReqInfo: ExcelReqInfo): ExcelReqInfo {
        return excelReqInfoDataRepository.save(excelReqInfo)
    }

    override suspend fun saveAll(excelReqInfos: List<ExcelReqInfo>): Flow<ExcelReqInfo> {
        return excelReqInfoDataRepository.saveAll(excelReqInfos)
    }

    override suspend fun findById(id: String): ExcelReqInfo? {
        return excelReqInfoDataRepository.findById(id)
    }

    override suspend fun deleteById(id: String) {
        return excelReqInfoDataRepository.deleteById(id)
    }

    override suspend fun deleteByExcelInfoId(excelInfoId: String): Int {
        return excelReqInfoDataRepository.deleteByExcelInfoId(excelInfoId)
    }
}
