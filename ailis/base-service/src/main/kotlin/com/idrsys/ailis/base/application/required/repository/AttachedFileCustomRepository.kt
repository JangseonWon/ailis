package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.domain.model.AttachedFile
import kotlinx.coroutines.flow.Flow

interface AttachedFileCustomRepository {
    suspend fun save(attachedFile: AttachedFile): AttachedFile
    suspend fun findById(id: String): AttachedFile?
    suspend fun findByIds(ids: List<String>): List<AttachedFile>
    suspend fun findByAttachedGroupId(attachedGroupId: String): List<AttachedFile>
    suspend fun deleteById(id: String)
}
