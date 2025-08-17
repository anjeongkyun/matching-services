package org.matching.services.domain

import jakarta.persistence.*

/**
 * 관심 표현 엔티티
 * 사용자가 다른 사용자의 프로필에 "관심 있어요" 버튼을 누른 기록
 */
@Entity
@Table(
    name = "interests",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_interest_from_to_profile",
            columnNames = ["from_user_id", "to_user_id", "target_profile_id"],
        ),
    ],
)
class Interest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    /**
     * 관심을 표현한 사용자
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user_id", nullable = false)
    val fromUser: User,
    /**
     * 관심을 받은 사용자 (프로필 소유자)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_user_id", nullable = false)
    val toUser: User,
    /**
     * 관심을 표현한 대상 프로필
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_profile_id", nullable = false)
    val targetProfile: Profile,
    /**
     * 관심 표현 활성화 상태
     * 사용자가 관심을 취소하면 false로 설정 (소프트 삭제)
     */
    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,
    /**
     * 관심 표현 타입 (향후 확장용)
     * 현재는 LIKE만 사용하지만, SUPER_LIKE 등 추가 가능
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "interest_type", nullable = false)
    val interestType: InterestType = InterestType.LIKE,
) : BaseEntity() {
    /**
     * 관심 표현을 취소 (소프트 삭제)
     */
    fun cancel() {
        this.isActive = false
    }

    /**
     * 관심 표현을 다시 활성화
     */
    fun reactivate() {
        this.isActive = true
    }

    /**
     * 상호 관심인지 확인 (상대방도 나에게 관심을 표현했는지)
     */
    fun isMutual(): Boolean =
        toUser.expressedInterests.any { interest ->
            interest.toUser == this.fromUser &&
                interest.isActive &&
                interest.interestType == this.interestType
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Interest) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String =
        "Interest(id=$id, fromUser=${fromUser.nickname}, toUser=${toUser.nickname}, type=$interestType, isActive=$isActive)"

    companion object {
        /**
         * 관심 표현 생성 팩토리 메서드
         */
        fun create(
            fromUser: User,
            targetProfile: Profile,
            interestType: InterestType = InterestType.LIKE,
        ): Interest =
            Interest(
                fromUser = fromUser,
                toUser = targetProfile.user,
                targetProfile = targetProfile,
                interestType = interestType,
            )
    }
}

/**
 * 관심 표현 타입
 * 현재는 일반 LIKE만 사용하지만 향후 확장 가능
 */
enum class InterestType(
    val displayName: String,
) {
    LIKE("관심 있어요"),
    SUPER_LIKE("정말 관심 있어요"), // 향후 프리미엄 기능으로 확장 가능
}
