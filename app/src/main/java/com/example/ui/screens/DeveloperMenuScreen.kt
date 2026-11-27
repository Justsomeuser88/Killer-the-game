package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.engine.GameViewModel
import com.example.game.model.AppScreen
import com.example.game.model.CutsceneId
import com.example.game.model.DifficultyLevel
import com.example.game.model.GameUiState
import com.example.game.model.NpcBehaviorMode
import com.example.game.model.StoryCatalog
import com.example.game.model.WeatherType
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CourtGold
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldStealth
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirBorder
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.PrisonOrange
import com.example.ui.theme.SuratSaffron

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperMenuScreen(
    uiState: GameUiState,
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val tabs = listOf("Gameplay", "World & Char", "Story & Endings", "Cutscene Selector")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("developer_menu_screen")
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(NoirCarbon)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("dev_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = BoneWhite)
            }
            Icon(Icons.Filled.Terminal, contentDescription = null, tint = EmeraldStealth)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("DEVELOPER CONSOLE [dev1]", style = MaterialTheme.typography.titleMedium, color = EmeraldStealth, fontWeight = FontWeight.Bold)
                Text("Live Cheats • Teleport • Story Jumps • Cutscene Selector", style = MaterialTheme.typography.labelSmall, color = MutedSteel)
            }
            Button(
                onClick = { viewModel.openScreen(AppScreen.PLAYING) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("dev_resume_game_btn")
            ) {
                Text("PLAY")
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = NoirCarbon,
            contentColor = EmeraldStealth,
            edgePadding = 8.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("dev_tab_$idx")
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            when (selectedTab) {
                0 -> GameplayCheatsTab(uiState, viewModel)
                1 -> WorldAndCharacterCheatsTab(uiState, viewModel)
                2 -> StoryAndEndingsCheatsTab(uiState, viewModel)
                3 -> CutsceneSelectorTab(uiState, viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GameplayCheatsTab(uiState: GameUiState, vm: GameViewModel) {
    val c = uiState.devCheats
    DevSection("SURVIVAL & AI TOGGLES") {
        DevToggleRow("God Mode (Invulnerable & No Capture)", c.godMode) { vm.toggleGodMode() }
        DevToggleRow("Unlimited Stamina", c.unlimitedStamina) { vm.toggleUnlimitedStamina() }
        DevToggleRow("Freeze / Unfreeze All NPCs", c.freezeNpcs) { vm.toggleFreezeNpcs() }
    }

    DevSection("TAKEDOWN COUNTER & 100-MARK MILESTONE") {
        Text("Current Takedowns: ${uiState.takedownCount} / 100", color = BoneWhite, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.setTakedownCountDev(uiState.takedownCount + 10) }) { Text("+10 Takedowns") }
            Button(onClick = { vm.setTakedownCountDev(99) }) { Text("Set 99 (1 Away!)") }
            Button(
                onClick = { vm.triggerHundredTakedownMilestone() },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("dev_trigger_100_btn")
            ) { Text("Trigger 100-Takedown Escalation") }
        }
    }

    DevSection("ALERT LEVEL & DIFFICULTY") {
        Text("Alert Level: ${uiState.alertLevel.toInt()}%", color = BoneWhite)
        Slider(
            value = uiState.alertLevel,
            onValueChange = { vm.setAlertLevel(it) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(thumbColor = CrimsonPrimary, activeTrackColor = CrimsonPrimary)
        )
        Text("Game Difficulty", color = MutedSteel, style = MaterialTheme.typography.labelSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DifficultyLevel.entries.forEach { d ->
                FilterChip(
                    selected = uiState.difficulty == d,
                    onClick = { vm.setDifficulty(d) },
                    label = { Text(d.label) }
                )
            }
        }
    }

    DevSection("UNLOCKS & PROGRESSION TOOLS") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.unlockAllMissionsDev() }) { Text("Unlock All Missions") }
            OutlinedButton(onClick = { vm.unlockAllLocationsDev() }) { Text("Unlock All Locations") }
            OutlinedButton(onClick = { vm.unlockAllChaptersDev() }) { Text("Unlock All Chapters") }
            OutlinedButton(onClick = { vm.unlockAllAchievementsDev() }) { Text("Unlock All Achievements") }
            OutlinedButton(onClick = { vm.skipCurrentMissionDev() }) { Text("Skip Current Mission") }
            Button(
                onClick = { vm.resetProgressDev() },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Reset Game Progress") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorldAndCharacterCheatsTab(uiState: GameUiState, vm: GameViewModel) {
    val c = uiState.devCheats
    DevSection("CHARACTER SPEED & ANIMATIONS") {
        Text("Movement Speed Multiplier: ${String.format("%.2fx", c.speedMultiplier)}", color = BoneWhite)
        Slider(
            value = c.speedMultiplier,
            onValueChange = { vm.setSpeedMultiplier(it) },
            valueRange = 0.5f..3.0f,
            colors = SliderDefaults.colors(thumbColor = EmeraldStealth, activeTrackColor = EmeraldStealth)
        )
        OutlinedButton(
            onClick = { vm.unlockAllAnimationsDev() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (c.allAnimationsUnlocked) "All Character Animations Unlocked ✓" else "Unlock All Character Animations")
        }
    }

    DevSection("NPC BEHAVIOR OVERRIDE") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NpcBehaviorMode.entries.forEach { mode ->
                FilterChip(
                    selected = c.npcBehaviorMode == mode,
                    onClick = { vm.setNpcBehaviorMode(mode) },
                    label = { Text(mode.label) }
                )
            }
        }
    }

    DevSection("TIME OF DAY & WEATHER CONTROL") {
        Text("Time of Day: ${String.format("%02d:00", uiState.timeOfDay.toInt())}", color = BoneWhite)
        Slider(
            value = uiState.timeOfDay,
            onValueChange = { vm.setTimeOfDay(it, lock = true) },
            valueRange = 0f..23.5f
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WeatherType.entries.forEach { w ->
                FilterChip(
                    selected = uiState.weather == w,
                    onClick = { vm.setWeather(w) },
                    label = { Text(w.label) }
                )
            }
        }
    }

    DevSection("TELEPORT TO ANY LOCATION") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StoryCatalog.teleportLocations.forEach { loc ->
                OutlinedButton(onClick = { vm.teleportTo(loc) }) {
                    Text(loc.name, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryAndEndingsCheatsTab(uiState: GameUiState, vm: GameViewModel) {
    DevSection("DIRECT STORY & ENDING TRIGGERS") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { vm.launchSuratEndingChapter() },
                colors = ButtonDefaults.buttonColors(containerColor = SuratSaffron),
                modifier = Modifier.testTag("dev_launch_surat_btn")
            ) { Text("Explore Surat Ending City") }

            Button(
                onClick = { vm.triggerSuratConfrontation() },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("dev_surat_confrontation_btn")
            ) { Text("Trigger Surat Confrontation") }

            Button(
                onClick = { vm.launchCourtroomDirectly(forceHundredVerdict = false) },
                colors = ButtonDefaults.buttonColors(containerColor = CourtGold),
                modifier = Modifier.testTag("dev_court_standard_btn")
            ) { Text("Access Court Sequence", color = NoirObsidian) }

            Button(
                onClick = { vm.launchCourtroomDirectly(forceHundredVerdict = true) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("dev_court_100_btn")
            ) { Text("Trigger 100-Takedown Verdict") }

            Button(
                onClick = { vm.enterPrisonWorld() },
                colors = ButtonDefaults.buttonColors(containerColor = PrisonOrange),
                modifier = Modifier.testTag("dev_prison_btn")
            ) { Text("Access Prison Chapter") }

            OutlinedButton(onClick = { vm.unlockAllEndingsDev() }) {
                Text("Unlock All Endings")
            }
        }
    }

    DevSection("DIRECT CHAPTER JUMP") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { ch ->
                OutlinedButton(onClick = { vm.jumpToChapterDev(ch) }) {
                    Text("Chapter $ch")
                }
            }
        }
    }

    DevSection("DIRECT MISSION LAUNCHER") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StoryCatalog.missions.forEach { m ->
                OutlinedButton(
                    onClick = { vm.launchSpecificMissionDev(m.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${m.title} — ${m.targetDistrict}", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CutsceneSelectorTab(uiState: GameUiState, vm: GameViewModel) {
    Text(
        text = "DEVELOPER CUTSCENE SELECTOR (${CutsceneId.entries.size} SCENES)",
        style = MaterialTheme.typography.labelLarge,
        color = EmeraldStealth
    )
    Text(
        text = "Directly preview, launch, replay, or skip any cutscene—including Police Capture, Courtroom, Prison, 100-Takedown Verdict, and the Surat Ending.",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedSteel
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StoryCatalog.cutscenes.forEach { script ->
            val watched = script.id in uiState.unlockedCutsceneIds
            val previewRes = when (script.backdropResName) {
                "court" -> R.drawable.img_court_backdrop_1795783318003
                "prison" -> R.drawable.img_prison_backdrop_1795783408829
                "surat" -> R.drawable.img_surat_backdrop_1795783321850
                else -> R.drawable.img_menu_backdrop_1795783319967
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NoirCarbon)
                    .border(1.dp, NoirBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                // Visual Scene Preview Thumbnail
                Box(
                    modifier = Modifier
                        .size(width = 92.dp, height = 62.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Image(
                        painter = painterResource(id = previewRes),
                        contentDescription = script.id.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${script.id.chapterLabel} • ${script.id.category}" + if (watched) " • VIEWED" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAlert
                    )
                    Text(
                        text = script.id.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = BoneWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = script.previewTagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel,
                        fontSize = 11.sp,
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { vm.playSingleCutscene(script.id, returnTo = AppScreen.DEVELOPER_MENU) },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.testTag("dev_play_cutscene_${script.id.name}")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${script.id.title}", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DevSection(title: String, content: @Composable () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NoirCarbon)
            .border(1.dp, EmeraldStealth.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = EmeraldStealth)
        content()
    }
}

@Composable
private fun DevToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, color = BoneWhite, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
