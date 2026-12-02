package com.example.firebase

import android.util.Log
import com.example.engine.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiMathTutorService"

sealed interface AiTutorState {
    data object Idle : AiTutorState
    data object Thinking : AiTutorState
    data class Streaming(val text: String) : AiTutorState
    data class Success(val text: String) : AiTutorState
    data class Error(val message: String) : AiTutorState
}

/**
 * Optional online STEM & Math Deep-Think Tutor powered by Firebase AI Logic.
 * Uses gemini-4-carbon with ThinkingLevel.HIGH and no maxOutputTokens cap.
 * Standard calculator, math solver, physics, chemistry, electrical, and graphing work 100% offline without this service.
 */
class AiMathTutorService {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            },
            systemInstruction = content {
                text(
                    "You are an expert mathematics, physics, chemistry, and DAE electrical engineering tutor inside Smart Scientific Calculator. " +
                        "Provide clear, rigorous, step-by-step derivations showing formulas, variable substitutions, exact answers, approximate decimals, and SI units. " +
                        "Respond concisely in clean plain text with mathematical symbols (√, π, ∫, ∑, ², ³, Ω, ∠)."
                )
            }
        )
    }

    fun solveStream(problem: String, language: AppLanguage): Flow<AiTutorState> = flow {
        emit(AiTutorState.Thinking)
        val langInstruction = if (language == AppLanguage.UR) {
            "Explain step-by-step in clear Urdu (اردو) alongside standard mathematical symbols and formulas."
        } else {
            "Explain step-by-step in clear English."
        }
        val prompt = "$langInstruction\n\nProblem:\n$problem"
        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                model.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(AiTutorState.Streaming(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                emit(AiTutorState.Success(accumulated.toString()))
            } else {
                emit(AiTutorState.Error("Deep Think AI returned an empty response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI generation timed out", e)
            emit(AiTutorState.Error("Request timed out after 60 seconds. Check internet connection or use Offline Solver."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            emit(AiTutorState.Error(e.localizedMessage ?: "AI tutor request failed. Offline solver remains available."))
        }
    }
}
