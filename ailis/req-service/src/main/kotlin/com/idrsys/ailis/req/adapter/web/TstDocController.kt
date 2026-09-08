package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.response.TstDocListResponse
import com.idrsys.ailis.req.application.usecase.TstDocUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.CacheControl
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.Duration

/**
 * 검사의뢰 제출서류(의뢰서/동의서) 조회 Controller (BO).
 *
 * bo-gateway 가 `/api/req` 하위 경로를 이 서비스로 라우팅하므로 프론트에서는
 * `/api/req/rbs/tst-documents` 로 호출한다.
 *
 * 파일 실물은 LIMS 의 S3 에만 있고 그 엔드포인트는 내부망이다.
 * 외부망까지 열린 BO 클라이언트가 직접 붙을 수 없으므로 이 서비스가 프록시한다.
 */
@RestController
@RequestMapping("/api/rbs/tst-documents")
@Tag(name = "TstDocController", description = "검사의뢰 제출서류(의뢰서/동의서) 조회 Controller")
class TstDocController(
    private val tstDocUseCase: TstDocUseCase
) {

    @Operation(
        summary = "getTstDocuments",
        description = "의뢰별 의뢰서/동의서 목록. tstCd 를 주면 의뢰 단위 서류와 해당 검사코드 서류만 반환한다."
    )
    @GetMapping
    suspend fun getTstDocuments(
        @RequestParam tstReqDt: LocalDate,
        @RequestParam tstReqNo: Long,
        @RequestParam(required = false) tstCd: String?,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstDocListResponse {
        return tstDocUseCase.getDocuments(tstReqDt, tstReqNo, tstCd, auth)
    }

    /**
     * 뷰어용 이미지.
     *
     * 원본은 PDF 이지만 내용이 스캔 JPEG 1장이라 서버에서 이미지를 추출해 내려준다.
     * 프론트는 일반 `<img>` 로 표시하고 CSS transform 으로 확대/이동한다.
     *
     * 문서는 매핑 이후 내용이 바뀌지 않으므로 짧은 private 캐시를 허용한다.
     * 뷰어를 닫고 다시 열 때 재다운로드를 줄이는 효과가 있다.
     */
    @Operation(summary = "getTstDocumentImage", description = "뷰어용 이미지 (PDF 내 스캔 이미지 추출)")
    @GetMapping("/{tstDocId}/image")
    suspend fun getTstDocumentImage(
        @PathVariable tstDocId: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<ByteArray> {
        val result = tstDocUseCase.getDocumentImage(tstDocId, auth)

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(result.contentType))
            .contentLength(result.bytes.size.toLong())
            .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePrivate())
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline()
                    .filename(result.fileName, StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(result.bytes)
    }

    /**
     * 원본 파일 다운로드.
     *
     * 가공이 없으므로 스트리밍으로 흘려보낸다. 이미지 추출이 실패하는 문서
     * (텍스트·벡터 PDF 등)의 폴백 경로로도 쓰인다.
     */
    @Operation(summary = "downloadTstDocument", description = "원본 파일 다운로드 (스트리밍)")
    @GetMapping("/{tstDocId}/download")
    suspend fun downloadTstDocument(
        @PathVariable tstDocId: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<Flow<DataBuffer>> {
        val result = tstDocUseCase.getDocumentDownload(tstDocId, auth)
        val encodedFilename = URLEncoder.encode(result.fileName, StandardCharsets.UTF_8.name())
            .replace("+", "%20")

        val builder = ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(result.contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$encodedFilename")

        // Content-Length 를 알면 브라우저가 진행률을 보여줄 수 있다. 모르면 청크 전송으로 둔다.
        result.contentLength?.let { builder.contentLength(it) }

        return builder.body(result.content)
    }
}
