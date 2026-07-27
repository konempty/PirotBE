package kr.konempty.pirotbe

import kr.konempty.pirotbe.tarot.TarotController
import kr.konempty.pirotbe.tarot.TarotReadingService
import kr.konempty.pirotbe.tarot.ai.SpringAiTarotInterpreter
import kr.konempty.pirotbe.tarot.ai.TarotInterpreter
import kr.konempty.pirotbe.tarot.ai.TarotPromptFactory
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.Clock

@SpringBootTest
@DisplayName("애플리케이션 컨텍스트")
class PirotBeApplicationTests
    @Autowired
    constructor(
        private val controller: TarotController,
        private val readingService: TarotReadingService,
        private val interpreter: TarotInterpreter,
        private val promptFactory: TarotPromptFactory,
        private val clock: Clock,
    ) {
        @Test
        fun `컨텍스트가 뜨고 타로 관련 빈이 모두 등록된다`() {
            assertThat(controller).isNotNull()
            assertThat(readingService).isNotNull()
            assertThat(promptFactory).isNotNull()
            assertThat(clock).isNotNull()
        }

        @Test
        fun `해석 포트는 Spring AI 어댑터로 주입된다`() {
            // 모델을 교체할 때 이 구현체만 바뀌고 상위 계층은 그대로여야 한다.
            assertThat(interpreter).isInstanceOf(SpringAiTarotInterpreter::class.java)
        }
    }
