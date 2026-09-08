package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.attachedfile.AttachedFileGroupCreateCommand
import com.idrsys.ailis.fobase.application.dto.response.AttachedFileAddUserResponse
import com.idrsys.ailis.fobase.application.dto.response.AttachedFileGroupResponse
import com.idrsys.ailis.fobase.application.dto.response.AttachedFileResponse
import com.idrsys.ailis.fobase.application.usecase.AttachedFileUseCase
import com.idrsys.ailis.fobase.domain.enums.AttachedFileType
import com.idrsys.ailis.fobase.domain.model.AttachedFile
import com.idrsys.ailis.fobase.shared.util.resolveFileName
import com.idrsys.ailis.fobase.shared.vo.AuthenticationAdmin
import com.idrsys.reactive.upload.AttachedFileDto
import com.idrsys.web.annotation.JwtAuthorization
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
import org.springframework.http.codec.multipart.FilePart
import org.springframework.web.bind.annotation.*
import java.nio.charset.StandardCharsets

@RestController
@RequestMapping("/api/attachements")
@Tag(name = "AttachedFileController", description = "첨부파일 업로드 Controller")
class AttachedFileController(private val attachedFileUseCase: AttachedFileUseCase) {

    @PostMapping("/upload/{fileType}")
    @Operation(summary = "uploadAttachedFile", description = "첨부파일 upload")
    @Parameter(name = "fileType", description = "첨부파일 유형", `in` = ParameterIn.PATH)
    suspend fun uploadAttachedFile(
        @PathVariable("fileType") fileType: AttachedFileType,
        @RequestPart("file") @Parameter(description = "업로드 파일") file: FilePart,
        @Parameter(description = "동적 경로 파라미터 (예: tst_cd=LAB001)", hidden = true)
        @RequestParam(required = false) pathParams: Map<String, String>?
    ): ResponseEntity<AttachedFileDto> {
        val attachedFile = attachedFileUseCase.uploadAttachedFile(fileType, file, pathParams)
        return ResponseEntity.ok(attachedFile)
    }

    @PostMapping
    @Operation(summary = "saveAttachedFiles", description = "첨부파일 그룹 생성 (기존 파일 재사용 + 새 파일 추가)")
    suspend fun saveAttachedFiles(@RequestBody request: AttachedFileGroupCreateCommand, @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin): ResponseEntity<AttachedFileResponse> {
        val attachedFileGroupId = attachedFileUseCase.saveAttachedFiles(request, auth.adminId)
        return ResponseEntity.ok(AttachedFileResponse(attachedFileGroupId))
    }

    @GetMapping("/{id}")
    @Operation(summary = "getAttachedFile", description = "첨부파일 상세 조회")
    @Parameter(name = "id", description = "첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun getAttachedFile(@PathVariable("id") id: String): ResponseEntity<AttachedFile> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFile(id))

    @GetMapping("/byids")
    @Operation(summary = "getAttachedFileListByIds", description = "ids 첨부파일 목록 조회")
    @Parameter(name = "ids", description = "첨부파일 ID 리스트", `in` = ParameterIn.QUERY)
    suspend fun getAttachedFileListByIds(@RequestParam("ids") ids: List<String>): ResponseEntity<List<AttachedFile>> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFileListByIds(ids))

    @GetMapping("/by-groupid/{groupId}")
    @Operation(summary = "getAttachedFilesByGroupId", description = "첨부파일그룹아이디로 첨부파일 목록 조회")
    @Parameter(name = "groupId", description = "첨부파일 Group ID", `in` = ParameterIn.PATH)
    suspend fun getAttachedFilesByGroupId(@PathVariable("groupId") groupId: String): ResponseEntity<List<AttachedFileAddUserResponse>> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFilesByGroupId(groupId))

    @GetMapping("/image/{id}")
    @Operation(summary = "downloadImage", description = "이미지 첨부파일 다운로드")
    @Parameter(name = "id", description = "첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun downloadImage(
        @PathVariable("id") id: String,
    ): ResponseEntity<Flow<DataBuffer>> {
        val (attachedFile, dataBufferFlow) = attachedFileUseCase.downloadImage(id)

        val mediaType = when (attachedFile.fileExtension) {
            "png" -> MediaType.IMAGE_PNG
            "gif" -> MediaType.IMAGE_GIF
            "jpg", "jpeg" -> MediaType.IMAGE_JPEG
            else -> MediaType.APPLICATION_OCTET_STREAM
        }

        return ResponseEntity.ok()
            .contentType(mediaType)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline()
                    .filename(resolveFileName(attachedFile.orgFileName, attachedFile.fileExtension), StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(dataBufferFlow)
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "downloadFile", description = "첨부파일 다운로드")
    @Parameter(name = "id", description = "첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun downloadFile(
        @PathVariable("id") id: String,
    ): ResponseEntity<Flow<DataBuffer>> {
        val (attachedFile, dataBufferFlow) = attachedFileUseCase.downloadFile(id)

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename(resolveFileName(attachedFile.orgFileName, attachedFile.fileExtension), StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(dataBufferFlow)
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "deleteAttachedFile", description = "첨부파일 삭제")
    @Parameter(name = "id", description = "삭제 대상 첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun deleteAttachedFile(@PathVariable("id") id: String, @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin) {
        attachedFileUseCase.deleteAttachedFile(id, auth.adminId)
    }

    @GetMapping("/download/group/{groupId}")
    @Operation(summary = "downloadFileByGroupId", description = "그룹ID로 첨부파일 다운로드 (그룹 내 최신 파일 1개)")
    @Parameter(name = "groupId", description = "첨부파일 그룹 ID", `in` = ParameterIn.PATH)
    suspend fun downloadFileByGroupId(
        @PathVariable("groupId") groupId: String,
    ): ResponseEntity<Flow<DataBuffer>> {
        val (attachedFile, dataBufferFlow) = attachedFileUseCase.downloadByGroupId(groupId)

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename(resolveFileName(attachedFile.orgFileName, attachedFile.fileExtension), StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(dataBufferFlow)
    }

    @GetMapping("/download/group/{groupId}/zip")
    @Operation(summary = "downloadAllFilesByGroupId", description = "그룹ID로 모든 첨부파일을 ZIP으로 다운로드")
    suspend fun downloadAllFilesByGroupId(
        @PathVariable("groupId") groupId: String,
    ): ResponseEntity<ByteArray> {
        require(groupId.matches(Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"))) { "Invalid groupId" }
        val zipBytes = attachedFileUseCase.downloadAllByGroupId(groupId)

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/zip"))
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename("result_${groupId}.zip", StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(zipBytes)
    }

    @GetMapping("/group-list")
    @Operation(summary = "getAttachedFilesByGroupId", description = "내부용 첨부파일그룹 ID 리스트로 파일 목록 조회")
    suspend fun getAttachedFilesByGroupList(
        @RequestParam("groupList") groupList: List<String>
    ): ResponseEntity<List<AttachedFileGroupResponse>> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFilesByGroupList(groupList))
}

