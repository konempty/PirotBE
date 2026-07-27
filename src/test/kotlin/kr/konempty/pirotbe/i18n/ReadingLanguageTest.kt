package kr.konempty.pirotbe.i18n

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank

class ReadingLanguageTest :
    DescribeSpec({
        describe("Accept-Language 해석") {

            context("지원하는 언어가 들어오면 해당 언어로 해석한다") {
                mapOf(
                    "ko" to ReadingLanguage.KOREAN,
                    "en" to ReadingLanguage.ENGLISH,
                    "ja" to ReadingLanguage.JAPANESE,
                    "zh" to ReadingLanguage.CHINESE_SIMPLIFIED,
                    "ko-KR" to ReadingLanguage.KOREAN,
                    "en-US" to ReadingLanguage.ENGLISH,
                    "ja-JP" to ReadingLanguage.JAPANESE,
                    // 브라우저가 실제로 보내는 형태
                    "ko-KR,ko;q=0.9,en-US;q=0.8,en;q=0.7" to ReadingLanguage.KOREAN,
                    "en-US,en;q=0.9" to ReadingLanguage.ENGLISH,
                ).forEach { (header, expected) ->
                    it("\"$header\" -> $expected") {
                        ReadingLanguage.fromAcceptLanguage(header) shouldBe expected
                    }
                }
            }

            context("중국어 변형을 간체/번체로 구분한다") {
                listOf("zh-TW", "zh-Hant", "zh-HK", "zh-MO").forEach { header ->
                    it("\"$header\" 는 번체로 해석한다") {
                        ReadingLanguage.fromAcceptLanguage(header) shouldBe ReadingLanguage.CHINESE_TRADITIONAL
                    }
                }
                listOf("zh", "zh-CN", "zh-Hans", "zh-SG").forEach { header ->
                    it("\"$header\" 는 간체로 해석한다") {
                        ReadingLanguage.fromAcceptLanguage(header) shouldBe ReadingLanguage.CHINESE_SIMPLIFIED
                    }
                }
            }

            context("우선순위를 반영한다") {
                it("q-value 가 더 높은 언어를 고른다") {
                    // en 이 앞에 있지만 q 값은 ja 가 더 높다.
                    ReadingLanguage.fromAcceptLanguage("en;q=0.5,ja;q=0.9") shouldBe ReadingLanguage.JAPANESE
                }

                it("지원하지 않는 언어를 건너뛰고 지원하는 언어를 고른다") {
                    ReadingLanguage.fromAcceptLanguage("sw,mn;q=0.9,ko;q=0.5") shouldBe ReadingLanguage.KOREAN
                }
            }

            context("헤더를 해석할 수 없으면 영어로 폴백한다") {
                listOf(null, "", "   ", "*", "sw", "!!!not-a-language!!!", "en;q=abc").forEach { header ->
                    it("\"$header\" -> 영어") {
                        ReadingLanguage.fromAcceptLanguage(header) shouldBe ReadingLanguage.ENGLISH
                    }
                }

                it("기본 언어는 영어다") {
                    ReadingLanguage.DEFAULT shouldBe ReadingLanguage.ENGLISH
                }
            }

            context("언어 정의") {
                it("프론트엔드가 노출하는 4개 언어를 모두 지원한다") {
                    val frontendLocales = listOf("ko", "en", "ja", "zh")

                    frontendLocales.map { ReadingLanguage.fromAcceptLanguage(it).tag } shouldContainExactly frontendLocales
                }

                ReadingLanguage.entries.forEach { language ->
                    it("$language 는 프롬프트용 이름과 유효한 Locale 을 가진다") {
                        language.tag.shouldNotBeBlank()
                        language.promptName.shouldNotBeBlank()
                        language.locale.language.shouldNotBeBlank()
                    }
                }
            }
        }
    })
