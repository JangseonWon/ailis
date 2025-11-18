package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.attachedfile.AttachedFileCreateCommand
import com.idrsys.ailis.base.domain.model.AttachedFile

interface AttachedFileUseCase {
    suspend fun getAttachedFile(id: String): AttachedFile

    suspend fun getAttachedFileListByIds(ids: List<String>): List<AttachedFile>

    suspend fun saveAttachedFiles(attachedFiles: List<AttachedFileCreateCommand>, creator: String): String

    suspend fun deleteAttachedFile(id: String, updater: String)
}
