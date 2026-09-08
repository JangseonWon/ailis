package com.idrsys.ailis.req.application.dto.response

import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer

/**
 * 뷰어용 이미지 결과.
 *
 * PDF 안의 스캔 JPEG 을 추출한 결과이므로 전체 바이트를 들고 있다.
 * 대상 파일이 A4 스캔 1장이라 감수 가능한 크기이며, 상한은 설정으로 제한한다.
 */
class TstDocImageResult(
    val bytes: ByteArray,
    val contentType: String,
    val fileName: String
)

/**
 * 원본 다운로드 결과.
 *
 * 가공이 없으므로 힙에 전체를 올리지 않고 스트리밍으로 흘려보낸다.
 */
class TstDocDownloadResult(
    val content: Flow<DataBuffer>,
    val contentType: String,
    val fileName: String,
    val contentLength: Long?
)
