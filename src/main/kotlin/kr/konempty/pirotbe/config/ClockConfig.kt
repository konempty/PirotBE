package kr.konempty.pirotbe.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

/** 테스트에서 시각을 고정할 수 있도록 [Clock] 을 빈으로 노출한다. */
@Configuration
class ClockConfig {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
