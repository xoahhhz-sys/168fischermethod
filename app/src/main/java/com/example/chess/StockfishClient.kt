package com.example.chess

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class ImportedLichessGame(
    val white: String,
    val black: String,
    val whiteElo: Int,
    val blackElo: Int,
    val userColor: String,
    val result: String,
    val pgn: String,
    val dateStr: String
)

class StockfishClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    /**
     * Queries Lichess Cloud Eval (real Stockfish 16+ cloud evaluation cache).
     * Never simulates Stockfish values if offline or missing from cache.
     */
    suspend fun queryCloudEval(fen: String, multiPv: Int = 3): StockfishEvalResult =
        withContext(Dispatchers.IO) {
            try {
                val encodedFen = URLEncoder.encode(fen, "UTF-8")
                val url = "https://lichess.org/api/cloud-eval?fen=$encodedFen&multiPv=$multiPv"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "Ajedrez168TrainingApp/1.0")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (response.code == 404) {
                        return@withContext StockfishEvalResult.NotInCloudCache(
                            "Esta posición no está en la caché pública de Lichess Cloud Eval (Stockfish). " +
                                "No hay un binario local de Stockfish integrado en el APK; puedes usar el análisis sin motor o el Entrenador IA."
                        )
                    }
                    if (!response.isSuccessful) {
                        return@withContext StockfishEvalResult.Error(
                            "Error HTTP ${response.code} al consultar Lichess Cloud Eval."
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val depth = json.optInt("depth", 0)
                    val knodes = json.optInt("knodes", 0)
                    val pvsArray = json.optJSONArray("pvs") ?: JSONArray()
                    val lines = mutableListOf<CloudEvalLine>()
                    for (i in 0 until pvsArray.length()) {
                        val pvObj = pvsArray.getJSONObject(i)
                        val cp = if (pvObj.has("cp") && !pvObj.isNull("cp")) pvObj.getInt("cp") else null
                        val mate = if (pvObj.has("mate") && !pvObj.isNull("mate")) pvObj.getInt("mate") else null
                        val moves = pvObj.optString("moves", "")
                        val evalText = when {
                            mate != null -> if (mate > 0) "M$mate" else "-M${kotlin.math.abs(mate)}"
                            cp != null -> {
                                val pawns = cp / 100.0
                                if (pawns >= 0) "+%.2f".format(pawns) else "%.2f".format(pawns)
                            }
                            else -> "0.00"
                        }
                        lines.add(CloudEvalLine(evalText, cp, mate, moves))
                    }
                    StockfishEvalResult.Available(depth = depth, knodes = knodes, lines = lines)
                }
            } catch (e: Exception) {
                StockfishEvalResult.Error(
                    "No se pudo conectar a Lichess Cloud Eval (${e.localizedMessage ?: "sin red"})."
                )
            }
        }

    /**
     * Fetches up to 8 recent Rapid games from a public Lichess username via official Lichess API.
     */
    suspend fun fetchRecentRapidGames(username: String): Result<List<ImportedLichessGame>> =
        withContext(Dispatchers.IO) {
            val cleanUser = username.trim()
            if (cleanUser.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Introduce un usuario de Lichess válido."))
            }
            try {
                val encoded = URLEncoder.encode(cleanUser, "UTF-8")
                val url = "https://lichess.org/api/games/user/$encoded?max=8&perfType=rapid&pgnInJson=true&clocks=false&evals=false"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/x-ndjson")
                    .header("User-Agent", "Ajedrez168TrainingApp/1.0")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("Lichess API devolvió HTTP ${response.code} para '$cleanUser'.")
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val games = mutableListOf<ImportedLichessGame>()
                    for (line in body.lines()) {
                        if (line.isBlank()) continue
                        val obj = JSONObject(line)
                        val pgn = obj.optString("pgn", "")
                        if (pgn.isBlank()) continue
                        val players = obj.optJSONObject("players")
                        val whiteObj = players?.optJSONObject("white")
                        val blackObj = players?.optJSONObject("black")
                        val wName = whiteObj?.optJSONObject("user")?.optString("name") ?: "Blancas"
                        val bName = blackObj?.optJSONObject("user")?.optString("name") ?: "Negras"
                        val wElo = whiteObj?.optInt("rating", 1500) ?: 1500
                        val bElo = blackObj?.optInt("rating", 1500) ?: 1500
                        val userColor = if (bName.equals(cleanUser, ignoreCase = true)) "BLACK" else "WHITE"
                        val winner = obj.optString("winner", "")
                        val result = when (winner) {
                            "white" -> "1-0"
                            "black" -> "0-1"
                            else -> "1/2-1/2"
                        }
                        val parsed = ChessEngine.parsePgn(pgn)
                        val dateStr = parsed.headers["UTCDate"] ?: parsed.headers["Date"] ?: "2026-12-06"
                        games.add(
                            ImportedLichessGame(
                                white = wName,
                                black = bName,
                                whiteElo = wElo,
                                blackElo = bElo,
                                userColor = userColor,
                                result = result,
                                pgn = pgn,
                                dateStr = dateStr.replace('.', '-')
                            )
                        )
                    }
                    Result.success(games)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
