package kr.konempty.pirotbe.tarot.domain

/**
 * 스프레드에 놓인 카드 한 장. 뽑힌 카드와 그 카드가 놓인 자리의 의미를 함께 들고 있다.
 *
 * @param order 스프레드 상의 순서 (1부터 시작)
 * @param position 자리의 의미(영문). Gemini 가 사용자 언어로 번역해서 응답한다.
 */
data class DrawnCard(
    val order: Int,
    val card: TarotCard,
    val position: String,
    val reversed: Boolean,
) {
    companion object {
        /**
         * 카드 id 목록을 스프레드로 배치한다.
         *
         * [ReadingCategory.positions] 의 순서대로 자리 의미를 붙인다.
         * 자리 정의보다 카드가 많은 경우(방어 코드)에는 순번을 자리 이름으로 사용한다.
         */
        fun spread(
            category: ReadingCategory,
            cards: List<Pair<TarotCard, Boolean>>,
        ): List<DrawnCard> =
            cards.mapIndexed { index, (card, reversed) ->
                DrawnCard(
                    order = index + 1,
                    card = card,
                    position = category.positions.getOrElse(index) { "Card ${index + 1}" },
                    reversed = reversed,
                )
            }
    }
}
