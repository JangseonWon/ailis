package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.request.sms.SmsSendCommand
import com.idrsys.ailis.req.application.dto.response.inner.*
import java.time.LocalDate

interface BaseServicePort {
    suspend fun sendSms(command: SmsSendCommand)
    suspend fun getUser(userId: String?): BaseUserResponse?
    suspend fun getUsers(): List<BaseUserResponse>?
    suspend fun getUsersByIds(userIds: List<String>): List<BaseUserResponse>?
    suspend fun getUserAutoCompleteList(creatorNm: String?): List<BaseUserAutoCompleteResponse>?
    suspend fun getDepartments(): List<BaseDepartmentResponse>?
    suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse?
    suspend fun findDepartmentsByDeptTypeCd(deptTypeCd: String): List<BaseDepartmentResponse>?
    suspend fun getDepartmentsByIds(deptCds: List<String>): List<BaseDepartmentResponse>?
    suspend fun getChildrenSystemCodes(cateCds: List<String>): Map<String, List<BaseSysCodeResponse>>?
    suspend fun getAttachedFile(attachedFileId: String): BaseAttachedFileResponse?
    suspend fun getAttachedFilesByIds(ids: List<String>): List<BaseAttachedFileResponse>?
    suspend fun getAttachedFilesByGroupId(groupId: String): List<BaseAttachedFileResponse>?
    suspend fun getAttachedFilesByGroupList(groupList: List<String>): List<AttachedFileGroupResponse>?
    suspend fun downloadFile(attachedFileId: String): ByteArray
    suspend fun logicallyDeleteAttachedFileGroup(groupId: String)
    suspend fun getApprovalLine(userId: String, apprDocTypeCd: String): List<BaseApprovalLineResponse>?
    suspend fun getHolyYears(years: List<Int>): List<BaseHolyYearResponse>
    suspend fun isCtSyncEnabled(tableName: String, syncGroup: String): Boolean
}
