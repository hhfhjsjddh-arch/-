package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap

class GeminiChatService {

    private val modelCache = ConcurrentHashMap<Pair<GeminiModelTier, AssistantRole>, GenerativeModel>()

    private fun getOrCreateModel(tier: GeminiModelTier, role: AssistantRole): GenerativeModel {
        return modelCache.getOrPut(tier to role) {
            Firebase.ai.generativeModel(
                modelName = tier.modelName,
                systemInstruction = content { text(role.systemInstruction) }
            )
        }
    }

    fun streamReply(
        tier: GeminiModelTier,
        role: AssistantRole,
        priorHistory: List<ChatMessage>,
        userMessage: String
    ): Flow<String> = flow {
        val model = getOrCreateModel(tier, role)
        val sdkHistory: List<Content> = priorHistory
            .filter { it.id != "welcome_msg" && it.text.isNotBlank() }
            .takeLast(20)
            .map { msg ->
                content(role = if (msg.isFromUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val chat = model.startChat(history = sdkHistory)
        val accumulated = StringBuilder()

        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("لم يُرجع النموذج نصاً. حاول إعادة صياغة سؤالك.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini chat streaming timed out", e)
            throw IllegalStateException("انتهت مهلة الاتصال بـ Gemini بعد 60 ثانية. تحقق من الإنترنت وحاول مجدداً.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini chat error (${tier.modelName})", e)
            val rawMsg = e.localizedMessage.orEmpty()
            val friendly = when {
                rawMsg.contains("403") || rawMsg.contains("App Check", ignoreCase = true) ->
                    "تعذر التحقق من App Check. تأكد من تهيئة التطبيق والاتصال بالإنترنت."
                rawMsg.contains("billing", ignoreCase = true) || tier == GeminiModelTier.REASONING && rawMsg.contains("quota", ignoreCase = true) ->
                    "النموذج ${tier.modelName} يتطلب تفعيل خطة Blaze أو انتهى الحد المتاح. جرّب الوضع المتوازن (${GeminiModelTier.GENERAL.modelName})."
                else -> rawMsg.ifBlank { "حدث خطأ أثناء الاتصال بـ Gemini. حاول مرة أخرى." }
            }
            throw IllegalStateException(friendly, e)
        }
    }

    private companion object {
        const val TAG = "GeminiChatService"
    }
}
