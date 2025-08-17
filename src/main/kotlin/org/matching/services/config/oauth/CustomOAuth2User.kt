package org.matching.services.config.oauth

import org.matching.services.domain.User
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.core.user.OAuth2User

/**
 * Spring Security OAuth2User 구현체
 * 인증된 사용자 정보를 담고 있음
 */
class CustomOAuth2User(
    private val user: User,
    private val attributes: Map<String, Any>
) : OAuth2User {
    
    override fun getName(): String = user.id.toString()
    
    override fun getAttributes(): Map<String, Any> = attributes
    
    override fun getAuthorities(): Collection<GrantedAuthority> {
        return listOf(SimpleGrantedAuthority("ROLE_USER"))
    }
    
    /**
     * 현재 로그인한 사용자 정보 반환
     */
    fun getUser(): User = user
    
    /**
     * 사용자 닉네임 반환
     */
    fun getNickname(): String = user.nickname
    
    /**
     * 사용자 ID 반환
     */
    fun getUserId(): Long = user.id
    
    companion object {
        fun create(user: User, attributes: Map<String, Any>): CustomOAuth2User {
            return CustomOAuth2User(user, attributes)
        }
    }
}