// package org.matching.services.controller.web
//
// import org.matching.services.service.InterestService
// import org.matching.services.service.ProfileService
// import org.matching.services.service.UserService
// import org.springframework.security.core.annotation.AuthenticationPrincipal
// import org.springframework.security.oauth2.core.user.OAuth2User
// import org.springframework.stereotype.Controller
// import org.springframework.ui.Model
// import org.springframework.web.bind.annotation.GetMapping
// import org.springframework.web.bind.annotation.RequestMapping
// import org.springframework.web.bind.annotation.RequestParam
//
// /**
// * 관심 표현 관련 웹 페이지 컨트롤러
// * 받은/보낸 관심 표현 조회 및 관리 페이지를 담당
// */
// @Controller
// @RequestMapping("/interest")
// class InterestController(
//    private val interestService: InterestService,
//    private val profileService: ProfileService,
//    private val userService: UserService
// ) {
//
//    /**
//     * 관심 표현 메인 페이지 (받은/보낸 관심)
//     */
//    @GetMapping
//    fun interests(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        @RequestParam(defaultValue = "received") tab: String,
//        @RequestParam(defaultValue = "1") page: Int,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 받은 관심 표현 목록
//        val receivedInterests = interestService.getReceivedInterests(oauth2User, page, 20)
//        model.addAttribute("receivedInterests", receivedInterests.content)
//        model.addAttribute("receivedCount", receivedInterests.totalElements.toInt())
//
//        // 보낸 관심 표현 목록
//        val sentInterests = interestService.getSentInterests(oauth2User, page, 20)
//        model.addAttribute("sentInterests", sentInterests.content)
//        model.addAttribute("sentCount", sentInterests.totalElements.toInt())
//
//        // 상호 관심 표현 수
//        val mutualCount = interestService.getMutualInterestCount(oauth2User)
//        model.addAttribute("mutualCount", mutualCount)
//
//        // 새로운 관심 표현 알림 처리
//        val hasNewInterests = checkNewInterests(oauth2User)
//        model.addAttribute("hasNewInterests", hasNewInterests)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "관심 표현")
//        model.addAttribute("currentPage", "interest")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "interest")
//
//        return "interest/express"
//    }
//
//    /**
//     * 받은 관심 표현 페이지
//     */
//    @GetMapping("/received")
//    fun receivedInterests(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        @RequestParam(defaultValue = "1") page: Int,
//        @RequestParam(defaultValue = "latest") sort: String,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 받은 관심 표현 목록 조회
//        val interests = interestService.getReceivedInterests(oauth2User, page, 20, sort)
//        model.addAttribute("interests", interests.content)
//        model.addAttribute("totalCount", interests.totalElements.toInt())
//        model.addAttribute("hasMore", !interests.isLast)
//        model.addAttribute("currentPage", page)
//
//        // 상호 관심 표현 수
//        val mutualCount = interestService.getMutualInterestCount(oauth2User)
//        model.addAttribute("mutualCount", mutualCount)
//
//        // 읽지 않은 관심 표현 수
//        val unreadCount = interestService.getUnreadInterestCount(oauth2User)
//        model.addAttribute("unreadCount", unreadCount)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "받은 관심 표현")
//        model.addAttribute("currentPage", "interest")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "interest-received")
//
//        return "interest/received"
//    }
//
//    /**
//     * 보낸 관심 표현 페이지
//     */
//    @GetMapping("/sent")
//    fun sentInterests(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        @RequestParam(defaultValue = "1") page: Int,
//        @RequestParam(defaultValue = "latest") sort: String,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 보낸 관심 표현 목록 조회
//        val interests = interestService.getSentInterests(oauth2User, page, 20, sort)
//        model.addAttribute("interests", interests.content)
//        model.addAttribute("totalCount", interests.totalElements.toInt())
//        model.addAttribute("hasMore", !interests.isLast)
//        model.addAttribute("currentPage", page)
//
//        // 상호 관심 표현 수
//        val mutualCount = interestService.getMutualInterestCount(oauth2User)
//        model.addAttribute("mutualCount", mutualCount)
//
//        // 응답 대기 중인 관심 표현 수
//        val pendingCount = interestService.getPendingInterestCount(oauth2User)
//        model.addAttribute("pendingCount", pendingCount)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "보낸 관심 표현")
//        model.addAttribute("currentPage", "interest")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "interest-sent")
//
//        return "interest/sent"
//    }
//
//    /**
//     * 상호 관심 표현 페이지 (매칭된 사용자들)
//     */
//    @GetMapping("/matches")
//    fun matches(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        @RequestParam(defaultValue = "1") page: Int,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 상호 관심 표현 목록 조회
//        val matches = interestService.getMutualInterests(oauth2User, page, 20)
//        model.addAttribute("matches", matches.content)
//        model.addAttribute("totalCount", matches.totalElements.toInt())
//        model.addAttribute("hasMore", !matches.isLast)
//        model.addAttribute("currentPage", page)
//
//        // 새로운 매칭 알림
//        val hasNewMatches = checkNewMatches(oauth2User)
//        model.addAttribute("hasNewMatches", hasNewMatches)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "매칭된 사용자")
//        model.addAttribute("currentPage", "interest")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "interest-matches")
//
//        return "interest/matches"
//    }
//
//    /**
//     * 관심 표현 알림 설정 페이지
//     */
//    @GetMapping("/settings")
//    fun interestSettings(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 알림 설정 조회
//        val notificationSettings = interestService.getNotificationSettings(oauth2User)
//        model.addAttribute("notificationSettings", notificationSettings)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "알림 설정")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "interest-settings")
//
//        return "interest/settings"
//    }
//
//    /**
//     * 관심 표현 통계 페이지
//     */
//    @GetMapping("/stats")
//    fun interestStats(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 관심 표현 통계 조회
//        val stats = interestService.getInterestStats(oauth2User)
//        model.addAttribute("stats", stats)
//
//        // 일별 통계 (최근 7일)
//        val dailyStats = interestService.getDailyInterestStats(oauth2User, 7)
//        model.addAttribute("dailyStats", dailyStats)
//
//        // 시간대별 통계
//        val hourlyStats = interestService.getHourlyInterestStats(oauth2User)
//        model.addAttribute("hourlyStats", hourlyStats)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "관심 표현 통계")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "interest-stats")
//
//        return "interest/stats"
//    }
//
//    /**
//     * 새로운 관심 표현 확인
//     */
//    private fun checkNewInterests(oauth2User: OAuth2User): Boolean {
//        return try {
//            interestService.hasNewInterests(oauth2User)
//        } catch (e: Exception) {
//            false
//        }
//    }
//
//    /**
//     * 새로운 매칭 확인
//     */
//    private fun checkNewMatches(oauth2User: OAuth2User): Boolean {
//        return try {
//            interestService.hasNewMatches(oauth2User)
//        } catch (e: Exception) {
//            false
//        }
//    }
// }
//
// /**
// * 관심 표현 정보 데이터 클래스
// */
// data class InterestInfo(
//    val id: Long,
//    val fromProfileId: Long,
//    val toProfileId: Long,
//    val fromNickname: String,
//    val toNickname: String,
//    val fromImageUrl: String?,
//    val toImageUrl: String?,
//    val beachName: String,
//    val isMutual: Boolean,
//    val hasResponded: Boolean,
//    val createdAt: String,
//    val isRead: Boolean = true
// )
//
// /**
// * 상호 관심 표현 정보 데이터 클래스
// */
// data class MutualInterestInfo(
//    val id: Long,
//    val profileId: Long,
//    val nickname: String,
//    val imageUrl: String?,
//    val beachName: String,
//    val introduction: String?,
//    val matchedAt: String,
//    val hasNewActivity: Boolean = false
// )
//
// /**
// * 관심 표현 통계 데이터 클래스
// */
// data class InterestStatsInfo(
//    val totalReceived: Int,
//    val totalSent: Int,
//    val mutualCount: Int,
//    val todayReceived: Int,
//    val todaySent: Int,
//    val weeklyReceived: Int,
//    val weeklySent: Int,
//    val averageResponseTime: String?, // 평균 응답 시간
//    val popularHour: Int? // 가장 활발한 시간대
// )
//
// /**
// * 일별 통계 데이터 클래스
// */
// data class DailyInterestStats(
//    val date: String,
//    val received: Int,
//    val sent: Int,
//    val mutual: Int
// )
//
// /**
// * 시간대별 통계 데이터 클래스
// */
// data class HourlyInterestStats(
//    val hour: Int,
//    val received: Int,
//    val sent: Int
// )
//
// /**
// * 알림 설정 데이터 클래스
// */
// data class NotificationSettings(
//    val enableInterestReceived: Boolean = true,
//    val enableMutualMatch: Boolean = true,
//    val enableProfileExpiring: Boolean = true,
//    val enableDailyDigest: Boolean = false,
//    val quietHourStart: Int? = null, // 22 (오후 10시)
//    val quietHourEnd: Int? = null // 8 (오전 8시)
// )
