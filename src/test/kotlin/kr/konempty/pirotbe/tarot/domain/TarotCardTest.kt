package kr.konempty.pirotbe.tarot.domain

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeUnique
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank

class TarotCardTest :
    DescribeSpec({
        describe("78장 타로 덱") {

            it("카드는 78장이다") {
                TarotCard.entries shouldHaveSize 78
            }

            it("id 는 0부터 77까지 빠짐없이 한 번씩 존재한다") {
                TarotCard.entries.map { it.id } shouldContainExactly (0..77).toList()
            }

            it("카드 이름은 중복되지 않는다") {
                TarotCard.entries.map { it.cardName }.shouldBeUnique()
            }

            it("메이저 아르카나는 22장이고 id 0~21 을 차지한다") {
                val major = TarotCard.entries.filter { it.arcana == Arcana.MAJOR }

                major shouldHaveSize 22
                major.map { it.id } shouldContainExactly (0..21).toList()
                major.forEach {
                    it.suit.shouldBeNull()
                    it.rank.shouldBeNull()
                }
            }

            context("마이너 아르카나는 수트별로 14장씩 연속된 id 를 갖는다") {
                mapOf(
                    Suit.WANDS to 22..35,
                    Suit.CUPS to 36..49,
                    Suit.SWORDS to 50..63,
                    Suit.PENTACLES to 64..77,
                ).forEach { (suit, idRange) ->
                    it("$suit 는 id ${idRange.first}~${idRange.last}") {
                        val cards = TarotCard.entries.filter { it.suit == suit }

                        cards shouldHaveSize 14
                        cards.map { it.id } shouldContainExactly idRange.toList()
                        cards.forEach {
                            it.arcana shouldBe Arcana.MINOR
                            it.rank.shouldNotBeBlank()
                        }
                    }
                }
            }

            context("각 수트의 랭크는 Ace 에서 King 까지 정해진 순서다") {
                val expectedRanks =
                    listOf(
                        "Ace",
                        "Two",
                        "Three",
                        "Four",
                        "Five",
                        "Six",
                        "Seven",
                        "Eight",
                        "Nine",
                        "Ten",
                        "Page",
                        "Knight",
                        "Queen",
                        "King",
                    )
                Suit.entries.forEach { suit ->
                    it("$suit 의 랭크 순서") {
                        TarotCard.entries.filter { it.suit == suit }.map { it.rank } shouldContainExactly expectedRanks
                    }
                }
            }

            context("프론트엔드 덱 인덱스로 카드를 찾는다") {
                mapOf(
                    0 to "The Fool",
                    6 to "The Lovers",
                    21 to "The World",
                    22 to "Ace of Wands",
                    36 to "Ace of Cups",
                    50 to "Ace of Swords",
                    64 to "Ace of Pentacles",
                    77 to "King of Pentacles",
                ).forEach { (id, expectedName) ->
                    it("id $id -> $expectedName") {
                        TarotCard.findById(id)?.cardName shouldBe expectedName
                    }
                }
            }

            context("범위를 벗어난 id 는 null 을 반환한다") {
                listOf(-1, 78, 100, Int.MAX_VALUE, Int.MIN_VALUE).forEach { id ->
                    it("id $id -> null") {
                        TarotCard.findById(id).shouldBeNull()
                    }
                }
            }
        }
    })
