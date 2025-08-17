package org.matching.services.config.oauth

/**
 * 카카오 OAuth2 사용자 정보를 담는 데이터 클래스
 * 개인정보는 저장하지 않고 식별에 필요한 최소한의 정보만 사용
 */
data class KakaoOAuth2UserInfo(
    /**
     * 카카오에서 제공하는 고유 사용자 ID
     */
    val id: String,
    
    /**
     * 카카오 닉네임 (참고용으로만 사용, 저장하지 않음)
     * 우리 서비스에서는 랜덤 닉네임을 자체 생성
     */
    val nickname: String? = null
) {
    companion object {
        /**
         * OAuth2User에서 카카오 사용자 정보 추출
         */
        fun from(attributes: Map<String, Any>): KakaoOAuth2UserInfo {
            val id = attributes["id"]?.toString() 
                ?: throw IllegalArgumentException("카카오 사용자 ID를 찾을 수 없습니다")
            
            // 카카오 계정 정보에서 닉네임 추출 (참고용)
            val kakaoAccount = attributes["kakao_account"] as? Map<String, Any>
            val profile = kakaoAccount?.get("profile") as? Map<String, Any>
            val nickname = profile?.get("nickname") as? String
            
            return KakaoOAuth2UserInfo(
                id = id,
                nickname = nickname
            )
        }
    }
}