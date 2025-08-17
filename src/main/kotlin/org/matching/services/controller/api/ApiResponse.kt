package org.matching.services.controller.api

import com.fasterxml.jackson.annotation.JsonFormat
import org.matching.services.domain.Beach
import org.matching.services.domain.Profile
import org.matching.services.domain.User
import java.time.LocalDateTime

/**
 * 통일된 API 응답 형식
 */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    val timestamp: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun <T> success(message: String, data: T): ApiResponse<T> {
            return ApiResponse(success = true, message = message, data = data)
        }
        
        fun <T> error(message: String): ApiResponse<T> {
            return ApiResponse(success = false, message = message, data = null)
        }
    }
}

/**
 * 페이징된 응답 데이터
 */
data class PagedResponse<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val currentPage: Int,
    val size: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)

/**
 * 프로필 응답 데이터
 */
data class ProfileResponse(
    val id: Long,
    val userId: Long,
    val userNickname: String,
    val beachId: Long,
    val beachName: String,
    val imageUrl: String,
    val memo: String?,
    val interestCount: Int,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    val createdAt: LocalDateTime,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    val expiresAt: LocalDateTime,
    val isActive: Boolean
) {
    companion object {
        fun from(profile: Profile): ProfileResponse {
            return ProfileResponse(
                id = profile.id,
                userId = profile.user.id,
                userNickname = profile.user.nickname,
                beachId = profile.beach.id,
                beachName = profile.beach.name,
                imageUrl = "/files/${profile.imagePath}", // 실제 파일 서비스 URL로 변경 필요
                memo = profile.memo,
                interestCount = profile.getInterestCount(),
                createdAt = profile.createdAt,
                expiresAt = profile.expiresAt,
                isActive = profile.isActive
            )
        }
    }
}

/**
 * 사용자 응답 데이터
 */
data class UserResponse(
    val id: Long,
    val nickname: String,
    val isActive: Boolean,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    val createdAt: LocalDateTime
) {
    companion object {
        fun from(user: User): UserResponse {
            return UserResponse(
                id = user.id,
                nickname = user.nickname,
                isActive = user.isActive,
                createdAt = user.createdAt
            )
        }
    }
}

/**
 * 해수욕장 응답 데이터
 */
data class BeachResponse(
    val id: Long,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val description: String?,
    val profileCount: Long = 0,
    val isActive: Boolean
) {
    companion object {
        fun from(beach: Beach, profileCount: Long = 0): BeachResponse {
            return BeachResponse(
                id = beach.id,
                name = beach.name,
                region = beach.region,
                latitude = beach.latitude,
                longitude = beach.longitude,
                description = beach.description,
                profileCount = profileCount,
                isActive = beach.isActive
            )
        }
    }
}