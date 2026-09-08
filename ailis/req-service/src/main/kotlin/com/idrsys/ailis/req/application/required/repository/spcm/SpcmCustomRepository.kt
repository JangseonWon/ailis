package com.idrsys.ailis.req.application.required.repository.spcm

import com.idrsys.ailis.req.application.dto.query.BarcodeItemInfo
import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import java.time.LocalDate

interface SpcmCustomRepository {
    suspend fun findBarcodeItemsByPatientRequests(requests: List<Pair<LocalDate, Long>>): List<BarcodeItemInfo>
    suspend fun countBarcodeItemsByDate(tstReqDt: LocalDate, startTstReqNo: Long? = null, endTstReqNo: Long? = null): Long
    suspend fun findBarcodeItemsByDate(tstReqDt: LocalDate, startTstReqNo: Long? = null, endTstReqNo: Long? = null, offset: Int = 0, limit: Int = 100): List<BarcodeItemInfo>
    suspend fun findSpcmsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<SpcmInfo>
    suspend fun cancelByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, worker: String, now: java.time.LocalDateTime): Int
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCd(tstReqDt: LocalDate, tstReqNo: Long, spcmCd: String): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCds(tstReqDt: LocalDate, tstReqNo: Long, spcmCds: List<String>): Int

    /**
     * 검사코드로 대표검체코드 조회 (sort_order = 0인 검체)
     * 엑셀 업로드 시 내부검사코드 → 대표검체코드 조회에 사용
     *
     * @param tstCd 내부 검사코드
     * @return 대표검체코드 (없으면 null)
     */
    suspend fun findRepresentativeSpcmCdByTstCd(tstCd: String): String?
}
