package com.idrsys.ailis.exgateway.application.dto.inner

// GCLabs Genome API 연동용 커맨드 DTO (평문 값, 암호화는 GcgnServiceClient에서 처리)

data class GcgnFileData(
    val filename: String,
    val filedata: String   // Base64 인코딩된 파일 내용
)

data class GcgnNgsFileData(
    val seqno: String,
    val gubun: String,
    val filename: String,
    val filepath: String
)

data class GcgnExtensionData(
    val code: String,
    val name: String,
    val value: String
)

/**
 * GenomeResult (검사결과 입력) 커맨드
 * POST https://api-genome.stg.gclabs.net/V2/GenomeResult
 */
data class GcgnGenomeResultCommand(
    val reqno: String,          // 의뢰번호 (tstReqDtNo), 클라이언트에서 RSA 암호화
    val itemcd: String,         // 검사코드
    val textresult: String?,    // 검사 텍스트 결과 (CDATA)
    val ctextresult: String?,   // 결과 코드 (CDATA)
    val inputdate: String,      // 입력일자 (yyyyMMdd)
    val inputid: String,        // 입력자 ID
    val files: List<GcgnFileData> = emptyList(),
    val ngsfiles: List<GcgnNgsFileData> = emptyList(),
    val extensions: List<GcgnExtensionData> = emptyList()
)

/**
 * GenomeImageResult (결과이미지 입력) 커맨드
 * POST https://api-genome.stg.gclabs.net/V2/GenomeImageResult
 */
data class GcgnGenomeImageResultCommand(
    val reqno: String,          // 의뢰번호, 클라이언트에서 RSA 암호화
    val itemcd: String,
    val files: List<GcgnFileData>
)

/**
 * GenomeFileResult 개별 파일 항목
 */
data class GcgnFileResultItemData(
    val seqno: String,
    val gubun: String,      // 파일 구분 (PDF, IMAGE 등)
    val filename: String,
    val filepath: String
)

/**
 * GenomeFileResult (파일결과 입력) 커맨드
 * POST https://api-genome.stg.gclabs.net/V2/GenomeFileResult
 */
data class GcgnGenomeFileResultCommand(
    val reqno: String,          // 의뢰번호, 클라이언트에서 RSA 암호화
    val itemcd: String,
    val fileItems: List<GcgnFileResultItemData>
)
