package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.domain.model.AttachedFile

interface AttachedFileCustomRepository {
    suspend fun save(attachedFile: AttachedFile): AttachedFile
    suspend fun findById(id: String): AttachedFile?
    suspend fun findByIds(ids: List<String>): List<AttachedFile>
    suspend fun findByAttachedGroupId(attachedGroupId: String): List<AttachedFile>
    suspend fun findByAttachedGroupList(attachedGroupIdList: List<String>): List<AttachedFile>
    suspend fun findTopByAttachedGroupId(attachedGroupId: String): AttachedFile?
    suspend fun deleteById(id: String)
    suspend fun updateUseYnByAttachedGroupId(groupId: String, useYn: Boolean): Int
}
