package kr.konempty.pirotbe.tarot.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import kr.konempty.pirotbe.tarot.domain.ReadingCategory

@Schema(
    name = "TarotReadingRequest",
    description = """
        타로 해석 요청.

        사용자가 선택한 점괘 종류(`category`)와, 덱에서 뽑은 카드 목록(`cards`)을 담는다.
        `cards` 의 길이는 점괘 종류가 요구하는 카드 수와 정확히 같아야 한다
        (`today` 1장, `love` / `money` / `career` 3장, `overall` 5장).
        카드 목록의 순서가 그대로 스프레드 자리 순서(과거 → 현재 → 미래 등)로 해석된다.
    """,
)
data class TarotReadingRequest(
    @field:Schema(
        description = "점괘 종류. 종류별로 필요한 카드 수와 파이코인 결제 금액이 다르다.",
        example = "love",
        requiredMode = Schema.RequiredMode.REQUIRED,
        allowableValues = ["today", "love", "money", "career", "overall"],
    )
    val category: ReadingCategory,
    @field:Schema(
        description = "사용자가 뽑은 카드 목록. 배열 순서 = 스프레드에 놓인 순서.",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minLength = 1,
        maxLength = 5,
    )
    @field:NotEmpty(message = "뽑은 카드 목록은 비어 있을 수 없습니다.")
    @field:Size(max = 5, message = "한 번에 최대 5장까지 해석할 수 있습니다.")
    @field:Valid
    val cards: List<DrawnCardRequest>,
    @field:Schema(
        description = """
            사용자가 직접 입력한 질문(선택). 입력되면 해석이 이 질문에 초점을 맞춘다.
            사용자 언어로 자유롭게 입력할 수 있다.
        """,
        example = "요즘 마음이 가는 사람과 잘 될 수 있을까요?",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED,
        maxLength = 300,
    )
    @field:Size(max = 300, message = "질문은 300자 이하로 입력해 주세요.")
    val question: String? = null,
    // TODO(payment): 파이코인 결제 연동 시 결제 식별자를 여기서 함께 받는다.
    //  - Pi Platform API 의 `paymentId` (Pi SDK `createPayment` 콜백에서 전달받은 값)
    //  - 서버는 이 값으로 Pi Platform `/v2/payments/{paymentId}` 를 조회해서
    //    (1) 결제 금액이 category.piCoinPrice 와 일치하는지
    //    (2) `developer_approved` / `transaction_verified` 상태인지
    //    (3) 아직 해석에 사용되지 않은 결제인지(중복 사용 방지)
    //    를 검증한 뒤에 해석을 진행하고, 응답 성공 후 `/complete` 를 호출해야 한다.
    // val paymentId: String,
) {
    /** 요청 자체의 정합성(카드 수, 중복 여부)을 검증한다. */
    fun validateAgainstCategory() {
        require(cards.size == category.cardCount) {
            "'${category.code}' 점괘는 카드 ${category.cardCount}장이 필요하지만 ${cards.size}장이 전달되었습니다."
        }
        val duplicated =
            cards
                .groupingBy { it.cardId }
                .eachCount()
                .filterValues { it > 1 }
                .keys
        require(duplicated.isEmpty()) {
            "같은 카드를 중복해서 뽑을 수 없습니다. 중복된 카드 id: ${duplicated.sorted()}"
        }
    }
}

@Schema(
    name = "DrawnCardRequest",
    description = "사용자가 뽑은 카드 한 장.",
)
data class DrawnCardRequest(
    @field:Schema(
        description = """
            78장 덱의 카드 인덱스. 프론트엔드 덱 데이터의 `id` 와 동일하다.
            0~21 은 메이저 아르카나, 22~35 완드, 36~49 컵, 50~63 소드, 64~77 펜타클.
        """,
        example = "6",
        minimum = "0",
        maximum = "77",
        requiredMode = Schema.RequiredMode.REQUIRED,
    )
    @field:Min(value = 0, message = "카드 id 는 0 이상이어야 합니다.")
    @field:Max(value = 77, message = "카드 id 는 77 이하여야 합니다.")
    val cardId: Int,
    @field:Schema(
        description = "역방향으로 뽑혔는지 여부. 생략하면 정방향(false)으로 해석한다.",
        example = "false",
        defaultValue = "false",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED,
    )
    val reversed: Boolean = false,
)
