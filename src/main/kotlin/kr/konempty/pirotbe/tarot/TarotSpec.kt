package kr.konempty.pirotbe.tarot

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import kr.konempty.pirotbe.tarot.dto.ReadingCategoryResponse
import kr.konempty.pirotbe.tarot.dto.TarotCardResponse
import kr.konempty.pirotbe.tarot.dto.TarotReadingRequest
import kr.konempty.pirotbe.tarot.dto.TarotReadingResponse

/**
 * 타로 API 명세.
 *
 * 컨트롤러의 가독성을 위해 Swagger 어노테이션은 전부 이 인터페이스에 선언하고,
 * [TarotController] 는 이 인터페이스를 구현하며 실제 로직만 갖는다.
 */
@Tag(
    name = "Tarot",
    description = """
        AI 타로 해석 API.

        ## 이용 흐름
        1. `GET /api/v1/tarot/categories` 로 점괘 종류별 카드 수 / 파이코인 금액을 조회한다.
        2. 사용자가 점괘 종류를 고르고 파이코인으로 결제한다. **(결제 검증은 아직 미구현)**
        3. 사용자가 78장 덱에서 필요한 수만큼 카드를 뽑는다.
        4. `POST /api/v1/tarot/readings` 로 뽑은 카드를 보내 AI 해석을 받는다.

        ## 다국어
        모든 엔드포인트는 표준 `Accept-Language` 헤더를 사용한다.
        해석 요청 시 이 헤더로 결정된 언어로 AI 가 해석문을 작성하며,
        지원하지 않는 언어가 오면 영어(`en`)로 폴백한다.
        응답의 `language` 필드에 실제로 사용된 언어가 담긴다.
    """,
)
interface TarotSpec {
    @Operation(
        summary = "점괘 종류 목록 조회",
        description = """
            선택 가능한 점괘 종류 5종과 각 종류에 필요한 카드 수 / 파이코인 결제 금액을 반환한다.

            프론트엔드가 가격 정책을 하드코딩하지 않도록 서버를 단일 출처로 사용하기 위한 엔드포인트다.
            화면에 노출되는 주제명·설명 문구는 프론트엔드 i18n 리소스를 사용하고, 이 API 는 코드와 수치만 제공한다.
        """,
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "조회 성공",
            content = [
                Content(
                    mediaType = "application/json",
                    array = ArraySchema(schema = Schema(implementation = ReadingCategoryResponse::class)),
                    examples = [
                        ExampleObject(
                            name = "전체 점괘 종류",
                            value = """
                                [
                                  { "code": "today",   "cardCount": 1, "piCoinPrice": 1, "topic": "Daily Fortune" },
                                  { "code": "love",    "cardCount": 3, "piCoinPrice": 3, "topic": "Love & Compatibility" },
                                  { "code": "money",   "cardCount": 3, "piCoinPrice": 3, "topic": "Money & Wealth" },
                                  { "code": "career",  "cardCount": 3, "piCoinPrice": 4, "topic": "Career & Work" },
                                  { "code": "overall", "cardCount": 5, "piCoinPrice": 7, "topic": "Full Life Reading" }
                                ]
                            """,
                        ),
                    ],
                ),
            ],
        ),
    )
    fun getCategories(): List<ReadingCategoryResponse>

    @Operation(
        summary = "78장 덱 메타데이터 조회",
        description = """
            서버가 인식하는 78장 덱 전체를 반환한다. 배열 순서와 `id` 가 프론트엔드 덱 데이터와 동일해야 한다.

            해석 요청에서 보내는 `cardId` 는 여기 있는 `id` 값이다.
            - `0` ~ `21` : 메이저 아르카나 (The Fool ~ The World)
            - `22` ~ `35` : 완드 (Ace ~ King)
            - `36` ~ `49` : 컵 (Ace ~ King)
            - `50` ~ `63` : 소드 (Ace ~ King)
            - `64` ~ `77` : 펜타클 (Ace ~ King)
        """,
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "조회 성공 (항상 78개)"),
    )
    fun getCards(): List<TarotCardResponse>

    @Operation(
        summary = "타로 해석 생성",
        description = """
            사용자가 뽑은 카드를 AI 에게 해석시켜 결과를 돌려준다.

            ### 요청 규칙
            - `cards` 배열의 길이는 점괘 종류가 요구하는 카드 수와 **정확히** 같아야 한다.
              (`today` 1장 / `love`·`money`·`career` 3장 / `overall` 5장)
            - 같은 카드를 두 번 보낼 수 없다.
            - 배열 순서가 그대로 스프레드 자리 순서로 해석된다.
              3장 스프레드는 `과거·원인 → 현재·상황 → 미래·흐름`,
              5장 스프레드는 `핵심 → 장애물 → 과거 → 미래 → 결론` 순서다.
            - `question` 은 선택이다. 넣으면 해석이 그 질문에 초점을 맞춘다.

            ### 응답 언어
            `Accept-Language` 헤더로 결정된다. 지원 언어는
            `ko`, `en`, `ja`, `zh`, `zh-TW`, `es`, `pt`, `fr`, `de`, `it`, `ru`, `tr`, `vi`, `id`, `th`, `hi`, `ar` 이며
            매칭되지 않으면 `en` 으로 폴백한다. 실제 사용된 언어는 응답의 `language` 로 확인할 수 있다.

            ### 응답 시간
            AI 호출이 포함되어 있어 보통 3~15초가 소요된다. 프론트엔드는 충분한 타임아웃과 로딩 UI 를 준비해야 한다.

            > **참고:** 파이코인 결제 검증은 아직 구현되지 않았다. 현재는 결제 없이 호출할 수 있다.
        """,
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "해석 생성 성공",
            content = [
                Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = TarotReadingResponse::class),
                    examples = [
                        ExampleObject(
                            name = "연애·궁합 3장 해석 (ko)",
                            value = """
                                {
                                  "readingId": "3f0b8f22-6b1e-4a91-9f0f-0c4b7f2f9a11",
                                  "category": "love",
                                  "language": "ko",
                                  "title": "마음이 흐르는 방향을 믿어도 좋을 때",
                                  "summary": "지금의 인연은 서로를 알아가는 초반을 지나 조금 더 단단한 자리로 옮겨 가는 중입니다. 다만 상대의 속도를 기다려 주는 여유가 필요합니다.",
                                  "cards": [
                                    {
                                      "order": 1,
                                      "cardId": 17,
                                      "cardName": "The Star",
                                      "localizedCardName": "별",
                                      "position": "과거 · 원인",
                                      "reversed": false,
                                      "keyword": "희망",
                                      "interpretation": "이 관계는 조용한 기대에서 시작되었습니다. 크게 드러내지 않았지만 마음 한쪽은 계속 그 사람을 향하고 있었습니다."
                                    },
                                    {
                                      "order": 2,
                                      "cardId": 6,
                                      "cardName": "The Lovers",
                                      "localizedCardName": "연인",
                                      "position": "현재 · 상황",
                                      "reversed": false,
                                      "keyword": "선택",
                                      "interpretation": "지금은 마음을 어디에 둘지 스스로 알고 있는 시기입니다. 확인받기보다 먼저 표현하는 쪽이 흐름을 만듭니다."
                                    },
                                    {
                                      "order": 3,
                                      "cardId": 21,
                                      "cardName": "The World",
                                      "localizedCardName": "세계",
                                      "position": "미래 · 흐름",
                                      "reversed": false,
                                      "keyword": "완성",
                                      "interpretation": "한 단계가 마무리되며 관계의 성격이 분명해집니다. 애매함이 걷히고 서로의 자리가 정해집니다."
                                    }
                                  ],
                                  "advice": "먼저 안부를 묻는 짧은 연락 한 통이 지금 가장 큰 변화를 만듭니다.",
                                  "luckyKeywords": ["설렘", "용기", "솔직함"],
                                  "createdAt": "2026-07-27T04:12:33.412Z"
                                }
                            """,
                        ),
                    ],
                ),
            ],
        ),
        ApiResponse(
            responseCode = "400",
            description = """
                요청이 잘못된 경우.
                - 점괘 종류에 필요한 카드 수와 `cards` 길이가 다름
                - 같은 카드를 중복해서 보냄
                - `cardId` 가 0~77 범위를 벗어남
                - 지원하지 않는 `category` 값
            """,
            content = [
                Content(
                    mediaType = "application/problem+json",
                    examples = [
                        ExampleObject(
                            name = "카드 수 불일치",
                            value = """
                                {
                                  "type": "about:blank",
                                  "title": "Bad Request",
                                  "status": 400,
                                  "detail": "'love' 점괘는 카드 3장이 필요하지만 2장이 전달되었습니다.",
                                  "instance": "/api/v1/tarot/readings"
                                }
                            """,
                        ),
                    ],
                ),
            ],
        ),
        ApiResponse(
            responseCode = "502",
            description = "AI 해석 생성 실패 (모델 호출 오류 / 응답 형식 오류). 재시도하면 대부분 성공한다.",
            content = [Content(mediaType = "application/problem+json")],
        ),
    )
    fun createReading(
        @Parameter(
            `in` = ParameterIn.HEADER,
            name = "Accept-Language",
            description = """
                해석문을 작성할 언어. 표준 `Accept-Language` 형식(q-value 포함)을 그대로 사용한다.
                예) `ko-KR,ko;q=0.9,en;q=0.8` -> 한국어로 해석.
                생략하거나 지원하지 않는 언어만 들어오면 영어로 해석한다.
            """,
            example = "ko-KR,ko;q=0.9,en;q=0.8",
            required = false,
            schema = Schema(type = "string"),
        )
        acceptLanguage: String?,
        request: TarotReadingRequest,
    ): TarotReadingResponse
}
