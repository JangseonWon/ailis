package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.attachedfile.AttachedFileGroupCreateCommand
import com.idrsys.ailis.base.application.dto.response.AttachedFileAddUserResponse
import com.idrsys.ailis.base.application.dto.response.AttachedFileGroupResponse
import com.idrsys.ailis.base.domain.enums.AttachedFileType
import com.idrsys.ailis.base.domain.model.AttachedFile
import com.idrsys.reactive.upload.AttachedFileDto
import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.codec.multipart.FilePart

interface AttachedFileUseCase {
    suspend fun uploadAttachedFile(fileType: AttachedFileType, file: FilePart, pathParams: Map<String, String>?): AttachedFileDto
    suspend fun getAttachedFile(id: String): AttachedFile

    suspend fun getAttachedFileListByIds(ids: List<String>): List<AttachedFile>

    suspend fun getAttachedFilesByGroupId(groupId: String): List<AttachedFileAddUserResponse>

    suspend fun getAttachedFileByGroupIdAndType(groupId: String, type: AttachedFileType): AttachedFile

    suspend fun getAttachedFilesByGroupList(groupList: List<String>): List<AttachedFileGroupResponse>

    suspend fun downloadFile(id: String): Pair<AttachedFile, Flow<DataBuffer>>

    suspend fun downloadImage(id: String): Pair<AttachedFile, Flow<DataBuffer>>

    suspend fun downloadByGroupId(groupId: String): Pair<AttachedFile, Flow<DataBuffer>>

    suspend fun saveAttachedFiles(request: AttachedFileGroupCreateCommand, creator: String): String

    suspend fun deleteAttachedFile(id: String, updater: String)

    suspend fun logicallyDeleteAttachedFileGroup(groupId: String)
}
