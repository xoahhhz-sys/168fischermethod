package com.example.data.local

import android.content.Context
import com.example.data.curriculum.CompetencePhase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val PREFS_NAME = "chess168_local_session"
private const val KEY_ACTIVE_UID = "active_user_id"

class LocalTrainingRepository(
    context: Context,
    private val dao: ChessDao = ChessRoomDatabase.getInstance(context).chessDao()
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun getSavedActiveUserId(): String? =
        prefs.getString(KEY_ACTIVE_UID, null)?.takeIf { it.isNotBlank() }

    private fun saveActiveUserId(uid: String) {
        prefs.edit().putString(KEY_ACTIVE_UID, uid).apply()
    }

    /**
     * Ensures there is always an active local profile on startup so the user
     * enters directly without being forced through a login screen.
     */
    suspend fun ensureActiveAccount(): String = withContext(Dispatchers.IO) {
        val savedUid = getSavedActiveUserId()
        if (savedUid != null && dao.getAccountById(savedUid) != null) {
            ensureProfileRowExists(savedUid, "Jugador", false)
            return@withContext savedUid
        }
        val quickUid = "local_default"
        val existingDefault = dao.getAccountById(quickUid)
        if (existingDefault == null) {
            dao.upsertAccount(
                LocalAccountEntity(
                    userId = quickUid,
                    username = "Jugador",
                    usernameNormalized = "jugador",
                    passwordHash = null,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
        ensureProfileRowExists(quickUid, existingDefault?.username ?: "Jugador", existingDefault?.passwordHash != null)
        saveActiveUserId(quickUid)
        quickUid
    }

    fun observeAllAccounts(): Flow<List<LocalAccountSummary>> =
        dao.observeAccounts().map { list ->
            list.map { LocalAccountSummary(it.userId, it.username, it.passwordHash != null) }
        }

    /**
     * Creates a new local account protected only by username + password (PBKDF2 salted hash).
     */
    suspend fun createLocalAccount(username: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanName = username.trim()
            if (cleanName.length < 2) {
                return@withContext Result.failure(IllegalArgumentException("El nombre debe tener al menos 2 caracteres."))
            }
            if (password.length < 4) {
                return@withContext Result.failure(IllegalArgumentException("La contraseña debe tener al menos 4 caracteres."))
            }
            val norm = cleanName.lowercase(Locale.ROOT)
            if (dao.getAccountByUsername(norm) != null) {
                return@withContext Result.failure(IllegalArgumentException("Ya existe una cuenta local con el nombre '$cleanName'."))
            }
            val uid = "usr_${UUID.randomUUID().toString().take(12)}"
            val hash = LocalPasswordHasher.hashPassword(password)
            dao.upsertAccount(
                LocalAccountEntity(
                    userId = uid,
                    username = cleanName,
                    usernameNormalized = norm,
                    passwordHash = hash,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            ensureProfileRowExists(uid, cleanName, true)
            saveActiveUserId(uid)
            Result.success(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Upgrades the current quick-start profile with a user-chosen name and password
     * while preserving all existing sessions, Elo, exams, and games.
     */
    suspend fun configureCurrentAccountCredentials(
        uid: String,
        username: String,
        password: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanName = username.trim()
            if (cleanName.length < 2) {
                return@withContext Result.failure(IllegalArgumentException("El nombre debe tener al menos 2 caracteres."))
            }
            if (password.length < 4) {
                return@withContext Result.failure(IllegalArgumentException("La contraseña debe tener al menos 4 caracteres."))
            }
            val norm = cleanName.lowercase(Locale.ROOT)
            val existingWithName = dao.getAccountByUsername(norm)
            if (existingWithName != null && existingWithName.userId != uid) {
                return@withContext Result.failure(IllegalArgumentException("Ese nombre ya está en uso en otro perfil local."))
            }
            val existingAcc = dao.getAccountById(uid)
            val hash = LocalPasswordHasher.hashPassword(password)
            dao.upsertAccount(
                LocalAccountEntity(
                    userId = uid,
                    username = cleanName,
                    usernameNormalized = norm,
                    passwordHash = hash,
                    createdAtMillis = existingAcc?.createdAtMillis ?: System.currentTimeMillis()
                )
            )
            val currentProfile = dao.getProfile(uid)?.toDomain() ?: UserProfile(userId = uid)
            dao.upsertProfile(currentProfile.copy(username = cleanName, hasPassword = true).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun switchToAccount(username: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val norm = username.trim().lowercase(Locale.ROOT)
            val account = dao.getAccountByUsername(norm)
                ?: return@withContext Result.failure(IllegalArgumentException("No existe ninguna cuenta llamada '${username.trim()}'."))
            val storedHash = account.passwordHash
            if (storedHash != null && !LocalPasswordHasher.verifyPassword(password, storedHash)) {
                return@withContext Result.failure(IllegalArgumentException("Contraseña incorrecta."))
            }
            ensureProfileRowExists(account.userId, account.username, storedHash != null)
            saveActiveUserId(account.userId)
            Result.success(account.userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun switchDirectlyWithoutPassword(uid: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val acc = dao.getAccountById(uid)
                ?: return@withContext Result.failure(IllegalArgumentException("Cuenta no encontrada."))
            if (acc.passwordHash != null) {
                return@withContext Result.failure(IllegalStateException("Esta cuenta requiere su contraseña."))
            }
            saveActiveUserId(uid)
            Result.success(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun ensureProfileRowExists(
        uid: String,
        username: String,
        hasPassword: Boolean,
        initialElo: Int = 1500
    ) {
        if (dao.getProfile(uid) == null) {
            val today = todayIso()
            val profile = UserProfile(
                id = uid,
                userId = uid,
                username = username,
                hasPassword = hasPassword,
                currentRapidElo = initialElo,
                bestRapidElo = initialElo,
                targetRapidElo = 2100,
                currentPhase = "II",
                currentCycleNumber = 1,
                activePhaseStartedAt = today,
                activePhaseStartElo = initialElo,
                activePhaseMaxElo = initialElo,
                activePhaseMinElo = initialElo
            )
            dao.upsertProfile(profile.toEntity())
            dao.insertEloEntry(
                EloEntryEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    dateStr = today,
                    rapidElo = initialElo,
                    blitzElo = 0,
                    phaseCode = "II",
                    cycleNumber = 1,
                    sessionDay = 1,
                    note = "Inicio del plan de 168 días",
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    // --- PROFILE & TRAINING DATA ---

    fun observeProfile(uid: String): Flow<UserProfile?> =
        dao.observeProfile(uid).map { it?.toDomain() }

    suspend fun updateRatingsAndSettings(
        uid: String,
        currentProfile: UserProfile,
        rapidElo: Int,
        blitzElo: Int,
        lichessUsername: String,
        note: String = "Actualización manual de Elo",
        sessionDay: Int = 0
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val safeRapid = rapidElo.coerceIn(100, 4000)
            val safeBlitz = blitzElo.coerceIn(0, 4000)
            val updated = currentProfile.copy(
                userId = uid,
                currentRapidElo = safeRapid,
                currentBlitzElo = safeBlitz,
                bestRapidElo = maxOf(currentProfile.bestRapidElo, safeRapid),
                activePhaseMaxElo = maxOf(currentProfile.activePhaseMaxElo, safeRapid),
                activePhaseMinElo = minOf(currentProfile.activePhaseMinElo, safeRapid),
                lichessUsername = lichessUsername.trim().take(40)
            )
            dao.upsertProfile(updated.toEntity())
            dao.insertEloEntry(
                EloEntryEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    dateStr = todayIso(),
                    rapidElo = safeRapid,
                    blitzElo = safeBlitz,
                    phaseCode = currentProfile.currentPhase,
                    cycleNumber = currentProfile.currentCycleNumber,
                    sessionDay = sessionDay.coerceIn(0, 168),
                    note = note.take(500),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun switchPhaseManually(
        uid: String,
        currentProfile: UserProfile,
        newPhase: CompetencePhase,
        incrementCycle: Boolean,
        notes: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val today = todayIso()
            dao.insertPhaseRecord(
                PhaseRecordEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    cycleNumber = currentProfile.currentCycleNumber,
                    phaseCode = currentProfile.currentPhase,
                    startDate = currentProfile.activePhaseStartedAt.ifBlank { today },
                    endDate = today,
                    startElo = currentProfile.activePhaseStartElo,
                    maxElo = currentProfile.activePhaseMaxElo,
                    minElo = currentProfile.activePhaseMinElo,
                    endElo = currentProfile.currentRapidElo,
                    eloDelta = currentProfile.currentRapidElo - currentProfile.activePhaseStartElo,
                    notes = notes.take(2000),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            val nextCycle = if (incrementCycle) {
                (currentProfile.currentCycleNumber + 1).coerceAtMost(100)
            } else {
                currentProfile.currentCycleNumber
            }
            dao.upsertProfile(
                currentProfile.copy(
                    userId = uid,
                    currentPhase = newPhase.code,
                    currentCycleNumber = nextCycle,
                    activePhaseStartedAt = today,
                    activePhaseStartElo = currentProfile.currentRapidElo,
                    activePhaseMaxElo = currentProfile.currentRapidElo,
                    activePhaseMinElo = currentProfile.currentRapidElo
                ).toEntity()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addWeaknessOrMastery(
        uid: String,
        currentProfile: UserProfile,
        newWeakness: String? = null,
        newMasteredTopic: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val latest = dao.getProfile(uid)?.toDomain() ?: currentProfile
            var updated = latest
            if (!newWeakness.isNullOrBlank()) {
                updated = updated.copy(
                    recurringWeaknesses = (listOf(newWeakness.trim()) + latest.recurringWeaknesses).distinct().take(50)
                )
            }
            if (!newMasteredTopic.isNullOrBlank()) {
                updated = updated.copy(
                    masteredTopics = (latest.masteredTopics + newMasteredTopic.trim()).distinct().take(200)
                )
            }
            dao.upsertProfile(updated.toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeSessionProgress(uid: String): Flow<Map<Int, SessionProgress>> =
        dao.observeSessionProgress(uid).map { list ->
            list.map { it.toDomain() }.associateBy { it.dayNumber }
        }

    suspend fun saveSessionProgress(
        uid: String,
        progress: SessionProgress,
        addedTrainingMinutes: Int = 0
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.upsertSessionProgress(progress.toEntity(uid))
            if (addedTrainingMinutes > 0) {
                val prof = dao.getProfile(uid)?.toDomain()
                if (prof != null) {
                    dao.upsertProfile(
                        prof.copy(
                            totalTrainingMinutes = (prof.totalTrainingMinutes + addedTrainingMinutes).coerceIn(0, 1_000_000)
                        ).toEntity()
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observePhaseRecords(uid: String): Flow<List<PhaseRecord>> =
        dao.observePhaseRecords(uid).map { list -> list.map { it.toDomain() } }

    fun observeExamResults(uid: String): Flow<List<ExamResult>> =
        dao.observeExamResults(uid).map { list -> list.map { it.toDomain() } }

    suspend fun saveExamResult(uid: String, result: ExamResult): Result<String> = withContext(Dispatchers.IO) {
        try {
            val id = result.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertExamResult(
                ExamResultEntity(
                    id = id,
                    userId = uid,
                    targetType = if (result.targetType == "CYCLE") "CYCLE" else "PHASE",
                    targetCode = result.targetCode.ifBlank { "II" }.take(40),
                    score = result.score.coerceIn(0, 10),
                    totalQuestions = 10,
                    passed = result.score >= 9,
                    skippedConfirmed = result.skippedConfirmed,
                    incorrectTopicsJson = StringListCodec.encode(result.incorrectTopics.take(10)),
                    errorExplanationsJson = StringListCodec.encode(result.errorExplanations.take(10)),
                    dateStr = result.dateStr.ifBlank { todayIso() },
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmExamSkip(
        uid: String,
        examId: String,
        currentProfile: UserProfile,
        targetType: String,
        targetCode: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.markExamSkipped(uid, examId)
            val latest = dao.getProfile(uid)?.toDomain() ?: currentProfile
            val updated = if (targetType == "CYCLE") {
                latest.copy(skippedCyclesCount = (latest.skippedCyclesCount + 1).coerceIn(0, 100))
            } else {
                latest.copy(skippedPhases = (latest.skippedPhases + targetCode).distinct().take(10))
            }
            dao.upsertProfile(updated.toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeRapidGames(uid: String): Flow<List<RapidGame>> =
        dao.observeRapidGames(uid).map { list -> list.map { it.toDomain() } }

    suspend fun saveRapidGame(
        uid: String,
        game: RapidGame,
        currentProfile: UserProfile? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val isNew = game.id.isBlank()
            val id = game.id.ifBlank { UUID.randomUUID().toString() }
            val existing = if (!isNew) dao.getRapidGame(uid, id) else null
            dao.upsertRapidGame(
                RapidGameEntity(
                    id = id,
                    userId = uid,
                    sessionDay = game.sessionDay.coerceIn(0, 168),
                    dateStr = game.dateStr.ifBlank { todayIso() },
                    whitePlayer = game.whitePlayer.ifBlank { "Blancas" }.take(80),
                    blackPlayer = game.blackPlayer.ifBlank { "Negras" }.take(80),
                    userColor = if (game.userColor == "BLACK") "BLACK" else "WHITE",
                    result = if (game.result in listOf("1-0", "0-1", "1/2-1/2")) game.result else "1/2-1/2",
                    userElo = game.userElo.coerceIn(100, 4000),
                    opponentElo = game.opponentElo.coerceIn(100, 4000),
                    eloChange = game.eloChange.coerceIn(-500, 500),
                    pgn = game.pgn.take(25000),
                    userPlanAnalysis = game.userPlanAnalysis.take(5000),
                    recommendedPlan = game.recommendedPlan.take(5000),
                    criticalMoments = game.criticalMoments.take(5000),
                    tacticalErrors = game.tacticalErrors.coerceIn(0, 200),
                    strategicErrors = game.strategicErrors.coerceIn(0, 200),
                    calculationErrors = game.calculationErrors.coerceIn(0, 200),
                    stockfishSummary = game.stockfishSummary.take(5000),
                    aiSummary = game.aiSummary.take(8000),
                    analyzedWithoutEngine = game.analyzedWithoutEngine,
                    createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                )
            )
            if (isNew && currentProfile != null && game.userElo > 100) {
                updateRatingsAndSettings(
                    uid = uid,
                    currentProfile = currentProfile,
                    rapidElo = game.userElo,
                    blitzElo = currentProfile.currentBlitzElo,
                    lichessUsername = currentProfile.lichessUsername,
                    note = "Partida Rapid vs ${game.opponentElo} (${game.result})",
                    sessionDay = game.sessionDay
                )
            }
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeEloHistory(uid: String): Flow<List<EloEntry>> =
        dao.observeEloHistory(uid).map { list -> list.map { it.toDomain() } }

    fun observeCoachMessages(uid: String): Flow<List<CoachMessage>> =
        dao.observeCoachMessages(uid).map { list -> list.map { it.toDomain() } }

    suspend fun saveCoachMessage(uid: String, message: CoachMessage): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.insertCoachMessage(
                CoachMessageEntity(
                    id = message.id.ifBlank { UUID.randomUUID().toString() },
                    userId = uid,
                    sender = if (message.sender == "COACH") "COACH" else "USER",
                    content = message.content.ifBlank { "..." }.take(20000),
                    contextTopic = message.contextTopic.take(200),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
