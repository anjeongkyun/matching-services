// package org.matching.services.controller.web
//
// import org.matching.services.service.BeachService
// import org.matching.services.service.ProfileService
// import org.matching.services.service.UserService
// import org.springframework.security.core.annotation.AuthenticationPrincipal
// import org.springframework.security.oauth2.core.user.OAuth2User
// import org.springframework.stereotype.Controller
// import org.springframework.ui.Model
// import org.springframework.web.bind.annotation.GetMapping
// import org.springframework.web.bind.annotation.PathVariable
// import org.springframework.web.bind.annotation.RequestMapping
//
// /**
// * 프로필 관련 웹 페이지 컨트롤러
// * 프로필 등록, 수정, 조회 페이지를 담당
// */
// @Controller
// @RequestMapping("/profile")
// class ProfileController(
//    private val profileService: ProfileService,
//    private val beachService: BeachService,
//    private val userService: UserService
// ) {
//
//    /**
//     * 프로필 등록 페이지
//     */
//    @GetMapping("/register")
//    fun registerProfile(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 이미 활성 프로필이 있다면 수정 페이지로 리다이렉트
//        if (currentUser.hasActiveProfile) {
//            return "redirect:/profile/edit"
//        }
//
//        // 해수욕장 목록
//        val beaches = beachService.getAllBeaches()
//        model.addAttribute("beaches", beaches)
//
//        // 기본 선택 해수욕장 (사용자 위치 기반 추후 구현)
//        model.addAttribute("selectedBeach", null)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "프로필 등록")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("hideBottomNav", true)
//        model.addAttribute("pageName", "profile-register")
//
//        return "profile/register"
//    }
//
//    /**
//     * 프로필 수정 페이지
//     */
//    @GetMapping("/edit")
//    fun editProfile(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 활성 프로필이 없다면 등록 페이지로 리다이렉트
//        if (!currentUser.hasActiveProfile) {
//            return "redirect:/profile/register"
//        }
//
//        // 현재 프로필 정보 조회
//        val profile = currentUser.profileId?.let {
//            profileService.getMyProfile(oauth2User)
//        }
//        model.addAttribute("profile", profile)
//
//        // 해수욕장 목록
//        val beaches = beachService.getAllBeaches()
//        model.addAttribute("beaches", beaches)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "프로필 수정")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("hideBottomNav", true)
//        model.addAttribute("pageName", "profile-edit")
//
//        return "profile/edit"
//    }
//
//    /**
//     * 내 프로필 관리 페이지
//     */
//    @GetMapping("/my")
//    fun myProfile(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//        model.addAttribute("hasActiveProfile", currentUser.hasActiveProfile)
//
//        // 활성 프로필이 있는 경우 상세 정보 조회
//        if (currentUser.hasActiveProfile) {
//            val profile = profileService.getMyProfile(oauth2User)
//            model.addAttribute("profile", profile)
//
//            // 프로필 통계 정보
//            val stats = profileService.getProfileStats(oauth2User)
//            model.addAttribute("sentInterestCount", stats["sentInterestCount"] ?: 0)
//
//            // 최근 활동 내역
//            val recentActivities = profileService.getRecentActivities(oauth2User)
//            model.addAttribute("recentActivities", recentActivities)
//        }
//
//        // 해수욕장 목록 (해수욕장 변경용)
//        val beaches = beachService.getAllBeaches()
//        model.addAttribute("beaches", beaches)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "내 프로필")
//        model.addAttribute("currentPage", "profile")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "my-profile")
//
//        return "profile/my"
//    }
//
//    /**
//     * 프로필 상세 조회 페이지 (다른 사용자 프로필)
//     */
//    @GetMapping("/{profileId}")
//    fun viewProfile(
//        @PathVariable profileId: Long,
//        @AuthenticationPrincipal oauth2User: OAuth2User?,
//        model: Model
//    ): String {
//
//        try {
//            // 프로필 상세 정보 조회
//            val profile = profileService.getProfileDetail(profileId, oauth2User)
//            model.addAttribute("profile", profile)
//
//            // 현재 사용자 정보 (로그인한 경우)
//            oauth2User?.let { user ->
//                val currentUser = userService.getCurrentUserInfo(user)
//                model.addAttribute("currentUser", currentUser)
//
//                // 관심 표현 여부 확인
//                val hasInterested = profileService.hasExpressedInterest(currentUser.profileId, profileId)
//                model.addAttribute("hasInterested", hasInterested)
//            }
//
//            // 조회수 증가
//            profileService.incrementViewCount(profileId)
//
//            // 페이지 메타 정보
//            model.addAttribute("pageTitle", "${profile.nickname}님의 프로필")
//            model.addAttribute("showBackButton", true)
//            model.addAttribute("pageName", "profile-detail")
//
//            return "profile/detail"
//
//        } catch (e: Exception) {
//            // 프로필을 찾을 수 없거나 접근 권한이 없는 경우
//            return "redirect:/?error=profile_not_found"
//        }
//    }
//
//    /**
//     * 프로필 미리보기 페이지 (등록 전 확인)
//     */
//    @GetMapping("/preview")
//    fun previewProfile(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 임시 프로필 정보 (세션에서 가져오기 - 추후 구현)
//        // model.addAttribute("previewProfile", tempProfile)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "프로필 미리보기")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("hideBottomNav", true)
//
//        return "profile/preview"
//    }
//
//    /**
//     * 프로필 설정 페이지
//     */
//    @GetMapping("/settings")
//    fun profileSettings(
//        @AuthenticationPrincipal oauth2User: OAuth2User,
//        model: Model
//    ): String {
//
//        // 현재 사용자 정보
//        val currentUser = userService.getCurrentUserInfo(oauth2User)
//        model.addAttribute("currentUser", currentUser)
//
//        // 활성 프로필이 없다면 메인으로 리다이렉트
//        if (!currentUser.hasActiveProfile) {
//            return "redirect:/"
//        }
//
//        // 프로필 설정 정보 조회
//        val profileSettings = profileService.getProfileSettings(oauth2User)
//        model.addAttribute("profileSettings", profileSettings)
//
//        // 페이지 메타 정보
//        model.addAttribute("pageTitle", "프로필 설정")
//        model.addAttribute("showBackButton", true)
//        model.addAttribute("pageName", "profile-settings")
//
//        return "profile/settings"
//    }
// }
//
// /**
// * 프로필 상세 정보 데이터 클래스
// */
// data class ProfileDetailInfo(
//    val id: Long,
//    val nickname: String,
//    val beachName: String,
//    val beachCode: String,
//    val introduction: String?,
//    val viewCount: Int,
//    val interestCount: Int,
//    val expiryTime: String,
//    val imageUrl: String,
//    val isOwner: Boolean,
//    val createdAt: String
// )
//
// /**
// * 내 프로필 정보 데이터 클래스
// */
// data class MyProfileInfo(
//    val id: Long,
//    val nickname: String,
//    val beachName: String,
//    val beachCode: String,
//    val introduction: String?,
//    val viewCount: Int,
//    val interestCount: Int,
//    val expiryTime: String,
//    val imageUrl: String,
//    val createdAt: String,
//    val rank: Int? // 인기 순위
// )
//
// /**
// * 프로필 통계 데이터 클래스
// */
// data class ProfileStats(
//    val viewCount: Int,
//    val interestCount: Int,
//    val sentInterestCount: Int,
//    val rank: Int?
// )
//
// /**
// * 최근 활동 데이터 클래스
// */
// data class RecentActivity(
//    val id: Long,
//    val type: String, // view, interest_received, interest_sent 등
//    val description: String,
//    val icon: String,
//    val createdAt: String
// )
//
// /**
// * 프로필 설정 데이터 클래스
// */
// data class ProfileSettings(
//    val visibility: String, // public, beach, private
//    val allowInterests: Boolean,
//    val showOnlineStatus: Boolean,
//    val notificationEnabled: Boolean
// )
