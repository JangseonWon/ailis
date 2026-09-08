package com.idrsys.ailis.exgateway.application.required.external

import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.domain.enums.AttachedFileType
import org.springframework.http.codec.multipart.FilePart

interface BaseServicePort {
    suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse?
    suspend fun findDepartmentByBzoffiCd(bzoffiCd: String): BaseDepartmentResponse?
    suspend fun registerDepartment(command: DepartmentRegisterWrapper): BaseDepartmentResponse
    /**
     * Step1: 파일 스토리지만 저장
     * @return 파일 메타정보 (filePath, orgFileName, realFileName, fileExtension, fileSize, mimeType)
     */
    suspend fun uploadFileToStorage(
        fileType: String,
        filePart: FilePart,
        pathParams: Map<String, String>? = null
    ): BaseStoredFileInfo

    /**
     * 파일 스토리지 저장 (pathParams를 query parameter로 전달)
     */
    suspend fun uploadFileToStorageWithPathParams(
        fileType: String,
        filePart: FilePart,
        pathParams: Map<String, String>
    ): BaseStoredFileInfo

    /**
     * Step2: 그룹 DB 저장 (inner 엔드포인트 호출, JWT 불필요)
     * @return attachedFileGroupId
     */
    suspend fun createOrAddToFileGroup(
        existingGrupId: String?,
        fileInfo: BaseStoredFileInfo,
        fileType: String,
        updater: String
    ): String

    /**
     * 그룹 파일 목록 조회
     */
    suspend fun getFilesByGroupId(grupId: String): List<BaseAttachedFileInfo>

    /**
     * 파일 soft delete (inner 엔드포인트 호출, JWT 불필요)
     */
    suspend fun deleteFile(fileId: String, updater: String)

    /**
     * 파일 다운로드 (inner 엔드포인트 호출)
     * @return Pair(orgFileName, bytes)
     */
    suspend fun downloadFile(fileId: String): Pair<String, ByteArray>

    suspend fun getFileByGroupIdAndType(groupId: String, type: AttachedFileType): AttachedFile?
}
