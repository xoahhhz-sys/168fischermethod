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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CompetencePhase
import com.example.data.local.LocalAccountSummary
import com.example.data.local.UserProfile
import com.example.ui.components.PhaseBadge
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
fun SettingsScreen(
    profile: UserProfile,
    accounts: List<LocalAccountSummary>,
    onUpdateRatings: (rapidElo: Int, blitzElo: Int, lichessUser: String) -> Unit,
    onSwitchPhaseManually: (CompetencePhase, Boolean, String) -> Unit,
    onConfigureCurrentAccount: (username: String, password: String) -> Unit,
    onCreateLocalAccount: (username: String, password: String) -> Unit,
    onSwitchLocalAccount: (username: String, password: String) -> Unit,
    onSwitchDirectlyWithoutPassword: (uid: String) -> Unit
) {
    var rapidInput by remember(profile.currentRapidElo) { mutableStateOf(profile.currentRapidElo.toString()) }
    var blitzInput by remember(profile.currentBlitzElo) { mutableStateOf(profile.currentBlitzElo.toString()) }
    var lichessInput by remember(profile.lichessUsername) { mutableStateOf(profile.lichessUsername) }
    var showPhaseDialog by remember { mutableStateOf(false) }

    var currentAccountName by remember(profile.username) { mutableStateOf(profile.username) }
    var currentAccountPassword by remember { mutableStateOf("") }
    var showCurrentPass by remember { mutableStateOf(false) }

    var showCreateAccountDialog by remember { mutableStateOf(false) }
    var switchTargetAccount by remember { mutableStateOf<LocalAccountSummary?>(null) }

    val currentPhase = CompetencePhase.fromCode(profile.currentPhase)

    if (showPhaseDialog) {
        ManualPhaseSelectorDialog(
            currentPhase = currentPhase,
            currentCycle = profile.currentCycleNumber,
            onDismiss = { showPhaseDialog = false },
            onConfirm = { np, inc, note ->
                showPhaseDialog = false
                onSwitchPhaseManually(np, inc, note)
            }
        )
    }

    if (showCreateAccountDialog) {
        CreateLocalAccountDialog(
            onDismiss = { showCreateAccountDialog = false },
            onConfirm = { name, pass ->
                showCreateAccountDialog = false
                onCreateLocalAccount(name, pass)
            }
        )
    }

    switchTargetAccount?.let { target ->
        SwitchAccountPasswordDialog(
            username = target.username,
            onDismiss = { switchTargetAccount = null },
            onConfirm = { pass ->
                switchTargetAccount = null
                onSwitchLocalAccount(target.username, pass)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Configuración y cuenta local", style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
        }

        // Local account management (username + password only)
        item {
            TechnicalCard(borderColor = ElectricBlue.copy(alpha = 0.55f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CUENTA LOCAL (NOMBRE Y CONTRASEÑA)", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Perfil activo: ${profile.username}",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispWhite
                            )
                            Text(
                                text = if (profile.hasPassword) "Protegida con contraseña local" else "Perfil rápido sin contraseña obligatoria",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (profile.hasPassword) EmeraldSuccess else MutedSlate
                            )
                        }
                    }

                    HorizontalDivider(color = ChessBorder)

                    Text(
                        text = if (profile.hasPassword) "Actualizar nombre o contraseña del perfil actual:"
                        else "Configurar nombre y contraseña para este perfil:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                    OutlinedTextField(
                        value = currentAccountName,
                        onValueChange = { currentAccountName = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_account_name_input")
                    )
                    OutlinedTextField(
                        value = currentAccountPassword,
                        onValueChange = { currentAccountPassword = it },
                        label = { Text("Contraseña (mín. 4 caracteres)") },
                        singleLine = true,
                        visualTransformation = if (showCurrentPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showCurrentPass = !showCurrentPass }) {
                                Icon(
                                    imageVector = if (showCurrentPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showCurrentPass) "Ocultar" else "Mostrar"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("settings_account_password_input")
                    )
                    Button(
                        onClick = {
                            onConfigureCurrentAccount(currentAccountName, currentAccountPassword)
                            currentAccountPassword = ""
                        },
                        enabled = currentAccountName.trim().length >= 2 && currentAccountPassword.length >= 4,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_account_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar nombre y contraseña")
                    }

                    OutlinedButton(
                        onClick = { showCreateAccountDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_new_account_btn")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Crear nueva cuenta local")
                    }

                    if (accounts.size > 1) {
                        HorizontalDivider(color = ChessBorder)
                        Text("CAMBIAR DE PERFIL LOCAL (${accounts.size})", style = MaterialTheme.typography.labelSmall, color = ElectricBlueLight)
                        accounts.forEach { acc ->
                            val isCurrent = acc.userId == profile.userId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isCurrent) ElectricBlueContainer else ChessSurfaceElevated,
                                border = BorderStroke(1.dp, if (isCurrent) ElectricBlue else ChessBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(acc.username, style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                                        Text(
                                            text = when {
                                                isCurrent -> "Activa ahora"
                                                acc.hasPassword -> "Requiere contraseña"
                                                else -> "Sin contraseña"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCurrent) EmeraldSuccess else MutedSlate
                                        )
                                    }
                                    if (!isCurrent) {
                                        OutlinedButton(
                                            onClick = {
                                                if (acc.hasPassword) {
                                                    switchTargetAccount = acc
                                                } else {
                                                    onSwitchDirectlyWithoutPassword(acc.userId)
                                                }
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Default.SwapHoriz, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Usar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PERFIL Y RATINGS", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    OutlinedTextField(
                        value = rapidInput,
                        onValueChange = { rapidInput = it.filter(Char::isDigit) },
                        label = { Text("Elo Rapid actual (Lichess)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_rapid_elo_input")
                    )
                    OutlinedTextField(
                        value = blitzInput,
                        onValueChange = { blitzInput = it.filter(Char::isDigit) },
                        label = { Text("Elo Blitz (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lichessInput,
                        onValueChange = { lichessInput = it },
                        label = { Text("Usuario de Lichess (para importar partidas Rapid)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateRatings(
                                rapidInput.toIntOrNull()?.coerceIn(100, 4000) ?: profile.currentRapidElo,
                                blitzInput.toIntOrNull()?.coerceIn(0, 4000) ?: profile.currentBlitzElo,
                                lichessInput.trim()
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar Elo y usuario")
                    }
                }
            }
        }

        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("FASE MANUAL ACTUAL", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    PhaseBadge(phase = currentPhase)
                    Text(
                        text = "Ciclo actual #${profile.currentCycleNumber}. El cambio de fase requiere confirmación manual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    OutlinedButton(
                        onClick = { showPhaseDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Cambiar fase manualmente")
                    }
                }
            }
        }

        item {
            TechnicalCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SERVICIOS EXTERNOS Y TRANSPARENCIA TÉCNICA", style = MaterialTheme.typography.labelMedium, color = ElectricBlueLight)
                    Text("• Base de datos local (Room SQLite): guarda en tu dispositivo sesiones, notas, fases, exámenes, historial Elo, partidas y tus cuentas locales (con hash PBKDF2 para la contraseña), sin exigir inicio de sesión externo.", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                    Text("• Firebase AI Logic (Gemini): impulsa el Entrenador IA socrático y la revisión de PGN con streaming real sin requerir cuenta ni inicio de sesión.", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                    Text("• Lichess Cloud Eval y Games API: evalúa posiciones con Stockfish en la nube cuando están en caché pública e importa partidas Rapid reales. El APK no incluye un binario local nativo de Stockfish; en el tablero siempre dispones además de validación legal y heurística estática local.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    Text("• YouTube: cada una de las 168 sesiones enlaza directamente al vídeo exacto del calendario.", style = MaterialTheme.typography.bodySmall, color = CrispWhite)
                }
            }
        }
    }
}

@Composable
private fun CreateLocalAccountDialog(
    onDismiss: () -> Unit,
    onConfirm: (username: String, password: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva cuenta local") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Crea un nuevo perfil de entrenamiento únicamente con nombre y contraseña (sin correo ni inicio de sesión externo).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_new_account_name")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña (mín. 4 caracteres)") },
                    singleLine = true,
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPass) "Ocultar" else "Mostrar"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_new_account_password")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, password) },
                enabled = name.trim().length >= 2 && password.length >= 4
            ) {
                Text("Crear y usar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun SwitchAccountPasswordDialog(
    username: String,
    onDismiss: () -> Unit,
    onConfirm: (password: String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cambiar a $username") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Introduce la contraseña local de '$username' para cargar su progreso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPass) "Ocultar" else "Mostrar"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(password) },
                enabled = password.isNotEmpty()
            ) {
                Text("Entrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
