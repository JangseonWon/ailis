package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.attachedfile.AttachedFileCreateCommand
import com.idrsys.ailis.base.application.required.repository.AttachedFileCustomRepository
import com.idrsys.ailis.base.application.usecase.AttachedFileUseCase
import com.idrsys.ailis.base.domain.enums.AttachedFileType
import com.idrsys.ailis.base.domain.model.AttachedFile
import com.idrsys.reactive.upload.AttachedFileDto
import com.idrsys.reactive.upload.FileUploadException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional(readOnly = true)
class AttachedFileService(private val attachedFileRepository: AttachedFileCustomRepository) : AttachedFileUseCase {
    override suspend fun getAttachedFile(id: String): AttachedFile = attachedFileRepository.findById(id) ?: throw IllegalArgumentException("대상파일이 존재하지 않습니다.")

    override suspend fun getAttachedFileListByIds(ids: List<String>): List<AttachedFile> =
        attachedFileRepository.findByIds(ids)

    @Transactional(readOnly = false)
    override suspend fun saveAttachedFiles(attachedFiles: List<AttachedFileCreateCommand>, creator: String): String {
        val now = LocalDateTime.now()
        val newAttachedFileGroupId = UUID.randomUUID().toString()

        attachedFiles.map {
            val attachedFile = AttachedFile(
                attachedFileGroupId = newAttachedFileGroupId,
                fileType = AttachedFileType.valueOf(it.uploadType),
                filePath = it.filePath ?: throw FileUploadException("File Upload가 실패하였습니다."),
                fileName = it.realFileName ?: throw FileUploadException("File Upload가 실패하였습니다."),
                orgFileName = it.orgFileName,
                fileExtension = it.fileExtension,
                fileSize = it.fileSize,
                mimeType = it.mimeType,
                useYn = it.useYn,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )

            attachedFileRepository.save(attachedFile)
        }

        return newAttachedFileGroupId
    }

    @Transactional(readOnly = false)
    override suspend fun deleteAttachedFile(id: String, updater: String) {
        attachedFileRepository.findById(id)
            ?.run {
                val delAttachedFile = this.copy(useYn = false, updater = updater, updateDtime = LocalDateTime.now())
                attachedFileRepository.save(delAttachedFile)
            }
    }
}
