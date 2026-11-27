package com.example.ui.hud

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.ActiveDialogue
import com.example.game.model.GameStrings
import com.example.game.model.GameUiState
import com.example.game.model.NpcRole
import com.example.game.model.NpcState
import com.example.game.model.StoryCatalog
import com.example.game.model.WorldMapData
import com.example.game.model.WorldMapType
import com.example.game.render.ProtagonistCompositeCard
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldStealth
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirBorder
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.PrisonOrange
import com.example.ui.theme.SirenBlue
import com.example.ui.theme.SuratSaffron

@Composable
fun GameHud(
    uiState: GameUiState,
    worldData: WorldMapData,
    onPause: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickSave: () -> Unit,
    onToggleMinimap: () -> Unit,
    onResume: () -> Unit,
    onOpenLoad: () -> Unit,
    onExitToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMission = StoryCatalog.getMissionById(uiState.activeMissionId)
    val lang = uiState.settings.language

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // TOP BAR: Left Status + Center Objective + Right Counter/Minimap/Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // LEFT: Protagonist real-face badge + Health / Stamina / Alert bars
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NoirObsidian.copy(alpha = 0.80f))
                        .border(1.dp, NoirBorder, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    ProtagonistCompositeCard(
                        outfit = uiState.playerOutfit,
                        size = 48.dp,
                        circular = true,
                        borderColor = if (uiState.alertLevel >= 60f) CrimsonGlow else CrimsonPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.width(106.dp)
                    ) {
                        HudMeterBar(
                            label = if (uiState.devCheats.godMode) "HP (GOD)" else "HP",
                            value = uiState.health / 100f,
                            color = CrimsonPrimary
                        )
                        HudMeterBar(
                            label = "STA",
                            value = uiState.stamina / 100f,
                            color = EmeraldStealth
                        )
                        HudMeterBar(
                            label = "${GameStrings.hudAlert(lang)} ${uiState.alertLevel.toInt()}%",
                            value = uiState.alertLevel / 100f,
                            color = when {
                                uiState.alertLevel >= 65f -> CrimsonGlow
                                uiState.alertLevel >= 30f -> AmberAlert
                                else -> SirenBlue
                            }
                        )
                    }
                }

                // RIGHT: Takedown Counter + Pause & Settings Buttons
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 100-Takedown Progression Counter Pill
                        val counterColor = when {
                            uiState.currentWorld == WorldMapType.PRISON -> PrisonOrange
                            uiState.currentWorld == WorldMapType.SURAT -> SuratSaffron
                            uiState.takedownCount >= 100 -> CrimsonGlow
                            else -> CrimsonPrimary
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(NoirObsidian.copy(alpha = 0.84f))
                                .border(1.dp, counterColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("takedown_counter_badge")
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (uiState.currentWorld == WorldMapType.PRISON) {
                                        "DAY ${uiState.prisonDay} • REP ${uiState.prisonReputation}/50"
                                    } else {
                                        "${GameStrings.hudTakedowns(lang)} ${uiState.takedownCount}/100"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BoneWhite,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = if (uiState.hundredMilestoneTriggered) {
                                        "100-MARK DRAGNET ACTIVE"
                                    } else {
                                        formatClock(uiState.timeOfDay) + " • " + uiState.weather.label
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.hundredMilestoneTriggered) CrimsonGlow else MutedSteel,
                                    fontSize = 9.sp
                                )
                            }
                        }

                        // Minimap Toggle
                        HudIconChip(
                            icon = Icons.Filled.Map,
                            contentDescription = "Toggle Minimap",
                            testTag = "btn_toggle_minimap",
                            onClick = onToggleMinimap
                        )
                        // Settings Button
                        HudIconChip(
                            icon = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            testTag = "btn_hud_settings",
                            onClick = onOpenSettings
                        )
                        // Pause Button
                        HudIconChip(
                            icon = Icons.Filled.Pause,
                            contentDescription = "Pause",
                            testTag = "btn_hud_pause",
                            onClick = onPause
                        )
                    }

                    // Compact Tactical Minimap Radar
                    if (uiState.showMinimap) {
                        MiniMapRadar(
                            uiState = uiState,
                            worldData = worldData
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // MISSION OBJECTIVE BANNER (non-overlapping compact pill below top row)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NoirObsidian.copy(alpha = 0.78f))
                    .border(1.dp, NoirBorder.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("mission_objective_banner")
            ) {
                Icon(
                    imageVector = if (uiState.inShadowCover) Icons.Filled.Shield else Icons.Filled.Warning,
                    contentDescription = "Objective",
                    tint = if (uiState.inShadowCover) EmeraldStealth else CrimsonPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${activeMission.title}  •  ${uiState.currentDistrict}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAlert,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeMission.objective,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BoneWhite,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // FLOATING TOAST FEEDBACK
        uiState.activeToast?.let { toast ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 140.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NoirCarbon.copy(alpha = 0.94f))
                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("game_toast_banner")
            ) {
                Text(
                    text = toast,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BoneWhite,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // NPC / STORY DIALOGUE OVERLAY
        uiState.activeDialogue?.let { dlg ->
            DialogueOverlayCard(
                dialogue = dlg,
                uiState = uiState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            )
        }

        // PAUSE MENU OVERLAY
        if (uiState.isPaused) {
            PauseOverlayDialog(
                uiState = uiState,
                onResume = onResume,
                onQuickSave = onQuickSave,
                onOpenLoad = onOpenLoad,
                onOpenSettings = onOpenSettings,
                onExitToMenu = onExitToMenu
            )
        }
    }
}

@Composable
private fun HudMeterBar(label: String, value: Float, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSteel,
            fontSize = 9.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun HudIconChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(NoirObsidian.copy(alpha = 0.82f))
            .border(1.dp, NoirBorder, CircleShape)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = BoneWhite,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MiniMapRadar(
    uiState: GameUiState,
    worldData: WorldMapData
) {
    val activeMission = StoryCatalog.getMissionById(uiState.activeMissionId)
    Box(
        modifier = Modifier
            .size(width = 104.dp, height = 82.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(NoirObsidian.copy(alpha = 0.84f))
            .border(1.dp, NoirBorder, RoundedCornerShape(10.dp))
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / worldData.width
            val sy = size.height / worldData.height

            worldData.roads.forEach { r ->
                drawRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(r.x * sx, r.y * sy),
                    size = Size(r.width * sx, r.height * sy)
                )
            }
            worldData.parks.forEach { p ->
                drawRect(
                    color = Color(0xFF14532D),
                    topLeft = Offset(p.x * sx, p.y * sy),
                    size = Size(p.width * sx, p.height * sy)
                )
            }
            // Police & target dots
            uiState.npcs.forEach { npc ->
                if (npc.state == NpcState.KNOCKED_OUT) return@forEach
                val dotColor = when (npc.role) {
                    NpcRole.POLICE, NpcRole.DETECTIVE, NpcRole.GUARD -> SirenBlue
                    NpcRole.TARGET, NpcRole.VICTIM_FAMILY -> CrimsonGlow
                    else -> Color.White.copy(alpha = 0.4f)
                }
                drawCircle(dotColor, 2.2f, Offset(npc.x * sx, npc.y * sy))
            }
            // Mission beacon
            if (activeMission.world == uiState.currentWorld) {
                drawCircle(AmberAlert, 3.8f, Offset(activeMission.targetX * sx, activeMission.targetY * sy))
            }
            // Player position
            drawCircle(BoneWhite, 4.2f, Offset(uiState.playerX * sx, uiState.playerY * sy))
        }
    }
}

@Composable
private fun DialogueOverlayCard(
    dialogue: ActiveDialogue,
    uiState: GameUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NoirObsidian.copy(alpha = 0.95f))
            .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("dialogue_box")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProtagonistCompositeCard(
                outfit = uiState.playerOutfit,
                size = 56.dp,
                borderColor = AmberAlert
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${dialogue.speakerName}  •  ${dialogue.speakerRole}",
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberAlert
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dialogue.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BoneWhite
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            dialogue.choices.forEachIndexed { idx, (label, action) ->
                Button(
                    onClick = action,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (idx == 0) CrimsonPrimary else NoirCarbon
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dialogue_choice_$idx")
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PauseOverlayDialog(
    uiState: GameUiState,
    onResume: () -> Unit,
    onQuickSave: () -> Unit,
    onOpenLoad: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitToMenu: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(18.dp))
                .background(NoirCarbon)
                .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "PAUSED",
                style = MaterialTheme.typography.displayMedium,
                color = BoneWhite
            )
            Text(
                text = "${uiState.currentWorld.displayName} • Takedowns: ${uiState.takedownCount}/100",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSteel
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.fillMaxWidth().testTag("pause_resume_btn")
            ) {
                Text("Resume Game")
            }
            OutlinedButton(
                onClick = onQuickSave,
                modifier = Modifier.fillMaxWidth().testTag("pause_quicksave_btn")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Quick Save (Slot 1)")
            }
            OutlinedButton(
                onClick = onOpenLoad,
                modifier = Modifier.fillMaxWidth().testTag("pause_save_load_btn")
            ) {
                Text("Save / Load Slots")
            }
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth().testTag("pause_settings_btn")
            ) {
                Text("Settings")
            }
            OutlinedButton(
                onClick = onExitToMenu,
                modifier = Modifier.fillMaxWidth().testTag("pause_exit_menu_btn")
            ) {
                Text("Main Menu", color = CrimsonGlow)
            }
        }
    }
}

private fun formatClock(hourFloat: Float): String {
    val totalMins = (hourFloat * 60f).toInt() % (24 * 60)
    val h = totalMins / 60
    val m = totalMins % 60
    return String.format("%02d:%02d", h, m)
}
