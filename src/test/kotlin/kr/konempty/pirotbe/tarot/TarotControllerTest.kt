package kr.konempty.pirotbe.tarot

import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kr.konempty.pirotbe.common.GlobalExceptionHandler
import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.ai.TarotInterpretationException
import kr.konempty.pirotbe.tarot.domain.ReadingCategory
import kr.konempty.pirotbe.tarot.dto.CardInterpretation
import kr.konempty.pirotbe.tarot.dto.TarotReadingRequest
import kr.konempty.pirotbe.tarot.dto.TarotReadingResponse
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant

/**
 * 웹 계층 슬라이스 테스트.
 *
 * Boot 가 구성한 실제 메시지 컨버터(Jackson + Kotlin 모듈)와 예외 핸들러를 그대로 사용해야 하므로
 * Kotest 대신 Spring Boot 테스트 슬라이스(JUnit 5)를 쓰고, 목 객체만 MockK 로 만든다.
 */
@WebMvcTest(TarotController::class)
@Import(GlobalExceptionHandler::class, TarotControllerTest.MockedServiceConfig::class)
@DisplayName("타로 API")
class TarotControllerTest
    @Autowired
    constructor(
        private val mockMvc: MockMvc,
        private val readingService: TarotReadingService,
    ) {
        @TestConfiguration
        class MockedServiceConfig {
            @Bean
            fun readingService(): TarotReadingService = mockk()
        }

        @BeforeEach
        fun resetMocks() {
            clearMocks(readingService)
        }

        @Test
        fun `점괘 종류 목록은 프론트엔드 정의와 동일한 코드, 카드 수, 금액을 반환한다`() {
            mockMvc
                .perform(get("/api/v1/tarot/categories"))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[*].code", contains("today", "love", "money", "career", "overall")))
                .andExpect(jsonPath("$[*].cardCount", contains(1, 3, 3, 3, 5)))
                .andExpect(jsonPath("$[*].piCoinPrice", contains(1, 3, 3, 4, 7)))
        }

        @Test
        fun `덱 조회는 78장을 프론트엔드와 같은 순서로 반환한다`() {
            mockMvc
                .perform(get("/api/v1/tarot/cards"))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.length()").value(78))
                .andExpect(jsonPath("$[0].id").value(0))
                .andExpect(jsonPath("$[0].name").value("The Fool"))
                .andExpect(jsonPath("$[77].id").value(77))
                .andExpect(jsonPath("$[77].name").value("King of Pentacles"))
        }

        @Test
        fun `해석 요청을 서비스에 위임하고 결과를 그대로 반환한다`() {
            every { readingService.createReading(any(), any()) } returns response()

            mockMvc
                .perform(
                    post("/api/v1/tarot/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "ko-KR,ko;q=0.9,en;q=0.8")
                        .content(
                            """
                            {
                              "category": "love",
                              "cards": [{"cardId": 17}, {"cardId": 6, "reversed": true}, {"cardId": 21}],
                              "question": "잘 될까요?"
                            }
                            """.trimIndent(),
                        ),
                ).andExpect(status().isOk)
                .andExpect(jsonPath("$.language").value("ko"))
                .andExpect(jsonPath("$.category").value("love"))
                .andExpect(jsonPath("$.cards.length()").value(3))
                .andExpect(jsonPath("$.cards[0].cardName").value("The Star"))
                .andExpect(jsonPath("$.cards[0].localizedCardName").value("별"))
                .andExpect(jsonPath("$.luckyKeywords.length()").value(3))
                .andExpect(jsonPath("$.createdAt").exists())
        }

        @Test
        fun `요청 본문의 카드 정보를 그대로 서비스에 전달한다`() {
            val requestSlot = slot<TarotReadingRequest>()
            every { readingService.createReading(capture(requestSlot), any()) } returns response()

            postReading(body = """{"category": "love", "cards": [{"cardId": 17}, {"cardId": 6, "reversed": true}, {"cardId": 21}]}""")

            assertThat(requestSlot.captured.category).isEqualTo(ReadingCategory.LOVE)
            assertThat(requestSlot.captured.cards.map { it.cardId }).containsExactly(17, 6, 21)
            // reversed 를 생략한 카드는 정방향으로 채워진다.
            assertThat(requestSlot.captured.cards.map { it.reversed }).containsExactly(false, true, false)
        }

        @Test
        fun `Accept-Language 헤더를 언어로 변환해서 서비스에 전달한다`() {
            val languageSlot = slot<ReadingLanguage>()
            every { readingService.createReading(any(), capture(languageSlot)) } returns response()

            postReading(acceptLanguage = "ja-JP,ja;q=0.9,en;q=0.5")

            assertThat(languageSlot.captured).isEqualTo(ReadingLanguage.JAPANESE)
        }

        @Test
        fun `Accept-Language 헤더가 없으면 영어로 해석한다`() {
            val languageSlot = slot<ReadingLanguage>()
            every { readingService.createReading(any(), capture(languageSlot)) } returns response()

            postReading(acceptLanguage = null)

            assertThat(languageSlot.captured).isEqualTo(ReadingLanguage.ENGLISH)
        }

        @Test
        fun `지원하지 않는 언어는 영어로 폴백한다`() {
            val languageSlot = slot<ReadingLanguage>()
            every { readingService.createReading(any(), capture(languageSlot)) } returns response()

            postReading(acceptLanguage = "sw-KE")

            assertThat(languageSlot.captured).isEqualTo(ReadingLanguage.ENGLISH)
        }

        @Test
        fun `도메인 규칙 위반은 400 과 problem+json 으로 응답한다`() {
            every { readingService.createReading(any(), any()) } throws
                IllegalArgumentException("'love' 점괘는 카드 3장이 필요하지만 2장이 전달되었습니다.")

            mockMvc
                .perform(post("/api/v1/tarot/readings").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest)
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("'love' 점괘는 카드 3장이 필요하지만 2장이 전달되었습니다."))
        }

        @Test
        fun `AI 해석 실패는 502 로 응답한다`() {
            every { readingService.createReading(any(), any()) } throws
                TarotInterpretationException("타로 해석을 생성하지 못했습니다. 잠시 후 다시 시도해 주세요.")

            mockMvc
                .perform(post("/api/v1/tarot/readings").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadGateway)
                .andExpect(jsonPath("$.detail").value("타로 해석을 생성하지 못했습니다. 잠시 후 다시 시도해 주세요."))
        }

        @Test
        fun `지원하지 않는 점괘 종류는 서비스를 호출하지 않고 400 으로 응답한다`() {
            mockMvc
                .perform(
                    post("/api/v1/tarot/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"category": "health", "cards": [{"cardId": 1}]}"""),
                ).andExpect(status().isBadRequest)
                // 역직렬화 실패의 기본 메시지 대신 도메인이 알려주는 사유를 노출한다.
                .andExpect(jsonPath("$.detail").value(containsString("지원하지 않는 점괘 종류입니다: 'health'")))

            verify(exactly = 0) { readingService.createReading(any(), any()) }
        }

        @Test
        fun `카드 id 가 범위를 벗어나면 서비스를 호출하지 않고 400 으로 응답한다`() {
            mockMvc
                .perform(
                    post("/api/v1/tarot/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"category": "today", "cards": [{"cardId": 78}]}"""),
                ).andExpect(status().isBadRequest)

            verify(exactly = 0) { readingService.createReading(any(), any()) }
        }

        @Test
        fun `카드 목록이 비어 있으면 서비스를 호출하지 않고 400 으로 응답한다`() {
            mockMvc
                .perform(
                    post("/api/v1/tarot/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"category": "today", "cards": []}"""),
                ).andExpect(status().isBadRequest)

            verify(exactly = 0) { readingService.createReading(any(), any()) }
        }

        @Test
        fun `질문이 300자를 넘으면 400 으로 응답한다`() {
            val longQuestion = "가".repeat(301)

            mockMvc
                .perform(
                    post("/api/v1/tarot/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""{"category": "today", "cards": [{"cardId": 1}], "question": "$longQuestion"}"""),
                ).andExpect(status().isBadRequest)

            verify(exactly = 0) { readingService.createReading(any(), any()) }
        }

        private fun postReading(
            acceptLanguage: String? = "ko",
            body: String = BODY,
        ) {
            val request = post("/api/v1/tarot/readings").contentType(MediaType.APPLICATION_JSON).content(body)
            acceptLanguage?.let { request.header(HttpHeaders.ACCEPT_LANGUAGE, it) }

            mockMvc.perform(request).andExpect(status().isOk)
        }

        private fun response() =
            TarotReadingResponse(
                readingId = "3f0b8f22-6b1e-4a91-9f0f-0c4b7f2f9a11",
                category = "love",
                language = "ko",
                title = "마음이 흐르는 방향을 믿어도 좋을 때",
                summary = "요약",
                cards =
                    listOf(
                        CardInterpretation(1, 17, "The Star", "별", "과거 · 원인", false, "희망", "해석 1"),
                        CardInterpretation(2, 6, "The Lovers", "연인", "현재 · 상황", false, "선택", "해석 2"),
                        CardInterpretation(3, 21, "The World", "세계", "미래 · 흐름", false, "완성", "해석 3"),
                    ),
                advice = "조언",
                luckyKeywords = listOf("설렘", "용기", "솔직함"),
                createdAt = Instant.parse("2026-07-27T04:12:33.412Z"),
            )

        private companion object {
            const val BODY = """{"category": "love", "cards": [{"cardId": 17}, {"cardId": 6}, {"cardId": 21}]}"""
        }
    }
