package ai_service.tools

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class SrsDataBaseTools {
    private val log = org.slf4j.LoggerFactory.getLogger(SrsDataBaseTools::class.java)
    private val restClient = RestClient.builder()
        .baseUrl("http://localhost:8080/api/v1")
        .build()

    @Tool("Запросить следующий вопрос по SRS для пользователя. Возвращает текст вопроса и ID.")
    fun getNextSrsQuestion(): String {
        log.info(">>> Tool вызван: getNextSrsQuestion")
        return try {
            val result = restClient.get()
                .uri("/study/next?itemType=QUESTION")
                .retrieve()
                .body(String::class.java) ?: "Вопросов не найдено"
            log.info(">>> Ответ от бэкенда: $result")
            result
        } catch (e: Exception) {
            log.error(">>> Ошибка: ${e.message}")
            "База знаний недоступна. Задай вопрос из своей памяти."
        }
    }

    @Tool("Отметить вопрос как отвеченный правильно. Передай reviewId из результата getNextSrsQuestion.")
    fun markCorrect(@P("ID ревью из поля reviewId") reviewId: Long): String {
        return try {
            restClient.post()
                .uri("/study/$reviewId/correct")
                .retrieve()
                .body(String::class.java) ?: "ok"
        } catch (e: Exception) {
            "Не удалось сохранить результат"
        }
    }

    @Tool("Отметить вопрос как отвеченный неправильно. Передай reviewId из результата getNextSrsQuestion.")
    fun markIncorrect(@P("ID ревью из поля reviewId") reviewId: Long): String {
        return try {
            restClient.post()
                .uri("/study/$reviewId/incorrect")
                .retrieve()
                .body(String::class.java) ?: "ok"
        } catch (e: Exception) {
            "Не удалось сохранить результат"
        }
    }

    @Tool("Получить статистику: сколько вопросов ожидает повторения сегодня.")
    fun getStudyStats(): String {
        return try {
            restClient.get()
                .uri("/study/stats")
                .retrieve()
                .body(String::class.java) ?: "Статистика недоступна"
        } catch (e: Exception) {
            "Статистика недоступна"
        }
    }

    @Tool("Добавить новый вопрос в базу знаний. Используй когда пользователь просит запомнить что-то новое.")
    fun createQuestion(
        @P("ID топика (темы). Если неизвестен, используй 1") topicId: Long,
        @P("Текст вопроса") questionText: String,
        @P("Эталонный ответ") answerText: String
    ): String {
        return try {
            val body = mapOf(
                "topicId" to topicId,
                "questionText" to questionText,
                "answerText" to answerText
            )
            restClient.post()
                .uri("/questions")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String::class.java) ?: "Вопрос создан"
        } catch (e: Exception) {
            "Не удалось сохранить вопрос: ${e.message}"
        }
    }
}