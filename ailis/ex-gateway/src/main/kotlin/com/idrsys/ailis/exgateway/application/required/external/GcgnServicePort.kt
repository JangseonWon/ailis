package com.idrsys.ailis.exgateway.application.required.external

import com.idrsys.ailis.exgateway.application.dto.inner.GcgnGenomeFileResultCommand
import com.idrsys.ailis.exgateway.application.dto.inner.GcgnGenomeImageResultCommand
import com.idrsys.ailis.exgateway.application.dto.inner.GcgnGenomeResultCommand

/**
 * GCLabs Genome API 외부 서비스 포트
 * account.id / account.pwd / reqno 는 구현체(GcgnServiceClient)에서 RSA 암호화 처리
 */
interface GcgnServicePort {

    /** 검사결과 입력 (GenomeResult) */
    suspend fun submitGenomeResult(command: GcgnGenomeResultCommand)

    /** 결과이미지 입력 (GenomeImageResult) */
    suspend fun submitGenomeImageResult(command: GcgnGenomeImageResultCommand)

    /** 파일결과 입력 (GenomeFileResult) */
    suspend fun submitGenomeFileResult(command: GcgnGenomeFileResultCommand)
}
