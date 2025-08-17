package org.matching.services.service

import org.matching.services.domain.Beach
import org.matching.services.repository.BeachRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 해수욕장 관련 비즈니스 로직 서비스
 */
@Service
@Transactional(readOnly = true)
class BeachService(
    private val beachRepository: BeachRepository
) {
    
    private val logger = LoggerFactory.getLogger(BeachService::class.java)
    
    /**
     * 활성화된 모든 해수욕장 조회
     */
    fun getAllActiveBeaches(): List<Beach> {
        return beachRepository.findByIsActiveTrue()
    }
    
    /**
     * 해수욕장 ID로 조회
     */
    fun getBeachById(beachId: Long): Beach {
        return beachRepository.findById(beachId)
            .orElseThrow { IllegalArgumentException("해수욕장을 찾을 수 없습니다: $beachId") }
    }
    
    /**
     * 해수욕장 이름으로 조회
     */
    fun getBeachByName(name: String): Beach? {
        return beachRepository.findByName(name).orElse(null)
    }
    
    /**
     * 지역별 해수욕장 목록 조회
     */
    fun getBeachesByRegion(region: String): List<Beach> {
        return beachRepository.findByRegionAndIsActiveTrue(region)
    }
    
    /**
     * 활성화된 프로필이 있는 해수욕장 목록 조회
     * 현재 사용자들이 있는 해수욕장만 반환
     */
    fun getBeachesWithActiveProfiles(): List<Beach> {
        return beachRepository.findBeachesWithActiveProfiles()
    }
    
    /**
     * 위치 기반 주변 해수욕장 검색
     */
    fun getNearbyBeaches(latitude: Double, longitude: Double, radiusKm: Double = 50.0): List<Beach> {
        return beachRepository.findBeachesWithinRadius(latitude, longitude, radiusKm)
    }
    
    /**
     * 각 해수욕장별 활성 프로필 수와 함께 조회
     */
    fun getBeachesWithProfileCounts(): List<BeachWithProfileCount> {
        val results = beachRepository.findBeachesWithProfileCounts()
        return results.map { row ->
            BeachWithProfileCount(
                beachId = row[0] as Long,
                beachName = row[1] as String,
                profileCount = (row[2] as Number).toLong()
            )
        }
    }
    
    /**
     * 기본 해수욕장 데이터 초기화
     * 애플리케이션 시작 시 기본 데이터가 없으면 생성
     */
    @Transactional
    fun initializeDefaultBeaches() {
        if (beachRepository.count() == 0L) {
            val defaultBeaches = Beach.getDefaultBeaches()
            beachRepository.saveAll(defaultBeaches)
            logger.info("기본 해수욕장 데이터 초기화 완료: {}개", defaultBeaches.size)
        }
    }
    
    /**
     * 해수욕장별 활성 프로필 수 조회
     */
    fun getActiveProfileCountByBeach(beach: Beach): Long {
        return beachRepository.findById(beach.id)
            .map { it.profiles.count { profile -> profile.isValid() }.toLong() }
            .orElse(0L)
    }
}

/**
 * 해수욕장과 프로필 수를 함께 담는 데이터 클래스
 */
data class BeachWithProfileCount(
    val beachId: Long,
    val beachName: String,
    val profileCount: Long
)