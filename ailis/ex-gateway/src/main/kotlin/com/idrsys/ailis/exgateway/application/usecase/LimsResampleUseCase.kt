package com.idrsys.ailis.exgateway.application.usecase

import com.idrsys.ailis.exgateway.application.dto.request.LimsResampleCommand

interface LimsResampleUseCase {
    /**
     * 리샘플(검체 재채취) 요청 등록. LIMS가 같은 키로 다시 보내면 덮어쓴다 (멱등).
     * 원 검사항목의 상태는 바꾸지 않는다. 재의뢰는 BO/FO 화면에서 사용자가 진행한다.
     */
    suspend fun requestResample(tstReqDtNo: String, tstCd: String, command: LimsResampleCommand, updater: String)
}
