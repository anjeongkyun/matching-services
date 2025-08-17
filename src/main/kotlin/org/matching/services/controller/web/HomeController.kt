package org.matching.services.controller.web

import org.matching.services.service.BeachService
import org.matching.services.service.ProfileService
import org.matching.services.service.UserService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

/**
 * 홈 및 메인 페이지 컨트롤러
 * 프로필 리스트와 해수욕장 선택 기능을 담당
 */
@Controller
class HomeController(
    private val profileService: ProfileService,
    private val beachService: BeachService,
    private val userService: UserService,
) {
    /**
     * 메인 홈 페이지 (프로필 리스트)
     */
    @GetMapping("/")
    fun home(
        @AuthenticationPrincipal oauth2User: OAuth2User?,
        @RequestParam(defaultValue = "all") beach: String,
        @RequestParam(defaultValue = "latest") sort: String,
        @RequestParam(defaultValue = "1") page: Int,
        model: Model,
    ): String {
        // 현재 사용자 정보 설정
//        oauth2User?.let { user ->
//            val currentUser = userService.getCurrentUserInfo(user)
//            model.addAttribute("currentUser", currentUser)
//        }
//
//        // 해수욕장 목록 조회
//        val beaches = beachService.getAllBeaches()
//        model.addAttribute("beaches", beaches)
//
//        // 현재 선택된 해수욕장 정보
//        val currentBeach = if (beach != "all") {
//            beachService.getBeachByCode(beach)
//        } else null
//        model.addAttribute("currentBeach", currentBeach)
//
//        // 프로필 목록 조회 (페이징 적용)
//        val profileRequest = mapOf(
//            "beach" to beach,
//            "sort" to sort,
//            "page" to page,
//            "size" to 20
//        )
//
//        val profilesResponse = profileService.getProfiles(profileRequest, oauth2User)
//        model.addAttribute("profiles", profilesResponse.profiles)
//        model.addAttribute("hasMore", profilesResponse.hasMore)
//        model.addAttribute("currentPage", page)
//
//        // 활성 사용자 수 통계
//        val activeUserCount = profileService.getActiveUserCount(beach)
//        model.addAttribute("activeUserCount", activeUserCount)
//
//        // 전체 사용자 수
//        val allUserCount = profileService.getAllActiveUserCount()
//        model.addAttribute("allUserCount", allUserCount)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "둘러보기")
//        model.addAttribute("currentPage", "home")
//        model.addAttribute("showStatusBar", true)
//        model.addAttribute("pageName", "userlist")

        return "userlist/list"
    }

    /**
     * 로그인 페이지
     */
    @GetMapping("/login")
    fun login(
        @RequestParam(required = false) error: String?,
        @RequestParam(required = false) logout: String?,
        model: Model,
    ): String {
        // 에러 메시지 처리
        error?.let {
            model.addAttribute("errorMessage", getLoginErrorMessage(it))
        }

        // 로그아웃 성공 메시지
        logout?.let {
            if (it == "success") {
                model.addAttribute("logoutSuccess", true)
            }
        }

        // 페이지 메타 정보
        model.addAttribute("pageTitle", "로그인")
        model.addAttribute("hideHeader", true)
        model.addAttribute("hideBottomNav", true)
        model.addAttribute("hideTrustBanner", false)

        return "auth/login"
    }

    /**
     * 접근 거부 페이지
     */
    @GetMapping("/access-denied")
    fun accessDenied(model: Model): String {
        model.addAttribute("pageTitle", "접근 거부")
        return "error/access-denied"
    }

    /**
     * 에러 페이지
     */
    @GetMapping("/error")
    fun error(model: Model): String {
        model.addAttribute("pageTitle", "오류")
        return "error/error"
    }

    /**
     * 서비스 이용약관 페이지
     */
    @GetMapping("/terms")
    fun terms(model: Model): String {
        model.addAttribute("pageTitle", "이용약관")
        model.addAttribute("showBackButton", true)
        return "legal/terms"
    }

    /**
     * 개인정보처리방침 페이지
     */
    @GetMapping("/privacy")
    fun privacy(model: Model): String {
        model.addAttribute("pageTitle", "개인정보처리방침")
        model.addAttribute("showBackButton", true)
        return "legal/privacy"
    }

    /**
     * 도움말 페이지
     */
    @GetMapping("/help")
    fun help(model: Model): String {
        model.addAttribute("pageTitle", "사용법 안내")
        model.addAttribute("showBackButton", true)
        return "help/help"
    }

    /**
     * 문의하기 페이지
     */
    @GetMapping("/contact")
    fun contact(model: Model): String {
        model.addAttribute("pageTitle", "문의하기")
        model.addAttribute("showBackButton", true)
        return "help/contact"
    }

    /**
     * 신고하기 페이지
     */
    @GetMapping("/report")
    fun report(model: Model): String {
        model.addAttribute("pageTitle", "신고하기")
        model.addAttribute("showBackButton", true)
        return "help/report"
    }

    /**
     * 로그인 에러 메시지 변환
     */
    private fun getLoginErrorMessage(error: String): String =
        when (error) {
            "access_denied" -> "로그인이 취소되었습니다."
            "server_error" -> "서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요."
            "temporarily_unavailable" -> "카카오 서비스가 일시적으로 이용할 수 없습니다."
            "invalid_request" -> "잘못된 요청입니다."
            "unauthorized_client" -> "인증되지 않은 클라이언트입니다."
            "unsupported_response_type" -> "지원하지 않는 응답 형식입니다."
            "invalid_scope" -> "잘못된 권한 범위입니다."
            else -> "로그인 중 오류가 발생했습니다."
        }
}

/**
 * 프로필 응답 데이터 클래스
 */
data class ProfilesResponse(
    val profiles: List<ProfileSummary>,
    val hasMore: Boolean,
    val totalCount: Int,
)

/**
 * 프로필 요약 정보 데이터 클래스
 */
data class ProfileSummary(
    val id: Long,
    val nickname: String,
    val beachName: String,
    val beachCode: String,
    val viewCount: Int,
    val interestCount: Int,
    val hasInterested: Boolean,
    val expiryTime: String,
    val imageUrl: String,
    val introduction: String?,
)

/**
 * 현재 사용자 정보 데이터 클래스
 */
data class CurrentUserInfo(
    val nickname: String,
    val hasActiveProfile: Boolean,
    val profileId: Long?,
    val profileExpiry: String?,
)
