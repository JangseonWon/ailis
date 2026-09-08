package com.idrsys.ailis.req.application.required.storage

import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer

/**
 * HeadObject 결과.
 *
 * Create 시 payload 값과 대조해서 "등록됐는데 파일이 없는" 상태를 원천 차단하는 데 쓴다.
 */
data class StoredObjectInfo(
    val contentLength: Long,
    val contentType: String?,
    val versionId: String?,
    val eTag: String?
)

/**
 * 문서 저장소(S3 호환) 읽기 전용 포트.
 *
 * ARIS 는 파일 실물을 갖지 않으므로 쓰기·삭제 연산을 두지 않는다.
 * 버킷 소유자는 LIMS 이며 우리는 GetObject / HeadObject 만 사용한다.
 *
 * 실측 결과 대상 스토리지는 Ceph RGW(OpenShift Data Foundation)이며
 * versionId 지정 조회까지 정상 동작한다.
 */
interface DocumentStoragePort {

    /**
     * 객체 존재 및 메타 확인.
     *
     * @return 객체가 없으면 null. 접근 자체가 실패하면 예외를 던진다(없는 것과 구분해야 한다).
     */
    suspend fun headObject(bucket: String, key: String, versionId: String?): StoredObjectInfo?

    /**
     * 객체 전체를 바이트로 읽는다.
     *
     * PDF 에서 이미지를 추출할 때는 랜덤 액세스가 필요해 전체 바이트가 불가피하다.
     * 대상 파일이 A4 스캔 1장(대체로 600KB 내외)이라 감수할 수 있는 수준이다.
     */
    suspend fun getObjectBytes(bucket: String, key: String, versionId: String?): ByteArray

    /**
     * 객체를 스트리밍으로 읽는다.
     *
     * 원본 다운로드처럼 가공이 필요 없는 경로에서 쓴다. 힙에 전체를 올리지 않는다.
     */
    fun getObjectAsFlow(bucket: String, key: String, versionId: String?): Flow<DataBuffer>
}
