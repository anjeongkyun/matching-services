package org.matching.services.support.storage

import org.springframework.web.multipart.MultipartFile
import java.io.InputStream

/**
 * 파일 저장소 서비스 인터페이스
 * 현재는 로컬 파일 시스템을 사용하지만, 추후 AWS S3로 쉽게 교체 가능하도록 추상화
 */
interface FileStorageService {
    /**
     * 파일 저장
     * @param file 업로드된 파일
     * @param directory 저장할 디렉토리 (예: "profiles", "temp")
     * @return 저장된 파일의 경로 또는 URL
     */
    fun store(
        file: MultipartFile,
        directory: String,
    ): String

    /**
     * 파일 저장 (InputStream 사용)
     * @param inputStream 파일 데이터 스트림
     * @param filename 저장할 파일명
     * @param directory 저장할 디렉토리
     * @return 저장된 파일의 경로 또는 URL
     */
    fun store(
        inputStream: InputStream,
        filename: String,
        directory: String,
    ): String

    /**
     * 파일 삭제
     * @param filePath 삭제할 파일 경로
     * @return 삭제 성공 여부
     */
    fun delete(filePath: String): Boolean

    /**
     * 파일 존재 여부 확인
     * @param filePath 확인할 파일 경로
     * @return 파일 존재 여부
     */
    fun exists(filePath: String): Boolean

    /**
     * 파일 크기 조회
     * @param filePath 파일 경로
     * @return 파일 크기 (바이트), 파일이 없으면 -1
     */
    fun getFileSize(filePath: String): Long

    /**
     * 파일 URL 생성
     * @param filePath 파일 경로
     * @return 접근 가능한 URL
     */
    fun getFileUrl(filePath: String): String

    /**
     * 임시 파일 정리
     * @param olderThanHours 몇 시간 이전의 임시 파일을 삭제할지
     * @return 삭제된 파일 수
     */
    fun cleanupTempFiles(olderThanHours: Int = 24): Int

    /**
     * 디렉토리 내 모든 파일 삭제
     * @param directory 삭제할 디렉토리
     * @return 삭제된 파일 수
     */
    fun deleteDirectory(directory: String): Int
}

/**
 * 파일 저장소 관련 예외
 */
sealed class FileStorageException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause) {
    class FileNotFound(
        filePath: String,
    ) : FileStorageException("파일을 찾을 수 없습니다: $filePath")

    class StorageFailure(
        message: String,
        cause: Throwable? = null,
    ) : FileStorageException("파일 저장에 실패했습니다: $message", cause)

    class DeletionFailure(
        filePath: String,
        cause: Throwable? = null,
    ) : FileStorageException("파일 삭제에 실패했습니다: $filePath", cause)

    class InvalidFile(
        message: String,
    ) : FileStorageException("유효하지 않은 파일입니다: $message")
}
