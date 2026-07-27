package kr.konempty.pirotbe.tarot.ai

import org.slf4j.LoggerFactory
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.converter.BeanOutputConverter
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

/**
 * Spring AI [ChatClient] 기반 [TarotInterpreter] 구현체.
 *
 * 이 클래스는 특정 벤더 API 를 직접 호출하지 않고 Spring AI 의 `ChatModel` 추상화만 사용한다.
 * 따라서 모델을 바꾸려면 아래 두 가지만 바꾸면 된다.
 *  1. `build.gradle.kts` 의 `spring-ai-starter-model-*` 스타터 교체
 *  2. `application.yaml` 의 `spring.ai.*` 설정 교체
 *
 * 응답은 [BeanOutputConverter] 로 [TarotReadingDraft] 스키마를 프롬프트에 주입해서 받아온다.
 * 벤더 전용 structured-output 옵션 대신 이 방식을 쓰는 이유도 모델 교체 시 코드를 건드리지 않기 위해서다.
 */
@Component
class SpringAiTarotInterpreter(
    chatClientBuilder: ChatClient.Builder,
    /**
     * Spring Boot 가 구성한 [JsonMapper] 를 주입받는다.
     * Kotlin 모듈이 등록된 매퍼여야 data class 역직렬화가 동작한다.
     */
    jsonMapper: JsonMapper,
    private val promptFactory: TarotPromptFactory,
) : TarotInterpreter {
    private val log = LoggerFactory.getLogger(javaClass)

    private val chatClient: ChatClient = chatClientBuilder.build()

    private val outputConverter = BeanOutputConverter(TarotReadingDraft::class.java, jsonMapper)

    override fun interpret(command: TarotInterpretationCommand): TarotReadingDraft {
        val draft =
            try {
                chatClient
                    .prompt()
                    .system(promptFactory.systemMessage(command.language))
                    .user(promptFactory.userMessage(command))
                    .call()
                    .entity(outputConverter)
            } catch (e: Exception) {
                log.warn(
                    "타로 해석 생성 실패. category={}, language={}",
                    command.category.code,
                    command.language.tag,
                    e,
                )
                throw TarotInterpretationException("타로 해석을 생성하지 못했습니다. 잠시 후 다시 시도해 주세요.", e)
            }

        return draft?.takeIf { it.cards.size == command.cards.size }
            ?: throw TarotInterpretationException(
                "타로 해석 응답이 올바르지 않습니다. " +
                    "기대한 카드 수=${command.cards.size}, 실제=${draft?.cards?.size ?: 0}",
            )
    }
}
