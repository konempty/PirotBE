package kr.konempty.pirotbe.common

import kr.konempty.pirotbe.tarot.ai.TarotInterpretationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

/**
 * API 예외를 RFC 9457 `application/problem+json` 형태로 변환한다.
 */
@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 카드 수 불일치, 카드 중복, 존재하지 않는 카드 id 등 도메인 규칙 위반.
     */
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(e: IllegalArgumentException): ProblemDetail = problem(HttpStatus.BAD_REQUEST, e.message ?: "잘못된 요청입니다.")

    /**
     * LLM 호출 실패 또는 응답 형식 오류. 클라이언트 잘못이 아니므로 502 로 응답한다.
     */
    @ExceptionHandler(TarotInterpretationException::class)
    fun handleInterpretationFailure(e: TarotInterpretationException): ProblemDetail {
        log.error("타로 해석 생성 실패", e)
        return problem(HttpStatus.BAD_GATEWAY, e.message ?: "타로 해석을 생성하지 못했습니다.")
    }

    private fun problem(
        status: HttpStatus,
        detail: String,
    ): ProblemDetail = ProblemDetail.forStatusAndDetail(status, detail).apply { title = status.reasonPhrase }

    /**
     * `@Valid` 검증 실패 메시지를 사람이 읽을 수 있는 한 줄로 합친다.
     * ([MethodArgumentNotValidException] 은 부모 클래스가 이미 처리하므로 detail 만 보강한다.)
     */
    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ) = super.handleMethodArgumentNotValid(ex, headers, status, request).also { response ->
        (response?.body as? ProblemDetail)?.detail =
            ex.bindingResult.fieldErrors
                .takeIf { it.isNotEmpty() }
                ?.joinToString(separator = " ") { "${it.field}: ${it.defaultMessage}" }
                ?: ex.message
    }

    /**
     * 요청 본문을 역직렬화하지 못한 경우. 기본 메시지("Failed to read request")는 원인을 알 수 없으므로,
     * 지원하지 않는 `category` 값처럼 도메인이 던진 사유가 있으면 그 메시지를 노출한다.
     */
    override fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ) = super.handleHttpMessageNotReadable(ex, headers, status, request).also { response ->
        domainReason(ex)?.let { reason -> (response?.body as? ProblemDetail)?.detail = reason }
    }

    /** 예외 원인 체인에서 도메인이 직접 던진 [IllegalArgumentException] 메시지를 찾는다. */
    private fun domainReason(throwable: Throwable): String? =
        generateSequence(throwable) { current -> current.cause?.takeIf { it !== current } }
            .filterIsInstance<IllegalArgumentException>()
            .firstOrNull()
            ?.message
}
