// package org.matching.services.controller.web
//
// import org.matching.services.service.UserService
// import org.springframework.security.core.annotation.AuthenticationPrincipal
// import org.springframework.security.oauth2.core.user.OAuth2User
// import org.springframework.stereotype.Controller
// import org.springframework.ui.Model
// import org.springframework.web.bind.annotation.GetMapping
// import org.springframework.web.bind.annotation.RequestMapping
//
// /**
// * 설정 및 기타 페이지 컨트롤러
// * 사용자 설정, 도움말, 정보 페이지를 담당
// */
// @Controller
// @RequestMapping("/settings")
// class SettingsController(
//    private val userService: UserService
// ) {
//
//    /**
//     * 설정 메인 페이지
//     */
//    @GetMapping
//    fun settings(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 사용자 설정 정보 조회
//        val userSettings = userService.getUserSettings(oauth2User)
//        model.addAttribute("userSettings", userSettings)
//
//        // 앱 정보
//        val appInfo = getAppInfo()
//        model.addAttribute("appInfo", appInfo)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "설정")
//        model.addAttribute("currentPage", "settings")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings")
//
//        return "settings/settings"
//    }
//
//    /**
//     * 알림 설정 페이지
//     */
//    @GetMapping("/notifications")
//    fun notifications(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 알림 설정 조회
//        val notificationSettings = userService.getNotificationSettings(oauth2User)
//        model.addAttribute("notificationSettings", notificationSettings)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "알림 설정")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings-notifications")
//
//        return "settings/notifications"
//    }
//
//    /**
//     * 개인정보 관리 페이지
//     */
//    @GetMapping("/privacy")
//    fun privacy(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 개인정보 설정 조회
//        val privacySettings = userService.getPrivacySettings(oauth2User)
//        model.addAttribute("privacySettings", privacySettings)
//
//        // 데이터 사용 통계
//        val dataUsage = userService.getDataUsageStats(oauth2User)
//        model.addAttribute("dataUsage", dataUsage)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "개인정보 관리")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings-privacy")
//
//        return "settings/privacy"
//    }
//
//    /**
//     * 계정 관리 페이지
//     */
//    @GetMapping("/account")
//    fun account(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 계정 정보 조회
//        val accountInfo = userService.getAccountInfo(oauth2User)
//        model.addAttribute("accountInfo", accountInfo)
//
//        // 로그인 이력 (최근 5개)
//        val loginHistory = userService.getRecentLoginHistory(oauth2User, 5)
//        model.addAttribute("loginHistory", loginHistory)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "계정 관리")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings-account")
//
//        return "settings/account"
//    }
//
//    /**
//     * 고객센터 페이지
//     */
//    @GetMapping("/support")
//    fun support(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // FAQ 목록
//        val faqList = getSupportFAQ()
//        model.addAttribute("faqList", faqList)
//
//        // 문의 연락처
//        val contactInfo = getSupportContactInfo()
//        model.addAttribute("contactInfo", contactInfo)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "고객센터")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings-support")
//
//        return "settings/support"
//    }
//
//    /**
//     * 서비스 정보 페이지
//     */
//    @GetMapping("/about")
//    fun about(
//        @AuthenticationPrincipal oauth2User: OAuth2User?,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보 (로그인하지 않아도 접근 가능)
//        oauth2User?.let { user ->
//            val currentUser = userService.getCurrentUserInfo(user)
//            model.addAttribute("currentUser", currentUser)
//        }
//
//        // 앱 정보
//        val appInfo = getAppInfo()
//        model.addAttribute("appInfo", appInfo)
//
//        // 서비스 통계
//        val serviceStats = getServiceStats()
//        model.addAttribute("serviceStats", serviceStats)
//
//        // 개발자 정보
//        val developerInfo = getDeveloperInfo()
//        model.addAttribute("developerInfo", developerInfo)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "서비스 정보")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings-about")
//
//        return "settings/about"
//    }
//
//    /**
//     * 약관 및 정책 페이지
//     */
//    @GetMapping("/legal")
//    fun legal(
//        @AuthenticationPrincipal oauth2User: OAuth2User?,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보 (로그인하지 않아도 접근 가능)
//        oauth2User?.let { user ->
//            val currentUser = userService.getCurrentUserInfo(user)
//            model.addAttribute("currentUser", currentUser)
//        }
//
//        // 약관 정보
//        val legalInfo = getLegalInfo()
//        model.addAttribute("legalInfo", legalInfo)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "약관 및 정책")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "settings-legal")
//
//        return "settings/legal"
//    }
//
//    /**
//     * 앱 정보 생성
//     */
//    private fun getAppInfo(): AppInfo {
//        return AppInfo(
//            version = "1.0.0",
//            buildNumber = "2024.07.15.001",
//            description = "해수욕장에서 만나는 익명 프로필 매칭 서비스",
//            developer = "해수욕장 매칭팀",
//            releaseDate = "2024년 7월 15일",
//            copyright = "© 2024 해수욕장 매칭. All rights reserved."
//        )
//    }
//
//    /**
//     * 서비스 통계 생성
//     */
//    private fun getServiceStats(): ServiceStats {
//        return ServiceStats(
//            totalUsers = 1248,
//            totalProfiles = 892,
//            totalMatches = 156,
//            averageResponseTime = "2.3초",
//            uptime = "99.9%",
//            lastUpdated = "방금"
//        )
//    }
//
//    /**
//     * 개발자 정보 생성
//     */
//    private fun getDeveloperInfo(): DeveloperInfo {
//        return DeveloperInfo(
//            teamName = "해수욕장 매칭팀",
//            email = "contact@beachmatching.kr",
//            website = "https://beachmatching.kr",
//            description = "한국 해수욕장에서의 안전하고 익명인 만남을 위해 개발되었습니다."
//        )
//    }
//
//    /**
//     * FAQ 목록 생성
//     */
//    private fun getSupportFAQ(): List<FAQItem> {
//        return listOf(
//            FAQItem(
//                question = "프로필은 언제 삭제되나요?",
//                answer = "프로필은 등록 후 24시간이 지나면 자동으로 삭제됩니다. 연장은 불가능합니다."
//            ),
//            FAQItem(
//                question = "앨범에서 사진을 선택할 수 있나요?",
//                answer = "보안과 신뢰성을 위해 즉석 카메라 촬영만 가능합니다. 앨범 업로드는 지원하지 않습니다."
//            ),
//            FAQItem(
//                question = "실명이 공개되나요?",
//                answer = "실명은 절대 공개되지 않습니다. 랜덤 생성된 익명 닉네임만 사용됩니다."
//            ),
//            FAQItem(
//                question = "관심 표현을 취소할 수 있나요?",
//                answer = "관심 표현은 한 번 보내면 취소할 수 없습니다. 신중하게 결정해주세요."
//            ),
//            FAQItem(
//                question = "부적절한 콘텐츠를 신고하려면?",
//                answer = "프로필 페이지의 신고 버튼을 통해 신고할 수 있습니다. 빠르게 검토하여 조치하겠습니다."
//            )
//        )
//    }
//
//    /**
//     * 고객센터 연락처 정보 생성
//     */
//    private fun getSupportContactInfo(): ContactInfo {
//        return ContactInfo(
//            email = "support@beachmatching.kr",
//            hours = "평일 09:00 - 18:00 (주말, 공휴일 제외)",
//            response = "평균 24시간 내 답변",
//            languages = listOf("한국어")
//        )
//    }
//
//    /**
//     * 약관 정보 생성
//     */
//    private fun getLegalInfo(): LegalInfo {
//        return LegalInfo(
//            termsVersion = "1.0",
//            privacyVersion = "1.0",
//            lastUpdated = "2024년 7월 15일",
//            effectiveDate = "2024년 7월 15일"
//        )
//    }
// }
//
// /**
// * 앱 정보 데이터 클래스
// */
// data class AppInfo(
//    val version: String,
//    val buildNumber: String,
//    val description: String,
//    val developer: String,
//    val releaseDate: String,
//    val copyright: String
// )
//
// /**
// * 서비스 통계 데이터 클래스
// */
// data class ServiceStats(
//    val totalUsers: Int,
//    val totalProfiles: Int,
//    val totalMatches: Int,
//    val averageResponseTime: String,
//    val uptime: String,
//    val lastUpdated: String
// )
//
// /**
// * 개발자 정보 데이터 클래스
// */
// data class DeveloperInfo(
//    val teamName: String,
//    val email: String,
//    val website: String,
//    val description: String
// )
//
// /**
// * FAQ 아이템 데이터 클래스
// */
// data class FAQItem(
//    val question: String,
//    val answer: String
// )
//
// /**
// * 연락처 정보 데이터 클래스
// */
// data class ContactInfo(
//    val email: String,
//    val hours: String,
//    val response: String,
//    val languages: List<String>
// )
//
// /**
// * 약관 정보 데이터 클래스
// */
// data class LegalInfo(
//    val termsVersion: String,
//    val privacyVersion: String,
//    val lastUpdated: String,
//    val effectiveDate: String
// )
//
// /**
// * 사용자 설정 데이터 클래스
// */
// data class UserSettings(
//    val nickname: String,
//    val email: String?,
//    val notificationEnabled: Boolean,
//    val marketingEmailEnabled: Boolean,
//    val dataUsageOptimized: Boolean,
//    val language: String,
//    val theme: String // light, dark, auto
// )
//
// /**
// * 개인정보 설정 데이터 클래스
// */
// data class PrivacySettings(
//    val profileVisibility: String, // public, beach, private
//    val showOnlineStatus: Boolean,
//    val allowDirectMessage: Boolean,
//    val dataRetentionPeriod: Int // days
// )
//
// /**
// * 데이터 사용 통계 데이터 클래스
// */
// data class DataUsageStats(
//    val profileViewsToday: Int,
//    val interestsReceivedToday: Int,
//    val interestsSentToday: Int,
//    val totalDataSize: String, // "1.2 MB"
//    val lastActivityDate: String
// )
//
// /**
// * 계정 정보 데이터 클래스
// */
// data class AccountInfo(
//    val id: String,
//    val nickname: String,
//    val provider: String, // kakao
//    val providerId: String,
//    val joinDate: String,
//    val lastLoginDate: String,
//    val totalLoginCount: Int,
//    val profileCount: Int,
//    val interestCount: Int
// )
//
// /**
// * 로그인 이력 데이터 클래스
// */
// data class LoginHistory(
//    val id: Long,
//    val loginDate: String,
//    val ipAddress: String,
//    val userAgent: String,
//    val device: String, // mobile, desktop, tablet
//    val location: String? // 대략적인 위치 (선택사항)
// )
