package org.matching.services.domain

import jakarta.persistence.*

/**
 * 사용자 엔티티
 * 카카오 OAuth2 로그인을 통한 완전 익명 사용자 관리
 */
@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    /**
     * 카카오 OAuth2에서 제공하는 고유 사용자 ID
     * 개인정보는 저장하지 않고 식별용으로만 사용
     */
    @Column(name = "kakao_id", nullable = false, unique = true)
    val kakaoId: String,
    /**
     * 익명 랜덤 닉네임 (예: 파도321, 바다123)
     * 사용자 식별용으로만 사용하며 변경 불가
     */
    @Column(name = "nickname", nullable = false, unique = true)
    val nickname: String,
    /**
     * 계정 활성화 상태
     * 차단된 사용자는 false로 설정
     */
    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,
) : BaseEntity() {
    /**
     * 현재 활성화된 프로필 목록
     * 24시간 내에 등록된 프로필들만 포함
     */
    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val profiles: MutableList<Profile> = mutableListOf()

    /**
     * 다른 사용자에게 표현한 관심 목록
     */
    @OneToMany(mappedBy = "fromUser", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val expressedInterests: MutableList<Interest> = mutableListOf()

    /**
     * 다른 사용자로부터 받은 관심 목록
     */
    @OneToMany(mappedBy = "toUser", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val receivedInterests: MutableList<Interest> = mutableListOf()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is User) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "User(id=$id, nickname='$nickname', isActive=$isActive)"
}
