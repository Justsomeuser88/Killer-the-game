package com.example.ui.hud

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.model.PrisonMiniGameType
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldStealth
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirBorder
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.PrisonOrange
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun PrisonMiniGameOverlay(
    type: PrisonMiniGameType,
    onResult: (Boolean) -> Unit,
    onCancel: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NoirCarbon)
                .border(1.5.dp, PrisonOrange, RoundedCornerShape(18.dp))
                .padding(20.dp)
                .testTag("prison_minigame_dialog")
        ) {
            Text(
                text = type.title.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = PrisonOrange
            )
            Text(
                text = type.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteel
            )

            when (type) {
                PrisonMiniGameType.YARD_ENDURANCE -> YardEnduranceChallenge(onResult)
                PrisonMiniGameType.WORKSHOP_LOCKCRAFT -> WorkshopPrecisionChallenge(onResult)
                PrisonMiniGameType.INMATE_INTEL -> InmateIntelChallenge(onResult)
            }

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth().testTag("prison_minigame_cancel")
            ) {
                Text("Leave Activity", color = MutedSteel)
            }
        }
    }
}

@Composable
private fun YardEnduranceChallenge(onResult: (Boolean) -> Unit) {
    var pulse by remember { mutableFloatStateOf(0.2f) }
    var dir by remember { mutableFloatStateOf(1f) }
    var reps by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            pulse += dir * 0.022f
            if (pulse >= 1f) {
                pulse = 1f
                dir = -1f
            } else if (pulse <= 0.15f) {
                pulse = 0.15f
                dir = 1f
            }
        }
    }

    Text(
        text = "Reps: $reps / 4   •   Misses: $misses / 3",
        style = MaterialTheme.typography.labelLarge,
        color = BoneWhite
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension * 0.45f
        // Target green ring (0.58..0.82)
        drawCircle(EmeraldStealth.copy(alpha = 0.25f), maxR * 0.82f, c)
        drawCircle(NoirCarbon, maxR * 0.56f, c)
        drawCircle(EmeraldStealth, maxR * 0.70f, c, style = Stroke(width = 4f))
        // Moving pulse ring
        drawCircle(PrisonOrange, maxR * pulse, c, style = Stroke(width = 6f))
    }

    Button(
        onClick = {
            if (pulse in 0.54f..0.85f) {
                reps++
                if (reps >= 4) onResult(true)
            } else {
                misses++
                if (misses >= 3) onResult(false)
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = PrisonOrange),
        modifier = Modifier.fillMaxWidth().testTag("yard_rep_button")
    ) {
        Text("LIFT NOW!")
    }
}

@Composable
private fun WorkshopPrecisionChallenge(onResult: (Boolean) -> Unit) {
    var cursor by remember { mutableFloatStateOf(0.1f) }
    var dir by remember { mutableFloatStateOf(1f) }
    var targetCenter by remember { mutableFloatStateOf(0.55f) }
    var locksDone by remember { mutableIntStateOf(0) }
    var fails by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            cursor += dir * (0.018f + locksDone * 0.004f)
            if (cursor >= 0.96f) {
                cursor = 0.96f
                dir = -1f
            } else if (cursor <= 0.04f) {
                cursor = 0.04f
                dir = 1f
            }
        }
    }

    Text(
        text = "Tumblers Aligned: $locksDone / 3   •   Errors: $fails / 3",
        style = MaterialTheme.typography.labelLarge,
        color = BoneWhite
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        drawRoundRect(
            color = NoirBorder,
            size = Size(size.width, 28f),
            topLeft = Offset(0f, 13f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        val zoneLeft = (targetCenter - 0.13f) * size.width
        val zoneW = 0.26f * size.width
        drawRoundRect(
            color = EmeraldStealth.copy(alpha = 0.7f),
            topLeft = Offset(zoneLeft, 13f),
            size = Size(zoneW, 28f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = AmberAlert,
            topLeft = Offset(cursor * size.width - 5f, 4f),
            size = Size(10f, 46f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    Button(
        onClick = {
            if (abs(cursor - targetCenter) <= 0.14f) {
                locksDone++
                targetCenter = if (locksDone == 1) 0.30f else 0.72f
                if (locksDone >= 3) onResult(true)
            } else {
                fails++
                if (fails >= 3) onResult(false)
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldStealth),
        modifier = Modifier.fillMaxWidth().testTag("workshop_lock_button")
    ) {
        Text("STRIKE TUMBLER")
    }
}

@Composable
private fun InmateIntelChallenge(onResult: (Boolean) -> Unit) {
    val questions = remember {
        listOf(
            Triple(
                "Raju 'Keys': When does Guard Deshmukh rotate off the North Service Gate?",
                listOf("During Mess Hall Bell", "At Midnight Roll Call", "Never leaves"),
                0
            ),
            Triple(
                "Raju 'Keys': What gets you respect fastest inside Cellblock D?",
                listOf("Complaining to the Warden", "Working the Yard & Workshop", "Hiding in your bunk"),
                1
            )
        )
    }
    var step by remember { mutableIntStateOf(0) }
    val (q, options, correctIdx) = questions[step]

    Text(
        text = q,
        style = MaterialTheme.typography.bodyLarge,
        color = BoneWhite
    )
    Spacer(modifier = Modifier.height(4.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { idx, opt ->
            Button(
                onClick = {
                    if (idx == correctIdx) {
                        if (step + 1 >= questions.size) onResult(true) else step++
                    } else {
                        onResult(false)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.fillMaxWidth().testTag("intel_option_$idx")
            ) {
                Text(opt)
            }
        }
    }
}
