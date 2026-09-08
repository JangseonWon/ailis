package com.idrsys.ailis.fotst.application.required.external

import com.idrsys.ailis.fotst.application.dto.response.inner.AttachedFileGroupResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseAttachedFileResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseDepartmentResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseHolyYearResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseUserAutoCompleteResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseUserResponse

interface BaseServicePort {
    suspend fun getUser(userId: String?): BaseUserResponse?
    suspend fun getUserAutoCompleteList(creatorNm: String?): List<BaseUserAutoCompleteResponse>?
    suspend fun getDepartmentsByIds(deptCds: List<String>): List<BaseDepartmentResponse>?
    suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse?
    suspend fun getAttachedFilesByGroupId(groupId: String): List<BaseAttachedFileResponse>?
    suspend fun getAttachedFilesByGroupList(groupList: List<String>): List<AttachedFileGroupResponse>?
    suspend fun downloadFile(attachedFileId: String): ByteArray
    suspend fun logicallyDeleteAttachedFileGroup(groupId: String)
    suspend fun getHolyYears(years: List<Int>): List<BaseHolyYearResponse>
}
