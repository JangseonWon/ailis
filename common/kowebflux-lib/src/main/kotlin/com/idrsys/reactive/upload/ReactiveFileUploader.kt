package com.idrsys.reactive.upload

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.core.io.buffer.DefaultDataBufferFactory
import org.springframework.http.codec.multipart.FilePart
import reactor.core.publisher.Flux
import java.io.File
import java.nio.file.Path
import java.nio.file.Paths
import com.github.f4b6a3.uuid.UuidCreator
import java.util.*

/**
 * 로컬 파일시스템 기반 Reactive 파일 업로더 구현체
 *
 * @param uploadRoot 업로드 루트 경로
 */
class ReactiveFileUploader(
    private val uploadRoot: String
) : ReactiveUploader {

    private val logger = LoggerFactory.getLogger(ReactiveFileUploader::class.java)

    override suspend fun upload(filePart: FilePart, uploadType: UploadType): AttachedFileDto {
        return try {
            val savePath = uploadRoot + uploadType.savedPath

            // 1. 업로드 폴더 없으면 생성
            checkUploadFolder(savePath)
            logger.debug("파일업로드 ===== 폴더 체크완료")

            // 2. 파일 저장
            val saveFileName = saveFile(savePath, filePart)
            logger.debug("파일업로드 ===== 저장파일명 : {}", saveFileName)

            // 3. DTO 생성
            val originalFileName = filePart.filename()
            val fileExtension = extractFileExtension(originalFileName)
            val filePath = uploadType.savedPath
            val fullPath = Paths.get(savePath, saveFileName)
            val fileSize = getFileSize(fullPath)

            AttachedFileDto(
                uploadType = uploadType,
                filePath = filePath,
                orgFileName = originalFileName,
                realFileName = saveFileName,
                fileExtension = fileExtension,
                fileSize = fileSize,
                mimeType = filePart.headers().contentType?.toString(),
                useYn = true
            )
        } catch (ex: Exception) {
            logger.error("파일 업로드 실패: ${filePart.filename()}", ex)
            throw FileUploadException("파일 업로드 실패: ${filePart.filename()}", ex)
        }
    }

    override suspend fun deleteFile(dto: AttachedFileDto): Boolean {
        return try {
            val fullPath = "${dto.filePath}/${dto.realFileName}"
            val file = File(uploadRoot + fullPath)

            if (checkFileExists(file)) {
                withContext(Dispatchers.IO) {
                    file.delete()
                }
            } else {
                logger.warn("삭제할 파일이 존재하지 않습니다: $fullPath")
                false
            }
        } catch (ex: Exception) {
            logger.error("파일 삭제 실패: ${dto.realFileName}", ex)
            throw FileDeleteException("파일 삭제 실패: ${dto.realFileName}", ex)
        }
    }

    override suspend fun getObject(fullPath: String, bucketName: String): Flow<DataBuffer> {
        // Dispatchers.IO를 사용하여 blocking 파일 I/O를 별도 스레드 풀에서 처리
        // Kubernetes 환경에서 CPU limit과 무관하게 64개 스레드 보장
        return withContext(Dispatchers.IO) {
            val file = File(fullPath)

            if (!checkFileExists(file)) {
                throw FileNotFoundException("파일이 존재하지 않습니다: $fullPath")
            }

            try {
                val path = file.toPath()
                val dataBufferFactory = DefaultDataBufferFactory()

                // DataBufferUtils.read를 사용하여 파일을 Flux<DataBuffer>로 읽고 Flow로 변환
                val flux: Flux<DataBuffer> = DataBufferUtils.read(path, dataBufferFactory, 4096)

                // Flux를 Flow로 변환
                flux.asFlow()
            } catch (ex: Exception) {
                logger.error("파일 읽기 실패: $fullPath", ex)
                throw FileReadException("파일 읽기 실패: $fullPath", ex)
            }
        }
    }

    /**
     * 업로드 폴더 체크 및 생성
     */
    private suspend fun checkUploadFolder(folder: String) = withContext(Dispatchers.IO) {
        val folderFile = File(folder)
        if (!folderFile.exists()) {
            folderFile.mkdirs()
        }
    }

    /**
     * 파일 저장
     *
     * @param folder 저장할 폴더 경로
     * @param filePart 업로드된 파일 Part
     * @return 저장된 파일명 (UUID 기반 고유 파일명)
     */
    private suspend fun saveFile(folder: String, filePart: FilePart): String {
        checkUploadFolder(folder)

        val originalFileName = filePart.filename()
        val uniqueFileName = makeUniqueFileName(folder, originalFileName)
        val savePath = Paths.get(folder, uniqueFileName)

        // FilePart.transferTo는 Mono<Void>를 반환하므로 awaitSingleOrNull로 완료 대기
        filePart.transferTo(savePath).awaitSingleOrNull()

        return uniqueFileName
    }

    /**
     * 고유 파일명 생성 (UUID 기반)
     *
     * @param serverPath 서버 경로
     * @param fileName 원본 파일명
     * @return 고유 파일명
     */
    private suspend fun makeUniqueFileName(serverPath: String, fileName: String): String {
        val extension = extractFileExtension(fileName)
        val extensionWithDot = if (extension.isNullOrEmpty()) "" else ".$extension"

        var uniqueFileName: String
        var exists: Boolean

        do {
            uniqueFileName = UuidCreator.getTimeOrderedEpoch().toString()
            val fullPath = File(serverPath, uniqueFileName + extensionWithDot)
            exists = checkFileExists(fullPath)
        } while (exists)

        return uniqueFileName + extensionWithDot
    }

    /**
     * 파일 확장자 추출
     */
    private fun extractFileExtension(fileName: String): String? {
        val extIdx = fileName.lastIndexOf('.')
        return if (extIdx >= 0 && (extIdx + 1) < fileName.length) {
            fileName.substring(extIdx + 1)
        } else {
            null
        }
    }

    /**
     * 파일 존재 여부 확인
     * Blocking I/O이므로 Dispatchers.IO에서 실행
     */
    private suspend fun checkFileExists(file: File): Boolean = withContext(Dispatchers.IO) {
        file.exists()
    }

    /**
     * 파일 크기 조회
     */
    private suspend fun getFileSize(path: Path): Long = withContext(Dispatchers.IO) {
        path.toFile().length()
    }
}
