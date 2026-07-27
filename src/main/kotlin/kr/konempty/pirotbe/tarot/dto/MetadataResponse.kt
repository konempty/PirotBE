package kr.konempty.pirotbe.tarot.dto

import io.swagger.v3.oas.annotations.media.Schema
import kr.konempty.pirotbe.tarot.domain.ReadingCategory
import kr.konempty.pirotbe.tarot.domain.TarotCard

@Schema(
    name = "ReadingCategoryResponse",
    description = "선택 가능한 점괘 종류와 그에 필요한 카드 수 / 파이코인 금액.",
)
data class ReadingCategoryResponse(
    @field:Schema(description = "점괘 종류 코드", example = "career")
    val code: String,
    @field:Schema(description = "이 점괘에서 뽑아야 하는 카드 수", example = "3")
    val cardCount: Int,
    @field:Schema(description = "결제해야 하는 파이코인 수량 (π)", example = "4")
    val piCoinPrice: Int,
    @field:Schema(description = "주제의 영문 표기. 화면 문구는 프론트엔드 i18n 리소스를 사용한다.", example = "Career & Work")
    val topic: String,
) {
    companion object {
        fun from(category: ReadingCategory) =
            ReadingCategoryResponse(
                code = category.code,
                cardCount = category.cardCount,
                piCoinPrice = category.piCoinPrice,
                topic = category.topic,
            )
    }
}

@Schema(
    name = "TarotCardResponse",
    description = "78장 덱의 카드 한 장에 대한 메타데이터. 프론트엔드 덱 데이터와 `id` 가 일치하는지 검증할 때 사용한다.",
)
data class TarotCardResponse(
    @field:Schema(description = "덱 인덱스 (0~77)", example = "22")
    val id: Int,
    @field:Schema(description = "정식 영문 카드 이름", example = "Ace of Wands")
    val name: String,
    @field:Schema(description = "메이저 / 마이너 아르카나", example = "MINOR")
    val arcana: String,
    @field:Schema(description = "마이너 아르카나의 수트. 메이저 아르카나는 null.", example = "WANDS", nullable = true)
    val suit: String?,
    @field:Schema(description = "마이너 아르카나의 랭크. 메이저 아르카나는 null.", example = "Ace", nullable = true)
    val rank: String?,
) {
    companion object {
        fun from(card: TarotCard) =
            TarotCardResponse(
                id = card.id,
                name = card.cardName,
                arcana = card.arcana.name,
                suit = card.suit?.name,
                rank = card.rank,
            )
    }
}
