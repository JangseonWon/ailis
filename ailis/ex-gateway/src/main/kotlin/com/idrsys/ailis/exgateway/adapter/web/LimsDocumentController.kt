package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.inner.TstDocCreateInnerResponse
import com.idrsys.ailis.exgateway.application.dto.inner.TstDocCreateRequest
import com.idrsys.ailis.exgateway.application.dto.inner.TstDocDeleteInnerResponse
import com.idrsys.ailis.exgateway.application.dto.inner.TstDocDeleteRequest
import com.idrsys.ailis.exgateway.application.dto.inner.TstDocListInnerResponse
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter.Companion.CLIENT_INFO_ATTRIBUTE
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter.ClientInfo
import io.github.oshai.kotlinlogging.KotlinLogging
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

private val logger = KotlinLogging.logger {}

/**
 * LIMS 의뢰서/동의서 S3 매핑 API.
 *
 * 배경
 *   의뢰서/동의서를 203 온프레미스와 LIMS 양쪽에서 보관해 정합성이 깨질 수 있었다.
 *   보관 주체를 LIMS(S3)로 일원화하고 ARIS 는 조회만 한다.
 *   LIMS 가 의뢰와 S3 객체를 매핑/해제할 때 이 API 를 호출해 ARIS 쪽 매핑을 동기화한다.
 *
 * 이 컨트롤러는 얇은 프록시다. 검증·저장·멱등 판정은 모두 req-service 가 담당한다.
 * 게이트웨이가 같은 검증을 중복 구현하면 규칙이 두 곳으로 갈라진다.
 *
 * 인증은 [ApiKeyAuthenticationFilter] 가 처리한다(`Authorization: Bearer {apiKey}`).
 */
@RestController
@RequestMapping("/api/lims/documents")
@Tag(name = "LimsDocumentController", description = "LIMS 의뢰서/동의서 S3 매핑 API")
class LimsDocumentController(
    private val reqServicePort: ReqServicePort
) {

    /**
     * 매핑 등록.
     *
     * 호출 전에 S3 업로드가 끝나 있어야 한다. ARIS 가 HeadObject 로 실물을 확인하므로
     * 업로드 전에 호출하면 404(DOC103)로 거부된다.
     * 같은 객체를 다시 보내면 에러가 아니라 status=ALREADY_REGISTERED 로 응답한다.
     */
    @Operation(
        summary = "의뢰서/동의서 S3 매핑 등록",
        description = "S3 업로드 완료 후 호출한다. 재전송은 멱등 처리되므로 그냥 다시 보내면 된다."
    )
    @PostMapping("/{tstReqDtNo}", consumes = [MediaType.APPLICATION_JSON_VALUE])
    suspend fun createMapping(
        @PathVariable tstReqDtNo: String,
        @RequestBody request: TstDocCreateRequest,
        exchange: ServerWebExchange
    ): TstDocCreateInnerResponse {
        val creator = exchange.clientCode()
        logger.info {
            "[LIMS-DOC] createMapping tstReqDtNo=$tstReqDtNo docs=${request.documents.size} client=$creator"
        }
        return reqServicePort.createTstDocMapping(tstReqDtNo, creator, request)
    }

    /**
     * 매핑 해제.
     *
     * objectKeys 를 비우면 해당 의뢰의 모든 문서를 해제한다.
     * 대상이 없어도 에러가 아니라 deletedCount=0 으로 응답하므로 재시도가 안전하다.
     *
     * S3 객체는 ARIS 가 지우지 않는다. 버킷 소유자가 LIMS 다.
     */
    @Operation(
        summary = "의뢰서/동의서 S3 매핑 해제",
        description = "objectKeys 를 비우면 해당 의뢰 전체를 해제한다. 대상 0건도 정상 응답이다."
    )
    @DeleteMapping("/{tstReqDtNo}")
    suspend fun deleteMapping(
        @PathVariable tstReqDtNo: String,
        @RequestBody(required = false) request: TstDocDeleteRequest?,
        exchange: ServerWebExchange
    ): TstDocDeleteInnerResponse {
        val updater = exchange.clientCode()
        val body = request ?: TstDocDeleteRequest()
        logger.info {
            "[LIMS-DOC] deleteMapping tstReqDtNo=$tstReqDtNo keys=${body.objectKeys?.size ?: 0} client=$updater"
        }
        return reqServicePort.deleteTstDocMapping(tstReqDtNo, updater, body)
    }

    @Operation(
        summary = "의뢰서/동의서 S3 매핑 현황 조회",
        description = "재전송 필요 여부 판단용. 유효한(해제되지 않은) 매핑만 반환한다."
    )
    @GetMapping("/{tstReqDtNo}")
    suspend fun getMappings(
        @PathVariable tstReqDtNo: String
    ): TstDocListInnerResponse {
        return reqServicePort.getTstDocMappings(tstReqDtNo)
    }

    /**
     * 감사 추적용 호출자 식별값.
     *
     * ApiKeyAuthenticationFilter 가 넣어준 거래처 코드를 creator/updater 로 남긴다.
     * bypassMode 등으로 속성이 없을 수 있어 없으면 "LIMS" 로 대체한다.
     */
    private fun ServerWebExchange.clientCode(): String =
        (attributes[CLIENT_INFO_ATTRIBUTE] as? ClientInfo)?.organizationSerial ?: "LIMS"
}
