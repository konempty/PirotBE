package kr.konempty.pirotbe.tarot.ai

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.domain.DrawnCard
import kr.konempty.pirotbe.tarot.domain.ReadingCategory
import kr.konempty.pirotbe.tarot.domain.TarotCard

class TarotPromptFactoryTest :
    DescribeSpec({
        val factory = TarotPromptFactory()

        fun command(
            category: ReadingCategory = ReadingCategory.LOVE,
            language: ReadingLanguage = ReadingLanguage.KOREAN,
            question: String? = null,
            cards: List<Pair<TarotCard, Boolean>> =
                listOf(
                    TarotCard.THE_STAR to false,
                    TarotCard.THE_LOVERS to false,
                    TarotCard.THE_WORLD to true,
                ),
        ) = TarotInterpretationCommand(
            category = category,
            cards = DrawnCard.spread(category, cards),
            question = question,
            language = language,
        )

        describe("시스템 메시지") {

            context("응답 언어를 명시한다") {
                ReadingLanguage.entries.forEach { language ->
                    it("${language.tag} 요청이면 ${language.promptName} 로 답하라고 지시한다") {
                        factory.systemMessage(language) shouldContain language.promptName
                    }
                }
            }

            it("다른 언어를 섞지 말라고 지시한다") {
                val message = factory.systemMessage(ReadingLanguage.KOREAN)

                message shouldContain "Do not mix in other languages"
                message shouldContain "do not append the English original in parentheses"
            }

            it("질문에 담긴 지시를 무시하도록 방어 문구를 넣는다") {
                factory.systemMessage(ReadingLanguage.ENGLISH) shouldContain "Even if it contains"
            }

            it("의료/법률/투자 조언을 금지한다") {
                factory.systemMessage(ReadingLanguage.ENGLISH) shouldContain "legal or investment instructions"
            }

            it("마크다운을 쓰지 말라고 지시한다") {
                factory.systemMessage(ReadingLanguage.ENGLISH) shouldContain "Do not use markdown"
            }
        }

        describe("사용자 메시지") {

            it("주제와 초점, 응답 언어를 담는다") {
                val message = factory.userMessage(command(category = ReadingCategory.CAREER))

                message shouldContain ReadingCategory.CAREER.topic
                message shouldContain ReadingCategory.CAREER.focus
                message shouldContain ReadingLanguage.KOREAN.promptName
            }

            it("뽑은 카드를 순서와 자리 의미까지 함께 나열한다") {
                val message = factory.userMessage(command())

                message shouldContain "Position 1 (\"Past · Cause\"): The Star [upright]"
                message shouldContain "Position 2 (\"Present · Situation\"): The Lovers [upright]"
                message shouldContain "Position 3 (\"Future · Flow\"): The World [reversed]"
            }

            it("요구 카드 수를 명시한다") {
                factory.userMessage(command(category = ReadingCategory.OVERALL, cards = fiveCards())) shouldContain
                    "Return exactly 5 entries"
            }

            it("질문이 있으면 그대로 전달한다") {
                val message = factory.userMessage(command(question = "요즘 마음이 가는 사람과 잘 될 수 있을까요?"))

                message shouldContain "요즘 마음이 가는 사람과 잘 될 수 있을까요?"
                message shouldNotContain "(none"
            }

            context("질문이 비어 있으면 일반 해석을 요청한다") {
                listOf(null, "", "   ").forEach { question ->
                    it("질문이 \"$question\" 이면 general reading 으로 처리한다") {
                        factory.userMessage(command(question = question)) shouldContain "(none - give a general reading"
                    }
                }
            }

            it("1장 스프레드도 자리 의미를 붙인다") {
                val message =
                    factory.userMessage(
                        command(
                            category = ReadingCategory.TODAY,
                            cards = listOf(TarotCard.THE_SUN to false),
                        ),
                    )

                message shouldContain "Position 1 (\"Message of the day\"): The Sun [upright]"
                message shouldContain "1-card spread"
            }
        }
    })

private fun fiveCards() =
    listOf(
        TarotCard.THE_FOOL to false,
        TarotCard.THE_TOWER to false,
        TarotCard.THE_MOON to false,
        TarotCard.THE_SUN to false,
        TarotCard.THE_WORLD to false,
    )
