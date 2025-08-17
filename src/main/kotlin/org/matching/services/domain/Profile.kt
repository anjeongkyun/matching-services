package org.matching.services.domain

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * 사용자 프로필 엔티티
 * 즉석 카메라 촬영 사진만 허용하며 24시간 후 자동 만료
 */
@Entity
@Table(name = "profiles")
class Profile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    /**
     * 프로필 소유자
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,
    /**
     * 프로필이 등록된 해수욕장
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beach_id", nullable = false)
    val beach: Beach,
    /**
     * 프로필 이미지 파일 경로
     * 즉석 카메라로 촬영된 이미지만 허용
     */
    @Column(name = "image_path", nullable = false)
    val imagePath: String,
    /**
     * 원본 파일명 (사용자가 업로드한 파일명)
     */
    @Column(name = "original_filename")
    val originalFilename: String? = null,
    /**
     * 프로필 만료 시각 (등록 후 24시간)
     */
    @Column(name = "expires_at", nullable = false)
    val expiresAt: LocalDateTime,
    /**
     * 프로필 활성화 상태
     * 만료되거나 사용자가 삭제하면 false
     */
    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,
    /**
     * 프로필에 대한 간단한 메모 (선택사항)
     * 예: "해변에서 서핑 중!", "친구들과 함께~"
     */
    @Column(name = "memo", length = 100)
    val memo: String? = null,
) : BaseEntity() {
    /**
     * 이 프로필에 대해 다른 사용자들이 표현한 관심 목록
     */
    @OneToMany(mappedBy = "targetProfile", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val receivedInterests: MutableList<Interest> = mutableListOf()

    /**
     * 프로필이 만료되었는지 확인
     */
    fun isExpired(): Boolean = LocalDateTime.now().isAfter(expiresAt)

    /**
     * 프로필이 유효한지 확인 (활성화 상태이면서 만료되지 않음)
     */
    fun isValid(): Boolean = isActive && !isExpired()

    /**
     * 프로필을 비활성화 (소프트 삭제)
     */
    fun deactivate() {
        this.isActive = false
    }

    /**
     * 받은 관심 표현 수 계산
     */
    fun getInterestCount(): Int = receivedInterests.count { it.isActive }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Profile) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String =
        "Profile(id=$id, userId=${user.id}, beachName=${beach.name}, isActive=$isActive, expiresAt=$expiresAt)"

    companion object {
        /**
         * 새 프로필 생성 시 만료 시간 계산 (24시간 후)
         */
        fun calculateExpiryTime(): LocalDateTime = LocalDateTime.now().plusHours(24)

        /**
         * 프로필 생성 팩토리 메서드
         */
        fun create(
            user: User,
            beach: Beach,
            imagePath: String,
            originalFilename: String? = null,
            memo: String? = null,
        ): Profile =
            Profile(
                user = user,
                beach = beach,
                imagePath = imagePath,
                originalFilename = originalFilename,
                expiresAt = calculateExpiryTime(),
                memo = memo,
            )
    }
}
