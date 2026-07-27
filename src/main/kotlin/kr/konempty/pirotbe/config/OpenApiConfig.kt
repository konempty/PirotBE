package kr.konempty.pirotbe.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Swagger UI: http://localhost:8080/swagger-ui.html
 * OpenAPI 문서: http://localhost:8080/v3/api-docs
 */
@Configuration
class OpenApiConfig {
    @Bean
    fun pirotOpenApi(): OpenAPI =
        OpenAPI().info(
            Info()
                .title("PI-rot API")
                .version("v1")
                .description(
                    """
                    파이코인(Pi Coin) 결제로 이용하는 AI 타로 서비스의 백엔드 API.

                    ## 구조
                    프론트엔드가 사용자에게 78장 라이더-웨이트 덱을 보여주고, 사용자가 점괘 종류에 맞는 수만큼 카드를 뽑는다.
                    백엔드는 뽑힌 카드와 점괘 종류를 받아 LLM(Gemini)에게 해석을 요청하고, 그 결과를 정형화해서 돌려준다.
                    카드를 무작위로 뽑는 주체는 프론트엔드이며, 백엔드는 카드 선택에 개입하지 않는다.

                    ## 다국어
                    표준 `Accept-Language` 헤더로 해석 언어를 결정한다.
                    지원 언어는 `ko`, `en`, `ja`, `zh`, `zh-TW`, `es`, `pt`, `fr`, `de`, `it`, `ru`, `tr`, `vi`, `id`, `th`, `hi`, `ar` 이고,
                    매칭되는 언어가 없으면 영어(`en`)로 폴백한다.

                    ## 파이코인 결제 (미구현)
                    현재 결제 검증 로직은 **구현되어 있지 않다.** 해석 API 는 결제 없이 호출할 수 있다.
                    실제 연동 시에는 Pi SDK 가 만든 `paymentId` 를 해석 요청에 함께 받아
                    Pi Platform API 로 금액·상태·중복 사용 여부를 검증한 뒤 해석을 진행하도록 확장한다.
                    (`TarotReadingService` 의 `TODO(payment)` 주석 참고)

                    ## LLM 교체
                    LLM 연동은 Spring AI 의 `ChatModel` 추상화를 통해서만 이루어진다.
                    모델을 바꿀 때는 `spring-ai-starter-model-*` 스타터와 `spring.ai.*` 설정만 교체하면 되며,
                    서비스/컨트롤러 코드는 수정하지 않는다.
                    """.trimIndent(),
                ).contact(Contact().name("konempty").url("https://github.com/konempty"))
                .license(License().name("Proprietary")),
        )
}
