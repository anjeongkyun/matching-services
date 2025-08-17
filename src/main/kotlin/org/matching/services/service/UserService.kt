package org.matching.services.service

import org.matching.services.domain.User
import org.matching.services.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 사용자 관련 비즈니스 로직 서비스
 */
@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository
) {
    
    private val logger = LoggerFactory.getLogger(UserService::class.java)
    
    /**
     * 사용자 ID로 조회
     */
    fun getUserById(userId: Long): User {
        return userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("사용자를 찾을 수 없습니다: $userId") }
    }
    
    /**
     * 카카오 ID로 사용자 조회
     */
    fun getUserByKakaoId(kakaoId: String): User? {
        return userRepository.findByKakaoId(kakaoId).orElse(null)
    }
    
    /**
     * 닉네임으로 사용자 조회
     */
    fun getUserByNickname(nickname: String): User? {
        return userRepository.findByNickname(nickname).orElse(null)
    }
    
    /**
     * 활성화된 모든 사용자 조회
     */
    fun getAllActiveUsers(): List<User> {
        return userRepository.findByIsActiveTrue()
    }
    
    /**
     * 활성화된 프로필을 가진 사용자 목록 조회
     */
    fun getUsersWithActiveProfiles(): List<User> {
        return userRepository.findUsersWithActiveProfiles()
    }
    
    /**
     * 특정 해수욕장에 활성화된 프로필을 가진 사용자 수 조회
     */
    fun countUsersWithActiveProfilesAtBeach(beachId: Long): Long {
        return userRepository.countUsersWithActiveProfilesAtBeach(beachId)
    }
    
    /**
     * 사용자 계정 비활성화
     */
    @Transactional
    fun deactivateUser(userId: Long): Boolean {
        val user = userRepository.findById(userId).orElse(null) ?: return false
        
        user.isActive = false
        userRepository.save(user)
        
        logger.info("사용자 계정 비활성화: ID={}, 닉네임={}", userId, user.nickname)
        return true
    }
    
    /**
     * 사용자 계정 활성화
     */
    @Transactional
    fun activateUser(userId: Long): Boolean {
        val user = userRepository.findById(userId).orElse(null) ?: return false
        
        user.isActive = true
        userRepository.save(user)
        
        logger.info("사용자 계정 활성화: ID={}, 닉네임={}", userId, user.nickname)
        return true
    }
    
    /**
     * 사용자 존재 여부 확인
     */
    fun existsByKakaoId(kakaoId: String): Boolean {
        return userRepository.existsByKakaoId(kakaoId)
    }
    
    /**
     * 닉네임 존재 여부 확인
     */
    fun existsByNickname(nickname: String): Boolean {
        return userRepository.existsByNickname(nickname)
    }
    
    /**
     * 사용자의 현재 상태 확인
     */
    fun getUserStatus(user: User): UserStatus {
        val activeProfileCount = user.profiles.count { it.isValid() }
        val totalInterestsReceived = user.receivedInterests.count { it.isActive }
        val totalInterestsExpressed = user.expressedInterests.count { it.isActive }
        
        return UserStatus(
            user = user,
            activeProfileCount = activeProfileCount,
            totalInterestsReceived = totalInterestsReceived,
            totalInterestsExpressed = totalInterestsExpressed,
            isActive = user.isActive
        )
    }
}

/**
 * 사용자 상태 정보를 담는 데이터 클래스
 */
data class UserStatus(
    val user: User,
    val activeProfileCount: Int,
    val totalInterestsReceived: Int,
    val totalInterestsExpressed: Int,
    val isActive: Boolean
)