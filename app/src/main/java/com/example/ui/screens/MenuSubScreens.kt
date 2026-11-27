package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.CutsceneId
import com.example.game.model.GameUiState
import com.example.game.model.ProtagonistOutfit
import com.example.game.model.StoryCatalog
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun SubScreenScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(NoirCarbon)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = BoneWhite)
            }
            Column {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = BoneWhite)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedSteel)
                }
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun LoadGameScreen(
    uiState: GameUiState,
    canSaveHere: Boolean,
    onLoadSlot: (Int) -> Unit,
    onSaveSlot: (Int) -> Unit,
    onDeleteSlot: (Int) -> Unit,
    onBack: () -> Unit
) {
    val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val slotsById = uiState.saveSlots.associateBy { it.slotId }

    SubScreenScaffold(
        title = "SAVE & LOAD SLOTS",
        subtitle = "Auto-Save + 3 Manual Slots persisted via Room",
        onBack = onBack
    ) {
        (0..3).forEach { slotId ->
            val save = slotsById[slotId]
            val slotLabel = if (slotId == 0) "Auto-Save Slot" else "Manual Save Slot $slotId"
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NoirCarbon)
                    .border(1.dp, if (save != null) CrimsonPrimary.copy(alpha = 0.6f) else NoirBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(slotLabel, style = MaterialTheme.typography.titleMedium, color = BoneWhite, fontWeight = FontWeight.Bold)
                    if (save != null) {
                        Text(
                            formatter.format(Date(save.updatedAtMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberAlert
                        )
                    }
                }
                if (save != null) {
                    Text(
                        text = "World: ${save.currentWorld} • Chapter ${save.chapterIndex} • Takedowns: ${save.takedownCount}/100",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel
                    )
                } else {
                    Text("Empty Slot", style = MaterialTheme.typography.bodyMedium, color = MutedSteel)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (save != null) {
                        Button(
                            onClick = { onLoadSlot(slotId) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            modifier = Modifier.weight(1f).testTag("load_slot_$slotId")
                        ) {
                            Text("LOAD")
                        }
                    }
                    if (canSaveHere && slotId > 0) {
                        OutlinedButton(
                            onClick = { onSaveSlot(slotId) },
                            modifier = Modifier.weight(1f).testTag("save_slot_$slotId")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SAVE HERE")
                        }
                    }
                    if (save != null) {
                        IconButton(onClick = { onDeleteSlot(slotId) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Slot", tint = CrimsonGlow)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    uiState: GameUiState,
    onBack: () -> Unit
) {
    SubScreenScaffold(
        title = "ACHIEVEMENTS",
        subtitle = "Unlocked: ${uiState.unlockedAchievementIds.size} / ${StoryCatalog.achievements.size}",
        onBack = onBack
    ) {
        StoryCatalog.achievements.forEach { ach ->
            val unlocked = ach.id in uiState.unlockedAchievementIds
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NoirCarbon)
                    .border(
                        1.dp,
                        if (unlocked) EmeraldStealth.copy(alpha = 0.7f) else NoirBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                    contentDescription = if (unlocked) "Unlocked" else "Locked",
                    tint = if (unlocked) EmeraldStealth else MutedSteel,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(ach.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = AmberAlert)
                    Text(ach.title, style = MaterialTheme.typography.titleMedium, color = BoneWhite, fontWeight = FontWeight.Bold)
                    Text(ach.description, style = MaterialTheme.typography.bodyMedium, color = MutedSteel)
                }
            }
        }
    }
}

@Composable
fun CutsceneGalleryScreen(
    uiState: GameUiState,
    onPlayCutscene: (CutsceneId) -> Unit,
    onBack: () -> Unit
) {
    SubScreenScaffold(
        title = "CUTSCENE GALLERY",
        subtitle = "Unlocked: ${uiState.unlockedCutsceneIds.size} / ${StoryCatalog.cutscenes.size}",
        onBack = onBack
    ) {
        StoryCatalog.cutscenes.forEach { script ->
            val unlocked = script.id in uiState.unlockedCutsceneIds || uiState.devCheats.unlocked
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
                Box(
                    modifier = Modifier
                        .size(width = 86.dp, height = 58.dp)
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
                    Text("${script.id.chapterLabel} • ${script.id.category}", style = MaterialTheme.typography.labelSmall, color = AmberAlert)
                    Text(script.id.title, style = MaterialTheme.typography.titleMedium, color = BoneWhite)
                    Text(
                        if (unlocked) script.previewTagline else "Progress through the story to unlock.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel,
                        fontSize = 11.sp
                    )
                }
                if (unlocked) {
                    Button(
                        onClick = { onPlayCutscene(script.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        modifier = Modifier.testTag("gallery_play_${script.id.name}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play")
                    }
                } else {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MutedSteel, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    SubScreenScaffold(
        title = "ABOUT DARK RECKONING",
        subtitle = "2D Open-World Noir Crime Thriller for Android",
        onBack = onBack
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NoirCarbon)
                .border(1.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            ProtagonistCompositeCard(
                outfit = ProtagonistOutfit.NOIR_COAT,
                size = 86.dp,
                borderColor = CrimsonPrimary
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text("REAL-FACE COMPOSITING", style = MaterialTheme.typography.labelSmall, color = CrimsonGlow)
                Text("Protagonist Identity Preserved", style = MaterialTheme.typography.titleMedium, color = BoneWhite)
                Text(
                    "Your uploaded photograph is directly alpha-composited onto the 2D character rig across gameplay, dialogue, mugshots, courtroom, prison, and Surat endings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSteel
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NoirCarbon)
                .border(1.dp, NoirBorder, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Text("STORYLINE & FEATURES", style = MaterialTheme.typography.labelLarge, color = AmberAlert)
            Text(
                "• 6-District Explorable City (Ashvale Metro) with dynamic day/night, rain/fog/storms, ambient cruisers, and NPC routines.\n" +
                    "• Stealth Movement, Stylized Non-Graphic Takedowns, & Police Alert Pursuit System.\n" +
                    "• 100-Takedown Escalation Milestone unlocking elite taskforce investigations and the Special High Court Predetermined Verdict.\n" +
                    "• Complete Police Capture, Booking, Transport, Courtroom Trial, and Explorable Ironwall Prison Chapter with 3 interactive mini-games.\n" +
                    "• Special Surat, Gujarat Escape Environment featuring Tapi Riverfront, Textile Bazaar, auto-rickshaws, and an emotional confrontation ending.\n" +
                    "• Persistent Room Save Slots, DataStore Settings, Procedural Noir Audio, and Password-Protected Developer Console inside Settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = BoneWhite
            )
        }
    }
}
