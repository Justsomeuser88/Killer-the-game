package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.GameStrings
import com.example.game.model.GameUiState
import com.example.game.model.ProtagonistOutfit
import com.example.game.render.ProtagonistCompositeCard
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirBorder
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.SirenBlue
import kotlin.math.sin

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    worldTickSeconds: Float,
    onNewGame: () -> Unit,
    onContinue: () -> Unit,
    onLoadGame: () -> Unit,
    onSettings: () -> Unit,
    onAchievements: () -> Unit,
    onCutsceneGallery: () -> Unit,
    onAbout: () -> Unit
) {
    val lang = uiState.settings.language
    val latestSave = uiState.saveSlots.maxByOrNull { it.updatedAtMillis }

    Box(modifier = Modifier.fillMaxSize().background(NoirObsidian)) {
        // Atmospheric Noir City Backdrop Art
        Image(
            painter = painterResource(id = R.drawable.img_menu_backdrop_1795783319967),
            contentDescription = "Dark Reckoning Noir City Backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Animated Rain & Subtle Police Siren Shimmer Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val flash = sin(worldTickSeconds * 3.5f)
            val sirenAlpha = 0.08f + 0.06f * kotlin.math.abs(flash)
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        if (flash > 0f) CrimsonPrimary.copy(alpha = sirenAlpha) else SirenBlue.copy(alpha = sirenAlpha),
                        Color.Transparent,
                        if (flash > 0f) SirenBlue.copy(alpha = sirenAlpha) else CrimsonPrimary.copy(alpha = sirenAlpha)
                    )
                ),
                size = size
            )
            // Stylized rain streaks
            for (i in 0 until 65) {
                val seed = i * 83.7f
                val x = ((seed * 19.3f + worldTickSeconds * 110f) % (size.width + 60f)) - 30f
                val y = ((seed * 37.1f + worldTickSeconds * 520f) % (size.height + 60f)) - 30f
                drawLine(
                    color = Color.White.copy(alpha = 0.16f),
                    start = Offset(x, y),
                    end = Offset(x - 5f, y + 18f),
                    strokeWidth = 1.2f
                )
            }
        }

        // Deep cinematic scrim for crisp typography contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NoirObsidian.copy(alpha = 0.58f),
                            NoirObsidian.copy(alpha = 0.78f),
                            NoirObsidian.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Title & Composited Protagonist Emblem
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
            ) {
                ProtagonistCompositeCard(
                    outfit = ProtagonistOutfit.NOIR_COAT,
                    size = 92.dp,
                    borderColor = CrimsonPrimary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "A NOIR CRIME THRILLER",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonGlow,
                        letterSpacing = 2.5.sp
                    )
                    Text(
                        text = "DARK\nRECKONING",
                        style = MaterialTheme.typography.displayLarge,
                        color = BoneWhite,
                        lineHeight = 36.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ashvale Metro • Ironwall • Surat",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Menu Actions Column
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()
            ) {
                if (uiState.hasContinueSave && latestSave != null) {
                    Button(
                        onClick = onContinue,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("menu_continue_btn")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = GameStrings.menuContinue(lang).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ch. ${latestSave.chapterIndex} • Takedowns: ${latestSave.takedownCount}/100 • ${latestSave.slotName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BoneWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                MenuActionButton(
                    label = GameStrings.menuNewGame(lang),
                    icon = Icons.Filled.Refresh,
                    primary = !uiState.hasContinueSave,
                    testTag = "menu_new_game_btn",
                    onClick = onNewGame
                )

                MenuActionButton(
                    label = GameStrings.menuLoad(lang),
                    icon = Icons.Filled.FolderOpen,
                    primary = false,
                    testTag = "menu_load_game_btn",
                    onClick = onLoadGame
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompactMenuTile(
                        label = GameStrings.menuAchievements(lang),
                        subtitle = "${uiState.unlockedAchievementIds.size}/12",
                        icon = Icons.Filled.EmojiEvents,
                        testTag = "menu_achievements_btn",
                        onClick = onAchievements,
                        modifier = Modifier.weight(1f)
                    )
                    CompactMenuTile(
                        label = GameStrings.menuCutscenes(lang),
                        subtitle = "${uiState.unlockedCutsceneIds.size}/13",
                        icon = Icons.Filled.Movie,
                        testTag = "menu_cutscene_gallery_btn",
                        onClick = onCutsceneGallery,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompactMenuTile(
                        label = GameStrings.menuSettings(lang),
                        subtitle = "Audio • Controls",
                        icon = Icons.Filled.Settings,
                        testTag = "menu_settings_btn",
                        onClick = onSettings,
                        modifier = Modifier.weight(1f)
                    )
                    CompactMenuTile(
                        label = GameStrings.menuAbout(lang),
                        subtitle = "Credits & Lore",
                        icon = Icons.Filled.Info,
                        testTag = "menu_about_btn",
                        onClick = onAbout,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "2D Open-World Stealth Thriller • Real-Face Compositing Engine",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSteel.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun MenuActionButton(
    label: String,
    icon: ImageVector,
    primary: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    if (primary) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag(testTag)
        ) {
            Icon(icon, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text(label.uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = NoirCarbon.copy(alpha = 0.82f),
                contentColor = BoneWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag(testTag)
        ) {
            Icon(icon, contentDescription = null, tint = CrimsonGlow)
            Spacer(modifier = Modifier.width(10.dp))
            Text(label.uppercase(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CompactMenuTile(
    label: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = NoirCarbon.copy(alpha = 0.80f),
            contentColor = BoneWhite
        ),
        modifier = modifier
            .height(68.dp)
            .border(1.dp, NoirBorder, RoundedCornerShape(12.dp))
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(icon, contentDescription = null, tint = CrimsonGlow, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSteel,
                    fontSize = 10.sp
                )
            }
        }
    }
}
