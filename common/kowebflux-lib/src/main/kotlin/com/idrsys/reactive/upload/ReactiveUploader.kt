package com.idrsys.reactive.upload

import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.codec.multipart.FilePart

/**
 * Reactive 파일 업로더 인터페이스
 *
 * 파일 업로드, 다운로드, 삭제를 위한 핵심 인터페이스
 * 모든 메서드는 Non-blocking으로 동작하며 Kotlin Coroutines를 사용합니다.
 */
interface ReactiveUploader {
    /**
     * 파일 업로드
     *
     * @param filePart 업로드할 파일 (FilePart)
     * @param uploadType 업로드 타입 (저장 경로, 버킷 정보 등을 정의)
     * @return 업로드된 파일의 메타데이터
     * @throws UploadException 업로드 실패 시
     */
    suspend fun upload(filePart: FilePart, uploadType: UploadType): AttachedFileDto

    /**
     * 파일 삭제
     *
     * @param dto 삭제할 파일 정보
     * @return 삭제 성공 여부
     * @throws UploadException 삭제 실패 시
     */
    suspend fun deleteFile(dto: AttachedFileDto): Boolean

    /**
     * 파일 다운로드 (객체 조회)
     *
     * @param fullPath 파일 전체 경로
     * @param bucketName 버킷명 (S3의 경우 사용, 로컬 파일시스템은 빈 문자열)
     * @return 파일 데이터 스트림 (Flow<DataBuffer>)
     * @throws UploadException 파일이 존재하지 않거나 읽기 실패 시
     */
    suspend fun getObject(fullPath: String, bucketName: String): Flow<DataBuffer>
}
