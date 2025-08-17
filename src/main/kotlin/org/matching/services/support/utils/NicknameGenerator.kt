package org.matching.services.support.utils

import org.matching.services.repository.UserRepository
import org.springframework.stereotype.Component
import kotlin.random.Random

/**
 * 익명 랜덤 닉네임 생성기
 * "파도123", "바다456" 형태의 한국어 닉네임을 생성
 */
@Component
class NicknameGenerator(
    private val userRepository: UserRepository
) {
    
    companion object {
        /**
         * 해변/바다 관련 한국어 단어들
         */
        private val BEACH_WORDS = listOf(
            "파도", "바다", "모래", "해변", "바람", "조개", "갈매기", "등대", "선셋", "해안",
            "물결", "서핑", "요트", "조수", "암초", "소금", "해초", "불가사리", "산호", "진주",
            "썰물", "밀물", "해돋이", "해넘이", "백사장", "방파제", "선착장", "어부", "낚시", "갯벌"
        )
        
        private const val MAX_RETRY_COUNT = 50
    }
    
    /**
     * 중복되지 않는 고유한 닉네임 생성
     * 최대 재시도 횟수를 초과하면 예외 발생
     */
    fun generateUniqueNickname(): String {
        repeat(MAX_RETRY_COUNT) {
            val nickname = generateRandomNickname()
            if (!userRepository.existsByNickname(nickname)) {
                return nickname
            }
        }
        
        throw IllegalStateException("고유한 닉네임 생성에 실패했습니다. 최대 재시도 횟수를 초과했습니다.")
    }
    
    /**
     * 랜덤 닉네임 생성
     * 형태: "해변단어" + "숫자(100-999)"
     */
    private fun generateRandomNickname(): String {
        val word = BEACH_WORDS.random()
        val number = Random.nextInt(100, 1000)
        return "$word$number"
    }
    
    /**
     * 닉네임 유효성 검사
     */
    fun isValidNickname(nickname: String): Boolean {
        // 2-10자의 한글+숫자 조합
        return nickname.matches(Regex("^[가-힣0-9]{2,10}$"))
    }
    
    /**
     * 사용 가능한 닉네임인지 확인 (유효성 + 중복 검사)
     */
    fun isAvailableNickname(nickname: String): Boolean {
        return isValidNickname(nickname) && !userRepository.existsByNickname(nickname)
    }
}