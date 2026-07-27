package kr.konempty.pirotbe

import kr.konempty.pirotbe.tarot.ai.TarotCardDraft
import kr.konempty.pirotbe.tarot.ai.TarotReadingDraft
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.json.JsonMapper

/**
 * Swagger 문서가 실제로 생성되는지 검증한다.
 *
 * Swagger 어노테이션은 컨트롤러가 아니라 `TarotSpec` 인터페이스에 선언되어 있으므로,
 * 그 설명이 문서에 제대로 반영되는지 확인하는 것이 이 테스트의 핵심 목적이다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("OpenAPI 문서")
class OpenApiDocumentationTest
    @Autowired
    constructor(
        private val mockMvc: MockMvc,
        private val jsonMapper: JsonMapper,
    ) {
        @Test
        fun `OpenAPI 문서에 3개 엔드포인트가 모두 등록된다`() {
            apiDocs()
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tarot/categories'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tarot/cards'].get").exists())
        }

        @Test
        fun `Spec 인터페이스에 선언한 Operation 설명이 문서에 반영된다`() {
            apiDocs()
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post.summary").value("타로 해석 생성"))
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post.description").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tarot/categories'].get.summary").value("점괘 종류 목록 조회"))
                .andExpect(jsonPath("$.paths['/api/v1/tarot/cards'].get.summary").value("78장 덱 메타데이터 조회"))
        }

        @Test
        fun `Spec 인터페이스의 Tag 설명이 문서에 반영된다`() {
            apiDocs()
                .andExpect(jsonPath("$.tags[?(@.name == 'Tarot')]").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post.tags[0]").value("Tarot"))
        }

        @Test
        fun `Accept-Language 헤더가 파라미터로 문서화된다`() {
            apiDocs()
                .andExpect(
                    jsonPath("$.paths['/api/v1/tarot/readings'].post.parameters[?(@.name == 'Accept-Language')].in")
                        .value("header"),
                ).andExpect(
                    jsonPath("$.paths['/api/v1/tarot/readings'].post.parameters[?(@.name == 'Accept-Language')].required")
                        .value(false),
                ).andExpect(
                    jsonPath("$.paths['/api/v1/tarot/readings'].post.parameters[?(@.name == 'Accept-Language')].description")
                        .exists(),
                )
        }

        @Test
        fun `응답 코드별 설명이 문서화된다`() {
            apiDocs()
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tarot/readings'].post.responses['502']").exists())
        }

        @Test
        fun `요청과 응답 스키마가 문서화된다`() {
            apiDocs()
                .andExpect(jsonPath("$.components.schemas.TarotReadingRequest").exists())
                .andExpect(jsonPath("$.components.schemas.DrawnCardRequest").exists())
                .andExpect(jsonPath("$.components.schemas.TarotReadingResponse").exists())
                .andExpect(jsonPath("$.components.schemas.CardInterpretation").exists())
                .andExpect(jsonPath("$.components.schemas.ReadingCategoryResponse").exists())
                .andExpect(jsonPath("$.components.schemas.TarotCardResponse").exists())
        }

        @Test
        fun `점괘 종류는 문서상 5개 값으로 제한된다`() {
            apiDocs()
                .andExpect(
                    jsonPath(
                        "$.components.schemas.TarotReadingRequest.properties.category.enum",
                        contains("today", "love", "money", "career", "overall"),
                    ),
                )
        }

        @Test
        fun `Swagger UI 가 제공된다`() {
            mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk)
        }

        /**
         * Spring AI 의 `BeanOutputConverter` 는 Spring 이 구성한 [JsonMapper] 로 응답 JSON 을 역직렬화한다.
         * Kotlin 모듈이 빠지면 data class 역직렬화가 런타임에 실패하므로 컨텍스트 수준에서 확인한다.
         */
        @Test
        fun `Spring 이 구성한 JsonMapper 로 Kotlin data class 를 역직렬화할 수 있다`() {
            val json =
                """
                {
                  "title": "제목",
                  "summary": "요약",
                  "cards": [
                    {"order": 1, "position": "자리", "localizedCardName": "별", "keyword": "희망", "interpretation": "해석"}
                  ],
                  "advice": "조언",
                  "luckyKeywords": ["가", "나", "다"]
                }
                """.trimIndent()

            val draft = jsonMapper.readValue(json, TarotReadingDraft::class.java)

            assertThat(draft.title).isEqualTo("제목")
            assertThat(draft.cards).containsExactly(
                TarotCardDraft(order = 1, position = "자리", localizedCardName = "별", keyword = "희망", interpretation = "해석"),
            )
        }

        private fun apiDocs() =
            mockMvc
                .perform(get("/v3/api-docs"))
                .andExpect(status().isOk)
    }
