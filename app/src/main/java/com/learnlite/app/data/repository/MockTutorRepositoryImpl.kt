package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.MessageRole
import com.learnlite.app.domain.model.TutorMessage
import com.learnlite.app.domain.repository.TutorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import javax.inject.Inject

class MockTutorRepositoryImpl @Inject constructor() : TutorRepository {

    private val messagesFlow = MutableStateFlow<List<TutorMessage>>(
        listOf(
            TutorMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.SYSTEM,
                content = "Demo Mode: I am a mock AI tutor. Try asking me about Photosynthesis, Quadratic Equations, or Newton's laws.",
                timestamp = System.currentTimeMillis()
            )
        )
    )

    override fun getConversationHistory(): Flow<List<TutorMessage>> = messagesFlow

    override suspend fun sendMessage(messageContent: String, language: String): Result<TutorMessage> {
        val userMessage = TutorMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.USER,
            content = messageContent,
            timestamp = System.currentTimeMillis()
        )
        
        // Add user message
        val currentMessages = messagesFlow.value.toMutableList()
        currentMessages.add(userMessage)
        messagesFlow.value = currentMessages

        // Simulate network delay
        delay(1000)

        // Generate deterministic response based on keywords and language
        val lowerContent = messageContent.lowercase()
        
        val responseText = when {
            "photosynthesis" in lowerContent -> {
                if (language == "Hindi") "प्रकाश संश्लेषण वह प्रक्रिया है जिसके द्वारा पौधे अपना भोजन बनाते हैं।"
                else "Photosynthesis is the process by which green plants and some other organisms use sunlight to synthesize foods from carbon dioxide and water."
            }
            "quadratic" in lowerContent -> {
                if (language == "Hindi") "एक द्विघात समीकरण का मानक रूप ax² + bx + c = 0 है।"
                else "A quadratic equation is a second-degree polynomial equation. The standard form is ax² + bx + c = 0."
            }
            "newton" in lowerContent -> {
                if (language == "Odia") "ନିଉଟନ୍ ଙ୍କର ୩ଟି ନିୟମ ଅଛି ।"
                else "Newton's laws of motion are three basic laws of classical mechanics that describe the relationship between the motion of an object and the forces acting on it."
            }
            "questions" in lowerContent || "practice" in lowerContent -> {
                "Here are some practice questions:\n1. What is the formula for force?\n2. State the first law of thermodynamics."
            }
            else -> {
                "[Demo Mode] I only have responses prepared for Photosynthesis, Quadratic Equations, and Newton's laws. For a real backend, this would connect to a Gemini API."
            }
        }

        val assistantMessage = TutorMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.ASSISTANT,
            content = responseText,
            timestamp = System.currentTimeMillis(),
            isReadAloudSupported = true
        )
        
        val newMessages = messagesFlow.value.toMutableList()
        newMessages.add(assistantMessage)
        messagesFlow.value = newMessages

        return Result.success(assistantMessage)
    }

    override suspend fun clearHistory() {
        messagesFlow.value = listOf(
            TutorMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.SYSTEM,
                content = "Demo Mode: Conversation cleared. How can I help you?",
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
