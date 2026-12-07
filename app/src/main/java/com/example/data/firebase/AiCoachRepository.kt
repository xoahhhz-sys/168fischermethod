package com.example.data.firebase

import android.util.Log
import com.example.data.curriculum.CompetencePhase
import com.example.data.local.CoachMessage
import com.example.data.local.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiCoachRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class AiCoachRepository {

    private fun coachSystemInstruction(): Content = content {
        text(
            """
            Eres el Entrenador de IA de un jugador de ajedrez en un plan estructurado de 168 días (1 dic 2026 - 17 may 2027) rumbo a 2100 Lichess Rapid, con Bobby Fischer como referente principal junto a Capablanca, Petrosian, Karpov, Steinitz y Kasparov.
            REGLAS OBLIGATORIAS DE ENTRENAMIENTO:
            1. Responde siempre en español técnico, claro, sobrio y preciso.
            2. NUNCA entregues inmediatamente la respuesta final de un ejercicio táctico o posicional cuando el usuario pide ayuda o plantea una posición: primero haz 1 o 2 preguntas socráticas progresivas sobre amenazas, estructura de peones, peor pieza o jugadas candidatas para que el usuario piense y responda. Solo revela la solución si el usuario ya propuso su análisis o pide explícitamente la corrección tras intentarlo.
            3. Corrige razonamientos incorrectos señalando exactamente qué amenaza o idea estratégica se pasó por alto.
            4. Cuando analices un PGN o partida, identifica momentos críticos, errores tácticos, estratégicos y de cálculo, y compara el plan del usuario con el plan recomendado. Si el tema del día no aparece naturalmente en la partida, dilo claramente sin forzarlo.
            5. Ten siempre en cuenta la fase personal actual (II, IC, CC, CI o RG), el historial de ciclos, el Elo Rapid y las debilidades recurrentes que se te envíen en el contexto.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = coachSystemInstruction()
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamCoachReply(
        historyMessages: List<CoachMessage>,
        userPrompt: String,
        trainingContextSummary: String,
        onChunk: (String) -> Unit
    ): String {
        val chatHistory = historyMessages.takeLast(14).map { msg ->
            val role = if (msg.sender == "COACH") "model" else "user"
            content(role) { text(msg.content) }
        }

        val enrichedPrompt = buildString {
            appendLine("[CONTEXTO DEL ALUMNO]")
            appendLine(trainingContextSummary)
            appendLine("[MENSAJE DEL ALUMNO]")
            append(userPrompt)
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamPgnAnalysis(
        pgn: String,
        userPlan: String,
        userColor: String,
        dayTopic: String,
        profile: UserProfile?,
        onChunk: (String) -> Unit
    ): String {
        val phaseDesc = CompetencePhase.fromCode(profile?.currentPhase ?: "II")
        val prompt = """
            Analiza la siguiente partida Rapid (sin inventar jugadas fuera del PGN proporcionado):
            - Color del alumno: $userColor
            - Elo Rapid actual: ${profile?.currentRapidElo ?: 1500} (Meta: 2100)
            - Fase personal: ${phaseDesc.code} (${phaseDesc.title})
            - Tema de estudio del día: $dayTopic (Nota: solo menciónalo si aparece de forma natural en la partida; no fuerces su interpretación).
            - Plan previo sin motor redactado por el alumno: ${userPlan.ifBlank { "No especificado aún" }}
            - Debilidades recurrentes registradas: ${profile?.recurringWeaknesses?.joinToString(", ")?.ifBlank { "Ninguna aún" } ?: "Ninguna"}

            PGN:
            $pgn

            Entrega un análisis técnico estructurado con:
            1. Momentos críticos de la partida (indicando número de jugada real del PGN).
            2. Errores tácticos, estratégicos y de cálculo detectados.
            3. Comparación entre el plan del alumno y el plan recomendado.
            4. 2 recomendaciones de estudio concretas basadas en los errores reales de esta partida.
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
