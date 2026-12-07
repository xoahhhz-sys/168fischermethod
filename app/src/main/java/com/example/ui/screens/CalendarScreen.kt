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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.curriculum.SessionDurationType
import com.example.data.local.SessionProgress
import com.example.ui.components.TechnicalCard
import com.example.ui.theme.ChessBorder
import com.example.ui.theme.ChessSurface
import com.example.ui.theme.ChessSurfaceElevated
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MutedSlate

private enum class CalendarFilter(val label: String) {
    ALL("Todas (168)"),
    PENDING("Pendientes"),
    COMPLETED("Completadas"),
    MIN_180("180 min"),
    MIN_90("90 min")
}

@Composable
fun CalendarScreen(
    selectedDay: Int,
    sessionsProgress: Map<Int, SessionProgress>,
    onSelectSession: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBlock by remember { mutableIntStateOf(0) } // 0 = all
    var filter by remember { mutableStateOf(CalendarFilter.ALL) }

    val allSessions = CurriculumCatalogPart2.allSessions
    val blocks = CurriculumCatalogPart2.allBlocks

    val filteredSessions = remember(searchQuery, selectedBlock, filter, sessionsProgress) {
        allSessions.filter { s ->
            val prog = sessionsProgress[s.dayNumber]
            val matchesQuery = searchQuery.isBlank() ||
                s.title.contains(searchQuery, ignoreCase = true) ||
                s.dateDisplay.contains(searchQuery, ignoreCase = true) ||
                s.dayNumber.toString() == searchQuery.trim()
            val matchesBlock = selectedBlock == 0 || s.blockNumber == selectedBlock
            val matchesFilter = when (filter) {
                CalendarFilter.ALL -> true
                CalendarFilter.PENDING -> prog?.completed != true
                CalendarFilter.COMPLETED -> prog?.completed == true
                CalendarFilter.MIN_180 -> s.durationType == SessionDurationType.ONE_EIGHTY
                CalendarFilter.MIN_90 -> s.durationType == SessionDurationType.NINETY
            }
            matchesQuery && matchesBlock && matchesFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calendar_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Calendario completo · 168 sesiones",
                style = MaterialTheme.typography.headlineSmall,
                color = CrispWhite
            )
            Text(
                text = "01/12/2026 al 17/05/2027 · 16 bloques temáticos · Duración fija 90 min (L–V) y 180 min (S–D)",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar tema, fecha (dd/mm/aaaa) o día...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("calendar_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CalendarFilter.entries) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlueContainer,
                            selectedLabelColor = ElectricBlueLight
                        )
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedBlock == 0,
                        onClick = { selectedBlock = 0 },
                        label = { Text("Todos los bloques") }
                    )
                }
                items(blocks) { block ->
                    FilterChip(
                        selected = selectedBlock == block.number,
                        onClick = { selectedBlock = block.number },
                        label = { Text("B${block.number}: ${block.title.take(18)}") }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredSessions, key = { it.dayNumber }) { session ->
                val prog = sessionsProgress[session.dayNumber]
                val block = CurriculumCatalogPart2.getBlock(session.blockNumber)
                val isSelected = session.dayNumber == selectedDay

                TechnicalCard(
                    containerColor = if (isSelected) ChessSurfaceElevated else ChessSurface,
                    borderColor = if (isSelected) ElectricBlue else ChessBorder,
                    onClick = { onSelectSession(session.dayNumber) },
                    modifier = Modifier.testTag("calendar_day_${session.dayNumber}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DÍA ${session.dayNumber} · ${session.dateDisplay}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricBlueLight
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ElectricBlueContainer,
                                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = session.durationType.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricBlueLight,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (prog?.videoWatched == true) {
                                    Icon(
                                        imageVector = Icons.Default.OndemandVideo,
                                        contentDescription = "Vídeo visto",
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (prog?.completed == true) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Sesión completada",
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Bloque ${block.number}: ${block.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    }
                }
            }
        }
    }
}
