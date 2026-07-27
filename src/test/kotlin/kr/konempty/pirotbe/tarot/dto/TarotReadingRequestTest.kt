package kr.konempty.pirotbe.tarot.dto

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kr.konempty.pirotbe.tarot.domain.ReadingCategory

private fun request(
    category: ReadingCategory,
    cardIds: List<Int>,
    question: String? = null,
) = TarotReadingRequest(
    category = category,
    cards = cardIds.map { DrawnCardRequest(cardId = it) },
    question = question,
)

class TarotReadingRequestTest :
    DescribeSpec({
        describe("해석 요청 정합성 검증") {

            context("점괘 종류가 요구하는 카드 수를 채우면 통과한다") {
                ReadingCategory.entries.forEach { category ->
                    it("${category.code} 는 ${category.cardCount}장이면 통과한다") {
                        shouldNotThrowAny {
                            request(category, (0 until category.cardCount).toList()).validateAgainstCategory()
                        }
                    }
                }
            }

            it("카드가 부족하면 거부한다") {
                shouldThrow<IllegalArgumentException> {
                    request(ReadingCategory.LOVE, listOf(1, 2)).validateAgainstCategory()
                }.message shouldBe "'love' 점괘는 카드 3장이 필요하지만 2장이 전달되었습니다."
            }

            it("카드가 남으면 거부한다") {
                shouldThrow<IllegalArgumentException> {
                    request(ReadingCategory.TODAY, listOf(1, 2, 3)).validateAgainstCategory()
                }.message.shouldContain("'today' 점괘는 카드 1장이 필요하지만 3장이 전달되었습니다.")
            }

            it("같은 카드를 중복해서 뽑으면 거부한다") {
                shouldThrow<IllegalArgumentException> {
                    request(ReadingCategory.OVERALL, listOf(5, 5, 7, 9, 9)).validateAgainstCategory()
                }.message.shouldContain("중복된 카드 id: [5, 9]")
            }

            it("역방향 여부는 기본값이 정방향이다") {
                DrawnCardRequest(cardId = 0).reversed shouldBe false
            }

            it("질문은 선택 항목이다") {
                request(ReadingCategory.TODAY, listOf(0)).question.shouldBeNull()
            }
        }
    })
