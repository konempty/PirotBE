package kr.konempty.pirotbe.tarot

import jakarta.validation.Valid
import kr.konempty.pirotbe.i18n.ReadingLanguage
import kr.konempty.pirotbe.tarot.domain.ReadingCategory
import kr.konempty.pirotbe.tarot.domain.TarotCard
import kr.konempty.pirotbe.tarot.dto.ReadingCategoryResponse
import kr.konempty.pirotbe.tarot.dto.TarotCardResponse
import kr.konempty.pirotbe.tarot.dto.TarotReadingRequest
import kr.konempty.pirotbe.tarot.dto.TarotReadingResponse
import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 타로 API 진입점. API 문서(Swagger) 정의는 [TarotSpec] 에 있다.
 */
@RestController
@RequestMapping("/api/v1/tarot")
class TarotController(
    private val readingService: TarotReadingService,
) : TarotSpec {
    @GetMapping("/categories")
    override fun getCategories(): List<ReadingCategoryResponse> = ReadingCategory.entries.map(ReadingCategoryResponse::from)

    @GetMapping("/cards")
    override fun getCards(): List<TarotCardResponse> = TarotCard.entries.map(TarotCardResponse::from)

    @PostMapping("/readings")
    override fun createReading(
        @RequestHeader(name = HttpHeaders.ACCEPT_LANGUAGE, required = false) acceptLanguage: String?,
        @Valid @RequestBody request: TarotReadingRequest,
    ): TarotReadingResponse = readingService.createReading(request, ReadingLanguage.fromAcceptLanguage(acceptLanguage))
}
