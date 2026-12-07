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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CompetencePhase
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.local.RapidGame
import com.example.data.local.SessionProgress
import com.example.data.local.UserProfile
import com.example.ui.components.PhaseBadge
import com.example.ui.components.StatMetricTile
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate

@Composable
fun HomeScreen(
    profile: UserProfile,
    selectedDay: Int,
    sessionsProgress: Map<Int, SessionProgress>,
    rapidGames: List<RapidGame>,
    onOpenSession: (Int) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenBoard: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenGames: () -> Unit,
    onSwitchPhaseManually: (CompetencePhase, Boolean, String) -> Unit,
    onConfigureLocalAccount: (username: String, password: String) -> Unit
) {
    val session = CurriculumCatalogPart2.getSession(selectedDay)
    val block = CurriculumCatalogPart2.getBlock(session.blockNumber)
    val progress = sessionsProgress[selectedDay]
    val completedSessions = sessionsProgress.values.count { it.completed }
    val watchedVideos = sessionsProgress.values.count { it.videoWatched }
    val todayRapidCount = rapidGames.count { it.sessionDay == selectedDay }
    val currentPhase = CompetencePhase.fromCode(profile.currentPhase)

    var showPhaseDialog by remember { mutableStateOf(false) }
    var dismissedAccountCard by remember { mutableStateOf(false) }
    var quickName by remember(profile.username) {
        mutableStateOf(if (profile.username == "Jugador") "" else profile.username)
    }
    var quickPassword by remember { mutableStateOf("") }
    var showQuickPassword by remember { mutableStateOf(false) }

    if (showPhaseDialog) {
        ManualPhaseSelectorDialog(
            currentPhase = currentPhase,
            currentCycle = profile.currentCycleNumber,
            onDismiss = { showPhaseDialog = false },
            onConfirm = { newPhase, newCycle, notes ->
                showPhaseDialog = false
                onSwitchPhaseManually(newPhase, newCycle, notes)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                Text(
                    text = "ENTRENO 168 · PERFIL: ${profile.username.uppercase()} · META 2100",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricBlueLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Panel de Control",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite
                )
                Text(
                    text = "Plan del 01/12/2026 al 17/05/2027 · Referente: Bobby Fischer y clásicos posicionales. El objetivo 2100 es una meta de trabajo, no una garantía.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }

        if (!profile.hasPassword && !dismissedAccountCard) {
            item {
                TechnicalCard(
                    containerColor = ChessSurfaceElevated,
                    borderColor = ElectricBlue.copy(alpha = 0.6f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CUENTA LOCAL (SOLO NOMBRE Y CONTRASEÑA)",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueLight
                        )
                        Text(
                            text = "No necesitas iniciar sesión para entrenar. Si deseas identificar y proteger este perfil en el dispositivo, escribe un nombre y una contraseña:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                        OutlinedTextField(
                            value = quickName,
                            onValueChange = { quickName = it },
                            label = { Text("Nombre de usuario") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("home_account_name_input")
                        )
                        OutlinedTextField(
                            value = quickPassword,
                            onValueChange = { quickPassword = it },
                            label = { Text("Contraseña (mín. 4 caracteres)") },
                            singleLine = true,
                            visualTransformation = if (showQuickPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showQuickPassword = !showQuickPassword }) {
                                    Icon(
                                        imageVector = if (showQuickPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showQuickPassword) "Ocultar contraseña" else "Mostrar contraseña"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("home_account_password_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    onConfigureLocalAccount(quickName, quickPassword)
                                    quickPassword = ""
                                },
                                enabled = quickName.trim().length >= 2 && quickPassword.length >= 4,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("home_save_account_btn")
                            ) {
                                Text("Guardar cuenta")
                            }
                            TextButton(
                                onClick = { dismissedAccountCard = true },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Más tarde")
                            }
                        }
                    }
                }
            }
        }

        // Top KPI Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricTile(
                    label = "Elo Rapid Actual",
                    value = "${profile.currentRapidElo}",
                    subtext = "Mejor: ${profile.bestRapidElo} / Meta ${profile.targetRapidElo}",
                    accentColor = CrispWhite,
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    label = "Sesiones Completas",
                    value = "$completedSessions / 168",
                    subtext = "Vídeos vistos: $watchedVideos",
                    accentColor = ElectricBlueLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Current Personal Competence Phase Card (Manual Selector ONLY)
        item {
            TechnicalCard(borderColor = ElectricBlue.copy(alpha = 0.45f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FASE PERSONAL ACTUAL · CICLO #${profile.currentCycleNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            PhaseBadge(phase = currentPhase)
                        }
                        OutlinedButton(
                            onClick = { showPhaseDialog = true },
                            modifier = Modifier.testTag("change_phase_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cambiar fase")
                        }
                    }

                    Text(
                        text = currentPhase.eloTrendSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Inicio (${profile.activePhaseStartedAt}): ${profile.activePhaseStartElo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite
                        )
                        Text(
                            text = "Mín: ${profile.activePhaseMinElo} · Máx: ${profile.activePhaseMaxElo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlueLight
                        )
                    }

                    Text(
                        text = "Ciclo: II → IC → CC → CI → RG → II. La fase nunca cambia automáticamente sin tu autorización ni por variación puntual de Elo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
            }
        }

        // Selected / Today's Session Card
        item {
            TechnicalCard(
                containerColor = ChessSurfaceElevated,
                borderColor = ElectricBlue
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SESIÓN ${session.dayNumber} DE 168 · ${session.dateDisplay}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueLight
                        )
                        Text(
                            text = session.durationType.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispWhite
                        )
                    }
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite
                    )
                    Text(
                        text = "Bloque ${block.number}: ${block.title} — ${block.objective}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )

                    if (progress != null && progress.completed) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Sesión completada",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sesión completada",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSuccess
                            )
                        }
                    }

                    Button(
                        onClick = { onOpenSession(session.dayNumber) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_today_session_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = CrispWhite
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (progress == null) "Iniciar entrenamiento (${session.durationType.label})"
                            else "Continuar sesión (${session.durationType.label})"
                        )
                    }
                }
            }
        }

        // Post-Session 8 Rapid Games (Explicitly separated from training hours)
        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TAREA POSTERIOR: 8 PARTIDAS RAPID",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispWhite
                        )
                        Text(
                            text = "$todayRapidCount / 8",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueLight
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (todayRapidCount / 8f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = ElectricBlue,
                        trackColor = ElectricBlueContainer
                    )
                    Text(
                        text = "Las 8 partidas rapid posteriores son independientes de las horas de estudio (${session.durationType.label}). Analízalas primero sin motor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    OutlinedButton(
                        onClick = onOpenGames,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("home_open_games_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.SportsEsports, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Registrar / analizar partidas Rapid")
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ACCESOS RÁPIDOS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = "Calendario 168",
                        icon = Icons.Default.CalendarMonth,
                        onClick = onOpenCalendar,
                        modifier = Modifier.weight(1f).testTag("home_calendar_btn")
                    )
                    QuickActionButton(
                        label = "Entrenador IA",
                        icon = Icons.Default.Psychology,
                        onClick = onOpenCoach,
                        modifier = Modifier.weight(1f).testTag("home_coach_btn")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        label = "Tablero libre",
                        icon = Icons.Default.Extension,
                        onClick = onOpenBoard,
                        modifier = Modifier.weight(1f).testTag("home_board_btn")
                    )
                    QuickActionButton(
                        label = "Exámenes 9/10",
                        icon = Icons.Default.Quiz,
                        onClick = onOpenExams,
                        modifier = Modifier.weight(1f).testTag("home_exams_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TechnicalCard(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = label, style = MaterialTheme.typography.titleSmall, color = CrispWhite)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun ManualPhaseSelectorDialog(
    currentPhase: CompetencePhase,
    currentCycle: Int,
    onDismiss: () -> Unit,
    onConfirm: (CompetencePhase, Boolean, String) -> Unit
) {
    var selected by remember { mutableStateOf(currentPhase.nextInCycle()) }
    var incrementCycle by remember { mutableStateOf(currentPhase == CompetencePhase.RG) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Selección manual de fase") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Selecciona manualmente la fase en la que te encuentras (ciclo actual #$currentCycle). El cambio queda registrado con Elo inicial, máximo, mínimo y final.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                CompetencePhase.entries.forEach { phase ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected == phase,
                            onClick = {
                                selected = phase
                                incrementCycle = (currentPhase == CompetencePhase.RG && phase == CompetencePhase.II)
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "${phase.code} — ${phase.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispWhite
                            )
                            Text(
                                text = phase.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate
                            )
                        }
                    }
                }
                HorizontalDivider(color = ChessBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Iniciar nuevo ciclo (#${currentCycle + 1})",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite
                    )
                    Switch(
                        checked = incrementCycle,
                        onCheckedChange = { incrementCycle = it }
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Nota de cierre de fase (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selected, incrementCycle, notes) }) {
                Text("Confirmar cambio")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
