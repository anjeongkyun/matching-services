package org.matching.services.repository

import org.matching.services.domain.Beach
import org.matching.services.domain.Profile
import org.matching.services.domain.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

/**
 * 프로필 데이터 접근 인터페이스
 */
@Repository
interface ProfileRepository : JpaRepository<Profile, Long> {
    /**
     * 사용자의 활성화된 프로필 목록 조회
     */
    fun findByUserAndIsActiveTrueOrderByCreatedAtDesc(user: User): List<Profile>

    /**
     * 해수욕장별 활성화된 프로필 목록 조회 (페이징)
     */
    @Query(
        """
        SELECT p FROM Profile p 
        WHERE p.beach = :beach 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        ORDER BY p.createdAt DESC
    """,
    )
    fun findActiveProfilesByBeach(
        beach: Beach,
        pageable: Pageable,
    ): Page<Profile>

    /**
     * 특정 사용자를 제외한 해수욕장별 활성화된 프로필 목록 조회
     * 자신의 프로필은 제외하고 다른 사용자들의 프로필만 반환
     */
    @Query(
        """
        SELECT p FROM Profile p 
        WHERE p.beach = :beach 
        AND p.user != :excludeUser
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        ORDER BY p.createdAt DESC
    """,
    )
    fun findActiveProfilesByBeachExcludingUser(
        beach: Beach,
        excludeUser: User,
        pageable: Pageable,
    ): Page<Profile>

    /**
     * 만료된 프로필 목록 조회 (스케줄러에서 정리용)
     */
    @Query(
        """
        SELECT p FROM Profile p 
        WHERE p.isActive = true 
        AND p.expiresAt <= CURRENT_TIMESTAMP
    """,
    )
    fun findExpiredActiveProfiles(): List<Profile>

    /**
     * 특정 시간 이전에 생성된 비활성화된 프로필 목록 조회 (완전 삭제용)
     */
    fun findByIsActiveFalseAndCreatedAtBefore(cutoffTime: LocalDateTime): List<Profile>

    /**
     * 사용자의 현재 활성화된 프로필 수 조회
     */
    @Query(
        """
        SELECT COUNT(p) FROM Profile p 
        WHERE p.user = :user 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
    """,
    )
    fun countActiveProfilesByUser(user: User): Long

    /**
     * 특정 해수욕장의 활성화된 프로필 수 조회
     */
    @Query(
        """
        SELECT COUNT(p) FROM Profile p 
        WHERE p.beach = :beach 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
    """,
    )
    fun countActiveProfilesByBeach(beach: Beach): Long

    /**
     * 만료된 프로필들을 비활성화 (배치 업데이트)
     */
    @Modifying
    @Query(
        """
        UPDATE Profile p 
        SET p.isActive = false, p.updatedAt = CURRENT_TIMESTAMP
        WHERE p.isActive = true 
        AND p.expiresAt <= CURRENT_TIMESTAMP
    """,
    )
    fun deactivateExpiredProfiles(): Int

    /**
     * 특정 사용자의 모든 프로필 비활성화
     */
    @Modifying
    @Query(
        """
        UPDATE Profile p 
        SET p.isActive = false, p.updatedAt = CURRENT_TIMESTAMP
        WHERE p.user = :user 
        AND p.isActive = true
    """,
    )
    fun deactivateAllProfilesByUser(user: User): Int

    /**
     * 가장 인기 있는 프로필 조회 (관심 표현을 많이 받은 순)
     */
    @Query(
        """
        SELECT p FROM Profile p 
        LEFT JOIN p.receivedInterests i ON (i.isActive = true)
        WHERE p.beach = :beach 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        AND p.user != :excludeUser
        GROUP BY p 
        ORDER BY COUNT(i) DESC, p.createdAt DESC
    """,
    )
    fun findPopularProfilesByBeach(
        beach: Beach,
        excludeUser: User,
        pageable: Pageable,
    ): Page<Profile>

    /**
     * 최근 생성된 프로필 조회
     */
    @Query(
        """
        SELECT p FROM Profile p 
        WHERE p.beach = :beach 
        AND p.user != :excludeUser
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        AND p.createdAt >= :since
        ORDER BY p.createdAt DESC
    """,
    )
    fun findRecentProfilesByBeach(
        beach: Beach,
        excludeUser: User,
        since: LocalDateTime,
        pageable: Pageable,
    ): Page<Profile>
}
