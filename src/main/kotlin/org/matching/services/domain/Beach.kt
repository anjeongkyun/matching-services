package org.matching.services.domain

import jakarta.persistence.*

/**
 * 해수욕장 엔티티
 * 한국 주요 해수욕장 정보를 관리
 */
@Entity
@Table(name = "beaches")
class Beach(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    /**
     * 해수욕장 이름 (예: 속초해수욕장, 양양해수욕장, 대천해수욕장)
     */
    @Column(name = "name", nullable = false, unique = true)
    val name: String,
    /**
     * 해수욕장 지역 (예: 강원도, 충청남도)
     */
    @Column(name = "region", nullable = false)
    val region: String,
    /**
     * 위도 (GPS 좌표)
     */
    @Column(name = "latitude", nullable = false)
    val latitude: Double,
    /**
     * 경도 (GPS 좌표)
     */
    @Column(name = "longitude", nullable = false)
    val longitude: Double,
    /**
     * 해수욕장 설명
     */
    @Column(name = "description")
    val description: String? = null,
    /**
     * 활성화 여부 (시즌 오프 등으로 비활성화 가능)
     */
    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,
) : BaseEntity() {
    /**
     * 이 해수욕장에 등록된 프로필 목록
     */
    @OneToMany(mappedBy = "beach", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val profiles: MutableList<Profile> = mutableListOf()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Beach) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Beach(id=$id, name='$name', region='$region')"

    companion object {
        /**
         * 한국 주요 해수욕장 기본 데이터
         */
        fun getDefaultBeaches(): List<Beach> =
            listOf(
                Beach(name = "속초해수욕장", region = "강원도", latitude = 38.2070, longitude = 128.5918, description = "강원도 속초시의 대표 해수욕장"),
                Beach(name = "양양해수욕장", region = "강원도", latitude = 38.0754, longitude = 128.6190, description = "서핑으로 유명한 강원도 양양군 해수욕장"),
                Beach(name = "대천해수욕장", region = "충청남도", latitude = 36.3134, longitude = 126.4855, description = "서해안 최대 규모의 해수욕장"),
                Beach(name = "해운대해수욕장", region = "부산광역시", latitude = 35.1587, longitude = 129.1604, description = "부산의 대표 해수욕장"),
                Beach(name = "광안리해수욕장", region = "부산광역시", latitude = 35.1532, longitude = 129.1186, description = "광안대교 야경으로 유명한 부산 해수욕장"),
                Beach(name = "을왕리해수욕장", region = "인천광역시", latitude = 37.4456, longitude = 126.3618, description = "인천 중구 용유도의 해수욕장"),
                Beach(name = "망상해수욕장", region = "강원도", latitude = 37.5905, longitude = 129.0450, description = "강원도 동해시의 가족형 해수욕장"),
                Beach(name = "경포해수욕장", region = "강원도", latitude = 37.7983, longitude = 128.9086, description = "강릉시의 대표 해수욕장"),
                Beach(name = "제주 협재해수욕장", region = "제주특별자치도", latitude = 33.3939, longitude = 126.2393, description = "제주도 서쪽의 에메랄드빛 바다"),
                Beach(name = "제주 김녕해수욕장", region = "제주특별자치도", latitude = 33.5567, longitude = 126.7585, description = "제주도 동쪽의 한적한 해수욕장"),
            )
    }
}
