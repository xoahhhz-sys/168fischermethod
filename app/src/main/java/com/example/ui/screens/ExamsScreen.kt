package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessEngine
import com.example.data.curriculum.CompetencePhase
import com.example.data.local.ExamResult
import com.example.data.local.UserProfile
import com.example.ui.ExamSessionUiState
import com.example.ui.components.InteractiveChessBoard
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate

@Composable
fun ExamsScreen(
    profile: UserProfile,
    examState: ExamSessionUiState?,
    pastResults: List<ExamResult>,
    onStartExam: (targetType: String, targetCode: String) -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onSubmitExam: () -> Unit,
    onConfirmSkip: () -> Unit,
    onDismissExam: () -> Unit
) {
    if (examState != null) {
        ActiveExamRunner(
            examState = examState,
            onSelectAnswer = onSelectAnswer,
            onPrevQuestion = onPrevQuestion,
            onNextQuestion = onNextQuestion,
            onSubmitExam = onSubmitExam,
            onConfirmSkip = onConfirmSkip,
            onDismissExam = onDismissExam
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exams_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Exámenes de dominio (9/10)", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
                Text(
                    text = "Cada examen consta de 10 ejercicios variados sin pistas ni soluciones previas. Se aprueba con 9/10 o 10/10 (máximo 1 error). Si apruebas, tú decides manualmente si omites esa fase o ciclo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }

        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ESTADO ACTUAL DE OMISIONES", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    Text(
                        text = "Fases omitidas confirmadas: ${profile.skippedPhases.joinToString(", ").ifBlank { "Ninguna" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite
                    )
                    Text(
                        text = "Ciclos omitidos por dominio: ${profile.skippedCyclesCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            }
        }

        item {
            Text("EXÁMENES POR FASE", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
        }
        items(CompetencePhase.entries) { phase ->
            val alreadySkipped = phase.code in profile.skippedPhases
            TechnicalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${phase.code} · ${phase.title}", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                        Text(
                            text = if (alreadySkipped) "Marcada como dominada/omitida" else phase.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (alreadySkipped) EmeraldSuccess else MutedSlate
                        )
                    }
                    Button(
                        onClick = { onStartExam("PHASE", phase.code) },
                        modifier = Modifier.height(48.dp).testTag("start_exam_${phase.code}")
                    ) {
                        Text("Evaluar")
                    }
                }
            }
        }

        item {
            Text("EXÁMENES DE CICLO COMPLETO", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
        }
        items(listOf("CICLO_1" to "Ciclo completo #1", "CICLO_2" to "Ciclo completo #2", "CICLO_3" to "Ciclo completo #3")) { (code, label) ->
            TechnicalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                        Text("Evaluación mixta de 10 preguntas variadas (9/10 para omitir).", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    OutlinedButton(
                        onClick = { onStartExam("CYCLE", code) },
                        modifier = Modifier.height(48.dp).testTag("start_exam_$code")
                    ) {
                        Text("Iniciar")
                    }
                }
            }
        }

        if (pastResults.isNotEmpty()) {
            item {
                Text("HISTORIAL DE INTENTOS", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
            }
            items(pastResults, key = { it.id.ifBlank { "${it.targetCode}_${it.dateStr}_${it.score}" } }) { res ->
                TechnicalCard(
                    borderColor = if (res.passed) EmeraldSuccess.copy(alpha = 0.5f) else CrimsonError.copy(alpha = 0.5f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${res.targetType} · ${res.targetCode}", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                            Text(
                                text = "${res.score}/10 · ${if (res.passed) "APROBADO" else "REPROBADO"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (res.passed) EmeraldSuccess else CrimsonError
                            )
                        }
                        Text("Fecha: ${res.dateStr} · Omisión confirmada: ${if (res.skippedConfirmed) "Sí" else "No"}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        if (res.errorExplanations.isNotEmpty()) {
                            Text("Errores revisados:", style = MaterialTheme.typography.labelSmall, color = CrispWhite)
                            res.errorExplanations.forEach { exp ->
                                Text("• $exp", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveExamRunner(
    examState: ExamSessionUiState,
    onSelectAnswer: (Int, Int) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onSubmitExam: () -> Unit,
    onConfirmSkip: () -> Unit,
    onDismissExam: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("active_exam_runner"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!examState.completed) {
            val q = examState.questions.getOrNull(examState.currentIndex)
            item {
                TechnicalCard(containerColor = ChessSurfaceElevated, borderColor = ElectricBlue) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "EXAMEN ${examState.targetCode} · PREGUNTA ${examState.currentIndex + 1} / 10",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricBlueLight
                            )
                            Text(
                                text = "Sin pistas · Mín. 9/10",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }

                        if (q != null) {
                            Text(q.topic, style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                            Text(q.question, style = MaterialTheme.typography.titleMedium, color = CrispWhite)

                            val boardPos = q.fen?.let { ChessEngine.fromFen(it) }
                            if (boardPos != null) {
                                InteractiveChessBoard(
                                    position = boardPos,
                                    interactive = false,
                                    modifier = Modifier.widthIn(max = 360.dp).align(Alignment.CenterHorizontally)
                                )
                            }

                            val picked = examState.selectedOptions[examState.currentIndex]
                            q.options.forEachIndexed { optIdx, optText ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (picked == optIdx) ElectricBlue.copy(alpha = 0.2f) else ChessSurfaceElevated,
                                    border = BorderStroke(1.dp, if (picked == optIdx) ElectricBlue else ChessBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = picked == optIdx,
                                            onClick = { onSelectAnswer(examState.currentIndex, optIdx) }
                                        )
                                        Text(optText, style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPrevQuestion,
                                enabled = examState.currentIndex > 0,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Anterior")
                            }
                            if (examState.currentIndex < 9) {
                                Button(
                                    onClick = onNextQuestion,
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Siguiente")
                                }
                            } else {
                                Button(
                                    onClick = onSubmitExam,
                                    enabled = examState.selectedOptions.size == 10,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("submit_exam_btn")
                                ) {
                                    Text("Finalizar (${examState.selectedOptions.size}/10)")
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onDismissExam,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Abandonar examen")
                        }
                    }
                }
            }
        } else {
            item {
                TechnicalCard(
                    containerColor = if (examState.passed) EmeraldContainer else CrimsonContainer,
                    borderColor = if (examState.passed) EmeraldSuccess else CrimsonError
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (examState.passed) "EXAMEN APROBADO: ${examState.score} / 10"
                            else "EXAMEN REPROBADO: ${examState.score} / 10",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (examState.passed)
                                "Cumples el criterio estricto de máximo 1 error (9/10 o 10/10). Puedes confirmar manualmente si deseas omitir ${examState.targetCode} en tu planificación futura."
                            else
                                "Se requiere 9/10 o 10/10 para aprobar. Revisa las explicaciones de tus errores antes de volver a intentarlo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite
                        )

                        if (examState.passed && !examState.skipConfirmed) {
                            Button(
                                onClick = onConfirmSkip,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("confirm_skip_exam_btn")
                            ) {
                                Text("Confirmar manualmente omisión de ${examState.targetCode}")
                            }
                        } else if (examState.skipConfirmed) {
                            Text("Omisión confirmada y guardada en tu perfil.", color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onDismissExam,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Volver a exámenes")
                        }
                    }
                }
            }

            item {
                Text("REVISIÓN DE PREGUNTAS Y EXPLICACIONES", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
            }
            items(examState.questions.size) { idx ->
                val q = examState.questions[idx]
                val picked = examState.selectedOptions[idx]
                val correct = picked == q.correctIndex
                TechnicalCard(borderColor = if (correct) EmeraldSuccess.copy(alpha = 0.5f) else CrimsonError.copy(alpha = 0.6f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${idx + 1}. ${q.topic} — ${if (correct) "Correcta" else "Error"}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (correct) EmeraldSuccess else CrimsonError
                        )
                        Text(q.question, style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                        if (!correct) {
                            Text(
                                text = "Tu respuesta: ${picked?.let { q.options.getOrNull(it) } ?: "Sin respuesta"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonError
                            )
                            Text(
                                text = "Respuesta correcta: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        }
                        Text("Explicación: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
            }
        }
    }
}
