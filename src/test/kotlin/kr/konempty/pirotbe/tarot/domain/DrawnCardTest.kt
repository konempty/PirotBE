package kr.konempty.pirotbe.tarot.domain

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class DrawnCardTest :
    DescribeSpec({
        describe("스프레드 배치") {

            it("카드를 순서대로 자리에 배치한다") {
                val spread =
                    DrawnCard.spread(
                        ReadingCategory.LOVE,
                        listOf(
                            TarotCard.THE_STAR to false,
                            TarotCard.THE_LOVERS to false,
                            TarotCard.THE_WORLD to true,
                        ),
                    )

                spread shouldHaveSize 3
                spread.map { it.order } shouldContainExactly listOf(1, 2, 3)
                spread.map { it.card } shouldContainExactly
                    listOf(TarotCard.THE_STAR, TarotCard.THE_LOVERS, TarotCard.THE_WORLD)
                spread.map { it.position } shouldContainExactly ReadingCategory.LOVE.positions
                spread.map { it.reversed } shouldContainExactly listOf(false, false, true)
            }

            it("1장 스프레드는 오늘의 메시지 자리에 놓인다") {
                val spread = DrawnCard.spread(ReadingCategory.TODAY, listOf(TarotCard.THE_SUN to false))

                spread shouldHaveSize 1
                spread.single().order shouldBe 1
                spread.single().position shouldBe ReadingCategory.TODAY.positions.single()
            }

            it("5장 스프레드는 핵심-장애물-과거-미래-결론 순서로 배치된다") {
                val cards =
                    listOf(
                        TarotCard.THE_FOOL,
                        TarotCard.THE_TOWER,
                        TarotCard.THE_MOON,
                        TarotCard.THE_SUN,
                        TarotCard.THE_WORLD,
                    ).map { it to false }

                val spread = DrawnCard.spread(ReadingCategory.OVERALL, cards)

                spread.map { it.position } shouldContainExactly
                    listOf("Core", "Obstacle", "Past", "Future", "Conclusion")
            }

            it("자리 정의보다 카드가 많으면 순번을 자리 이름으로 사용한다") {
                // 방어 코드 경로. 정합성 검증을 통과한 정상 요청에서는 발생하지 않는다.
                val cards = (0..2).map { TarotCard.entries[it] to false }

                val spread = DrawnCard.spread(ReadingCategory.TODAY, cards)

                spread.map { it.position } shouldContainExactly
                    listOf(ReadingCategory.TODAY.positions.single(), "Card 2", "Card 3")
            }

            it("빈 목록을 배치하면 빈 스프레드가 된다") {
                DrawnCard.spread(ReadingCategory.LOVE, emptyList()).shouldBeEmpty()
            }
        }
    })
