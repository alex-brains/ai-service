package ai_service.config

import dev.langchain4j.memory.chat.ChatMemoryProvider
import dev.langchain4j.memory.chat.MessageWindowChatMemory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AiAgentConfiguration {
    @Bean
    fun memoryProvider(): ChatMemoryProvider {
        return ChatMemoryProvider { _ ->
            MessageWindowChatMemory.withMaxMessages(20)
        }
    }
}