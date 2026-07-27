package kr.konempty.pirotbe.tarot.ai

import com.fasterxml.jackson.annotation.JsonClassDescription
import com.fasterxml.jackson.annotation.JsonPropertyDescription

/**
 * LLM 이 생성한 해석 원본.
 *
 * Spring AI 의 `BeanOutputConverter` 가 이 클래스로부터 JSON 스키마를 만들어 프롬프트에 주입하고,
 * 응답 JSON 을 다시 이 타입으로 변환한다. 따라서 `@JsonPropertyDescription` 이 곧 모델에게 주는 필드 설명이 된다.
 *
 * 카드 id 같은 식별 정보는 서버가 이미 알고 있으므로 모델에게 되돌려 받지 않고, [TarotCardDraft.order] 로만 매칭한다.
 */
@JsonClassDescription("A complete tarot reading written entirely in the requested answer language.")
data class TarotReadingDraft(
    @param:JsonPropertyDescription("One short evocative title for the whole reading. Max 40 characters.")
    val title: String,
    @param:JsonPropertyDescription("2-4 sentences that read all the drawn cards together as one connected story.")
    val summary: String,
    @param:JsonPropertyDescription("One entry per drawn card, in the same order as the cards were drawn.")
    val cards: List<TarotCardDraft>,
    @param:JsonPropertyDescription("1-2 sentences of concrete advice the querent can act on today.")
    val advice: String,
    @param:JsonPropertyDescription("Exactly 3 short keywords summarising the mood of this reading.")
    val luckyKeywords: List<String>,
)

@JsonClassDescription("Interpretation of a single card in the spread.")
data class TarotCardDraft(
    @param:JsonPropertyDescription("The position number of this card in the spread, starting at 1.")
    val order: Int,
    @param:JsonPropertyDescription("The meaning of the position this card landed on, translated into the answer language.")
    val position: String,
    @param:JsonPropertyDescription("The conventional name of this card in the answer language.")
    val localizedCardName: String,
    @param:JsonPropertyDescription("A single word capturing what this card means in this position.")
    val keyword: String,
    @param:JsonPropertyDescription("2-3 sentences interpreting this card in this position.")
    val interpretation: String,
)
