package org.matching.services.repository

import org.matching.services.domain.Interest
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
 * 관심 표현 데이터 접근 인터페이스
 */
@Repository
interface InterestRepository : JpaRepository<Interest, Long> {
    /**
     * 특정 사용자가 특정 프로필에 표현한 관심 조회
     */
    fun findByFromUserAndTargetProfileAndIsActiveTrue(
        fromUser: User,
        targetProfile: Profile,
    ): Optional<Interest>

    /**
     * 특정 사용자가 특정 사용자에게 표현한 관심 조회
     */
    fun findByFromUserAndToUserAndIsActiveTrue(
        fromUser: User,
        toUser: User,
    ): List<Interest>

    /**
     * 사용자가 표현한 모든 활성 관심 목록 조회
     */
    fun findByFromUserAndIsActiveTrueOrderByCreatedAtDesc(fromUser: User): List<Interest>

    /**
     * 사용자가 받은 모든 활성 관심 목록 조회 (페이징)
     */
    fun findByToUserAndIsActiveTrueOrderByCreatedAtDesc(
        toUser: User,
        pageable: Pageable,
    ): Page<Interest>

    /**
     * 특정 프로필에 대한 모든 활성 관심 목록 조회
     */
    fun findByTargetProfileAndIsActiveTrueOrderByCreatedAtDesc(targetProfile: Profile): List<Interest>

    /**
     * 상호 관심 여부 확인
     * A가 B에게 관심을 표현했고, B도 A에게 관심을 표현했는지 확인
     */
    @Query(
        """
        SELECT COUNT(i) > 0 FROM Interest i 
        WHERE i.fromUser = :userA 
        AND i.toUser = :userB 
        AND i.isActive = true
        AND EXISTS (
            SELECT 1 FROM Interest i2 
            WHERE i2.fromUser = :userB 
            AND i2.toUser = :userA 
            AND i2.isActive = true
        )
    """,
    )
    fun existsMutualInterest(
        userA: User,
        userB: User,
    ): Boolean

    /**
     * 상호 관심 목록 조회
     * 서로 관심을 표현한 사용자들의 목록
     */
    @Query(
        """
        SELECT i FROM Interest i 
        WHERE i.fromUser = :user 
        AND i.isActive = true
        AND EXISTS (
            SELECT 1 FROM Interest i2 
            WHERE i2.fromUser = i.toUser 
            AND i2.toUser = :user 
            AND i2.isActive = true
        )
        ORDER BY i.createdAt DESC
    """,
    )
    fun findMutualInterests(
        user: User,
        pageable: Pageable,
    ): Page<Interest>

    /**
     * 사용자가 표현한 관심 수 조회
     */
    fun countByFromUserAndIsActiveTrue(fromUser: User): Long

    /**
     * 사용자가 받은 관심 수 조회
     */
    fun countByToUserAndIsActiveTrue(toUser: User): Long

    /**
     * 특정 프로필에 대한 관심 수 조회
     */
    fun countByTargetProfileAndIsActiveTrue(targetProfile: Profile): Long

    /**
     * 중복 관심 표현 존재 여부 확인
     */
    fun existsByFromUserAndTargetProfileAndIsActiveTrue(
        fromUser: User,
        targetProfile: Profile,
    ): Boolean

    /**
     * 특정 기간 내의 관심 표현 조회
     */
    @Query(
        """
        SELECT i FROM Interest i 
        WHERE i.createdAt >= :startTime 
        AND i.createdAt <= :endTime
        AND i.isActive = true
        ORDER BY i.createdAt DESC
    """,
    )
    fun findInterestsByDateRange(
        startTime: LocalDateTime,
        endTime: LocalDateTime,
        pageable: Pageable,
    ): Page<Interest>

    /**
     * 만료된 프로필에 대한 관심 표현들을 비활성화
     */
    @Modifying
    @Query(
        """
        UPDATE Interest i 
        SET i.isActive = false, i.updatedAt = CURRENT_TIMESTAMP
        WHERE i.isActive = true 
        AND (i.targetProfile.isActive = false OR i.targetProfile.expiresAt <= CURRENT_TIMESTAMP)
    """,
    )
    fun deactivateInterestsForExpiredProfiles(): Int

    /**
     * 특정 사용자의 모든 관심 표현 비활성화
     */
    @Modifying
    @Query(
        """
        UPDATE Interest i 
        SET i.isActive = false, i.updatedAt = CURRENT_TIMESTAMP
        WHERE (i.fromUser = :user OR i.toUser = :user) 
        AND i.isActive = true
    """,
    )
    fun deactivateAllInterestsByUser(user: User): Int

    /**
     * 인기 있는 사용자 조회 (받은 관심이 많은 순)
     */
    @Query(
        """
        SELECT i.toUser, COUNT(i) as interestCount
        FROM Interest i 
        JOIN i.targetProfile p
        WHERE i.isActive = true 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        AND i.createdAt >= :since
        GROUP BY i.toUser 
        ORDER BY COUNT(i) DESC
    """,
    )
    fun findPopularUsersByInterests(
        since: LocalDateTime,
        pageable: Pageable,
    ): Page<Array<Any>>

    /**
     * 특정 관심 타입별 통계 조회
     */
    @Query(
        """
        SELECT i.interestType, COUNT(i) 
        FROM Interest i 
        WHERE i.isActive = true 
        AND i.createdAt >= :since
        GROUP BY i.interestType
    """,
    )
    fun getInterestStatsByType(since: LocalDateTime): List<Array<Any>>
}
