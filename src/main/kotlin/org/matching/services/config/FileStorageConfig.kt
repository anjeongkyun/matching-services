package org.matching.services.config

import org.matching.services.support.storage.FileStorageService
import org.matching.services.support.storage.LocalFileStorageService
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

/**
 * 파일 저장소 설정
 * 현재는 로컬 파일 시스템을 사용하지만, 추후 S3 등으로 교체 가능
 */
@Configuration
class FileStorageConfig {
    
    @Value("\${app.file-storage.type:local}")
    private lateinit var storageType: String
    
    /**
     * 파일 저장소 서비스 Bean 등록
     * storageType에 따라 다른 구현체를 사용할 수 있음
     */
    @Bean
    @Primary
    fun fileStorageService(
        localFileStorageService: LocalFileStorageService
    ): FileStorageService {
        return when (storageType.lowercase()) {
            "local" -> localFileStorageService
            "s3" -> {
                // 추후 S3FileStorageService 구현 시 여기에 추가
                // s3FileStorageService
                localFileStorageService // 임시로 로컬 사용
            }
            else -> {
                throw IllegalArgumentException("지원하지 않는 파일 저장소 타입: $storageType")
            }
        }
    }
}