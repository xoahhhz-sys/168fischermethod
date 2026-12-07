package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CompetencePhase
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.local.EloEntry
import com.example.data.local.ExamResult
import com.example.data.local.PhaseRecord
import com.example.data.local.RapidGame
import com.example.data.local.SessionProgress
import com.example.data.local.UserProfile
import com.example.ui.components.StatMetricTile
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    profile: UserProfile,
    sessionsProgress: Map<Int, SessionProgress>,
    phaseRecords: List<PhaseRecord>,
    eloHistory: List<EloEntry>,
    rapidGames: List<RapidGame>,
    onRegisterWeakness: (String) -> Unit
) {
    val completedDays = sessionsProgress.values.count { it.completed }
    val watchedVideos = sessionsProgress.values.count { it.videoWatched }
    val exercisesSolved = sessionsProgress.values.sumOf { it.exercisesSolvedCount }
    val totalHours = profile.totalTrainingMinutes / 60
    val totalMinsRem = profile.totalTrainingMinutes % 60
    var newWeakness by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("progress_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Progreso y tendencias de Elo", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
                Text(
                    text = "Comparación objetiva entre tus resultados reales y tus referencias por fase sin forzar conclusiones automáticas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricTile(
                    label = "Tiempo estudio",
                    value = "${totalHours}h ${totalMinsRem}m",
                    subtext = "Sesiones: $completedDays/168",
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    label = "Vídeos / Ejerc.",
                    value = "$watchedVideos / $exercisesSolved",
                    subtext = "Partidas Rapid: ${rapidGames.size}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Custom Canvas Elo Evolution Chart vs 2100 goal
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("EVOLUCIÓN DE ELO RAPID VS META 2100", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    val points = remember(eloHistory, profile.currentRapidElo) {
                        val list = eloHistory.map { it.rapidElo }
                        if (list.isEmpty()) listOf(profile.currentRapidElo) else list
                    }
                    EloLineChart(points = points, targetElo = profile.targetRapidElo)
                    Text(
                        text = "Actual: ${profile.currentRapidElo} · Mejor: ${profile.bestRapidElo} · Blitz: ${profile.currentBlitzElo} · Meta de trabajo: ${profile.targetRapidElo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            }
        }

        // Cycle & Phase Comparison
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CICLOS Y FASES REGISTRADAS", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    Text(
                        text = "Fase activa: ${profile.currentPhase} (Ciclo #${profile.currentCycleNumber}) · Inicio ${profile.activePhaseStartElo}, Mín ${profile.activePhaseMinElo}, Máx ${profile.activePhaseMaxElo}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite
                    )
                    if (phaseRecords.isEmpty()) {
                        Text(
                            text = "Aún no hay fases cerradas. Al cambiar manualmente de fase, se guardará aquí su Elo inicial, máximo, mínimo y final.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    } else {
                        phaseRecords.forEach { rec ->
                            val phase = CompetencePhase.fromCode(rec.phaseCode)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricBlueContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, ChessBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Ciclo #${rec.cycleNumber} · ${rec.phaseCode} (${phase.title})", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                                        Text(
                                            text = if (rec.eloDelta >= 0) "+${rec.eloDelta}" else "${rec.eloDelta}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (rec.eloDelta >= 0) EmeraldSuccess else CrimsonError
                                        )
                                    }
                                    Text("${rec.startDate} → ${rec.endDate} · Ini ${rec.startElo} / Mín ${rec.minElo} / Máx ${rec.maxElo} / Fin ${rec.endElo}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                    Text(phase.eloTrendSummary, style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Weaknesses & Mastered topics
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DEBILIDADES DETECTADAS Y TEMAS DOMINADOS", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newWeakness,
                            onValueChange = { newWeakness = it },
                            label = { Text("Registrar debilidad") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newWeakness.isNotBlank()) {
                                    onRegisterWeakness(newWeakness.trim())
                                    newWeakness = ""
                                }
                            },
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("Añadir")
                        }
                    }
                    if (profile.recurringWeaknesses.isNotEmpty()) {
                        Text("Debilidades activas:", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.recurringWeaknesses.forEach { w ->
                                Surface(shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.5f))) {
                                    Text(w, style = MaterialTheme.typography.labelSmall, color = CrispWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                    if (profile.masteredTopics.isNotEmpty()) {
                        Text("Temas completados (${profile.masteredTopics.size}):", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.masteredTopics.take(16).forEach { m ->
                                Surface(shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f))) {
                                    Text(m, style = MaterialTheme.typography.labelSmall, color = CrispWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EloLineChart(points: List<Int>, targetElo: Int) {
    val minVal = remember(points, targetElo) { (points + targetElo).minOrNull()?.minus(80) ?: 1200 }
    val maxVal = remember(points, targetElo) { (points + targetElo).maxOrNull()?.plus(80) ?: 2200 }
    val range = (maxVal - minVal).coerceAtLeast(100).toFloat()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 8.dp)
    ) {
        val targetY = size.height * (1f - (targetElo - minVal) / range)
        drawLine(
            color = EmeraldSuccess.copy(alpha = 0.6f),
            start = Offset(0f, targetY),
            end = Offset(size.width, targetY),
            strokeWidth = 2f
        )

        if (points.size == 1) {
            val y = size.height * (1f - (points.first() - minVal) / range)
            drawCircle(color = ElectricBlueLight, radius = 7f, center = Offset(size.width / 2f, y))
            return@Canvas
        }

        val path = Path()
        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
        points.forEachIndexed { idx, value ->
            val x = idx * stepX
            val y = size.height * (1f - (value - minVal) / range)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = ElectricBlueLight, radius = 5f, center = Offset(x, y))
        }
        drawPath(
            path = path,
            color = ElectricBlue,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun HistoryScreen(
    sessionsProgress: Map<Int, SessionProgress>,
    phaseRecords: List<PhaseRecord>,
    examResults: List<ExamResult>,
    rapidGames: List<RapidGame>,
    onOpenSession: (Int) -> Unit
) {
    val completed = remember(sessionsProgress) {
        sessionsProgress.values.filter { it.completed || it.notes.isNotBlank() || it.videoWatched }
            .sortedByDescending { it.dayNumber }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Historial de entrenamiento", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
        }

        item {
            Text("SESIONES CON ACTIVIDAD (${completed.size})", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
        }
        if (completed.isEmpty()) {
            item {
                TechnicalCard {
                    Text("Aún no has registrado sesiones completadas o notas.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                }
            }
        } else {
            items(completed, key = { "sess_${it.dayNumber}" }) { prog ->
                val session = CurriculumCatalogPart2.getSession(prog.dayNumber)
                TechnicalCard(onClick = { onOpenSession(prog.dayNumber) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Día ${session.dayNumber} (${session.dateDisplay}) · ${session.title}", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                        Text(
                            text = "Estado: ${if (prog.completed) "Completada" else "En progreso"} · Vídeo: ${if (prog.videoWatched) "Visto" else "Pendiente"} · Ejercicios: ${prog.exercisesSolvedCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                        if (prog.conclusions.isNotBlank()) {
                            Text("Conclusiones: ${prog.conclusions}", style = MaterialTheme.typography.bodySmall, color = ElectricBlueLight)
                        }
                    }
                }
            }
        }

        if (examResults.isNotEmpty()) {
            item {
                Text("EXÁMENES REALIZADOS (${examResults.size})", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
            }
            items(examResults, key = { "ex_${it.id.ifBlank { it.dateStr + it.targetCode }}" }) { ex ->
                TechnicalCard {
                    Text("${ex.targetType} ${ex.targetCode} · ${ex.score}/10 (${if (ex.passed) "Aprobado" else "Reprobado"}) · ${ex.dateStr}", color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (phaseRecords.isNotEmpty()) {
            item {
                Text("FASES CERRADAS (${phaseRecords.size})", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
            }
            items(phaseRecords, key = { "ph_${it.id.ifBlank { it.phaseCode + it.cycleNumber }}" }) { p ->
                TechnicalCard {
                    Text("Ciclo #${p.cycleNumber} · ${p.phaseCode} · ${p.startDate} → ${p.endDate} · Elo ${p.startElo}→${p.endElo}", color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (rapidGames.isNotEmpty()) {
            item {
                Text("ÚLTIMAS PARTIDAS RAPID (${rapidGames.size})", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
            }
            items(rapidGames.take(15), key = { "rg_${it.id.ifBlank { it.dateStr + it.whitePlayer }}" }) { g ->
                TechnicalCard {
                    Text("${g.dateStr} · ${g.whitePlayer} vs ${g.blackPlayer} (${g.result}) · Sesión ${g.sessionDay}", color = CrispWhite, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
