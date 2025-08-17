package org.matching.services.repository

import org.matching.services.domain.Beach
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

/**
 * 해수욕장 데이터 접근 인터페이스
 */
@Repository
interface BeachRepository : JpaRepository<Beach, Long> {
    /**
     * 해수욕장 이름으로 조회
     */
    fun findByName(name: String): Optional<Beach>

    /**
     * 활성화된 해수욕장 목록 조회
     */
    fun findByIsActiveTrue(): List<Beach>

    /**
     * 지역별 해수욕장 목록 조회
     */
    fun findByRegionAndIsActiveTrue(region: String): List<Beach>

    /**
     * 해수욕장 이름 존재 여부 확인
     */
    fun existsByName(name: String): Boolean

    /**
     * 활성화된 프로필이 있는 해수욕장 목록 조회
     * 현재 사용자들이 있는 해수욕장만 반환
     */
    @Query(
        """
        SELECT DISTINCT b FROM Beach b 
        JOIN b.profiles p 
        WHERE b.isActive = true 
        AND p.isActive = true 
        AND p.expiresAt > CURRENT_TIMESTAMP
        ORDER BY b.name
    """,
    )
    fun findBeachesWithActiveProfiles(): List<Beach>

    /**
     * 특정 좌표 근처의 해수욕장 조회 (GPS 기반 검색)
     * 반경 내의 해수욕장을 거리 순으로 정렬
     */
    @Query(
        """
        SELECT b FROM Beach b 
        WHERE b.isActive = true 
        AND (
            6371 * acos(
                cos(radians(:latitude)) * cos(radians(b.latitude)) * 
                cos(radians(b.longitude) - radians(:longitude)) + 
                sin(radians(:latitude)) * sin(radians(b.latitude))
            )
        ) <= :radiusKm
        ORDER BY (
            6371 * acos(
                cos(radians(:latitude)) * cos(radians(b.latitude)) * 
                cos(radians(b.longitude) - radians(:longitude)) + 
                sin(radians(:latitude)) * sin(radians(b.latitude))
            )
        )
    """,
    )
    fun findBeachesWithinRadius(
        latitude: Double,
        longitude: Double,
        radiusKm: Double,
    ): List<Beach>

    /**
     * 각 해수욕장별 활성화된 프로필 수 조회
     */
    @Query(
        """
        SELECT b.id, b.name, COUNT(p) as profileCount
        FROM Beach b 
        LEFT JOIN b.profiles p ON (p.isActive = true AND p.expiresAt > CURRENT_TIMESTAMP)
        WHERE b.isActive = true 
        GROUP BY b.id, b.name 
        ORDER BY COUNT(p) DESC, b.name
    """,
    )
    fun findBeachesWithProfileCounts(): List<Array<Any>>
}
