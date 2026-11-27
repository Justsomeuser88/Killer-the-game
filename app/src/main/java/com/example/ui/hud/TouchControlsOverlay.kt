package com.example.ui.hud

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DoNotStep
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.GameUiState
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldStealth
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.SirenBlue
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TouchControlsOverlay(
    uiState: GameUiState,
    onJoystickChange: (Float, Float) -> Unit,
    onToggleRun: () -> Unit,
    onToggleCrouch: () -> Unit,
    onInteract: () -> Unit,
    onAction: () -> Unit,
    onTakedown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val scale = settings.buttonScale.coerceIn(0.8f, 1.25f)
    val swap = settings.swapControlsLayout

    val joystickAlignment = if (swap) Alignment.BottomEnd else Alignment.BottomStart
    val buttonsAlignment = if (swap) Alignment.BottomStart else Alignment.BottomEnd

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Left Side (or swapped): Virtual Movement Joystick
        VirtualJoystick(
            size = (128f * scale).dp,
            onVectorChanged = onJoystickChange,
            modifier = Modifier
                .align(joystickAlignment)
                .offset {
                    IntOffset(
                        settings.joystickOffsetX.dp.roundToPx(),
                        settings.joystickOffsetY.dp.roundToPx()
                    )
                }
                .testTag("virtual_joystick")
        )

        // Right Side (or swapped): Ergonomic Action Cluster (Run, Crouch, Interact, Action, Takedown)
        Column(
            horizontalAlignment = if (swap) Alignment.Start else Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(buttonsAlignment)
                .offset {
                    IntOffset(
                        settings.actionOffsetX.dp.roundToPx(),
                        settings.actionOffsetY.dp.roundToPx()
                    )
                }
        ) {
            // Contextual prompt pill above Interact button when near building or NPC
            uiState.nearbyInteractLabel?.let { prompt ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NoirObsidian.copy(alpha = 0.88f))
                        .border(1.dp, AmberAlert.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onInteract)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("contextual_interact_banner")
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAlert,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Top row: Crouch + Run + Action
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TactileActionButton(
                    icon = Icons.Filled.DoNotStep,
                    label = "CROUCH",
                    size = (52f * scale).dp,
                    accentColor = if (uiState.isCrouching) EmeraldStealth else Color(0xFF64748B),
                    isActive = uiState.isCrouching,
                    testTag = "btn_crouch",
                    onClick = onToggleCrouch
                )
                TactileActionButton(
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    label = "RUN",
                    size = (52f * scale).dp,
                    accentColor = if (uiState.isRunning) SirenBlue else Color(0xFF64748B),
                    isActive = uiState.isRunning,
                    testTag = "btn_run",
                    onClick = onToggleRun
                )
                TactileActionButton(
                    icon = Icons.Filled.Bolt,
                    label = "ACTION",
                    size = (52f * scale).dp,
                    accentColor = if (uiState.inShadowCover) EmeraldStealth else AmberAlert,
                    isActive = uiState.inShadowCover,
                    testTag = "btn_action",
                    onClick = onAction
                )
            }

            // Bottom primary row: Interact + Takedown/Combat
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val hasInteract = uiState.nearbyInteractLabel != null
                TactileActionButton(
                    icon = Icons.Filled.PanTool,
                    label = "INTERACT",
                    size = (60f * scale).dp,
                    accentColor = if (hasInteract) AmberAlert else Color(0xFF475569),
                    isActive = hasInteract,
                    testTag = "btn_interact",
                    onClick = onInteract
                )
                val hasTarget = uiState.nearbyTakedownTargetId != null
                TactileActionButton(
                    icon = Icons.Filled.SportsMma,
                    label = "TAKEDOWN",
                    size = (68f * scale).dp,
                    accentColor = if (hasTarget) CrimsonGlow else CrimsonPrimary,
                    isActive = hasTarget,
                    testTag = "btn_takedown",
                    onClick = onTakedown
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    size: Dp,
    onVectorChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val maxRadius = this.size.width * 0.36f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    fun updateFromPos(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val clamped = if (dist > maxRadius && dist > 0f) {
                            Offset(dx / dist * maxRadius, dy / dist * maxRadius)
                        } else {
                            Offset(dx, dy)
                        }
                        knobOffset = clamped
                        onVectorChanged(
                            (clamped.x / maxRadius).coerceIn(-1f, 1f),
                            (clamped.y / maxRadius).coerceIn(-1f, 1f)
                        )
                    }
                    updateFromPos(down.position)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null && change.pressed) {
                            updateFromPos(change.position)
                            change.consume()
                        } else {
                            break
                        }
                    } while (true)
                    isPressed = false
                    knobOffset = Offset.Zero
                    onVectorChanged(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.minDimension * 0.46f
            val innerR = this.size.minDimension * 0.19f

            // Outer translucent tactical base
            drawCircle(
                color = NoirObsidian.copy(alpha = 0.56f),
                radius = outerR,
                center = center
            )
            drawCircle(
                color = if (isPressed) CrimsonPrimary.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f),
                radius = outerR,
                center = center,
                style = Stroke(width = 2.5f)
            )
            // Subtle directional ticks
            val tickDist = outerR * 0.78f
            val tickColor = Color.White.copy(alpha = 0.28f)
            drawCircle(tickColor, 3f, Offset(center.x, center.y - tickDist))
            drawCircle(tickColor, 3f, Offset(center.x, center.y + tickDist))
            drawCircle(tickColor, 3f, Offset(center.x - tickDist, center.y))
            drawCircle(tickColor, 3f, Offset(center.x + tickDist, center.y))

            // Thumbstick knob
            val knobCenter = center + knobOffset
            drawCircle(
                color = if (isPressed) CrimsonPrimary.copy(alpha = 0.9f) else Color(0xFF334155).copy(alpha = 0.85f),
                radius = innerR,
                center = knobCenter
            )
            drawCircle(
                color = BoneWhite.copy(alpha = 0.75f),
                radius = innerR,
                center = knobCenter,
                style = Stroke(width = 2f)
            )
        }
    }
}

@Composable
private fun TactileActionButton(
    icon: ImageVector,
    label: String,
    size: Dp,
    accentColor: Color,
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bgColor = if (isActive) accentColor.copy(alpha = 0.88f) else NoirCarbon.copy(alpha = 0.76f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size.coerceAtLeast(48.dp))
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = if (isActive) 2.2.dp else 1.4.dp,
                color = if (isActive) BoneWhite else accentColor.copy(alpha = 0.75f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BoneWhite,
                modifier = Modifier.size((size.value * 0.36f).dp.coerceIn(18.dp, 28.dp))
            )
            Text(
                text = label,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.Bold,
                color = BoneWhite
            )
        }
    }
}
