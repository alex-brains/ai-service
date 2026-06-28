package ai_service.dto

import java.util.*

// Класс для входящего запроса от UI
data class ChatRequestDto(
    val sessionId: UUID,
    val text: String
)

// Класс для исходящего ответа от ИИ к UI
data class ChatResponseDto(
    val text: String
)