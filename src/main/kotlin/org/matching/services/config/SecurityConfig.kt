package org.matching.services.config

import org.matching.services.config.oauth.CustomOAuth2UserService
import org.matching.services.config.oauth.OAuth2LoginSuccessHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

/**
 * Spring Security 설정
 * 카카오 OAuth2 로그인과 익명성 보장을 위한 보안 설정
 */
@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val customOAuth2UserService: CustomOAuth2UserService,
    private val oAuth2LoginSuccessHandler: OAuth2LoginSuccessHandler,
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            // CSRF 보호 설정 (API 엔드포인트는 제외)
            .csrf { csrf ->
                csrf.ignoringRequestMatchers("/api/**", "/actuator/**")
            }
            // 요청별 인증 설정
            .authorizeHttpRequests { authz ->
                authz
                    // 정적 리소스는 인증 없이 접근 허용
                    .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/favicon.ico",
                        "/error",
                        "/actuator/health",
                    ).permitAll()
                    // 로그인 페이지는 인증 없이 접근 허용
                    .requestMatchers("/", "/login", "/oauth2/**")
                    .permitAll()
                    // 그 외 모든 요청은 인증 필요
                    .anyRequest()
                    .authenticated()
            }
            // OAuth2 로그인 설정
            .oauth2Login { oauth2 ->
                oauth2
                    .loginPage("/login")
                    .userInfoEndpoint { userInfo ->
                        userInfo.userService(customOAuth2UserService)
                    }.successHandler(oAuth2LoginSuccessHandler)
                    .failureUrl("/login?error=true")
            }
            // 로그아웃 설정
            .logout { logout ->
                logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
                    .clearAuthentication(true)
            }
            // 세션 관리 설정 (모바일 환경 고려)
            .sessionManagement { session ->
                session
                    .maximumSessions(1) // 동시 세션 1개로 제한
                    .maxSessionsPreventsLogin(false) // 새 로그인 시 기존 세션 만료
            }
            // 예외 처리 설정
            .exceptionHandling { exceptions ->
                exceptions
                    .authenticationEntryPoint { request, response, _ ->
                        // 인증되지 않은 사용자는 로그인 페이지로 리다이렉트
                        response.sendRedirect("/login")
                    }.accessDeniedHandler { request, response, _ ->
                        // 권한이 없는 경우 메인 페이지로 리다이렉트
                        response.sendRedirect("/main")
                    }
            }

        return http.build()
    }
}
