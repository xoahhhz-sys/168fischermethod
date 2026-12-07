package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import org.json.JSONArray

internal object StringListCodec {
    fun encode(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decode(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.optString(idx, "") }.filter { it.isNotEmpty() }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Entity(
    tableName = "local_accounts",
    indices = [Index(value = ["usernameNormalized"], unique = true)]
)
data class LocalAccountEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val usernameNormalized: String,
    val passwordHash: String?,
    val createdAtMillis: Long
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val hasPassword: Boolean,
    val currentRapidElo: Int,
    val currentBlitzElo: Int,
    val bestRapidElo: Int,
    val targetRapidElo: Int,
    val currentPhase: String,
    val currentCycleNumber: Int,
    val activePhaseStartedAt: String,
    val activePhaseStartElo: Int,
    val activePhaseMaxElo: Int,
    val activePhaseMinElo: Int,
    val totalTrainingMinutes: Int,
    val lichessUsername: String,
    val skippedPhasesJson: String,
    val skippedCyclesCount: Int,
    val masteredTopicsJson: String,
    val recurringWeaknessesJson: String,
    val updatedAtMillis: Long
) {
    fun toDomain(): UserProfile = UserProfile(
        id = userId,
        userId = userId,
        username = username,
        hasPassword = hasPassword,
        currentRapidElo = currentRapidElo,
        currentBlitzElo = currentBlitzElo,
        bestRapidElo = bestRapidElo,
        targetRapidElo = targetRapidElo,
        currentPhase = currentPhase,
        currentCycleNumber = currentCycleNumber,
        activePhaseStartedAt = activePhaseStartedAt,
        activePhaseStartElo = activePhaseStartElo,
        activePhaseMaxElo = activePhaseMaxElo,
        activePhaseMinElo = activePhaseMinElo,
        totalTrainingMinutes = totalTrainingMinutes,
        lichessUsername = lichessUsername,
        skippedPhases = StringListCodec.decode(skippedPhasesJson),
        skippedCyclesCount = skippedCyclesCount,
        masteredTopics = StringListCodec.decode(masteredTopicsJson),
        recurringWeaknesses = StringListCodec.decode(recurringWeaknessesJson)
    )
}

fun UserProfile.toEntity(updatedAtMillis: Long = System.currentTimeMillis()): UserProfileEntity =
    UserProfileEntity(
        userId = userId,
        username = username,
        hasPassword = hasPassword,
        currentRapidElo = currentRapidElo,
        currentBlitzElo = currentBlitzElo,
        bestRapidElo = bestRapidElo,
        targetRapidElo = targetRapidElo,
        currentPhase = currentPhase,
        currentCycleNumber = currentCycleNumber,
        activePhaseStartedAt = activePhaseStartedAt,
        activePhaseStartElo = activePhaseStartElo,
        activePhaseMaxElo = activePhaseMaxElo,
        activePhaseMinElo = activePhaseMinElo,
        totalTrainingMinutes = totalTrainingMinutes,
        lichessUsername = lichessUsername,
        skippedPhasesJson = StringListCodec.encode(skippedPhases),
        skippedCyclesCount = skippedCyclesCount,
        masteredTopicsJson = StringListCodec.encode(masteredTopics),
        recurringWeaknessesJson = StringListCodec.encode(recurringWeaknesses),
        updatedAtMillis = updatedAtMillis
    )

@Entity(
    tableName = "session_progress",
    indices = [Index(value = ["userId", "dayNumber"])]
)
data class SessionProgressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val dayNumber: Int,
    val completed: Boolean,
    val videoWatched: Boolean,
    val tacticsSolved: Boolean,
    val positionalSolved: Boolean,
    val masterGameReviewed: Boolean,
    val notes: String,
    val conclusions: String,
    val strategicPlan: String,
    val masterGameDecisions: String,
    val tacticsSeconds: Int,
    val strategicSeconds: Int,
    val positionalSeconds: Int,
    val masterGameSeconds: Int,
    val videoSeconds: Int,
    val conclusionsSeconds: Int,
    val exercisesSolvedCount: Int,
    val errorCount: Int,
    val rapidGamesCount: Int,
    val updatedAtMillis: Long
) {
    fun toDomain(): SessionProgress = SessionProgress(
        id = id,
        userId = userId,
        dayNumber = dayNumber,
        completed = completed,
        videoWatched = videoWatched,
        tacticsSolved = tacticsSolved,
        positionalSolved = positionalSolved,
        masterGameReviewed = masterGameReviewed,
        notes = notes,
        conclusions = conclusions,
        strategicPlan = strategicPlan,
        masterGameDecisions = masterGameDecisions,
        tacticsSeconds = tacticsSeconds,
        strategicSeconds = strategicSeconds,
        positionalSeconds = positionalSeconds,
        masterGameSeconds = masterGameSeconds,
        videoSeconds = videoSeconds,
        conclusionsSeconds = conclusionsSeconds,
        exercisesSolvedCount = exercisesSolvedCount,
        errorCount = errorCount,
        rapidGamesCount = rapidGamesCount
    )
}

fun SessionProgress.toEntity(uid: String, updatedAtMillis: Long = System.currentTimeMillis()): SessionProgressEntity =
    SessionProgressEntity(
        id = "${uid}_day_${dayNumber}",
        userId = uid,
        dayNumber = dayNumber.coerceIn(1, 168),
        completed = completed,
        videoWatched = videoWatched,
        tacticsSolved = tacticsSolved,
        positionalSolved = positionalSolved,
        masterGameReviewed = masterGameReviewed,
        notes = notes.take(10000),
        conclusions = conclusions.take(10000),
        strategicPlan = strategicPlan.take(5000),
        masterGameDecisions = masterGameDecisions.take(5000),
        tacticsSeconds = tacticsSeconds.coerceIn(0, 86400),
        strategicSeconds = strategicSeconds.coerceIn(0, 86400),
        positionalSeconds = positionalSeconds.coerceIn(0, 86400),
        masterGameSeconds = masterGameSeconds.coerceIn(0, 86400),
        videoSeconds = videoSeconds.coerceIn(0, 86400),
        conclusionsSeconds = conclusionsSeconds.coerceIn(0, 86400),
        exercisesSolvedCount = exercisesSolvedCount.coerceIn(0, 1000),
        errorCount = errorCount.coerceIn(0, 1000),
        rapidGamesCount = rapidGamesCount.coerceIn(0, 50),
        updatedAtMillis = updatedAtMillis
    )

@Entity(tableName = "phase_records", indices = [Index(value = ["userId"])])
data class PhaseRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val cycleNumber: Int,
    val phaseCode: String,
    val startDate: String,
    val endDate: String,
    val startElo: Int,
    val maxElo: Int,
    val minElo: Int,
    val endElo: Int,
    val eloDelta: Int,
    val notes: String,
    val createdAtMillis: Long
) {
    fun toDomain(): PhaseRecord = PhaseRecord(
        id = id,
        userId = userId,
        cycleNumber = cycleNumber,
        phaseCode = phaseCode,
        startDate = startDate,
        endDate = endDate,
        startElo = startElo,
        maxElo = maxElo,
        minElo = minElo,
        endElo = endElo,
        eloDelta = eloDelta,
        notes = notes
    )
}

@Entity(tableName = "exam_results", indices = [Index(value = ["userId"])])
data class ExamResultEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val targetType: String,
    val targetCode: String,
    val score: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val skippedConfirmed: Boolean,
    val incorrectTopicsJson: String,
    val errorExplanationsJson: String,
    val dateStr: String,
    val createdAtMillis: Long
) {
    fun toDomain(): ExamResult = ExamResult(
        id = id,
        userId = userId,
        targetType = targetType,
        targetCode = targetCode,
        score = score,
        totalQuestions = totalQuestions,
        passed = passed,
        skippedConfirmed = skippedConfirmed,
        incorrectTopics = StringListCodec.decode(incorrectTopicsJson),
        errorExplanations = StringListCodec.decode(errorExplanationsJson),
        dateStr = dateStr
    )
}

@Entity(tableName = "rapid_games", indices = [Index(value = ["userId"])])
data class RapidGameEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val sessionDay: Int,
    val dateStr: String,
    val whitePlayer: String,
    val blackPlayer: String,
    val userColor: String,
    val result: String,
    val userElo: Int,
    val opponentElo: Int,
    val eloChange: Int,
    val pgn: String,
    val userPlanAnalysis: String,
    val recommendedPlan: String,
    val criticalMoments: String,
    val tacticalErrors: Int,
    val strategicErrors: Int,
    val calculationErrors: Int,
    val stockfishSummary: String,
    val aiSummary: String,
    val analyzedWithoutEngine: Boolean,
    val createdAtMillis: Long
) {
    fun toDomain(): RapidGame = RapidGame(
        id = id,
        userId = userId,
        sessionDay = sessionDay,
        dateStr = dateStr,
        whitePlayer = whitePlayer,
        blackPlayer = blackPlayer,
        userColor = userColor,
        result = result,
        userElo = userElo,
        opponentElo = opponentElo,
        eloChange = eloChange,
        pgn = pgn,
        userPlanAnalysis = userPlanAnalysis,
        recommendedPlan = recommendedPlan,
        criticalMoments = criticalMoments,
        tacticalErrors = tacticalErrors,
        strategicErrors = strategicErrors,
        calculationErrors = calculationErrors,
        stockfishSummary = stockfishSummary,
        aiSummary = aiSummary,
        analyzedWithoutEngine = analyzedWithoutEngine
    )
}

@Entity(tableName = "elo_history", indices = [Index(value = ["userId"])])
data class EloEntryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val dateStr: String,
    val rapidElo: Int,
    val blitzElo: Int,
    val phaseCode: String,
    val cycleNumber: Int,
    val sessionDay: Int,
    val note: String,
    val createdAtMillis: Long
) {
    fun toDomain(): EloEntry = EloEntry(
        id = id,
        userId = userId,
        dateStr = dateStr,
        rapidElo = rapidElo,
        blitzElo = blitzElo,
        phaseCode = phaseCode,
        cycleNumber = cycleNumber,
        sessionDay = sessionDay,
        note = note
    )
}

@Entity(tableName = "coach_messages", indices = [Index(value = ["userId"])])
data class CoachMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val sender: String,
    val content: String,
    val contextTopic: String,
    val createdAtMillis: Long
) {
    fun toDomain(): CoachMessage = CoachMessage(
        id = id,
        userId = userId,
        sender = sender,
        content = content,
        contextTopic = contextTopic
    )
}
