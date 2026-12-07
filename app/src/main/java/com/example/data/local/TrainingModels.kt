package com.example.data.local

data class LocalAccountSummary(
    val userId: String,
    val username: String,
    val hasPassword: Boolean
)

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val username: String = "Jugador",
    val hasPassword: Boolean = false,
    val currentRapidElo: Int = 1500,
    val currentBlitzElo: Int = 0,
    val bestRapidElo: Int = 1500,
    val targetRapidElo: Int = 2100,
    val currentPhase: String = "II",
    val currentCycleNumber: Int = 1,
    val activePhaseStartedAt: String = "2026-12-01",
    val activePhaseStartElo: Int = 1500,
    val activePhaseMaxElo: Int = 1500,
    val activePhaseMinElo: Int = 1500,
    val totalTrainingMinutes: Int = 0,
    val lichessUsername: String = "",
    val skippedPhases: List<String> = emptyList(),
    val skippedCyclesCount: Int = 0,
    val masteredTopics: List<String> = emptyList(),
    val recurringWeaknesses: List<String> = emptyList()
)

data class SessionProgress(
    val id: String = "",
    val userId: String = "",
    val dayNumber: Int = 1,
    val completed: Boolean = false,
    val videoWatched: Boolean = false,
    val tacticsSolved: Boolean = false,
    val positionalSolved: Boolean = false,
    val masterGameReviewed: Boolean = false,
    val notes: String = "",
    val conclusions: String = "",
    val strategicPlan: String = "",
    val masterGameDecisions: String = "",
    val tacticsSeconds: Int = 0,
    val strategicSeconds: Int = 0,
    val positionalSeconds: Int = 0,
    val masterGameSeconds: Int = 0,
    val videoSeconds: Int = 0,
    val conclusionsSeconds: Int = 0,
    val exercisesSolvedCount: Int = 0,
    val errorCount: Int = 0,
    val rapidGamesCount: Int = 0
) {
    val totalElapsedSeconds: Int
        get() = tacticsSeconds + strategicSeconds + positionalSeconds +
            masterGameSeconds + videoSeconds + conclusionsSeconds
}

data class PhaseRecord(
    val id: String = "",
    val userId: String = "",
    val cycleNumber: Int = 1,
    val phaseCode: String = "II",
    val startDate: String = "2026-12-01",
    val endDate: String = "2026-12-06",
    val startElo: Int = 1500,
    val maxElo: Int = 1500,
    val minElo: Int = 1500,
    val endElo: Int = 1500,
    val eloDelta: Int = 0,
    val notes: String = ""
)

data class ExamResult(
    val id: String = "",
    val userId: String = "",
    val targetType: String = "PHASE",
    val targetCode: String = "II",
    val score: Int = 0,
    val totalQuestions: Int = 10,
    val passed: Boolean = false,
    val skippedConfirmed: Boolean = false,
    val incorrectTopics: List<String> = emptyList(),
    val errorExplanations: List<String> = emptyList(),
    val dateStr: String = ""
)

data class RapidGame(
    val id: String = "",
    val userId: String = "",
    val sessionDay: Int = 0,
    val dateStr: String = "2026-12-06",
    val whitePlayer: String = "Usuario",
    val blackPlayer: String = "Rival",
    val userColor: String = "WHITE",
    val result: String = "1-0",
    val userElo: Int = 1500,
    val opponentElo: Int = 1500,
    val eloChange: Int = 0,
    val pgn: String = "",
    val userPlanAnalysis: String = "",
    val recommendedPlan: String = "",
    val criticalMoments: String = "",
    val tacticalErrors: Int = 0,
    val strategicErrors: Int = 0,
    val calculationErrors: Int = 0,
    val stockfishSummary: String = "",
    val aiSummary: String = "",
    val analyzedWithoutEngine: Boolean = true
)

data class EloEntry(
    val id: String = "",
    val userId: String = "",
    val dateStr: String = "2026-12-06",
    val rapidElo: Int = 1500,
    val blitzElo: Int = 0,
    val phaseCode: String = "II",
    val cycleNumber: Int = 1,
    val sessionDay: Int = 0,
    val note: String = ""
)

data class CoachMessage(
    val id: String = "",
    val userId: String = "",
    val sender: String = "USER",
    val content: String = "",
    val contextTopic: String = ""
)
