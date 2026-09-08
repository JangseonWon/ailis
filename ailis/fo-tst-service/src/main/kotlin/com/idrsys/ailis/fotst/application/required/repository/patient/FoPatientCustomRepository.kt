package com.idrsys.ailis.fotst.application.required.repository.patient

import com.idrsys.ailis.fotst.application.dto.query.FoPatientListInfo
import com.idrsys.ailis.fotst.application.dto.query.FoRefItemDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.FoTstItemDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.FoTstItemListInfo
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstItemSearchParam
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface FoPatientCustomRepository {
    suspend fun countPatients(searchParam: FoPatientSearchParam): Long
    suspend fun findPatients(searchParam: FoPatientSearchParam, pageable: Pageable): List<FoPatientListInfo>
    suspend fun findTstItemDetails(tstReqDt: LocalDate, tstReqNo: Long): List<FoTstItemDetailInfo>
    suspend fun findRefItemDetails(tstReqDt: LocalDate, tstReqNo: Long): List<FoRefItemDetailInfo>
    suspend fun countTstItems(searchParam: FoTstItemSearchParam): Long
    suspend fun findTstItems(searchParam: FoTstItemSearchParam): List<FoTstItemListInfo>
    suspend fun countTstItemsByStatus(searchParam: FoTstItemSearchParam): Map<String, Long>
}
