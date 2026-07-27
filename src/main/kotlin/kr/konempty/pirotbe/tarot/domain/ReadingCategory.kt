package kr.konempty.pirotbe.tarot.domain

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue

/** 3장 스프레드에서 공통으로 쓰는 자리 의미 (과거 - 현재 - 미래). */
private val THREE_CARD_POSITIONS = listOf("Past · Cause", "Present · Situation", "Future · Flow")

/**
 * 타로 점괘 종류.
 *
 * 종류마다 뽑아야 하는 카드 수([cardCount])와 결제해야 하는 파이코인 수량([piCoinPrice])이 다르다.
 * [code]는 프론트엔드가 사용하는 카테고리 식별자와 동일하며, JSON 직렬화/역직렬화 값으로 쓰인다.
 */
enum class ReadingCategory(
    @get:JsonValue
    val code: String,
    val cardCount: Int,
    val piCoinPrice: Int,
    /** Gemini 프롬프트에 넘기는 주제 이름 */
    val topic: String,
    /** Gemini 가 해석의 초점을 잡을 수 있도록 전달하는 주제 설명 */
    val focus: String,
    /** 카드가 놓이는 자리의 의미(영문). Gemini 가 사용자 언어로 번역해서 응답한다. */
    val positions: List<String>,
) {
    TODAY(
        code = "today",
        cardCount = 1,
        piCoinPrice = 1,
        topic = "Daily Fortune",
        focus = "the single most important message for the querent's day today",
        positions = listOf("Message of the day"),
    ),
    LOVE(
        code = "love",
        cardCount = 3,
        piCoinPrice = 3,
        topic = "Love & Compatibility",
        focus = "romantic relationships, emotional connection and compatibility with the person on the querent's mind",
        positions = THREE_CARD_POSITIONS,
    ),
    MONEY(
        code = "money",
        cardCount = 3,
        piCoinPrice = 3,
        topic = "Money & Wealth",
        focus = "money flow, financial opportunities, spending habits and material stability",
        positions = THREE_CARD_POSITIONS,
    ),
    CAREER(
        code = "career",
        cardCount = 3,
        piCoinPrice = 4,
        topic = "Career & Work",
        focus = "work, career direction, professional growth and decisions at a crossroads",
        positions = THREE_CARD_POSITIONS,
    ),
    OVERALL(
        code = "overall",
        cardCount = 5,
        piCoinPrice = 7,
        topic = "Full Life Reading",
        focus = "the querent's life as a whole, weaving together love, money, work, health and inner growth",
        positions = listOf("Core", "Obstacle", "Past", "Future", "Conclusion"),
    ),
    ;

    companion object {
        private val BY_CODE: Map<String, ReadingCategory> = entries.associateBy { it.code }

        /** `today` 처럼 소문자 코드로 들어온 요청 값을 enum 으로 변환한다. enum 이름(`TODAY`)도 허용한다. */
        @JvmStatic
        @JsonCreator
        fun from(value: String): ReadingCategory =
            BY_CODE[value.lowercase()]
                ?: throw IllegalArgumentException(
                    "지원하지 않는 점괘 종류입니다: '$value'. 사용 가능한 값: ${entries.joinToString { it.code }}",
                )
    }
}
