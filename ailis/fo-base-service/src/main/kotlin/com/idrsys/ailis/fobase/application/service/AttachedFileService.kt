package com.idrsys.ailis.fobase.application.service

import com.idrsys.ailis.fobase.application.dto.request.attachedfile.AttachedFileGroupCreateCommand
import com.idrsys.ailis.fobase.application.dto.response.AttachedFileAddUserResponse
import com.idrsys.ailis.fobase.application.dto.response.AttachedFileGroupResponse
import com.idrsys.ailis.fobase.application.required.repository.AttachedFileCustomRepository
import com.idrsys.ailis.fobase.application.usecase.AttachedFileUseCase
import com.idrsys.ailis.fobase.domain.enums.AttachedFileType
import com.idrsys.ailis.fobase.domain.model.AttachedFile
import com.idrsys.ailis.fobase.shared.exception.NotFoundException
import com.idrsys.ailis.fobase.shared.mapper.AttachedFileMapper
import com.idrsys.ailis.fobase.shared.util.resolveFileName
import com.idrsys.reactive.config.ReactiveUploadProperties
import com.idrsys.reactive.upload.AttachedFileDto
import com.idrsys.reactive.upload.ReactiveUploader
import kotlinx.coroutines.flow.Flow
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.codec.multipart.FilePart
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.*
import kotlin.io.path.Path
import kotlin.io.path.pathString

@Service
@Transactional(readOnly = false)
class AttachedFileService(
    private val attachedFileRepository: AttachedFileCustomRepository,
    private val attachedFileMapper: AttachedFileMapper,
    private val uploader: ReactiveUploader,
    private val uploadConfig: ReactiveUploadProperties,
    private val userService: UserService
) : AttachedFileUseCase {
    override suspend fun uploadAttachedFile(fileType: AttachedFileType, file: FilePart, pathParams: Map<String, String>?): AttachedFileDto {
        val bucketName = if (fileType.isSecureBucket()) uploadConfig.s3.secureBucket ?: "" else uploadConfig.s3.bucket ?: ""
        return uploader.upload(file, fileType.toUploadType(bucketName, uploadConfig.subPaths[fileType.name] ?: "", pathParams))
    }

    @Transactional(readOnly = true)
    override suspend fun getAttachedFile(id: String): AttachedFile = attachedFileRepository.findById(id) ?: throw NotFoundException("대상파일")

    @Transactional(readOnly = true)
    override suspend fun getAttachedFileListByIds(ids: List<String>): List<AttachedFile> =
        attachedFileRepository.findByIds(ids)

    @Transactional(readOnly = true)
    override suspend fun getAttachedFilesByGroupId(groupId: String): List<AttachedFileAddUserResponse> {
        val attachedFiles = attachedFileRepository.findByAttachedGroupId(groupId)

        if (attachedFiles.isEmpty()) {
            return emptyList()
        }

        val userIds = attachedFiles.map { it.creator }.toMutableSet()
        attachedFiles.map { it.updater }.toCollection(userIds)

        val userResponses = userService.getUsersByIds(userIds.toList())
        val userMap = userResponses.associate { it.userId to it.userNm }

        return attachedFiles.map { attachedFile ->
            attachedFileMapper.toAttachedFileAddUserResponse(
                attachedFile,
                userMap[attachedFile.creator] ?: attachedFile.creator,
                userMap[attachedFile.updater] ?: attachedFile.updater
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getAttachedFilesByGroupList(groupList: List<String>): List<AttachedFileGroupResponse> {
        val files = attachedFileRepository.findByAttachedGroupList(groupList)
        return files.groupBy { it.attachedFileGroupId }
            .map { (groupId, fileList) ->
                AttachedFileGroupResponse(
                    atchFileGrupId = groupId!!,
                    files = fileList.map {
                        attachedFileMapper.toPatientResponse(it)
                    }
                )
            }
    }

    @Transactional(readOnly = true)
    override suspend fun downloadFile(id: String): Pair<AttachedFile, Flow<DataBuffer>> {
        val attachedFile = getAttachedFile(id)
        val bucketName = if (attachedFile.fileType.isSecureBucket() == true) {
            uploadConfig.s3.secureBucket
        } else {
            uploadConfig.s3.bucket
        } ?: ""
        val fullPath = buildSecureFilePath(
            uploadConfig.uploadRoot,
            attachedFile.filePath,
            attachedFile.fileName
        )
        val dataBufferFlow = uploader.getObject(fullPath.pathString, bucketName)
        return Pair(attachedFile, dataBufferFlow)
    }

    @Transactional(readOnly = true)
    override suspend fun downloadImage(id: String): Pair<AttachedFile, Flow<DataBuffer>> {
        val attachedFile = getAttachedFile(id)
        val bucketName = if (attachedFile.fileType.isSecureBucket()) {
            uploadConfig.s3.secureBucket
        } else {
            uploadConfig.s3.bucket
        } ?: ""
        val fullPath = buildSecureFilePath(
            uploadConfig.uploadRoot,
            attachedFile.filePath,
            attachedFile.fileName
        )
        val dataBufferFlow = uploader.getObject(fullPath.pathString, bucketName)
        return Pair(attachedFile, dataBufferFlow)
    }

    @Transactional(readOnly = true)
    override suspend fun downloadByGroupId(groupId: String): Pair<AttachedFile, Flow<DataBuffer>> {
        val attachedFile = attachedFileRepository.findTopByAttachedGroupId(groupId)
            ?: throw NoSuchElementException("No file found for group ID: $groupId")

        // 1. Bucket 이름 결정
        val bucketName = if (attachedFile.fileType.isSecureBucket() == true) {
            uploadConfig.s3.secureBucket
        } else {
            uploadConfig.s3.bucket
        } ?: ""

        // 2. 전체 경로 구성
        val fullPath = buildSecureFilePath(
            uploadConfig.uploadRoot,
            attachedFile.filePath,
            attachedFile.fileName
        )

        // 3. Reactive 스트리밍 다운로드
        val dataBufferFlow = uploader.getObject(fullPath.pathString, bucketName)

        return Pair(attachedFile, dataBufferFlow)
    }

    @Transactional(readOnly = true)
    override suspend fun downloadAllByGroupId(groupId: String): ByteArray {
        val files = attachedFileRepository.findByAttachedGroupId(groupId)
        if (files.isEmpty()) throw NoSuchElementException("No files found for group ID: $groupId")

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            for (file in files) {
                val bucketName = if (file.fileType.isSecureBucket() == true) {
                    uploadConfig.s3.secureBucket
                } else {
                    uploadConfig.s3.bucket
                } ?: ""
                val fullPath = buildSecureFilePath(uploadConfig.uploadRoot, file.filePath, file.fileName)

                val dataFlow = uploader.getObject(fullPath.pathString, bucketName)
                val fileBytes = ByteArrayOutputStream().also { buf ->
                    dataFlow.collect { buffer ->
                        val bytes = ByteArray(buffer.readableByteCount())
                        buffer.read(bytes)
                        buf.write(bytes)
                    }
                }.toByteArray()

                zos.putNextEntry(ZipEntry(resolveFileName(file.orgFileName, file.fileExtension)))
                zos.write(fileBytes)
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    override suspend fun saveAttachedFiles(request: AttachedFileGroupCreateCommand, creator: String): String {
        val now = LocalDateTime.now()
//        val newAttachedFileGroupId = UUID.randomUUID().toString()

        // 1. 기존 파일 재사용 (새 그룹 ID로 복사)
        val newAttachedFileGroupId = if (request.attachedFileGroupId.isNullOrBlank()) {
            // 신규 파일그룹 생성
            UUID.randomUUID().toString()
        } else {
            // 기존 파일그룹에 신규 파일들 추가
            val existingFiles = attachedFileRepository.findByAttachedGroupId(request.attachedFileGroupId)

            // 요청된 파일 ID가 모두 존재하는지 검증
            require(existingFiles.isNotEmpty()) {
                "존재하지 않는 파일 그룹입니다. 요청: ${request.attachedFileGroupId}"
            }

            request.attachedFileGroupId
        }

        // 2. 새 파일 저장
        request.newFiles.forEach { command ->
            val newFile = AttachedFile(
                attachedFileGroupId = newAttachedFileGroupId,
                fileType = AttachedFileType.valueOf(command.uploadType),
                additionalInfoCd = command.additionalInfoCd,
                filePath = command.filePath,
                fileName = command.realFileName,
                orgFileName = command.orgFileName,
                fileExtension = command.fileExtension,
                fileSize = command.fileSize,
                mimeType = command.mimeType,
                useYn = command.useYn,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
            attachedFileRepository.save(newFile)
        }

        return newAttachedFileGroupId
    }

    override suspend fun deleteAttachedFile(id: String, updater: String) {
        attachedFileRepository.findById(id)
            ?.run {
                val delAttachedFile = this.copy(useYn = false, updater = updater, updateDtime = LocalDateTime.now())
                attachedFileRepository.save(delAttachedFile)
            }
    }

    @Transactional
    override suspend fun logicallyDeleteAttachedFileGroup(groupId: String) {
        attachedFileRepository.updateUseYnByAttachedGroupId(groupId, false)
    }

    /**
     * 안전한 파일 경로를 구성합니다.
     * Path Traversal 공격을 방어하기 위해 경로를 정규화하고 검증합니다.
     *
     * @param basePath 업로드 루트 경로
     * @param filePath 하위 디렉토리 경로
     * @param fileName 파일명
     * @return 정규화되고 검증된 전체 파일 경로
     * @throws IllegalArgumentException Path Traversal 공격이 감지된 경우
     */
    private fun buildSecureFilePath(
        basePath: String,
        filePath: String,
        fileName: String
    ): Path {
        val base = Path(basePath).normalize().toAbsolutePath()

        val normalizedFilePath = filePath
            .replace('\\', '/')
            .trim()

        require(normalizedFilePath.isNotBlank()) {
            "Invalid file path: filePath is blank"
        }

        require(normalizedFilePath.startsWith("/")) {
            "Invalid file path: filePath must start with '/'"
        }

        val pathSegments = normalizedFilePath
            .split('/')
            .filter { it.isNotBlank() }

        require(pathSegments.none { it == "." || it == ".." }) {
            "Invalid file path: illegal path segment in $filePath"
        }

        val safeFileName = fileName
            .replace('\\', '/')
            .substringAfterLast('/')
            .trim()

        require(safeFileName.isNotBlank() && safeFileName != "." && safeFileName != "..") {
            "Invalid file name: $fileName"
        }

        val fullPath = pathSegments
            .fold(base) { acc, segment -> acc.resolve(segment) }
            .resolve(safeFileName)
            .normalize()

        require(fullPath.startsWith(base)) {
            "Invalid file path: path traversal detected for file $fileName"
        }

        return fullPath
    }
}
