package kr.konempty.pirotbe.tarot.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

@Schema(
    name = "TarotReadingResponse",
    description = """
        Gemini 가 생성한 타로 해석 결과.

        `title` / `summary` / `cards[].interpretation` / `advice` / `luckyKeywords` 등 사용자에게 보여지는 모든 문장은
        요청의 `Accept-Language` 로 결정된 언어(`language`)로 작성된다.
        카드 식별 정보(`cardId`, `cardName`)는 언어와 무관한 원본 값이므로 이미지 매칭에 그대로 사용할 수 있다.
    """,
)
data class TarotReadingResponse(
    @field:Schema(
        description = "해석 1건을 식별하는 값. 결제/문의 대응 시 로그 추적용으로 사용한다.",
        example = "3f0b8f22-6b1e-4a91-9f0f-0c4b7f2f9a11",
    )
    val readingId: String,
    @field:Schema(description = "요청한 점괘 종류", example = "love")
    val category: String,
    @field:Schema(
        description = "해석에 사용된 언어의 BCP-47 태그. `Accept-Language` 를 지원 언어로 매칭한 결과이며, 매칭 실패 시 `en`.",
        example = "ko",
    )
    val language: String,
    @field:Schema(description = "해석 전체를 대표하는 한 줄 제목", example = "마음이 흐르는 방향을 믿어도 좋을 때")
    val title: String,
    @field:Schema(
        description = "뽑은 카드 전체를 묶어서 읽어낸 종합 해석 (2~4문장)",
        example = "지금의 인연은 서로를 알아가는 초반의 설렘을 지나 조금 더 단단한 자리로 옮겨 가는 중입니다. ...",
    )
    val summary: String,
    @field:Schema(description = "카드별 해석. 요청에서 보낸 카드 순서와 동일하다.")
    val cards: List<CardInterpretation>,
    @field:Schema(
        description = "사용자가 오늘 실제로 해볼 수 있는 구체적인 조언 (1~2문장)",
        example = "먼저 안부를 묻는 짧은 연락 한 통이 지금 가장 큰 변화를 만듭니다.",
    )
    val advice: String,
    @field:Schema(
        description = "이번 해석의 분위기를 요약하는 키워드 3개",
        example = "[\"설렘\", \"용기\", \"솔직함\"]",
    )
    val luckyKeywords: List<String>,
    @field:Schema(description = "해석이 생성된 시각 (UTC)", example = "2026-07-27T04:12:33.412Z")
    val createdAt: Instant,
)

@Schema(
    name = "CardInterpretation",
    description = "카드 한 장에 대한 해석.",
)
data class CardInterpretation(
    @field:Schema(description = "스프레드 상의 순서 (1부터 시작)", example = "1")
    val order: Int,
    @field:Schema(description = "78장 덱의 카드 인덱스. 요청에서 보낸 값과 동일하다.", example = "6")
    val cardId: Int,
    @field:Schema(description = "카드의 정식 영문 이름 (언어와 무관한 고정 값)", example = "The Lovers")
    val cardName: String,
    @field:Schema(description = "사용자 언어로 표기한 카드 이름", example = "연인")
    val localizedCardName: String,
    @field:Schema(
        description = "이 카드가 놓인 자리의 의미를 사용자 언어로 표기한 값",
        example = "현재 · 상황",
    )
    val position: String,
    @field:Schema(description = "역방향 여부", example = "false")
    val reversed: Boolean,
    @field:Schema(description = "이 카드를 한 단어로 압축한 키워드", example = "선택")
    val keyword: String,
    @field:Schema(
        description = "자리의 의미와 카드의 상징을 연결한 해석 (2~3문장)",
        example = "연인 카드는 지금 당신이 마음을 어느 쪽으로 둘지 스스로 알고 있다고 말합니다. ...",
    )
    val interpretation: String,
)
