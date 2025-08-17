package org.matching.services.repository

import org.matching.services.domain.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

/**
 * 사용자 데이터 접근 인터페이스
 */
@Repository
interface UserRepository : JpaRepository<User, Long> {
    
    /**
     * 카카오 ID로 사용자 조회
     */
    fun findByKakaoId(kakaoId: String): Optional<User>
    
    /**
     * 닉네임으로 사용자 조회
     */
    fun findByNickname(nickname: String): Optional<User>
    
    /**
     * 활성화된 사용자 목록 조회
     */
    fun findByIsActiveTrue(): List<User>
    
    /**
     * 카카오 ID 존재 여부 확인
     */
    fun existsByKakaoId(kakaoId: String): Boolean
    
    /**
     * 닉네임 존재 여부 확인 (랜덤 닉네임 생성 시 중복 체크용)
     */
    fun existsByNickname(nickname: String): Boolean
    
    /**
     * 활성화된 프로필을 가진 사용자 목록 조회
     * 현재 유효한 프로필이 있는 사용자들만 반환
     */
    @Query("""
        SELECT DISTINCT u FROM User u 
        JOIN u.profiles p 
        WHERE u.isActive = true 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
    """)
    fun findUsersWithActiveProfiles(): List<User>
    
    /**
     * 특정 해수욕장에 활성화된 프로필을 가진 사용자 수 조회
     */
    @Query("""
        SELECT COUNT(DISTINCT u) FROM User u 
        JOIN u.profiles p 
        WHERE u.isActive = true 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        AND p.beach.id = :beachId
    """)
    fun countUsersWithActiveProfilesAtBeach(beachId: Long): Long
}