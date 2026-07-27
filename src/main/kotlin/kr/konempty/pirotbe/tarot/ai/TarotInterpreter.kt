package kr.konempty.pirotbe.tarot.ai

import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.domain.DrawnCard
import kr.konempty.pirotbe.tarot.domain.ReadingCategory

/**
 * 타로 해석 생성 포트.
 *
 * 서비스 계층은 이 인터페이스만 알고 있으므로, LLM 제공자를 Gemini -> 다른 모델로 바꿀 때
 * 구현체([SpringAiTarotInterpreter])만 교체하면 된다. 테스트에서도 이 포트를 가짜 구현으로 대체한다.
 */
interface TarotInterpreter {
    fun interpret(command: TarotInterpretationCommand): TarotReadingDraft
}

/**
 * 해석에 필요한 모든 입력. 프롬프트를 만들 때 필요한 정보가 여기에 다 모여 있다.
 */
data class TarotInterpretationCommand(
    val category: ReadingCategory,
    val cards: List<DrawnCard>,
    val question: String?,
    /** 해석 결과를 작성할 언어. 요청의 `Accept-Language` 로 결정된다. */
    val language: ReadingLanguage,
)

/** LLM 호출 자체가 실패했거나, 응답을 해석 결과로 변환할 수 없을 때 발생한다. */
class TarotInterpretationException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
