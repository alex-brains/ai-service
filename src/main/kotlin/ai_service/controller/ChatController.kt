package ai_service.controller

import ai_service.agent.InterviewCompanion
import ai_service.dto.ChatRequestDto
import ai_service.dto.ChatResponseDto
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("api/v1/chat")
@CrossOrigin(origins = ["*"]) // ["http://localhost:5173"]
class ChatController(
    private val interviewCompanion: InterviewCompanion
) {
    //временный хард-код
    private val hardcodedSessionId = java.util.UUID.fromString("00000000-0000-0000-0000-000000000000")

    @PostMapping
    fun handleChatMessage(
        //@RequestHeader("X-Session-Id") sessionId: java.util.UUID,
        @RequestBody request: ChatRequestDto
    ): ChatResponseDto {
        // Передаем в агент хардкодную сессию и текст из DTO
        val reply = interviewCompanion.chat(hardcodedSessionId, request.text)

        // Возвращаем JSON-ответ
        return ChatResponseDto(text = reply)
    }
}