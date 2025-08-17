package org.matching.services.config.oauth

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component

/**
 * OAuth2 로그인 성공 시 처리 핸들러
 * 로그인 후 메인 페이지로 리다이렉트
 */
@Component
class OAuth2LoginSuccessHandler : SimpleUrlAuthenticationSuccessHandler() {
    private val logger = LoggerFactory.getLogger(OAuth2LoginSuccessHandler::class.java)

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication,
    ) {
        val oauth2User = authentication.principal as CustomOAuth2User
        val user = oauth2User.getUser()

//        logger.info("OAuth2 로그인 성공: 사용자 ID={}, 닉네임={}", user.id, user.nickname)

        // 세션에 사용자 정보 저장
        val session = request.session
        session.setAttribute("userId", user.id)
        session.setAttribute("userNickname", user.nickname)

        // 메인 페이지로 리다이렉트
        val targetUrl = determineTargetUrl(request, response, authentication)

        if (response.isCommitted) {
//            logger.debug("응답이 이미 커밋되었습니다. 리다이렉트할 수 없습니다: {}", targetUrl)
            return
        }

        clearAuthenticationAttributes(request)
        redirectStrategy.sendRedirect(request, response, targetUrl)
    }

    override fun determineTargetUrl(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication,
    ): String {
        // 로그인 성공 후 메인 페이지로 이동
        return "/main"
    }
}
