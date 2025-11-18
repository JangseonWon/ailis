package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.attachedfile.AttachedFileCreateCommand
import com.idrsys.ailis.base.application.dto.response.AttachedFileResponse
import com.idrsys.ailis.base.application.usecase.AttachedFileUseCase
import com.idrsys.ailis.base.domain.enums.AttachedFileType
import com.idrsys.ailis.base.domain.model.AttachedFile
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.reactive.config.ReactiveUploadProperties
import com.idrsys.reactive.upload.AttachedFileDto
import com.idrsys.reactive.upload.ReactiveUploader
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
class AttachedFileController(private val uploader: ReactiveUploader, private val uploadConfig: ReactiveUploadProperties, private val attachedFileUseCase: AttachedFileUseCase) {

    @PostMapping("/upload/{fileType}")
    @Operation(summary = "uploadAttachedFile", description = "첨부파일 upload")
    @Parameter(name = "fileType", description = "첨부파일 유형", `in` = ParameterIn.PATH)
    suspend fun uploadAttachedFile(@PathVariable("fileType") fileType: AttachedFileType, @RequestPart("file") @Parameter(description = "업로드 파일") file: FilePart): ResponseEntity<AttachedFileDto> {
        val bucketName = if (fileType.isSecureBucket()) uploadConfig.s3.secureBucket ?: "" else uploadConfig.s3.bucket ?: ""
        val attachedFile = uploader.upload(file, fileType.toUploadType(bucketName, uploadConfig.subPaths[fileType.name] ?: ""))
        return ResponseEntity.ok(attachedFile)
    }

    @PostMapping
    suspend fun saveAttachedFiles(@RequestBody attachedFiles: List<AttachedFileCreateCommand>, @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin): ResponseEntity<AttachedFileResponse> {
        val attachedFileGroupId = attachedFileUseCase.saveAttachedFiles(attachedFiles, auth.adminId)
        return ResponseEntity.ok(AttachedFileResponse(attachedFileGroupId))
    }

    @GetMapping("/{id}")
    @Operation(summary = "getAttachedFile", description = "첨부파일 상세 조회")
    @Parameter(name = "id", description = "첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun getAttachedFile(@PathVariable("id") id: String): ResponseEntity<AttachedFile> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFile(id))

    @GetMapping("/byids")
    @Operation(summary = "getAttachedFileListByIds", description = "ids 첨부파일 목록 조회")
    @Parameter(name = "ids", description = "첨부파일 ID 리스트", `in` = ParameterIn.PATH)
    suspend fun getAttachedFileListByIds(@RequestParam("ids") ids: List<String>): ResponseEntity<List<AttachedFile>> =
        ResponseEntity.ok(attachedFileUseCase.getAttachedFileListByIds(ids))
//        attachedFileUseCase.getAttachedFileList(ids).run {
//            ResponseEntity.ok(this.map { mapper.toAttachedFileRespDto(it) })
//        }

    @GetMapping("/image/{id}")
    suspend fun downloadImage(
        @PathVariable("id") id: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<Flow<DataBuffer>> {
        val attachedFile = attachedFileUseCase.getAttachedFile(id)

        // 1. MediaType 결정
        val mediaType = when (attachedFile.fileExtension) {
            "png" -> MediaType.IMAGE_PNG
            "gif" -> MediaType.IMAGE_GIF
            "jpg", "jpeg" -> MediaType.IMAGE_JPEG
            else -> MediaType.APPLICATION_OCTET_STREAM
        }

        // 2. Bucket 이름 결정
        val bucketName = if (attachedFile.fileType.isSecureBucket()) {
            uploadConfig.s3.secureBucket
        } else {
            uploadConfig.s3.bucket
        } ?: ""

        // 3. 전체 경로 구성
        val fullPath = buildString {
            append(uploadConfig.uploadRoot)
            append(attachedFile.filePath)
            append("/")
            append(attachedFile.fileName)
        }

        // 4. Reactive 스트리밍 다운로드
        val dataBufferFlow = uploader.getObject(fullPath, bucketName)

        // 5. ResponseEntity 반환
        return ResponseEntity.ok()
            .contentType(mediaType)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline()
                    .filename(attachedFile.orgFileName, StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(dataBufferFlow)
    }

    @GetMapping("/download/{id}")
    suspend fun downloadFile(
        @PathVariable("id") id: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<Flow<DataBuffer>> {
        val attachedFile = attachedFileUseCase.getAttachedFile(id)

        // 1. Bucket 이름 결정
        val bucketName = if (attachedFile.fileType.isSecureBucket() == true) {
            uploadConfig.s3.secureBucket
        } else {
            uploadConfig.s3.bucket
        } ?: ""

        // 2. 전체 경로 구성
        val fullPath = buildString {
            append(uploadConfig.uploadRoot)
            append(attachedFile.filePath)
            append("/")
            append(attachedFile.fileName)
        }

        // 3. Reactive 스트리밍 다운로드
        val dataBufferFlow = uploader.getObject(fullPath, bucketName)

        // 4. ResponseEntity 반환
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

    @DeleteMapping("/{id}")
    @Operation(summary = "deleteAttachedFile", description = "첨부파일 삭제")
    @Parameter(name = "id", description = "삭제 대상 첨부파일 ID", `in` = ParameterIn.PATH)
    suspend fun deleteAttachedFile(@PathVariable("id") id: String, @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin) {
        attachedFileUseCase.deleteAttachedFile(id, auth.adminId)
    }
}
