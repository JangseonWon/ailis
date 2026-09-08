package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstDocInfo
import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocCreateCommand
import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocItemCommand
import com.idrsys.ailis.req.application.dto.response.TstDocCreateResponse
import com.idrsys.ailis.req.application.dto.response.TstDocCreateResult
import com.idrsys.ailis.req.application.dto.response.TstDocDeleteResponse
import com.idrsys.ailis.req.application.dto.response.TstDocDeleteResult
import com.idrsys.ailis.req.application.dto.response.TstDocDownloadResult
import com.idrsys.ailis.req.application.dto.response.TstDocImageResult
import com.idrsys.ailis.req.application.dto.response.TstDocListResponse
import com.idrsys.ailis.req.application.dto.response.TstDocRegisterStatus
import com.idrsys.ailis.req.application.dto.response.TstDocResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstDoc.TstDocCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstDoc.TstDocRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.storage.DocumentStoragePort
import com.idrsys.ailis.req.application.usecase.TstDocUseCase
import com.idrsys.ailis.req.domain.enums.TstDocDivision
import com.idrsys.ailis.req.domain.model.TstDoc
import com.idrsys.ailis.req.infrastructure.config.DocumentStorageProperties
import com.idrsys.ailis.req.shared.exception.DocumentImageExtractException
import com.idrsys.ailis.req.shared.exception.DocumentStorageException
import com.idrsys.ailis.req.shared.exception.TstDocException
import com.idrsys.ailis.req.shared.mapper.TstDocMapper
import com.idrsys.ailis.req.shared.util.PdfImageExtractor
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

private val logger = KotlinLogging.logger {}

/**
 * 검사의뢰 제출서류(의뢰서/동의서) 서비스.
 *
 * 이 서비스가 다루는 것은 "파일"이 아니라 "의뢰 <-> S3 객체 매핑"이다.
 * 파일 실물은 LIMS 가 관리하는 S3 에만 존재하고 ARIS 는 복제하지 않는다.
 *
 * 등록/삭제는 LIMS 가 호출할 때만 발생하며, ARIS 화면에서는 CUD 를 하지 않는다.
 */
@Service
@Transactional(readOnly = false)
class TstDocService(
    private val tstDocCustomRepository: TstDocCustomRepository,
    private val tstDocRepository: TstDocRepository,
    private val patientCustomRepository: PatientCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val documentStoragePort: DocumentStoragePort,
    private val pdfImageExtractor: PdfImageExtractor,
    private val storageProperties: DocumentStorageProperties,
    private val baseServicePort: BaseServicePort,
    private val salesServicePort: SalesServicePort,
    private val tstDocMapper: TstDocMapper
) : TstDocUseCase {

    companion object {
        private const val OBJ_KEY_MAX_LENGTH = 500
        private const val TST_REQ_DT_NO_LENGTH = 15
        private val TST_REQ_DT_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd")

        /** 영업소 담당 역할. 자기 영업소 고객으로 조회 범위가 제한된다. */
        private const val ROLE_SALES_PIC = "RO_SLCP"

        /**
         * 서류구분코드로 허용하는 형식.
         *
         * [TstDocDivision] 에 열거된 3종만 허용하면 기타문서처럼 나중에 늘어나는 종류를
         * LIMS 가 보낼 때마다 400(DOC002)으로 거부하고 코드를 배포해야 한다.
         * 그래서 시스템코드 그룹 접두사 형식만 확인하고 통과시킨다.
         *
         * 형식 검증을 아예 빼지 않는 이유는 두 가지다.
         *   [1] 오타로 들어온 값이 그대로 적재되면 화면에 정체불명 행이 남는다.
         *   [2] 이 값은 조회 조건에서 SQL 에 인라인되므로 인젝션 경로를 막아야 한다.
         *       (TstDocConditions 가 DSL.inline 을 쓴다 - 이 프로젝트의 R2DBC 바인딩 제약)
         */
        private val DOC_DIV_CD_PATTERN = Regex("^TST_REQ_DOC_[A-Z0-9_]{1,20}$")

        /**
         * PDF 추출을 거치지 않고 그대로 내려도 되는 확장자.
         *
         * 현재 LIMS 는 PDF 만 올리지만, 설정으로 이미지 확장자를 허용했을 때
         * 불필요하게 PDFBox 를 태우지 않도록 분기한다.
         */
        private val DIRECT_IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png")

        private val EXTENSION_MIME = mapOf(
            "jpg" to "image/jpeg",
            "jpeg" to "image/jpeg",
            "png" to "image/png",
            "pdf" to "application/pdf"
        )
    }

    // =================================================================================
    // LIMS -> ARIS : 매핑 등록
    // =================================================================================

    override suspend fun createMapping(
        tstReqDtNo: String,
        command: TstDocCreateCommand,
        creator: String
    ): TstDocCreateResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNoOrThrow(tstReqDtNo)

        // 의뢰가 없으면 등록을 막는다. 잘못된 의뢰번호로 컨펌된 건의 1차 방어선이다.
        // (존재하는 다른 의뢰번호로 잘못 매핑된 경우는 여기서 걸리지 않는다 - 설계안 참고)
        if (!patientCustomRepository.existByRequestCd(tstReqDt, tstReqNo)) {
            throw TstDocException.requestNotFound(tstReqDtNo)
        }

        if (command.documents.isEmpty()) {
            throw TstDocException.requiredFieldMissing("documents")
        }

        val now = LocalDateTime.now()
        val results = command.documents.map { item ->
            registerOne(
                tstReqDtNo = tstReqDtNo,
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                item = item,
                command = command,
                creator = creator,
                now = now
            )
        }

        logger.info {
            "[TST-DOC] createMapping tstReqDtNo=$tstReqDtNo count=${results.size} " +
                "registered=${results.count { it.status == TstDocRegisterStatus.REGISTERED }}"
        }

        return TstDocCreateResponse(tstReqDtNo = tstReqDtNo, results = results)
    }

    /**
     * 문서 1건 등록.
     *
     * 검증 순서를 "DB 조회 -> S3 조회" 로 둔 이유는, 잘못된 요청을 S3 호출 전에 걸러
     * 불필요한 외부 호출을 줄이기 위해서다.
     */
    private suspend fun registerOne(
        tstReqDtNo: String,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        item: TstDocItemCommand,
        command: TstDocCreateCommand,
        creator: String,
        now: LocalDateTime
    ): TstDocCreateResult {
        // [1] 서류구분코드
        //
        // enum 에 없는 코드도 형식이 맞으면 받는다. 문서 종류는 늘어난다(기타문서 등).
        // enum([TstDocDivision])은 이제 "의뢰서/동의서 도착 판정에 포함되는가"만 담당한다.
        // 모르는 코드는 어느 판정에도 포함되지 않는다 - 기타문서가 의뢰서 도착으로
        // 잡히면 검사팀이 오지 않은 의뢰서를 왔다고 보게 된다.
        //
        // 화면에 표시할 이름은 시스템코드 그룹 TST_REQ_DOC 에서 가져오므로
        // 여기서 라벨을 몰라도 된다. 새 종류는 시스템코드 등록만으로 이름이 붙는다.
        val docDivCd = item.docDivCd.trim()
        if (!DOC_DIV_CD_PATTERN.matches(docDivCd)) {
            throw TstDocException.invalidDocDivCd(item.docDivCd)
        }

        // [2] 버킷 - payload 값이 없으면 설정 기본값을 쓰고, 화이트리스트로 제한한다.
        val bucket = item.bucket.ifBlank { storageProperties.bucket }
        if (bucket.isBlank()) {
            throw TstDocException.requiredFieldMissing("bucket")
        }
        val allowedBuckets = storageProperties.resolveAllowedBuckets()
        if (allowedBuckets.isNotEmpty() && bucket !in allowedBuckets) {
            throw TstDocException.bucketNotAllowed(bucket)
        }

        // [3] 오브젝트 키 - 선행 슬래시는 받아주되 저장 시 제거한다(S3 키에 선행 / 는 없다).
        val objectKey = item.objectKey.trim().removePrefix("/")
        if (objectKey.isBlank()) {
            throw TstDocException.requiredFieldMissing("objectKey")
        }
        if (objectKey.length > OBJ_KEY_MAX_LENGTH) {
            throw TstDocException.objectKeyTooLong(objectKey.length, OBJ_KEY_MAX_LENGTH)
        }

        // [4] 검사코드가 지정된 경우에만 검사항목 존재를 확인한다.
        //     null 이면 의뢰 단위 서류이므로 확인 대상이 아니다.
        val tstCd = item.tstCd?.takeIf { it.isNotBlank() }
        if (tstCd != null) {
            tstItemCustomRepository.findTstItemByKey(tstReqDt, tstReqNo, tstCd)
                ?: throw TstDocException.testItemNotFound(tstReqDtNo, tstCd)
        }

        // [5] 확장자 화이트리스트. 뷰어가 처리 못 하는 포맷을 미리 막는다.
        val fileExt = (item.fileExt ?: objectKey.substringAfterLast('.', "")).lowercase()
        val allowedExtensions = storageProperties.allowedExtensions.map { it.lowercase() }
        if (allowedExtensions.isNotEmpty() && fileExt !in allowedExtensions) {
            throw TstDocException.extensionNotAllowed(fileExt, allowedExtensions)
        }

        // [6] S3 실물 확인. "등록됐는데 파일이 없는" 상태를 원천 차단한다.
        val stored = try {
            documentStoragePort.headObject(bucket, objectKey, item.objectVersionId)
        } catch (ex: DocumentStorageException) {
            throw TstDocException.storageFailure(ex.cause ?: ex)
        } ?: throw TstDocException.objectNotFound(bucket, objectKey)

        if (stored.contentLength > storageProperties.maxObjectSizeBytes) {
            throw TstDocException.objectTooLarge(stored.contentLength, storageProperties.maxObjectSizeBytes)
        }
        // payload 에 크기가 있으면 실물과 대조한다. 없으면 실물 값을 그대로 채운다.
        if (item.fileSize != null && item.fileSize != stored.contentLength) {
            throw TstDocException.fileSizeMismatch(item.fileSize, stored.contentLength)
        }

        // [7] 멱등 판정. 저장할 버전 값은 payload 우선, 없으면 S3 가 알려준 최신 버전을 쓴다.
        //     versioning 이 켜진 버킷이라 최신 버전을 고정해두면 나중에 덮어써도
        //     등록 시점의 문서를 그대로 볼 수 있다.
        val versionId = item.objectVersionId?.takeIf { it.isNotBlank() } ?: stored.versionId
        tstDocCustomRepository.findByObjectCoordinate(bucket, objectKey, versionId)?.let { existing ->
            logger.info { "[TST-DOC] 이미 등록된 객체 - 멱등 응답 key=$objectKey tstDocId=${existing.tstDocId}" }
            return TstDocCreateResult(
                docDivCd = existing.docDivCd,
                tstCd = existing.tstCd,
                docSeq = existing.docSeq,
                tstDocId = existing.tstDocId,
                status = TstDocRegisterStatus.ALREADY_REGISTERED
            )
        }

        // [8] 연번 - 미지정이면 같은 (의뢰, 검사코드, 구분) 의 최대값 + 1
        val docSeq = item.docSeq
            ?: (tstDocCustomRepository.findMaxDocSeq(tstReqDt, tstReqNo, tstCd, docDivCd) + 1)

        val saved = tstDocRepository.insert(
            TstDoc(
                tstDocId = UUID.randomUUID().toString().uppercase(),
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = tstCd,
                docDivCd = docDivCd,
                docSeq = docSeq,
                bucketNm = bucket,
                objKey = objectKey,
                objVerId = versionId,
                orgFileNm = item.orgFileName?.takeIf { it.isNotBlank() } ?: objectKey.substringAfterLast('/'),
                fileExt = fileExt.takeIf { it.isNotBlank() },
                fileSize = stored.contentLength,
                mimeTypeCd = item.mimeType ?: stored.contentType,
                mapUser = command.mappedBy,
                mapDtime = command.mappedDtime ?: now,
                useYn = true,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
        )

        return TstDocCreateResult(
            docDivCd = saved.docDivCd,
            tstCd = saved.tstCd,
            docSeq = saved.docSeq,
            tstDocId = saved.tstDocId,
            status = TstDocRegisterStatus.REGISTERED
        )
    }

    // =================================================================================
    // LIMS -> ARIS : 매핑 해제
    // =================================================================================

    override suspend fun deleteMapping(
        tstReqDtNo: String,
        command: TstDocDeleteCommand,
        updater: String
    ): TstDocDeleteResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNoOrThrow(tstReqDtNo)

        // 삭제는 의뢰 존재를 요구하지 않는다.
        // 의뢰가 지워졌더라도 남아 있는 매핑은 정리할 수 있어야 한다.
        val objectKeys = command.objectKeys
            ?.map { it.trim().removePrefix("/") }
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        val targets = tstDocCustomRepository.findForDelete(tstReqDt, tstReqNo, objectKeys)

        // 대상이 없어도 에러가 아니다. 같은 해제 통보가 두 번 오거나
        // 등록 통보가 유실돼 애초에 없던 문서의 해제가 와도 LIMS 재시도가 단순해야 한다.
        if (targets.isEmpty()) {
            logger.info { "[TST-DOC] deleteMapping 대상 없음 tstReqDtNo=$tstReqDtNo keys=${objectKeys.size}" }
            return TstDocDeleteResponse(tstReqDtNo = tstReqDtNo, deletedCount = 0, deleted = emptyList())
        }

        val deletedCount = tstDocRepository.softDeleteByIds(
            tstDocIds = targets.map { it.tstDocId },
            updater = command.unmappedBy?.takeIf { it.isNotBlank() } ?: updater
        )

        logger.info { "[TST-DOC] deleteMapping tstReqDtNo=$tstReqDtNo deleted=$deletedCount" }

        return TstDocDeleteResponse(
            tstReqDtNo = tstReqDtNo,
            deletedCount = deletedCount,
            deleted = targets.map {
                TstDocDeleteResult(
                    tstDocId = it.tstDocId,
                    docDivCd = it.docDivCd,
                    tstCd = it.tstCd,
                    docSeq = it.docSeq,
                    objectKey = it.objKey
                )
            }
        )
    }

    // =================================================================================
    // 조회
    // =================================================================================

    @Transactional(readOnly = true)
    override suspend fun getDocumentsByTstReqDtNo(tstReqDtNo: String): TstDocListResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNoOrThrow(tstReqDtNo)
        // LIMS 확인용 경로. ex-gateway 에서 API Key 인증을 통과했고 영업소 개념이 없어 auth 는 null.
        return getDocuments(tstReqDt, tstReqNo, null, null)
    }

    @Transactional(readOnly = true)
    override suspend fun getDocuments(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String?,
        auth: AuthenticationAdmin?
    ): TstDocListResponse {
        assertAccessible(tstReqDt, tstReqNo, auth)

        val documents = tstDocCustomRepository.findByTstReq(tstReqDt, tstReqNo, tstCd?.takeIf { it.isNotBlank() })

        return TstDocListResponse(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            documents = documents.map { it.toResponse() }
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getDocumentImage(tstDocId: String, auth: AuthenticationAdmin?): TstDocImageResult {
        val doc = findDocOrThrow(tstDocId)
        assertAccessible(doc.tstReqDt, doc.tstReqNo, auth)
        assertReadableSize(doc)

        val bytes = readObjectBytes(doc)
        val extension = resolveExtension(doc)

        // 분기
        //   [1] 이미 이미지 포맷이면 그대로 내려준다. PDFBox 를 태울 필요가 없다.
        //   [2] 그 밖에는 PDF 로 보고 내부 스캔 이미지를 추출한다.
        if (extension in DIRECT_IMAGE_EXTENSIONS) {
            return TstDocImageResult(
                bytes = bytes,
                contentType = EXTENSION_MIME[extension] ?: "application/octet-stream",
                fileName = resolveFileName(doc)
            )
        }

        val extracted = try {
            pdfImageExtractor.extractFirstPageImage(bytes, doc.objKey)
        } catch (ex: DocumentImageExtractException) {
            // 서버 결함이 아니라 "이 문서는 이미지로 못 본다"는 상태다.
            // 5xx 로 올리면 모니터링에 장애로 잡히므로 422 + DOC401 로 내려
            // 화면이 원본 다운로드로 안내하게 한다.
            logger.warn(ex) { "[TST-DOC] 이미지 추출 실패 tstDocId=$tstDocId key=${doc.objKey}" }
            throw TstDocException.imageExtractFailed(doc.objKey)
        }

        return TstDocImageResult(
            bytes = extracted.bytes,
            contentType = extracted.contentType,
            fileName = resolveFileName(doc)
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getDocumentDownload(tstDocId: String, auth: AuthenticationAdmin?): TstDocDownloadResult {
        val doc = findDocOrThrow(tstDocId)
        assertAccessible(doc.tstReqDt, doc.tstReqNo, auth)

        return TstDocDownloadResult(
            content = documentStoragePort.getObjectAsFlow(doc.bucketNm, doc.objKey, doc.objVerId),
            contentType = doc.mimeTypeCd
                ?: EXTENSION_MIME[resolveExtension(doc)]
                ?: "application/octet-stream",
            fileName = resolveFileName(doc),
            contentLength = doc.fileSize
        )
    }

    // =================================================================================
    // 내부 헬퍼
    // =================================================================================

    private suspend fun findDocOrThrow(tstDocId: String): TstDocInfo =
        tstDocCustomRepository.findById(tstDocId)
            ?: throw TstDocException.documentNotFound(tstDocId)

    /**
     * 영업소 범위 접근 제어.
     *
     * 의뢰서/동의서는 환자 개인정보 문서다. 기존 검사의뢰조회(document-status) 와 동일하게
     * `RO_SLCP`(영업소 담당) 역할은 자기 영업소 고객의 의뢰만 볼 수 있어야 한다.
     * 이 확인이 없으면 tstReqDt/tstReqNo 또는 tstDocId 를 알아내면 남의 영업소 환자 문서가 열린다.
     *
     * 분기
     *   [1] auth == null            : 내부/LIMS 호출. ex-gateway 에서 이미 인증됨 -> 통과
     *   [2] RO_SLCP 역할 아님        : 전사 조회 권한으로 보고 통과 (기존 화면과 동일한 기준)
     *   [3] 사용자 부서 조회 실패     : 판단 근거가 없으므로 통과 (기존 PatientService 와 동일하게 관대)
     *   [4] 의뢰를 못 찾음           : 문서 매핑만 남고 의뢰가 사라진 상태. 통과시키고 조회 결과로 판단
     *   [5] 의뢰의 고객이 내 영업소 밖 : 403
     */
    private suspend fun assertAccessible(tstReqDt: LocalDate, tstReqNo: Long, auth: AuthenticationAdmin?) {
        if (auth == null) return
        if (!auth.roleCodes.contains(ROLE_SALES_PIC)) return

        val userDeptCd = baseServicePort.getUser(auth.adminId)?.deptCd ?: return
        val patient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo) ?: return
        val patientCustCd = patient.custCd ?: return

        val allowedCustCds = salesServicePort.getCustList(bzoffiCd = userDeptCd)
            ?.mapNotNull { it.custCd }
            ?: emptyList()

        if (patientCustCd !in allowedCustCds) {
            logger.warn {
                "[TST-DOC] 영업소 범위 밖 접근 차단 adminId=${auth.adminId} deptCd=$userDeptCd " +
                    "tstReqDt=$tstReqDt tstReqNo=$tstReqNo custCd=$patientCustCd"
            }
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "해당 의뢰의 서류를 조회할 권한이 없습니다.")
        }
    }

    /**
     * 이미지 추출은 전체 바이트를 힙에 올리므로 크기 상한을 지킨다.
     *
     * 저장된 file_size 가 null 이면(이론상 발생 가능) HeadObject 로 실측한다.
     */
    private suspend fun assertReadableSize(doc: TstDocInfo) {
        val size = doc.fileSize ?: runCatching {
            documentStoragePort.headObject(doc.bucketNm, doc.objKey, doc.objVerId)?.contentLength
        }.getOrNull()

        if (size != null && size > storageProperties.maxObjectSizeBytes) {
            throw TstDocException.objectTooLarge(size, storageProperties.maxObjectSizeBytes)
        }
    }

    private suspend fun readObjectBytes(doc: TstDocInfo): ByteArray =
        try {
            documentStoragePort.getObjectBytes(doc.bucketNm, doc.objKey, doc.objVerId)
        } catch (ex: DocumentStorageException) {
            // LIMS 가 S3 객체를 지웠는데 해제 통보가 유실된 경우가 여기로 온다.
            // 화면에서 "원본 파일 없음"으로 안내할 수 있도록 404 로 내린다.
            logger.warn(ex) { "[TST-DOC] 원본 읽기 실패 tstDocId=${doc.tstDocId} key=${doc.objKey}" }
            throw TstDocException.objectNotFound(doc.bucketNm, doc.objKey)
        }

    private fun resolveExtension(doc: TstDocInfo): String =
        (doc.fileExt ?: doc.objKey.substringAfterLast('.', "")).lowercase()

    private fun resolveFileName(doc: TstDocInfo): String =
        doc.orgFileNm?.takeIf { it.isNotBlank() } ?: doc.objKey.substringAfterLast('/')

    /**
     * 조회 결과를 응답으로 변환한다.
     *
     * 파생 값 두 개만 여기서 계산하고 나머지 필드는 MapStruct 가 이름 기준으로 채운다.
     *   - docDivNm    : 시스템코드 대응 enum 에서 라벨을 얻는다. 미등록 코드면 코드값을 그대로 노출한다.
     *   - orgFileName : 저장된 원본 파일명이 없으면 S3 키의 마지막 세그먼트로 대체한다.
     */
    private fun TstDocInfo.toResponse(): TstDocResponse = tstDocMapper.toResponse(
        info = this,
        docDivNm = TstDocDivision.labelOf(docDivCd) ?: docDivCd,
        orgFileName = orgFileNm?.takeIf { it.isNotBlank() } ?: objKey.substringAfterLast('/')
    )

    /**
     * 의뢰 식별자 파싱.
     *
     * shared/util 의 parseTstReqDtNo 를 쓰지 않는 이유는 오류 코드다.
     * 그 함수는 ResponseStatusException(400) 을 던지는데, LIMS 연동 규격은
     * 응답 본문에 DOC001 같은 코드 필드를 요구하므로 전용 예외로 변환해야 한다.
     */
    private fun parseTstReqDtNoOrThrow(tstReqDtNo: String): Pair<LocalDate, Long> {
        if (tstReqDtNo.length != TST_REQ_DT_NO_LENGTH) {
            throw TstDocException.invalidTstReqDtNo(tstReqDtNo)
        }

        val tstReqDt = try {
            LocalDate.parse(tstReqDtNo.substring(0, 8), TST_REQ_DT_FORMAT)
        } catch (ex: Exception) {
            throw TstDocException.invalidTstReqDtNo(tstReqDtNo)
        }

        val tstReqNo = tstReqDtNo.substring(8).toLongOrNull()
            ?: throw TstDocException.invalidTstReqDtNo(tstReqDtNo)

        return tstReqDt to tstReqNo
    }
}
