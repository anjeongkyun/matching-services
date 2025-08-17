package org.matching.services.service

import org.matching.services.domain.Beach
import org.matching.services.domain.Profile
import org.matching.services.domain.User
import org.matching.services.repository.ProfileRepository
import org.matching.services.support.storage.FileStorageService
import org.matching.services.support.utils.FileUploadUtils
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

/**
 * 프로필 관련 비즈니스 로직 서비스
 */
@Service
@Transactional(readOnly = true)
class ProfileService(
    private val profileRepository: ProfileRepository,
    private val fileStorageService: FileStorageService
) {
    
    private val logger = LoggerFactory.getLogger(ProfileService::class.java)
    
    companion object {
        private const val MAX_PROFILES_PER_USER = 3 // 사용자당 최대 프로필 수
        private const val PROFILE_DIRECTORY = "profiles"
    }
    
    /**
     * 프로필 등록
     * 즉석 카메라로 촬영한 이미지만 허용
     */
    @Transactional
    fun createProfile(
        user: User, 
        beach: Beach, 
        imageFile: MultipartFile, 
        memo: String? = null
    ): Profile {
        // 파일 검증
        val validationResult = FileUploadUtils.validateProfileImageFile(imageFile)
        if (!validationResult.isValid) {
            throw IllegalArgumentException(validationResult.errorMessage ?: "유효하지 않은 파일입니다")
        }
        
        // 사용자별 프로필 수 제한 확인
        val currentProfileCount = profileRepository.countActiveProfilesByUser(user)
        if (currentProfileCount >= MAX_PROFILES_PER_USER) {
            throw IllegalStateException("사용자당 최대 ${MAX_PROFILES_PER_USER}개의 프로필만 등록할 수 있습니다")
        }
        
        // 파일 저장
        val imagePath = try {
            fileStorageService.store(imageFile, PROFILE_DIRECTORY)
        } catch (e: Exception) {
            logger.error("프로필 이미지 저장 실패", e)
            throw IllegalStateException("이미지 저장에 실패했습니다")
        }
        
        // 프로필 생성
        val profile = Profile.create(
            user = user,
            beach = beach,
            imagePath = imagePath,
            originalFilename = imageFile.originalFilename,
            memo = memo
        )
        
        val savedProfile = profileRepository.save(profile)
        logger.info("프로필 등록 완료: 사용자={}, 해수욕장={}, ID={}", 
            user.nickname, beach.name, savedProfile.id)
        
        return savedProfile
    }
    
    /**
     * 프로필 조회 (ID로)
     */
    fun getProfileById(profileId: Long): Profile {
        return profileRepository.findById(profileId)
            .orElseThrow { IllegalArgumentException("프로필을 찾을 수 없습니다: $profileId") }
    }
    
    /**
     * 사용자의 활성 프로필 목록 조회
     */
    fun getActiveProfilesByUser(user: User): List<Profile> {
        return profileRepository.findByUserAndIsActiveTrueOrderByCreatedAtDesc(user)
            .filter { it.isValid() }
    }
    
    /**
     * 해수욕장별 활성 프로필 목록 조회 (페이징)
     * 자신의 프로필은 제외
     */
    fun getActiveProfilesByBeach(
        beach: Beach, 
        currentUser: User?, 
        pageable: Pageable
    ): Page<Profile> {
        return if (currentUser != null) {
            profileRepository.findActiveProfilesByBeachExcludingUser(beach, currentUser, pageable)
        } else {
            profileRepository.findActiveProfilesByBeach(beach, pageable)
        }
    }
    
    /**
     * 인기 프로필 조회 (관심 표현을 많이 받은 순)
     */
    fun getPopularProfilesByBeach(
        beach: Beach, 
        currentUser: User, 
        pageable: Pageable
    ): Page<Profile> {
        return profileRepository.findPopularProfilesByBeach(beach, currentUser, pageable)
    }
    
    /**
     * 최근 등록된 프로필 조회
     */
    fun getRecentProfilesByBeach(
        beach: Beach, 
        currentUser: User, 
        hoursAgo: Long = 6, 
        pageable: Pageable
    ): Page<Profile> {
        val since = LocalDateTime.now().minusHours(hoursAgo)
        return profileRepository.findRecentProfilesByBeach(beach, currentUser, since, pageable)
    }
    
    /**
     * 프로필 삭제 (사용자 요청)
     */
    @Transactional
    fun deleteProfile(profileId: Long, user: User): Boolean {
        val profile = profileRepository.findById(profileId).orElse(null) ?: return false
        
        // 프로필 소유자 확인
        if (profile.user.id != user.id) {
            throw IllegalArgumentException("본인의 프로필만 삭제할 수 있습니다")
        }
        
        // 프로필 비활성화 (소프트 삭제)
        profile.deactivate()
        profileRepository.save(profile)
        
        // 파일 삭제 (비동기로 처리하거나 스케줄러에서 일괄 처리 가능)
        try {
            fileStorageService.delete(profile.imagePath)
        } catch (e: Exception) {
            logger.warn("프로필 이미지 파일 삭제 실패: {}", profile.imagePath, e)
        }
        
        logger.info("프로필 삭제 완료: ID={}, 사용자={}", profileId, user.nickname)
        return true
    }
    
    /**
     * 만료된 프로필 정리 (스케줄러에서 호출)
     */
    @Transactional
    fun cleanupExpiredProfiles(): Int {
        val expiredProfiles = profileRepository.findExpiredActiveProfiles()
        
        if (expiredProfiles.isEmpty()) {
            return 0
        }
        
        // 만료된 프로필들을 비활성화
        val deactivatedCount = profileRepository.deactivateExpiredProfiles()
        
        // 파일 삭제는 별도로 처리 (실패해도 프로필 비활성화는 유지)
        expiredProfiles.forEach { profile ->
            try {
                fileStorageService.delete(profile.imagePath)
            } catch (e: Exception) {
                logger.warn("만료된 프로필 이미지 파일 삭제 실패: {}", profile.imagePath, e)
            }
        }
        
        logger.info("만료된 프로필 정리 완료: {}개", deactivatedCount)
        return deactivatedCount
    }
    
    /**
     * 사용자의 모든 프로필 비활성화
     */
    @Transactional
    fun deactivateAllProfilesByUser(user: User): Int {
        val profiles = getActiveProfilesByUser(user)
        val deactivatedCount = profileRepository.deactivateAllProfilesByUser(user)
        
        // 파일들 삭제
        profiles.forEach { profile ->
            try {
                fileStorageService.delete(profile.imagePath)
            } catch (e: Exception) {
                logger.warn("프로필 이미지 파일 삭제 실패: {}", profile.imagePath, e)
            }
        }
        
        logger.info("사용자의 모든 프로필 비활성화 완료: 사용자={}, {}개", user.nickname, deactivatedCount)
        return deactivatedCount
    }
    
    /**
     * 프로필 조회 권한 확인
     */
    fun canViewProfile(profile: Profile, currentUser: User?): Boolean {
        // 비활성화되었거나 만료된 프로필은 볼 수 없음
        if (!profile.isValid()) return false
        
        // 본인 프로필은 항상 볼 수 있음
        if (currentUser != null && profile.user.id == currentUser.id) return true
        
        // 로그인한 사용자만 다른 사용자의 프로필을 볼 수 있음
        return currentUser != null
    }
    
    /**
     * 프로필 수정 권한 확인
     */
    fun canEditProfile(profile: Profile, currentUser: User?): Boolean {
        return currentUser != null && profile.user.id == currentUser.id && profile.isValid()
    }
}