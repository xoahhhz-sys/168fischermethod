package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.local.CoachMessage
import com.example.data.local.UserProfile
import com.example.ui.AiStreamState
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurface
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.MutedSlate

@Composable
fun CoachScreen(
    profile: UserProfile,
    selectedDay: Int,
    messages: List<CoachMessage>,
    aiState: AiStreamState,
    initialTopicPrompt: String = "",
    onSendMessage: (String, String) -> Unit
) {
    val session = remember(selectedDay) { CurriculumCatalogPart2.getSession(selectedDay) }
    var inputText by remember(initialTopicPrompt) { mutableStateOf(initialTopicPrompt) }
    val listState = rememberLazyListState()

    val quickPrompts = remember(session) {
        listOf(
            "Guíame paso a paso con preguntas sobre el tema de hoy: ${session.title}" to session.title,
            "Analiza mis debilidades recurrentes y cómo corregirlas en mi fase ${profile.currentPhase}" to "Debilidades",
            "¿Qué errores típicos debo vigilar en mi fase ${profile.currentPhase} (Ciclo #${profile.currentCycleNumber})?" to "Fases",
            "Quiero analizar un PGN de mi partida rapid sin spoilers inmediatos" to "Análisis PGN"
        )
    }

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("coach_screen")
    ) {
        // Context Header
        Surface(
            color = ChessSurface,
            border = BorderStroke(1.dp, ChessBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = ElectricBlueLight)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Entrenador IA · Método Socrático",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite
                    )
                }
                Text(
                    text = "Sesión ${session.dayNumber}: ${session.title} · Fase ${profile.currentPhase} (Ciclo #${profile.currentCycleNumber}) · Elo ${profile.currentRapidElo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { (prompt, tag) ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendMessage(prompt, tag) },
                            label = { Text(tag) }
                        )
                    }
                }
            }
        }

        // Chat Stream
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    TechnicalCard(borderColor = ElectricBlue.copy(alpha = 0.4f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Entrenador conectado con Gemini (Firebase AI Logic)",
                                style = MaterialTheme.typography.titleSmall,
                                color = ElectricBlueLight
                            )
                            Text(
                                text = "Haz preguntas sobre táctica, estrategia, Bobby Fischer, tu fase actual (${profile.currentPhase}) o pega un PGN. No revelaré respuestas directas hasta que razones tus candidatas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.sender}_${it.content.hashCode()}" } }) { msg ->
                val isUser = msg.sender == "USER"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isUser) ElectricBlueContainer else ChessSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isUser) ElectricBlue.copy(alpha = 0.6f) else ChessBorder
                        ),
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isUser) "TÚ" else "ENTRENADOR IA",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUser) ElectricBlueLight else MutedSlate
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispWhite
                            )
                        }
                    }
                }
            }

            when (aiState) {
                is AiStreamState.Loading -> {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Analizando posición y contexto...", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                    }
                }
                is AiStreamState.Streaming -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ChessSurfaceElevated,
                            border = BorderStroke(1.dp, ElectricBlue),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("ENTRENADOR IA (escribiendo...)", style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
                                Spacer(Modifier.height(4.dp))
                                Text(aiState.text, style = MaterialTheme.typography.bodyMedium, color = CrispWhite)
                            }
                        }
                    }
                }
                is AiStreamState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonContainer,
                            border = BorderStroke(1.dp, CrimsonError)
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                else -> Unit
            }
        }

        // Input Row
        Surface(
            color = ChessSurface,
            border = BorderStroke(1.dp, ChessBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Pregunta o pega PGN / FEN...") },
                    maxLines = 4,
                    modifier = Modifier.weight(1f).testTag("coach_input_field")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val txt = inputText.trim()
                        if (txt.isNotEmpty()) {
                            onSendMessage(txt, session.title)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && aiState !is AiStreamState.Loading && aiState !is AiStreamState.Streaming,
                    modifier = Modifier.size(48.dp).testTag("coach_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar mensaje",
                        tint = if (inputText.isNotBlank()) ElectricBlueLight else MutedSlate
                    )
                }
            }
        }
    }
}
