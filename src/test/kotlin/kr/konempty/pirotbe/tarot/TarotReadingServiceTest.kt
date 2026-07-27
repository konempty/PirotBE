package kr.konempty.pirotbe.tarot

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.ai.TarotCardDraft
import kr.konempty.pirotbe.tarot.ai.TarotInterpretationCommand
import kr.konempty.pirotbe.tarot.ai.TarotInterpretationException
import kr.konempty.pirotbe.tarot.ai.TarotInterpreter
import kr.konempty.pirotbe.tarot.ai.TarotReadingDraft
import kr.konempty.pirotbe.tarot.domain.ReadingCategory
import kr.konempty.pirotbe.tarot.dto.DrawnCardRequest
import kr.konempty.pirotbe.tarot.dto.TarotReadingRequest
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

private val FIXED_NOW: Instant = Instant.parse("2026-07-27T04:12:33.412Z")

private fun draftOf(
    orders: List<Int>,
    title: String = "마음이 흐르는 방향을 믿어도 좋을 때",
) = TarotReadingDraft(
    title = title,
    summary = "세 장의 카드가 하나의 흐름을 만들고 있습니다.",
    cards =
        orders.map { order ->
            TarotCardDraft(
                order = order,
                position = "자리 $order",
                localizedCardName = "카드 $order",
                keyword = "키워드 $order",
                interpretation = "해석 $order",
            )
        },
    advice = "먼저 연락해 보세요.",
    luckyKeywords = listOf("설렘", "용기", "솔직함"),
)

private fun request(
    category: ReadingCategory = ReadingCategory.LOVE,
    cardIds: List<Int> = listOf(17, 6, 21),
    reversedIds: Set<Int> = emptySet(),
    question: String? = null,
) = TarotReadingRequest(
    category = category,
    cards = cardIds.map { DrawnCardRequest(cardId = it, reversed = it in reversedIds) },
    question = question,
)

class TarotReadingServiceTest :
    DescribeSpec({
        lateinit var interpreter: TarotInterpreter
        lateinit var service: TarotReadingService

        beforeEach {
            interpreter = mockk()
            service = TarotReadingService(interpreter, Clock.fixed(FIXED_NOW, ZoneOffset.UTC))
        }

        describe("타로 해석 생성") {

            context("정상 요청") {
                it("AI 해석과 서버가 아는 카드 정보를 병합해서 응답한다") {
                    every { interpreter.interpret(any()) } returns draftOf(listOf(1, 2, 3))

                    val response = service.createReading(request(), ReadingLanguage.KOREAN)

                    response.category shouldBe "love"
                    response.language shouldBe "ko"
                    response.title shouldBe "마음이 흐르는 방향을 믿어도 좋을 때"
                    response.advice shouldBe "먼저 연락해 보세요."
                    response.luckyKeywords shouldContainExactly listOf("설렘", "용기", "솔직함")
                    response.createdAt shouldBe FIXED_NOW
                    response.readingId.length shouldBe 36

                    response.cards shouldHaveSize 3
                    // 카드 식별 정보는 서버 값이 그대로 유지된다.
                    response.cards.map { it.cardId } shouldContainExactly listOf(17, 6, 21)
                    response.cards.map { it.cardName } shouldContainExactly listOf("The Star", "The Lovers", "The World")
                    response.cards.map { it.order } shouldContainExactly listOf(1, 2, 3)
                    // 사용자에게 보이는 문장은 AI 응답 값이다.
                    response.cards.map { it.localizedCardName } shouldContainExactly listOf("카드 1", "카드 2", "카드 3")
                    response.cards.map { it.keyword } shouldContainExactly listOf("키워드 1", "키워드 2", "키워드 3")
                }

                it("역방향 여부는 AI 응답이 아니라 요청 값을 신뢰한다") {
                    every { interpreter.interpret(any()) } returns draftOf(listOf(1, 2, 3))

                    val response = service.createReading(request(reversedIds = setOf(6)), ReadingLanguage.KOREAN)

                    response.cards.map { it.reversed } shouldContainExactly listOf(false, true, false)
                }

                it("AI 가 order 를 뒤섞어 보내도 순서를 맞춰 병합한다") {
                    every { interpreter.interpret(any()) } returns draftOf(listOf(3, 1, 2))

                    val response = service.createReading(request(), ReadingLanguage.KOREAN)

                    response.cards.map { it.cardId } shouldContainExactly listOf(17, 6, 21)
                    response.cards.map { it.localizedCardName } shouldContainExactly listOf("카드 1", "카드 2", "카드 3")
                }

                it("1장 점괘도 처리한다") {
                    every { interpreter.interpret(any()) } returns draftOf(listOf(1))

                    val response =
                        service.createReading(
                            request(category = ReadingCategory.TODAY, cardIds = listOf(0)),
                            ReadingLanguage.ENGLISH,
                        )

                    response.category shouldBe "today"
                    response.language shouldBe "en"
                    response.cards shouldHaveSize 1
                    response.cards.single().cardName shouldBe "The Fool"
                }
            }

            context("AI 호출 입력") {
                it("점괘 종류, 스프레드, 질문, 언어를 그대로 전달한다") {
                    val commandSlot = slot<TarotInterpretationCommand>()
                    every { interpreter.interpret(capture(commandSlot)) } returns draftOf(listOf(1, 2, 3))

                    service.createReading(request(question = "잘 될까요?"), ReadingLanguage.JAPANESE)

                    val command = commandSlot.captured
                    command.category shouldBe ReadingCategory.LOVE
                    command.question shouldBe "잘 될까요?"
                    command.language shouldBe ReadingLanguage.JAPANESE
                    command.cards.map { it.card.cardName } shouldContainExactly listOf("The Star", "The Lovers", "The World")
                    command.cards.map { it.position } shouldContainExactly ReadingCategory.LOVE.positions
                }
            }

            context("잘못된 요청") {
                it("카드 수가 맞지 않으면 AI 를 호출하지 않고 거부한다") {
                    shouldThrow<IllegalArgumentException> {
                        service.createReading(request(cardIds = listOf(1, 2)), ReadingLanguage.KOREAN)
                    }.message.shouldContain("카드 3장이 필요하지만 2장")

                    verify(exactly = 0) { interpreter.interpret(any()) }
                }

                it("카드가 중복되면 AI 를 호출하지 않고 거부한다") {
                    shouldThrow<IllegalArgumentException> {
                        service.createReading(request(cardIds = listOf(1, 1, 2)), ReadingLanguage.KOREAN)
                    }.message.shouldContain("중복된 카드 id")

                    verify(exactly = 0) { interpreter.interpret(any()) }
                }
            }

            context("AI 호출 실패") {
                it("예외를 그대로 전파한다") {
                    every { interpreter.interpret(any()) } throws TarotInterpretationException("모델 호출 실패")

                    shouldThrow<TarotInterpretationException> {
                        service.createReading(request(), ReadingLanguage.KOREAN)
                    }.message shouldBe "모델 호출 실패"
                }
            }
        }
    })
