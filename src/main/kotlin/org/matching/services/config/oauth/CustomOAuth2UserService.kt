package org.matching.services.config.oauth

import org.matching.services.domain.User
import org.matching.services.repository.UserRepository
import org.matching.services.support.utils.NicknameGenerator
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 카카오 OAuth2 로그인 처리 서비스
 * 사용자 최초 로그인 시 자동으로 익명 계정을 생성
 */
@Service
class CustomOAuth2UserService(
    private val userRepository: UserRepository,
    private val nicknameGenerator: NicknameGenerator
) : DefaultOAuth2UserService() {
    
    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oauth2User = super.loadUser(userRequest)
        
        try {
            return processOAuth2User(userRequest, oauth2User)
        } catch (ex: Exception) {
            throw OAuth2AuthenticationProcessingException("OAuth2 사용자 정보 처리 중 오류가 발생했습니다", ex)
        }
    }
    
    private fun processOAuth2User(userRequest: OAuth2UserRequest, oauth2User: OAuth2User): OAuth2User {
        val userInfo = KakaoOAuth2UserInfo.from(oauth2User.attributes)
        
        // 기존 사용자 조회 또는 신규 생성
        val user = userRepository.findByKakaoId(userInfo.id)
            .orElseGet { createNewUser(userInfo) }
        
        // 비활성화된 사용자인 경우 에러 처리
        if (!user.isActive) {
            throw OAuth2AuthenticationProcessingException("비활성화된 계정입니다")
        }
        
        return CustomOAuth2User.create(user, oauth2User.attributes)
    }
    
    private fun createNewUser(userInfo: KakaoOAuth2UserInfo): User {
        // 중복되지 않는 랜덤 닉네임 생성
        val nickname = nicknameGenerator.generateUniqueNickname()
        
        val newUser = User(
            kakaoId = userInfo.id,
            nickname = nickname
        )
        
        return userRepository.save(newUser)
    }
}

/**
 * OAuth2 인증 처리 중 발생하는 예외
 */
class OAuth2AuthenticationProcessingException(
    message: String, 
    cause: Throwable? = null
) : RuntimeException(message, cause)