package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.response.AttachedFileAddUserResponse
import com.idrsys.ailis.fobase.application.dto.response.AttachedFileGroupResponse
import com.idrsys.ailis.fobase.application.usecase.AttachedFileUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.nio.charset.StandardCharsets

@RestController
@RequestMapping("/api/inner/attachments")
@Tag(name = "AttachedFileInnerController", description = "내부용 첨부파일 Controller")
class AttachedFileInnerController(
    private val attachedFileUseCase: AttachedFileUseCase,
) {
    @GetMapping("/by-groupid/{groupId}")
    @Operation(summary = "getAttachedFilesByGroupId", description = "내부용 첨부파일그룹 ID로 파일 목록 조회")
    @Parameter(name = "groupId", description = "첨부파일 Group ID", `in` = ParameterIn.PATH)
    suspend fun getAttachedFilesByGroupId(@PathVariable("groupId") groupId: String): ResponseEntity<List<AttachedFileAddUserResponse>> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFilesByGroupId(groupId))

    @GetMapping("/group-list")
    @Operation(summary = "getAttachedFilesByGroupId", description = "내부용 첨부파일그룹 ID 리스트로 파일 목록 조회")
    suspend fun getAttachedFilesByGroupList(
        @RequestParam("groupList") groupList: List<String>
    ): ResponseEntity<List<AttachedFileGroupResponse>> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFilesByGroupList(groupList))

    @GetMapping("/download/{id}")
    @Operation(summary = "downloadFile", description = "내부용 첨부파일 다운로드")
    @Parameter(name = "id", description = "첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun downloadFile(@PathVariable("id") id: String): ResponseEntity<Flow<DataBuffer>> {
        val (attachedFile, dataBufferFlow) = attachedFileUseCase.downloadFile(id)

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename(attachedFile.orgFileName, StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(dataBufferFlow)
    }

    @DeleteMapping("/groups/{groupId}")
    @Operation(summary = "logicallyDeleteAttachedFileGroup", description = "내부용 첨부파일그룹 논리적 삭제")
    @Parameter(name = "groupId", description = "첨부파일 Group ID", `in` = ParameterIn.PATH)
    suspend fun logicallyDeleteAttachedFileGroup(@PathVariable("groupId") groupId: String): ResponseEntity<Void> {
        attachedFileUseCase.logicallyDeleteAttachedFileGroup(groupId)
        return ResponseEntity.noContent().build()
    }
}
