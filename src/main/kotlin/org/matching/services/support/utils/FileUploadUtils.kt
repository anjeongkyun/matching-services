package org.matching.services.support.utils

import org.springframework.web.multipart.MultipartFile

/**
 * 파일 업로드 관련 유틸리티
 * 파일 검증, 타입 체크 등의 기능 제공
 */
object FileUploadUtils {
    
    /**
     * 허용되는 이미지 파일 확장자
     */
    private val ALLOWED_IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "webp")
    
    /**
     * 허용되는 이미지 MIME 타입
     */
    private val ALLOWED_IMAGE_MIME_TYPES = setOf(
        "image/jpeg", "image/png", "image/gif", "image/webp"
    )
    
    /**
     * 최대 파일 크기 (10MB)
     */
    private const val MAX_FILE_SIZE = 10 * 1024 * 1024L
    
    /**
     * 이미지 파일 여부 검사
     */
    fun isValidImageFile(file: MultipartFile): Boolean {
        if (file.isEmpty) return false
        
        // MIME 타입 검사
        val contentType = file.contentType
        if (contentType == null || !ALLOWED_IMAGE_MIME_TYPES.contains(contentType)) {
            return false
        }
        
        // 파일 확장자 검사
        val filename = file.originalFilename ?: return false
        val extension = getFileExtension(filename).lowercase()
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            return false
        }
        
        // 파일 크기 검사
        if (file.size > MAX_FILE_SIZE) {
            return false
        }
        
        return true
    }
    
    /**
     * 파일 크기 검사
     */
    fun isValidFileSize(file: MultipartFile): Boolean {
        return file.size <= MAX_FILE_SIZE
    }
    
    /**
     * 즉석 카메라 촬영 파일인지 검사
     * (현재는 간단한 검사만 수행, 추후 EXIF 데이터 등을 활용한 고도화 가능)
     */
    fun isInstantCameraFile(file: MultipartFile): Boolean {
        // 현재는 이미지 파일인지만 검사
        // 추후 EXIF 데이터에서 촬영 시각, GPS 정보 등을 확인하여 
        // 즉석 촬영 여부를 더 정확히 판단할 수 있음
        return isValidImageFile(file)
    }
    
    /**
     * 파일 확장자 추출
     */
    fun getFileExtension(filename: String): String {
        val lastDotIndex = filename.lastIndexOf('.')
        return if (lastDotIndex > 0 && lastDotIndex < filename.length - 1) {
            filename.substring(lastDotIndex + 1)
        } else {
            ""
        }
    }
    
    /**
     * 파일 크기를 사람이 읽기 쉬운 형태로 변환
     */
    fun formatFileSize(sizeInBytes: Long): String {
        return when {
            sizeInBytes < 1024 -> "${sizeInBytes}B"
            sizeInBytes < 1024 * 1024 -> String.format("%.1fKB", sizeInBytes / 1024.0)
            sizeInBytes < 1024 * 1024 * 1024 -> String.format("%.1fMB", sizeInBytes / (1024.0 * 1024.0))
            else -> String.format("%.1fGB", sizeInBytes / (1024.0 * 1024.0 * 1024.0))
        }
    }
    
    /**
     * 파일 업로드 검증 결과
     */
    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    ) {
        companion object {
            fun valid() = ValidationResult(true)
            fun invalid(message: String) = ValidationResult(false, message)
        }
    }
    
    /**
     * 종합적인 파일 업로드 검증
     */
    fun validateProfileImageFile(file: MultipartFile): ValidationResult {
        if (file.isEmpty) {
            return ValidationResult.invalid("파일이 선택되지 않았습니다")
        }
        
        if (!isValidFileSize(file)) {
            return ValidationResult.invalid("파일 크기가 너무 큽니다 (최대 ${formatFileSize(MAX_FILE_SIZE)})")
        }
        
        if (!isValidImageFile(file)) {
            return ValidationResult.invalid("지원하지 않는 파일 형식입니다 (JPG, PNG, GIF, WebP만 허용)")
        }
        
        if (!isInstantCameraFile(file)) {
            return ValidationResult.invalid("즉석 카메라로 촬영한 사진만 업로드 가능합니다")
        }
        
        return ValidationResult.valid()
    }
}