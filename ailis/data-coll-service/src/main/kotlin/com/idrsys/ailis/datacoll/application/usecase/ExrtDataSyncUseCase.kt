package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtInfo
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtSaveCommand
import kotlinx.coroutines.flow.Flow

/**
 * 환율 데이터 동기화 UseCase
 *
 * Reader-Processor-Writer 패턴 준수
 */
interface ExrtDataSyncUseCase {

    /**
     * [Reader] 환율 데이터 조회
     *
     * @param searchDate 조회 날짜 (yyyyMMdd)
     * @return 환율 정보 Flow (원본 데이터)
     */
    fun readExrtData(searchDate: String): Flow<ExrtInfo>

    /**
     * [Processor] 환율 데이터 변환 및 필터링
     *
     * - result=1 (성공) 필터링
     * - 대상 통화 필터링 (USD, JPY, EUR)
     * - dealBasR 파싱 (콤마 제거 → Double 변환)
     * - ExrtSaveCommand 변환
     *
     * @param rawExrtInfo 원본 환율 정보
     * @param searchDate 조회 날짜 (yyyyMMdd)
     * @return ExrtSaveCommand (실패 시 null → skip)
     */
    suspend fun processExrtData(rawExrtInfo: ExrtInfo, searchDate: String): ExrtSaveCommand?

    /**
     * [Writer] 환율 데이터 저장
     *
     * @param chunk ExrtSaveCommand 청크 리스트
     */
    suspend fun writeExrtData(chunk: List<ExrtSaveCommand>)
}
