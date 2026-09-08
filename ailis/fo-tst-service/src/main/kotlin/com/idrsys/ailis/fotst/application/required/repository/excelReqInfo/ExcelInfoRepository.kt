package com.idrsys.ailis.fotst.application.required.repository.excelReqInfo

import com.idrsys.ailis.fotst.domain.model.ExcelInfo

interface ExcelInfoRepository {
    suspend fun save(excelInfo: ExcelInfo): ExcelInfo
    suspend fun findById(id: String): ExcelInfo?
    suspend fun deleteById(id: String)

    /**
     * 미등록(req_create_yn=false) 파일만 등록완료로 마킹 (조건부 UPDATE)
     * @return true: 마킹 성공 / false: 이미 등록된 파일 (동시 요청 중복 등록 방지)
     */
    suspend fun markAsReqCreatedIfNot(excelInfoId: String, creatorId: String): Boolean
}
