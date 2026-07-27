package kr.konempty.pirotbe.tarot.domain

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotBeBlank

class ReadingCategoryTest :
    DescribeSpec({
        describe("점괘 종류") {

            it("점괘 종류는 5개다") {
                ReadingCategory.entries shouldHaveSize 5
            }

            context("프론트엔드와 카드 수 및 파이코인 금액이 일치한다") {
                // 프론트엔드 정의: [{id:"today",count:1,price:1}, {id:"love",count:3,price:3}, ...]
                listOf(
                    Triple("today", 1, 1),
                    Triple("love", 3, 3),
                    Triple("money", 3, 3),
                    Triple("career", 3, 4),
                    Triple("overall", 5, 7),
                ).forEach { (code, cardCount, price) ->
                    it("$code: ${cardCount}장 / ${price}π") {
                        val category = ReadingCategory.from(code)

                        category.cardCount shouldBe cardCount
                        category.piCoinPrice shouldBe price
                    }
                }
            }

            context("프롬프트에 필요한 정보가 모두 정의되어 있다") {
                ReadingCategory.entries.forEach { category ->
                    it("${category.code} 는 주제/초점/자리 정의를 갖는다") {
                        category.topic.shouldNotBeBlank()
                        category.focus.shouldNotBeBlank()
                        category.positions shouldHaveSize category.cardCount
                        category.positions.forEach { it.shouldNotBeBlank() }
                    }
                }
            }

            context("코드 문자열을 enum 으로 변환한다") {
                mapOf(
                    "today" to ReadingCategory.TODAY,
                    "love" to ReadingCategory.LOVE,
                    "money" to ReadingCategory.MONEY,
                    "career" to ReadingCategory.CAREER,
                    "overall" to ReadingCategory.OVERALL,
                    // 대소문자는 관대하게 받는다.
                    "TODAY" to ReadingCategory.TODAY,
                    "Overall" to ReadingCategory.OVERALL,
                ).forEach { (value, expected) ->
                    it("\"$value\" -> $expected") {
                        ReadingCategory.from(value) shouldBe expected
                    }
                }
            }

            context("지원하지 않는 코드는 예외를 던진다") {
                listOf("", " ", "health", "tomorrow", "LOVE_LIFE").forEach { value ->
                    it("\"$value\" 는 거부한다") {
                        shouldThrow<IllegalArgumentException> {
                            ReadingCategory.from(value)
                        }.message.shouldContain("지원하지 않는 점괘 종류")
                    }
                }
            }

            it("3장 스프레드는 모두 같은 자리 정의를 공유한다") {
                val threeCardCategories = ReadingCategory.entries.filter { it.cardCount == 3 }

                threeCardCategories shouldHaveSize 3
                threeCardCategories.map { it.positions }.distinct() shouldHaveSize 1
            }
        }
    })
