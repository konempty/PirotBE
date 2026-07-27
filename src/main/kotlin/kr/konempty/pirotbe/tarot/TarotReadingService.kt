package kr.konempty.pirotbe.tarot

import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.ai.TarotInterpretationCommand
import kr.konempty.pirotbe.tarot.ai.TarotInterpreter
import kr.konempty.pirotbe.tarot.domain.DrawnCard
import kr.konempty.pirotbe.tarot.domain.TarotCard
import kr.konempty.pirotbe.tarot.dto.CardInterpretation
import kr.konempty.pirotbe.tarot.dto.TarotReadingRequest
import kr.konempty.pirotbe.tarot.dto.TarotReadingResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.util.UUID

/**
 * 타로 해석 유스케이스.
 *
 * 1. 요청 정합성 검증 (카드 수 / 중복 / 존재하는 카드인지)
 * 2. (TODO) 파이코인 결제 검증
 * 3. 카드를 스프레드 자리에 배치
 * 4. [TarotInterpreter] 로 사용자 언어의 해석 생성
 * 5. 서버가 알고 있는 카드 식별 정보와 병합해서 응답 조립
 */
@Service
class TarotReadingService(
    private val interpreter: TarotInterpreter,
    private val clock: Clock,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createReading(
        request: TarotReadingRequest,
        language: ReadingLanguage,
    ): TarotReadingResponse {
        request.validateAgainstCategory()

        val category = request.category
        val cards =
            request.cards.map { drawn ->
                val card =
                    TarotCard.findById(drawn.cardId)
                        ?: throw IllegalArgumentException("존재하지 않는 카드 id 입니다: ${drawn.cardId}")
                card to drawn.reversed
            }

        // TODO(payment): 파이코인 결제 검증을 이 위치에서 수행한다.
        //  1) 요청에 함께 온 paymentId 로 Pi Platform API `GET /v2/payments/{paymentId}` 조회
        //  2) 조회 결과의 amount 가 category.piCoinPrice 와 일치하는지 확인
        //  3) status.developer_approved / status.transaction_verified 가 true 인지 확인
        //  4) 이미 해석에 사용된 paymentId 가 아닌지 확인 (멱등성 - 같은 결제로 재요청 시 기존 해석 반환)
        //  5) 검증 실패 시 402 Payment Required 로 응답
        //  해석 생성이 성공한 뒤에는 `POST /v2/payments/{paymentId}/complete` 를 호출해 결제를 확정한다.
        //  해석 생성이 실패하면 `POST /v2/payments/{paymentId}/cancel` 로 취소해 사용자에게 파이코인이 청구되지 않게 한다.
        log.debug(
            "타로 해석 시작. category={}, cards={}, language={} (결제 검증 미구현)",
            category.code,
            cards.map { it.first.id },
            language.tag,
        )

        val spread = DrawnCard.spread(category, cards)
        val draft =
            interpreter.interpret(
                TarotInterpretationCommand(
                    category = category,
                    cards = spread,
                    question = request.question,
                    language = language,
                ),
            )

        // 모델이 order 를 뒤섞어 보내는 경우가 있어 순서를 신뢰하지 않고 order 기준으로 정렬해 병합한다.
        val draftsByOrder = draft.cards.sortedBy { it.order }
        val interpretations =
            spread.mapIndexed { index, drawn ->
                val cardDraft = draftsByOrder[index]
                CardInterpretation(
                    order = drawn.order,
                    cardId = drawn.card.id,
                    cardName = drawn.card.cardName,
                    localizedCardName = cardDraft.localizedCardName,
                    position = cardDraft.position,
                    reversed = drawn.reversed,
                    keyword = cardDraft.keyword,
                    interpretation = cardDraft.interpretation,
                )
            }

        return TarotReadingResponse(
            readingId = UUID.randomUUID().toString(),
            category = category.code,
            language = language.tag,
            title = draft.title,
            summary = draft.summary,
            cards = interpretations,
            advice = draft.advice,
            luckyKeywords = draft.luckyKeywords,
            createdAt = clock.instant(),
        )
    }
}
