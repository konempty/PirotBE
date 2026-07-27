package kr.konempty.pirotbe.tarot.ai

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.domain.DrawnCard
import kr.konempty.pirotbe.tarot.domain.ReadingCategory
import kr.konempty.pirotbe.tarot.domain.TarotCard
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.converter.StructuredOutputConverter
import tools.jackson.module.kotlin.jacksonMapperBuilder
import tools.jackson.databind.json.JsonMapper as JacksonJsonMapper

/**
 * Spring AI 어댑터 단위 테스트.
 *
 * 실제 모델을 호출하지 않고 [ChatClient] 체인을 MockK 로 대체해서,
 * 어댑터가 프롬프트를 올바르게 넘기고 응답을 검증하는지만 확인한다.
 */
class SpringAiTarotInterpreterTest :
    DescribeSpec({
        lateinit var requestSpec: ChatClient.ChatClientRequestSpec
        lateinit var responseSpec: ChatClient.CallResponseSpec
        lateinit var interpreter: SpringAiTarotInterpreter

        val jsonMapper: JacksonJsonMapper = jacksonMapperBuilder().build()

        fun command(
            category: ReadingCategory = ReadingCategory.LOVE,
            language: ReadingLanguage = ReadingLanguage.KOREAN,
            cards: List<Pair<TarotCard, Boolean>> =
                listOf(
                    TarotCard.THE_STAR to false,
                    TarotCard.THE_LOVERS to false,
                    TarotCard.THE_WORLD to true,
                ),
        ) = TarotInterpretationCommand(
            category = category,
            cards = DrawnCard.spread(category, cards),
            question = null,
            language = language,
        )

        fun draft(cardCount: Int) =
            TarotReadingDraft(
                title = "제목",
                summary = "요약",
                cards =
                    (1..cardCount).map {
                        TarotCardDraft(
                            order = it,
                            position = "자리 $it",
                            localizedCardName = "카드 $it",
                            keyword = "키워드 $it",
                            interpretation = "해석 $it",
                        )
                    },
                advice = "조언",
                luckyKeywords = listOf("가", "나", "다"),
            )

        beforeEach {
            requestSpec = mockk()
            responseSpec = mockk()
            val chatClient = mockk<ChatClient>()
            val builder = mockk<ChatClient.Builder>()

            every { builder.build() } returns chatClient
            every { chatClient.prompt() } returns requestSpec
            every { requestSpec.system(any<String>()) } returns requestSpec
            every { requestSpec.user(any<String>()) } returns requestSpec
            every { requestSpec.call() } returns responseSpec

            interpreter = SpringAiTarotInterpreter(builder, jsonMapper, TarotPromptFactory())
        }

        describe("Spring AI 기반 타로 해석") {

            context("모델이 정상 응답하면") {
                it("해석 결과를 그대로 반환한다") {
                    every {
                        responseSpec.entity(any<StructuredOutputConverter<TarotReadingDraft>>())
                    } returns draft(cardCount = 3)

                    val result = interpreter.interpret(command())

                    result.title shouldBe "제목"
                    result.cards.map { it.order } shouldBe listOf(1, 2, 3)
                }

                it("시스템 메시지에 응답 언어를 담아 호출한다") {
                    val systemSlot = slot<String>()
                    val userSlot = slot<String>()
                    every { requestSpec.system(capture(systemSlot)) } returns requestSpec
                    every { requestSpec.user(capture(userSlot)) } returns requestSpec
                    every {
                        responseSpec.entity(any<StructuredOutputConverter<TarotReadingDraft>>())
                    } returns draft(cardCount = 3)

                    interpreter.interpret(command(language = ReadingLanguage.JAPANESE))

                    systemSlot.captured shouldContain ReadingLanguage.JAPANESE.promptName
                    userSlot.captured shouldContain ReadingLanguage.JAPANESE.promptName
                    userSlot.captured shouldContain "The Lovers"
                }
            }

            context("모델 응답을 신뢰할 수 없으면") {
                it("null 응답은 해석 실패로 처리한다") {
                    every { responseSpec.entity(any<StructuredOutputConverter<TarotReadingDraft>>()) } returns null

                    shouldThrow<TarotInterpretationException> {
                        interpreter.interpret(command())
                    }.message.shouldContain("올바르지 않습니다")
                }

                it("카드 수가 요청과 다르면 해석 실패로 처리한다") {
                    every {
                        responseSpec.entity(any<StructuredOutputConverter<TarotReadingDraft>>())
                    } returns draft(cardCount = 2)

                    shouldThrow<TarotInterpretationException> {
                        interpreter.interpret(command())
                    }.message.shouldContain("기대한 카드 수=3, 실제=2")
                }
            }

            context("모델 호출 자체가 실패하면") {
                it("TarotInterpretationException 으로 감싸서 던진다") {
                    every {
                        responseSpec.entity(any<StructuredOutputConverter<TarotReadingDraft>>())
                    } throws IllegalStateException("429 Too Many Requests")

                    val exception =
                        shouldThrow<TarotInterpretationException> {
                            interpreter.interpret(command())
                        }

                    exception.message.shouldContain("잠시 후 다시 시도")
                    exception.cause!!.message shouldBe "429 Too Many Requests"
                }
            }
        }
    })
