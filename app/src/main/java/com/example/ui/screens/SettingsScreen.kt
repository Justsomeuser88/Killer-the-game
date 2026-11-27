package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.GameLanguage
import com.example.data.GameSettings
import com.example.data.GraphicsQuality
import com.example.game.model.GameUiState
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldStealth
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirBorder
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: GameUiState,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onQuickSave: () -> Unit,
    onOpenLoadScreen: () -> Unit,
    onUnlockDeveloper: (String) -> Boolean,
    onOpenDeveloperMenu: () -> Unit,
    onBack: () -> Unit
) {
    val s = uiState.settings
    var showDevDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(NoirCarbon)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = BoneWhite)
            }
            Text(
                text = "SETTINGS",
                style = MaterialTheme.typography.headlineMedium,
                color = BoneWhite
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
            ) {
                // 1. AUDIO
                SettingsCard("AUDIO & SOUNDTRACK") {
                    LabeledSlider(
                        label = "Music Volume: ${(s.musicVolume * 100).toInt()}%",
                        value = s.musicVolume,
                        valueRange = 0f..1f,
                        onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } }
                    )
                    LabeledSlider(
                        label = "Sound Effects Volume: ${(s.sfxVolume * 100).toInt()}%",
                        value = s.sfxVolume,
                        valueRange = 0f..1f,
                        onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } }
                    )
                }

                // 2. GRAPHICS & RESOLUTION
                SettingsCard("GRAPHICS & DISPLAY SCALING") {
                    Text("Graphics Quality", style = MaterialTheme.typography.labelSmall, color = MutedSteel)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GraphicsQuality.entries.forEach { q ->
                            FilterChip(
                                selected = s.graphicsQuality == q,
                                onClick = { onUpdateSettings { it.copy(graphicsQuality = q) } },
                                label = { Text(q.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LabeledSlider(
                        label = "Camera Resolution Scale: ${String.format("%.2fx", s.resolutionScale)}",
                        value = s.resolutionScale,
                        valueRange = 0.75f..1.25f,
                        onValueChange = { v -> onUpdateSettings { it.copy(resolutionScale = v) } }
                    )
                }

                // 3. ANDROID TOUCHSCREEN CONTROLS CUSTOMIZATION
                SettingsCard("TOUCHSCREEN CONTROLS & PLACEMENT") {
                    LabeledSlider(
                        label = "Joystick Sensitivity: ${String.format("%.2fx", s.joystickSensitivity)}",
                        value = s.joystickSensitivity,
                        valueRange = 0.5f..2.0f,
                        onValueChange = { v -> onUpdateSettings { it.copy(joystickSensitivity = v) } }
                    )
                    LabeledSlider(
                        label = "Control Button Scale: ${(s.buttonScale * 100).toInt()}%",
                        value = s.buttonScale,
                        valueRange = 0.8f..1.25f,
                        onValueChange = { v -> onUpdateSettings { it.copy(buttonScale = v) } }
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text("Left-Handed / Swapped Layout", color = BoneWhite, style = MaterialTheme.typography.bodyMedium)
                            Text("Swap joystick and action buttons", color = MutedSteel, style = MaterialTheme.typography.labelSmall)
                        }
                        Switch(
                            checked = s.swapControlsLayout,
                            onCheckedChange = { checked -> onUpdateSettings { it.copy(swapControlsLayout = checked) } }
                        )
                    }
                    LabeledSlider(
                        label = "Joystick Horizontal Offset: ${s.joystickOffsetX.toInt()} dp",
                        value = s.joystickOffsetX,
                        valueRange = -40f..40f,
                        onValueChange = { v -> onUpdateSettings { it.copy(joystickOffsetX = v) } }
                    )
                    LabeledSlider(
                        label = "Action Cluster Vertical Offset: ${s.actionOffsetY.toInt()} dp",
                        value = s.actionOffsetY,
                        valueRange = -40f..40f,
                        onValueChange = { v -> onUpdateSettings { it.copy(actionOffsetY = v) } }
                    )
                    OutlinedButton(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    joystickSensitivity = 1.0f,
                                    buttonScale = 1.0f,
                                    swapControlsLayout = false,
                                    joystickOffsetX = 0f,
                                    joystickOffsetY = 0f,
                                    actionOffsetX = 0f,
                                    actionOffsetY = 0f
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reset Control Placement to Default")
                    }
                }

                // 4. LANGUAGE
                SettingsCard("LANGUAGE") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = s.language == lang,
                                onClick = { onUpdateSettings { it.copy(language = lang) } },
                                label = { Text(lang.displayName) }
                            )
                        }
                    }
                }

                // 5. SAVE & LOAD OPTIONS
                SettingsCard("SAVE & LOAD MANAGEMENT") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onQuickSave,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            modifier = Modifier.weight(1f).testTag("settings_quicksave_btn")
                        ) {
                            Text("Quick Save")
                        }
                        OutlinedButton(
                            onClick = onOpenLoadScreen,
                            modifier = Modifier.weight(1f).testTag("settings_load_slots_btn")
                        ) {
                            Text("Manage Slots")
                        }
                    }
                }

                // 6. HIDDEN DEVELOPER ACCESS (Password protected: dev1)
                SettingsCard("ADVANCED ACCESS") {
                    if (uiState.devCheats.unlocked) {
                        Button(
                            onClick = onOpenDeveloperMenu,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldStealth),
                            modifier = Modifier.fillMaxWidth().testTag("btn_open_dev_console")
                        ) {
                            Icon(Icons.Filled.Terminal, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("OPEN DEVELOPER CHEAT MENU & CUTSCENE SELECTOR", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                passwordInput = ""
                                passwordError = false
                                showDevDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().testTag("btn_dev_password_trigger")
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MutedSteel)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Restricted Access Code", color = MutedSteel)
                        }
                    }
                }
            }
        }
    }

    if (showDevDialog) {
        AlertDialog(
            onDismissRequest = { showDevDialog = false },
            containerColor = NoirCarbon,
            title = { Text("Restricted Access", color = BoneWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter authorization password to unlock the hidden Developer Cheat Menu.",
                        color = MutedSteel,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            passwordError = false
                        },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("dev_password_input")
                    )
                    if (passwordError) {
                        Text("Incorrect password.", color = CrimsonGlow, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUnlockDeveloper(passwordInput)) {
                            showDevDialog = false
                        } else {
                            passwordError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.testTag("dev_password_submit")
                ) {
                    Text("UNLOCK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDevDialog = false }) {
                    Text("Cancel", color = MutedSteel)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NoirCarbon)
            .border(1.dp, NoirBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = AmberAlert
        )
        content()
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = BoneWhite)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = CrimsonPrimary,
                activeTrackColor = CrimsonPrimary
            )
        )
    }
}
