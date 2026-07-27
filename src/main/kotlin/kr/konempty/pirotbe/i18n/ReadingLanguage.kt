package kr.konempty.pirotbe.i18n

import java.util.Locale

/**
 * 타로 해석 결과를 생성할 수 있는 언어.
 *
 * [tag] 는 BCP-47 언어 태그이며, [promptName] 은 Gemini 에게 "이 언어로 답해라" 라고 지시할 때 사용한다.
 * 프론트엔드가 UI 에서 노출하는 언어는 ko / en / ja / zh 4종이지만,
 * `Accept-Language` 로 다른 언어가 들어와도 해석 자체는 가능하도록 폭넓게 지원한다.
 */
enum class ReadingLanguage(
    val tag: String,
    /** Gemini 프롬프트에 넣는 언어 이름. 자국어 표기를 함께 넣어 오해를 줄인다. */
    val promptName: String,
) {
    KOREAN("ko", "Korean (한국어)"),
    ENGLISH("en", "English"),
    JAPANESE("ja", "Japanese (日本語)"),
    CHINESE_SIMPLIFIED("zh", "Simplified Chinese (简体中文)"),
    CHINESE_TRADITIONAL("zh-TW", "Traditional Chinese (繁體中文)"),
    SPANISH("es", "Spanish (Español)"),
    PORTUGUESE("pt", "Portuguese (Português)"),
    FRENCH("fr", "French (Français)"),
    GERMAN("de", "German (Deutsch)"),
    ITALIAN("it", "Italian (Italiano)"),
    RUSSIAN("ru", "Russian (Русский)"),
    TURKISH("tr", "Turkish (Türkçe)"),
    VIETNAMESE("vi", "Vietnamese (Tiếng Việt)"),
    INDONESIAN("id", "Indonesian (Bahasa Indonesia)"),
    THAI("th", "Thai (ไทย)"),
    HINDI("hi", "Hindi (हिन्दी)"),
    ARABIC("ar", "Arabic (العربية)"),
    ;

    val locale: Locale get() = Locale.forLanguageTag(tag)

    companion object {
        /** `Accept-Language` 를 해석할 수 없을 때 사용하는 기본 언어. */
        val DEFAULT = ENGLISH

        /**
         * BCP-47 태그 -> 언어 매핑.
         *
         * `zh-Hant` / `zh-HK` 처럼 실제로 자주 들어오는 변형은 번체 중국어로 별칭 처리한다.
         */
        private val BY_TAG: Map<String, ReadingLanguage> =
            buildMap {
                ReadingLanguage.entries.forEach { language -> put(language.tag.lowercase(), language) }
                put("zh-hant", CHINESE_TRADITIONAL)
                put("zh-hk", CHINESE_TRADITIONAL)
                put("zh-mo", CHINESE_TRADITIONAL)
                put("zh-hans", CHINESE_SIMPLIFIED)
                put("zh-cn", CHINESE_SIMPLIFIED)
                put("zh-sg", CHINESE_SIMPLIFIED)
                put("pt-br", PORTUGUESE)
                put("in", INDONESIAN) // Locale 의 구형 인도네시아어 코드
            }

        private val LOOKUP_TAGS: List<String> = BY_TAG.keys.toList()

        /**
         * `Accept-Language` 헤더 값에서 사용할 언어를 결정한다.
         *
         * q-value 우선순위를 반영해서 가장 선호하는 지원 언어를 고르고, 매칭되는 언어가 없으면 [DEFAULT] 로 폴백한다.
         * 예) `ko-KR,ko;q=0.9,en;q=0.8` -> [KOREAN]
         */
        fun fromAcceptLanguage(headerValue: String?): ReadingLanguage {
            if (headerValue.isNullOrBlank()) return DEFAULT
            val ranges =
                runCatching { Locale.LanguageRange.parse(headerValue) }
                    .getOrElse { return DEFAULT }
            val matched = Locale.lookupTag(ranges, LOOKUP_TAGS) ?: return DEFAULT
            return BY_TAG[matched.lowercase()] ?: DEFAULT
        }
    }
}
