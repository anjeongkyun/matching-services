package org.matching.services.config

import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

/**
 * JPA 설정
 * BaseEntity의 @CreatedDate, @LastModifiedDate 기능을 활성화
 */
@Configuration
@EnableJpaAuditing
class JpaConfig