package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SfxType
import com.example.game.model.CutsceneId
import com.example.game.model.PlayerAnimState
import com.example.game.model.StoryCatalog
import com.example.game.render.drawProtagonistSprite
import com.example.game.render.rememberProtagonistFaceBitmap
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CourtGold
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.SirenBlue
import kotlin.math.sin

@Composable
fun CutscenePlayerScreen(
    cutsceneId: CutsceneId,
    worldTickSeconds: Float,
    onPlaySfx: (SfxType) -> Unit,
    onFinished: () -> Unit
) {
    val script = remember(cutsceneId) { StoryCatalog.getCutsceneScript(cutsceneId) }
    var beatIndex by remember(cutsceneId) { mutableIntStateOf(0) }
    val beat = script.beats[beatIndex.coerceIn(0, script.beats.lastIndex)]
    val faceCutout = rememberProtagonistFaceBitmap()

    val animatedZoom by animateFloatAsState(
        targetValue = beat.cameraZoom,
        animationSpec = tween(durationMillis = 750),
        label = "cutscene_zoom"
    )
    val animatedPanX by animateFloatAsState(
        targetValue = beat.cameraPanX,
        animationSpec = tween(durationMillis = 750),
        label = "cutscene_pan"
    )

    LaunchedEffect(cutsceneId, beatIndex) {
        if (beat.gavelBang) {
            onPlaySfx(SfxType.GAVEL_STRIKE)
        } else if (beat.flashSirens) {
            onPlaySfx(SfxType.POLICE_SIREN_PING)
        } else {
            onPlaySfx(SfxType.DIALOGUE_BEEP)
        }
    }

    val backdropRes = when (script.backdropResName) {
        "court" -> R.drawable.img_court_backdrop_1795783318003
        "prison" -> R.drawable.img_prison_backdrop_1795783408829
        "surat" -> R.drawable.img_surat_backdrop_1795783321850
        else -> R.drawable.img_menu_backdrop_1795783319967
    }

    fun advanceOrFinish() {
        if (beatIndex + 1 < script.beats.size) {
            beatIndex++
        } else {
            onFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { advanceOrFinish() }
            .testTag("cutscene_player_root")
    ) {
        // Animated Camera Zoom/Pan Backdrop
        Image(
            painter = painterResource(id = backdropRes),
            contentDescription = script.id.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animatedZoom
                    scaleY = animatedZoom
                    translationX = animatedPanX
                }
        )

        // Cinematic Staged Characters Canvas (Protagonist with ACTUAL Real Face + Secondary Character)
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle dark floor gradient
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.85f))
                ),
                size = size
            )

            // Red/Blue Siren Sweep if active in cutscene beat
            if (beat.flashSirens) {
                val red = sin(worldTickSeconds * 9f) > 0f
                val alpha = 0.22f
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            (if (red) CrimsonPrimary else SirenBlue).copy(alpha = alpha),
                            Color.Transparent,
                            (if (red) SirenBlue else CrimsonPrimary).copy(alpha = alpha)
                        )
                    ),
                    size = size
                )
            }

            val stageY = size.height * 0.56f
            val spriteScale = (size.minDimension / 210f).coerceIn(1.5f, 3.2f)

            // Secondary character (Detective, Judge, Officer, Warden, or Rohan Mehta in Surat!)
            beat.secondaryActorName?.let {
                val sx = if (beat.showProtagonist) size.width * 0.68f else size.width * 0.5f
                drawOval(
                    color = Color.Black.copy(alpha = 0.45f),
                    topLeft = Offset(sx - 34f * spriteScale, stageY + 24f * spriteScale),
                    size = Size(68f * spriteScale, 18f * spriteScale)
                )
                drawRoundRect(
                    color = Color(beat.secondaryActorColor),
                    topLeft = Offset(sx - 18f * spriteScale, stageY - 22f * spriteScale),
                    size = Size(36f * spriteScale, 46f * spriteScale),
                    cornerRadius = CornerRadius(10f * spriteScale, 10f * spriteScale)
                )
                drawCircle(Color(0xFFD5A684), 14f * spriteScale, Offset(sx, stageY - 36f * spriteScale))
                drawArc(
                    color = Color(0xFF111827),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(sx - 15f * spriteScale, stageY - 51f * spriteScale),
                    size = Size(30f * spriteScale, 20f * spriteScale)
                )
            }

            // Protagonist with EXACT REAL UPLOADED FACE composited onto scene outfit body!
            if (beat.showProtagonist) {
                val px = if (beat.secondaryActorName != null) size.width * 0.34f else size.width * 0.50f
                drawProtagonistSprite(
                    faceCutout = faceCutout,
                    centerX = px,
                    centerY = stageY,
                    scale = spriteScale * 1.15f,
                    facingLeft = false,
                    animState = PlayerAnimState.IDLE,
                    animPhase = worldTickSeconds,
                    outfit = beat.protagonistOutfit,
                    defeatedOnGround = beat.protagonistDefeatedPose
                )
            }
        }

        // Optional Precinct 9 Mugshot / Case File Overlay (using user's REAL photograph!)
        if (beat.showMugshotOverlay) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 58.dp, end = 18.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NoirObsidian.copy(alpha = 0.92f))
                    .border(1.5.dp, CrimsonPrimary, RoundedCornerShape(10.dp))
                    .padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.protagonist_face_portrait),
                    contentDescription = "Precinct 9 Suspect Mugshot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CASE #DR-09",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonGlow,
                    fontSize = 10.sp
                )
            }
        }

        // Top Widescreen Letterbox Header + Skip Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.85f))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = "${cutsceneId.chapterLabel.uppercase()} • ${cutsceneId.category.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (script.backdropResName == "court") CourtGold else CrimsonGlow
                )
                Text(
                    text = cutsceneId.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BoneWhite
                )
            }
            OutlinedButton(
                onClick = onFinished,
                modifier = Modifier.testTag("btn_skip_cutscene")
            ) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Skip Cutscene", tint = BoneWhite)
                Spacer(modifier = Modifier.width(4.dp))
                Text("SKIP", color = BoneWhite)
            }
        }

        // Bottom Widescreen Letterbox Subtitle & Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.90f))
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = beat.speaker,
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAlert
                    )
                    Text(
                        text = "SCENE ${beatIndex + 1} / ${script.beats.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = beat.dialogue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BoneWhite,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { advanceOrFinish() },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        modifier = Modifier.testTag("btn_cutscene_next")
                    ) {
                        Text(if (beatIndex + 1 < script.beats.size) "NEXT" else "CONTINUE")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
