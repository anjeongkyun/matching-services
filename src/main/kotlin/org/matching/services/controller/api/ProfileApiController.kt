package org.matching.services.controller.api

import org.matching.services.config.oauth.CustomOAuth2User
import org.matching.services.service.BeachService
import org.matching.services.service.ProfileService
import org.matching.services.service.UserService
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

/**
 * 프로필 관련 REST API 컨트롤러
 */
@RestController
@RequestMapping("/api/profiles")
class ProfileApiController(
    private val profileService: ProfileService,
    private val userService: UserService,
    private val beachService: BeachService,
) {
    private val logger = LoggerFactory.getLogger(ProfileApiController::class.java)

    /**
     * 프로필 등록
     */
    @PostMapping
    fun createProfile(
        @RequestParam("beachId") beachId: Long,
        @RequestParam("imageFile") imageFile: MultipartFile,
        @RequestParam("memo", required = false) memo: String?,
        @AuthenticationPrincipal oauth2User: CustomOAuth2User,
    ): ResponseEntity<ApiResponse<ProfileResponse>> =
        try {
            val user = oauth2User.getUser()
            val beach = beachService.getBeachById(beachId)

            val profile = profileService.createProfile(user, beach, imageFile, memo)

            val response = ProfileResponse.from(profile)
            ApiResponse
                .success("프로필이 성공적으로 등록되었습니다", response)
                .let { ResponseEntity.ok(it) }
        } catch (e: IllegalArgumentException) {
            logger.warn("프로필 등록 실패 - 잘못된 요청: {}", e.message)
            ApiResponse
                .error<ProfileResponse>(e.message ?: "잘못된 요청입니다")
                .let { ResponseEntity.badRequest().body(it) }
        } catch (e: IllegalStateException) {
            logger.warn("프로필 등록 실패 - 상태 오류: {}", e.message)
            ApiResponse
                .error<ProfileResponse>(e.message ?: "프로필 등록에 실패했습니다")
                .let { ResponseEntity.badRequest().body(it) }
        } catch (e: Exception) {
            logger.error("프로필 등록 중 예상치 못한 오류 발생", e)
            ApiResponse
                .error<ProfileResponse>("서버 오류가 발생했습니다")
                .let { ResponseEntity.internalServerError().body(it) }
        }

    /**
     * 내 프로필 목록 조회
     */
    @GetMapping("/my")
    fun getMyProfiles(
        @AuthenticationPrincipal oauth2User: CustomOAuth2User,
    ): ResponseEntity<ApiResponse<List<ProfileResponse>>> =
        try {
            val user = oauth2User.getUser()
            val profiles = profileService.getActiveProfilesByUser(user)

            val responses = profiles.map { ProfileResponse.from(it) }
            ApiResponse
                .success("내 프로필 목록 조회 성공", responses)
                .let { ResponseEntity.ok(it) }
        } catch (e: Exception) {
            logger.error("내 프로필 목록 조회 중 오류 발생", e)
            ApiResponse
                .error<List<ProfileResponse>>("서버 오류가 발생했습니다")
                .let { ResponseEntity.internalServerError().body(it) }
        }

    /**
     * 해수욕장별 프로필 목록 조회
     */
    @GetMapping("/beach/{beachId}")
    fun getProfilesByBeach(
        @PathVariable beachId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(defaultValue = "recent") sort: String,
        @AuthenticationPrincipal oauth2User: CustomOAuth2User?,
    ): ResponseEntity<ApiResponse<PagedResponse<ProfileResponse>>> =
        try {
            val beach = beachService.getBeachById(beachId)
            val user = oauth2User?.getUser()
            val pageable: Pageable = PageRequest.of(page, size)

            val profilePage =
                when (sort) {
                    "popular" -> profileService.getPopularProfilesByBeach(beach, user!!, pageable)
                    "recent" -> profileService.getRecentProfilesByBeach(beach, user!!, pageable = pageable)
                    else -> profileService.getActiveProfilesByBeach(beach, user, pageable)
                }

            val responses = profilePage.content.map { ProfileResponse.from(it) }
            val pagedResponse =
                PagedResponse(
                    content = responses,
                    totalElements = profilePage.totalElements,
                    totalPages = profilePage.totalPages,
                    currentPage = profilePage.number,
                    size = profilePage.size,
                    hasNext = profilePage.hasNext(),
                    hasPrevious = profilePage.hasPrevious(),
                )

            ApiResponse
                .success("프로필 목록 조회 성공", pagedResponse)
                .let { ResponseEntity.ok(it) }
        } catch (e: IllegalArgumentException) {
            logger.warn("프로필 목록 조회 실패 - 잘못된 요청: {}", e.message)
            ApiResponse
                .error<PagedResponse<ProfileResponse>>(e.message ?: "잘못된 요청입니다")
                .let { ResponseEntity.badRequest().body(it) }
        } catch (e: Exception) {
            logger.error("프로필 목록 조회 중 오류 발생", e)
            ApiResponse
                .error<PagedResponse<ProfileResponse>>("서버 오류가 발생했습니다")
                .let { ResponseEntity.internalServerError().body(it) }
        }

    /**
     * 프로필 상세 조회
     */
    @GetMapping("/{profileId}")
    fun getProfile(
        @PathVariable profileId: Long,
        @AuthenticationPrincipal oauth2User: CustomOAuth2User?,
    ): ResponseEntity<ApiResponse<ProfileResponse>> {
        return try {
            val profile = profileService.getProfileById(profileId)
            val user = oauth2User?.getUser()

            if (!profileService.canViewProfile(profile, user)) {
                return ApiResponse
                    .error<ProfileResponse>("프로필 조회 권한이 없습니다")
                    .let { ResponseEntity.status(403).body(it) }
            }

            val response = ProfileResponse.from(profile)
            ApiResponse
                .success("프로필 조회 성공", response)
                .let { ResponseEntity.ok(it) }
        } catch (e: IllegalArgumentException) {
            logger.warn("프로필 조회 실패 - 잘못된 요청: {}", e.message)
            ApiResponse
                .error<ProfileResponse>("프로필을 찾을 수 없습니다")
                .let { ResponseEntity.notFound().build() }
        } catch (e: Exception) {
            logger.error("프로필 조회 중 오류 발생", e)
            ApiResponse
                .error<ProfileResponse>("서버 오류가 발생했습니다")
                .let { ResponseEntity.internalServerError().body(it) }
        }
    }

    /**
     * 프로필 삭제
     */
    @DeleteMapping("/{profileId}")
    fun deleteProfile(
        @PathVariable profileId: Long,
        @AuthenticationPrincipal oauth2User: CustomOAuth2User,
    ): ResponseEntity<ApiResponse<Unit>> =
        try {
            val user = oauth2User.getUser()
            val deleted = profileService.deleteProfile(profileId, user)

            if (deleted) {
                ApiResponse
                    .success("프로필이 성공적으로 삭제되었습니다", Unit)
                    .let { ResponseEntity.ok(it) }
            } else {
                ApiResponse
                    .error<Unit>("프로필을 찾을 수 없습니다")
                    .let { ResponseEntity.notFound().build() }
            }
        } catch (e: IllegalArgumentException) {
            logger.warn("프로필 삭제 실패 - 권한 없음: {}", e.message)
            ApiResponse
                .error<Unit>(e.message ?: "프로필 삭제 권한이 없습니다")
                .let { ResponseEntity.status(403).body(it) }
        } catch (e: Exception) {
            logger.error("프로필 삭제 중 오류 발생", e)
            ApiResponse
                .error<Unit>("서버 오류가 발생했습니다")
                .let { ResponseEntity.internalServerError().body(it) }
        }
}
