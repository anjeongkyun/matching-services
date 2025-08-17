package org.matching.services.support.storage

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.IOException
import java.io.InputStream
import java.nio.file.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * 로컬 파일 시스템 저장소 구현체
 * 추후 AWS S3FileStorageService로 교체 가능
 */
@Service
class LocalFileStorageService(
    @Value("\${app.file-storage.local.path:./uploads}")
    private val basePath: String,
) : FileStorageService {
    private val logger = LoggerFactory.getLogger(LocalFileStorageService::class.java)
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    init {
        // 기본 저장 디렉토리 생성
        try {
            Files.createDirectories(Paths.get(basePath))
            Files.createDirectories(Paths.get(basePath, "profiles"))
            Files.createDirectories(Paths.get(basePath, "temp"))
            logger.info("파일 저장소 초기화 완료: {}", basePath)
        } catch (e: IOException) {
            logger.error("파일 저장소 초기화 실패: {}", basePath, e)
            throw FileStorageException.StorageFailure("저장소 초기화 실패", e)
        }
    }

    override fun store(
        file: MultipartFile,
        directory: String,
    ): String {
        if (file.isEmpty) {
            throw FileStorageException.InvalidFile("빈 파일은 저장할 수 없습니다")
        }

        val originalFilename = file.originalFilename
        if (originalFilename.isNullOrBlank()) {
            throw FileStorageException.InvalidFile("파일명이 없습니다")
        }

        // 안전한 파일명 생성
        val safeFilename = generateSafeFilename(originalFilename)
        val relativePath = Paths.get(directory, getCurrentDateDirectory(), safeFilename)
        val fullPath = Paths.get(basePath).resolve(relativePath)

        try {
            // 디렉토리 생성
            Files.createDirectories(fullPath.parent)

            // 파일 저장
            file.inputStream.use { inputStream ->
                Files.copy(inputStream, fullPath, StandardCopyOption.REPLACE_EXISTING)
            }

            logger.debug("파일 저장 완료: {}", fullPath)
            return relativePath.toString().replace("\\", "/") // 경로 구분자 통일
        } catch (e: IOException) {
            logger.error("파일 저장 실패: {}", fullPath, e)
            throw FileStorageException.StorageFailure("파일 저장 실패: ${e.message}", e)
        }
    }

    override fun store(
        inputStream: InputStream,
        filename: String,
        directory: String,
    ): String {
        val safeFilename = generateSafeFilename(filename)
        val relativePath = Paths.get(directory, getCurrentDateDirectory(), safeFilename)
        val fullPath = Paths.get(basePath).resolve(relativePath)

        try {
            Files.createDirectories(fullPath.parent)

            inputStream.use { input ->
                Files.copy(input, fullPath, StandardCopyOption.REPLACE_EXISTING)
            }

            logger.debug("파일 저장 완료: {}", fullPath)
            return relativePath.toString().replace("\\", "/")
        } catch (e: IOException) {
            logger.error("파일 저장 실패: {}", fullPath, e)
            throw FileStorageException.StorageFailure("파일 저장 실패: ${e.message}", e)
        }
    }

    override fun delete(filePath: String): Boolean {
        val fullPath = Paths.get(basePath).resolve(filePath)

        return try {
            val deleted = Files.deleteIfExists(fullPath)
            if (deleted) {
                logger.debug("파일 삭제 완료: {}", fullPath)
            } else {
                logger.debug("삭제할 파일이 존재하지 않음: {}", fullPath)
            }
            deleted
        } catch (e: IOException) {
            logger.error("파일 삭제 실패: {}", fullPath, e)
            throw FileStorageException.DeletionFailure(filePath, e)
        }
    }

    override fun exists(filePath: String): Boolean {
        val fullPath = Paths.get(basePath).resolve(filePath)
        return Files.exists(fullPath)
    }

    override fun getFileSize(filePath: String): Long {
        val fullPath = Paths.get(basePath).resolve(filePath)

        return try {
            if (Files.exists(fullPath)) {
                Files.size(fullPath)
            } else {
                -1
            }
        } catch (e: IOException) {
            logger.error("파일 크기 조회 실패: {}", fullPath, e)
            -1
        }
    }

    override fun getFileUrl(filePath: String): String {
        // 로컬 파일의 경우 상대 경로를 반환
        // 실제 서비스에서는 웹 서버를 통해 접근 가능한 URL로 변환
        return "/files/$filePath"
    }

    override fun cleanupTempFiles(olderThanHours: Int): Int {
        val tempDir = Paths.get(basePath, "temp")
        if (!Files.exists(tempDir)) {
            return 0
        }

        val cutoffTime = System.currentTimeMillis() - (olderThanHours * 60 * 60 * 1000)
        var deletedCount = 0

        try {
            Files.walk(tempDir).use { paths ->
                paths
                    .filter { Files.isRegularFile(it) }
                    .filter {
                        try {
                            Files.getLastModifiedTime(it).toMillis() < cutoffTime
                        } catch (e: IOException) {
                            false
                        }
                    }.forEach { path ->
                        try {
                            Files.delete(path)
                            deletedCount++
                            logger.debug("임시 파일 삭제: {}", path)
                        } catch (e: IOException) {
                            logger.warn("임시 파일 삭제 실패: {}", path, e)
                        }
                    }
            }
        } catch (e: IOException) {
            logger.error("임시 파일 정리 중 오류 발생", e)
        }

        logger.info("임시 파일 정리 완료: {}개 파일 삭제", deletedCount)
        return deletedCount
    }

    override fun deleteDirectory(directory: String): Int {
        val dirPath = Paths.get(basePath).resolve(directory)
        if (!Files.exists(dirPath)) {
            return 0
        }

        var deletedCount = 0

        try {
            Files.walk(dirPath).use { paths ->
                paths
                    .sorted(Comparator.reverseOrder()) // 파일부터 삭제하고 디렉토리 삭제
                    .forEach { path ->
                        try {
                            Files.delete(path)
                            if (Files.isRegularFile(path)) {
                                deletedCount++
                            }
                            logger.debug("파일/디렉토리 삭제: {}", path)
                        } catch (e: IOException) {
                            logger.warn("파일/디렉토리 삭제 실패: {}", path, e)
                        }
                    }
            }
        } catch (e: IOException) {
            logger.error("디렉토리 삭제 중 오류 발생: {}", dirPath, e)
        }

        logger.info("디렉토리 삭제 완료: {} ({}개 파일 삭제)", directory, deletedCount)
        return deletedCount
    }

    /**
     * 안전한 파일명 생성 (UUID + 확장자)
     */
    private fun generateSafeFilename(originalFilename: String): String {
        val extension = getFileExtension(originalFilename)
        val uuid = UUID.randomUUID().toString()
        return if (extension.isNotBlank()) {
            "$uuid.$extension"
        } else {
            uuid
        }
    }

    /**
     * 파일 확장자 추출
     */
    private fun getFileExtension(filename: String): String {
        val lastDotIndex = filename.lastIndexOf('.')
        return if (lastDotIndex > 0 && lastDotIndex < filename.length - 1) {
            filename.substring(lastDotIndex + 1).lowercase()
        } else {
            ""
        }
    }

    /**
     * 현재 날짜 기반 디렉토리명 생성 (예: 20231215)
     */
    private fun getCurrentDateDirectory(): String = LocalDateTime.now().format(dateTimeFormatter)
}
