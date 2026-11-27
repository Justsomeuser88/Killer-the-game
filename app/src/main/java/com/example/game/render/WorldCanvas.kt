package com.example.game.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.GraphicsQuality
import com.example.game.model.AmbientVehicle
import com.example.game.model.Building
import com.example.game.model.GameUiState
import com.example.game.model.NpcEntity
import com.example.game.model.NpcRole
import com.example.game.model.NpcState
import com.example.game.model.StoryCatalog
import com.example.game.model.WeatherType
import com.example.game.model.WorldMapData
import com.example.game.model.WorldMapType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WorldCanvas(
    uiState: GameUiState,
    worldData: WorldMapData,
    worldTickSeconds: Float,
    modifier: Modifier = Modifier
) {
    val faceCutout = rememberProtagonistFaceBitmap()
    val activeMission = StoryCatalog.getMissionById(uiState.activeMissionId)

    Canvas(modifier = modifier.fillMaxSize()) {
        val zoom = uiState.settings.resolutionScale.coerceIn(0.75f, 1.25f)
        val viewW = size.width / zoom
        val viewH = size.height / zoom

        val camX = (uiState.playerX - viewW / 2f).coerceIn(0f, (worldData.width - viewW).coerceAtLeast(0f))
        val camY = (uiState.playerY - viewH / 2f).coerceIn(0f, (worldData.height - viewH).coerceAtLeast(0f))

        // Base ground fill
        drawRect(color = Color(worldData.groundColor), size = size)

        withTransform({
            scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
            translate(left = -camX, top = -camY)
        }) {
            // 1. Subtle pavement grid
            val gridStep = 120f
            val startX = ((camX / gridStep).toInt() * gridStep).coerceAtLeast(0f)
            val endX = (camX + viewW + gridStep).coerceAtMost(worldData.width)
            val startY = ((camY / gridStep).toInt() * gridStep).coerceAtLeast(0f)
            val endY = (camY + viewH + gridStep).coerceAtMost(worldData.height)
            var gx = startX
            while (gx <= endX) {
                drawLine(Color.White.copy(alpha = 0.03f), Offset(gx, startY), Offset(gx, endY), 1f)
                gx += gridStep
            }
            var gy = startY
            while (gy <= endY) {
                drawLine(Color.White.copy(alpha = 0.03f), Offset(startX, gy), Offset(endX, gy), 1f)
                gy += gridStep
            }

            // 2. Water zones (Harbor / Tapi River)
            worldData.waterZones.forEach { w ->
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = if (worldData.type == WorldMapType.SURAT) {
                            listOf(Color(0xFF1F2D46), Color(0xFF3E3548), Color(0xFF6B4226))
                        } else {
                            listOf(Color(0xFF0A192F), Color(0xFF0F294A))
                        },
                        startY = w.y,
                        endY = w.bottom
                    ),
                    topLeft = Offset(w.x, w.y),
                    size = Size(w.width, w.height)
                )
                // Shimmering water ripples
                for (i in 0..8) {
                    val ry = w.y + 30f + i * (w.height / 9f)
                    val offset = sin(worldTickSeconds * 2f + i) * 18f
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(w.x + 24f + offset, ry),
                        end = Offset(w.x + 120f + offset, ry),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }
                if (worldData.type == WorldMapType.SURAT) {
                    // Tapi suspension bridge golden cables silhouette
                    val bridgeY = w.y + 560f
                    drawRect(
                        color = Color(0xFF453022),
                        topLeft = Offset(w.x, bridgeY),
                        size = Size(w.width, 72f)
                    )
                    for (px in 0..4) {
                        val lx = w.x + 40f + px * 110f
                        drawCircle(Color(0xFFFFB74D).copy(alpha = 0.85f), 7f, Offset(lx, bridgeY + 12f))
                        drawCircle(Color(0xFFFFB74D).copy(alpha = 0.25f), 26f, Offset(lx, bridgeY + 12f))
                    }
                }
            }

            // 3. Parks / Prison Yard turf
            worldData.parks.forEach { park ->
                drawRoundRect(
                    color = if (worldData.type == WorldMapType.PRISON) Color(0xFF2B2D26) else Color(0xFF163024),
                    topLeft = Offset(park.x, park.y),
                    size = Size(park.width, park.height),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(park.x, park.y),
                    size = Size(park.width, park.height),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = Stroke(width = 3f)
                )
                if (worldData.type == WorldMapType.MAIN_CITY) {
                    // Stealth bushes inside Ashvale Park
                    val bushCoords = listOf(
                        park.x + 90f to park.y + 90f,
                        park.x + 650f to park.y + 100f,
                        park.x + 110f to park.y + 380f,
                        park.x + 630f to park.y + 380f
                    )
                    bushCoords.forEach { (bx, by) ->
                        drawCircle(Color(0xFF0E4429), 42f, Offset(bx, by))
                        drawCircle(Color(0xFF155D39), 28f, Offset(bx - 8f, by - 6f))
                    }
                }
            }

            // 4. Roads, intersections, and dashed lane markings
            worldData.roads.forEach { road ->
                drawRect(
                    color = Color(worldData.roadColor),
                    topLeft = Offset(road.x, road.y),
                    size = Size(road.width, road.height)
                )
                // Curb borders
                drawRect(
                    color = Color(0xFF334155).copy(alpha = 0.55f),
                    topLeft = Offset(road.x, road.y),
                    size = Size(road.width, road.height),
                    style = Stroke(width = 2.5f)
                )
                // Center dashed yellow markings for main roads
                if (road.width > road.height && road.height >= 100f) {
                    val midY = road.centerY
                    var rx = road.x + 20f
                    while (rx < road.right - 30f) {
                        drawLine(
                            color = Color(0xFFF59E0B).copy(alpha = 0.4f),
                            start = Offset(rx, midY),
                            end = Offset(rx + 36f, midY),
                            strokeWidth = 3f
                        )
                        rx += 74f
                    }
                } else if (road.height > road.width && road.width >= 100f) {
                    val midX = road.centerX
                    var ry = road.y + 20f
                    while (ry < road.bottom - 30f) {
                        drawLine(
                            color = Color(0xFFF59E0B).copy(alpha = 0.4f),
                            start = Offset(midX, ry),
                            end = Offset(midX, ry + 36f),
                            strokeWidth = 3f
                        )
                        ry += 74f
                    }
                }
            }

            // 5. Mission Objective Beacon on ground
            if (activeMission.world == uiState.currentWorld) {
                val pulse = 24f + sin(worldTickSeconds * 4.2f) * 10f
                drawCircle(
                    color = Color(0xFFD91E36).copy(alpha = 0.25f),
                    radius = pulse + 14f,
                    center = Offset(activeMission.targetX, activeMission.targetY)
                )
                drawCircle(
                    color = Color(0xFFFF4D64),
                    radius = pulse,
                    center = Offset(activeMission.targetX, activeMission.targetY),
                    style = Stroke(width = 3.5f)
                )
            }

            // 6. Moving Ambient Traffic (Cruisers & Surat Auto-Rickshaws)
            uiState.vehicles.forEach { v ->
                drawVehicle(v, worldTickSeconds)
            }

            // 7. Buildings (2.5D architectural facade + roof + lit windows + neon signs + interactive doors)
            worldData.buildings.forEach { b ->
                if (b.rect.right < camX - 80f || b.rect.x > camX + viewW + 80f ||
                    b.rect.bottom < camY - 80f || b.rect.y > camY + viewH + 80f
                ) return@forEach
                drawBuilding(b, worldTickSeconds, uiState.timeOfDay)
            }

            // 8. NPCs (vision cones, animated sprites, ground knockdown, speech bubbles)
            val sortedNpcs = uiState.npcs.sortedBy { it.y }
            val playerDrawnAfter = mutableListOf<NpcEntity>()

            sortedNpcs.forEach { npc ->
                if (npc.y <= uiState.playerY) {
                    drawNpc(npc, uiState.nearbyTakedownTargetId == npc.id, worldTickSeconds)
                } else {
                    playerDrawnAfter.add(npc)
                }
            }

            // 9. Protagonist (Layered 2D body + User's ACTUAL photograph face composited directly on head!)
            val ambientTint = computeAmbientHeadTint(uiState.timeOfDay, uiState.alertLevel, worldTickSeconds)
            if (uiState.inShadowCover) {
                drawCircle(
                    color = Color(0xFF10B981).copy(alpha = 0.22f),
                    radius = 34f,
                    center = Offset(uiState.playerX, uiState.playerY + 12f)
                )
            }
            drawProtagonistSprite(
                faceCutout = faceCutout,
                centerX = uiState.playerX,
                centerY = uiState.playerY,
                scale = 1.05f,
                facingLeft = uiState.playerFacingX < -0.05f,
                animState = uiState.playerAnimState,
                animPhase = uiState.playerAnimPhase,
                outfit = uiState.playerOutfit,
                ambientTint = ambientTint
            )

            // NPCs in front of player (proper 2.5D depth sorting)
            playerDrawnAfter.forEach { npc ->
                drawNpc(npc, uiState.nearbyTakedownTargetId == npc.id, worldTickSeconds)
            }

            // 10. Stylized Non-Graphic Takedown Motion Shockwave
            uiState.takedownEffect?.let { fx ->
                val ringRadius = 18f + fx.progress * 58f
                val alpha = (1f - fx.progress).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFFD91E36).copy(alpha = alpha * 0.65f),
                    radius = ringRadius,
                    center = Offset(fx.targetX, fx.targetY),
                    style = Stroke(width = 5f * alpha)
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 0.45f),
                    radius = ringRadius * 0.55f,
                    center = Offset(fx.targetX, fx.targetY),
                    style = Stroke(width = 2.5f)
                )
            }

            // 11. Warm Streetlamp Pools
            if (uiState.settings.graphicsQuality != GraphicsQuality.LOW) {
                worldData.lamps.forEach { lamp ->
                    if (lamp.x < camX - lamp.radius || lamp.x > camX + viewW + lamp.radius ||
                        lamp.y < camY - lamp.radius || lamp.y > camY + viewH + lamp.radius
                    ) return@forEach
                    val lampAlpha = if (uiState.timeOfDay in 7f..17f) 0.08f else 0.26f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(lamp.color).copy(alpha = lampAlpha), Color.Transparent),
                            center = Offset(lamp.x, lamp.y),
                            radius = lamp.radius
                        ),
                        radius = lamp.radius,
                        center = Offset(lamp.x, lamp.y)
                    )
                    drawCircle(Color(lamp.color), 4.5f, Offset(lamp.x, lamp.y))
                }
            }
        }

        // 12. Screen-space Day/Night Atmospheric Grading
        val nightOverlayColor = computeDayNightOverlay(
            timeOfDay = uiState.timeOfDay,
            worldType = uiState.currentWorld,
            escalatedHundred = uiState.hundredMilestoneTriggered
        )
        drawRect(color = nightOverlayColor, size = size)

        // 13. Weather Particles (Rain / Fog / Thunderstorm)
        drawWeatherOverlay(
            weather = uiState.weather,
            tick = worldTickSeconds,
            quality = uiState.settings.graphicsQuality
        )

        // 14. Red & Blue Police Siren Edge Glow during High Alert
        if (uiState.alertLevel >= 40f) {
            val intensity = ((uiState.alertLevel - 35f) / 65f).coerceIn(0f, 1f) * 0.24f
            val flashRed = sin(worldTickSeconds * 11f) > 0f
            val leftColor = if (flashRed) Color(0xFFD91E36).copy(alpha = intensity) else Color(0xFF2D7FF9).copy(alpha = intensity)
            val rightColor = if (flashRed) Color(0xFF2D7FF9).copy(alpha = intensity) else Color(0xFFD91E36).copy(alpha = intensity)
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(leftColor, Color.Transparent, Color.Transparent, rightColor)
                ),
                size = size
            )
        }

        // 15. Subtle Noir Vignette
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.maxDimension * 0.72f
            ),
            size = size
        )
    }
}

private fun DrawScope.drawBuilding(b: Building, tick: Float, timeOfDay: Float) {
    val r = b.rect
    // Building drop shadow
    drawRect(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(r.x + 12f, r.y + 14f),
        size = Size(r.width, r.height)
    )
    // Main roof slab
    val facadeH = 38f.coerceAtMost(r.height * 0.35f)
    drawRect(
        color = Color(b.roofColor),
        topLeft = Offset(r.x, r.y),
        size = Size(r.width, r.height - facadeH)
    )
    // Front 2.5D wall facade
    drawRect(
        color = Color(b.wallColor),
        topLeft = Offset(r.x, r.bottom - facadeH),
        size = Size(r.width, facadeH)
    )
    // Roof trim line
    drawRect(
        color = Color.White.copy(alpha = 0.08f),
        topLeft = Offset(r.x, r.y),
        size = Size(r.width, r.height - facadeH),
        style = Stroke(width = 2f)
    )

    // Lit storefront windows on facade
    val windowGlow = if (timeOfDay in 7f..17f) 0.25f else 0.78f
    val winCols = (r.width / 46f).toInt().coerceAtLeast(2)
    val winSpacing = r.width / (winCols + 0.5f)
    for (c in 0 until winCols) {
        val wx = r.x + 16f + c * winSpacing
        val litColor = if ((c + b.id.hashCode()) % 3 == 0) {
            Color(0xFFFBBF24).copy(alpha = windowGlow)
        } else {
            Color(0xFF93C5FD).copy(alpha = windowGlow * 0.55f)
        }
        drawRect(
            color = litColor,
            topLeft = Offset(wx, r.bottom - facadeH + 10f),
            size = Size(18f, 14f)
        )
    }

    // Interactive doorway glow
    if (b.isInteractive) {
        val pulse = 0.55f + 0.35f * sin(tick * 4f)
        drawRoundRect(
            color = Color(b.neonColor).copy(alpha = pulse),
            topLeft = Offset(b.doorX - 18f, r.bottom - 22f),
            size = Size(36f, 22f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(
            color = Color(b.neonColor).copy(alpha = 0.25f * pulse),
            radius = 30f,
            center = Offset(b.doorX, b.doorY)
        )
    }

    // Neon sign text
    b.neonSign?.let { signText ->
        val signColor = Color(b.neonColor)
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.75f),
            topLeft = Offset(r.centerX - 66f, r.centerY - 14f),
            size = Size(132f, 26f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = signColor.copy(alpha = 0.85f),
            topLeft = Offset(r.centerX - 66f, r.centerY - 14f),
            size = Size(132f, 26f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = 15f
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
                isAntiAlias = true
            }
            drawText(signText, r.centerX, r.centerY + 4f, paint)
        }
    }
}

private fun DrawScope.drawVehicle(v: AmbientVehicle, tick: Float) {
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.4f),
        topLeft = Offset(v.x + 4f, v.y + 5f),
        size = Size(v.width, v.height),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(v.bodyColor),
        topLeft = Offset(v.x, v.y),
        size = Size(v.width, v.height),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Windshield / canopy
    if (v.isAutoRickshaw) {
        // Distinctive Indian yellow-and-green Surat auto-rickshaw roof!
        drawRoundRect(
            color = Color(0xFF14532D),
            topLeft = Offset(v.x + 8f, v.y + 6f),
            size = Size(v.width - 16f, v.height - 12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    } else {
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(v.x + v.width * 0.22f, v.y + v.height * 0.18f),
            size = Size(v.width * 0.56f, v.height * 0.64f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
    if (v.isPoliceCruiser) {
        val redOn = sin(tick * 12f) > 0f
        val cx = v.x + v.width / 2f
        val cy = v.y + v.height / 2f
        drawCircle(
            color = if (redOn) Color(0xFFEF4444) else Color(0xFF3B82F6),
            radius = 7f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = (if (redOn) Color(0xFFEF4444) else Color(0xFF3B82F6)).copy(alpha = 0.26f),
            radius = 38f,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawNpc(npc: NpcEntity, isTakedownTarget: Boolean, tick: Float) {
    // Vision cone for police, detectives, and guards
    if (npc.state != NpcState.KNOCKED_OUT &&
        (npc.role == NpcRole.POLICE || npc.role == NpcRole.DETECTIVE || npc.role == NpcRole.GUARD)
    ) {
        val angle = atan2(npc.facingY.toDouble(), npc.facingX.toDouble())
        val coneRange = if (npc.state == NpcState.PURSUING) 220f else 175f
        val halfSpread = 0.42
        val conePath = Path().apply {
            moveTo(npc.x, npc.y)
            lineTo(
                npc.x + cos(angle - halfSpread).toFloat() * coneRange,
                npc.y + sin(angle - halfSpread).toFloat() * coneRange
            )
            lineTo(
                npc.x + cos(angle + halfSpread).toFloat() * coneRange,
                npc.y + sin(angle + halfSpread).toFloat() * coneRange
            )
            close()
        }
        val coneColor = when (npc.state) {
            NpcState.PURSUING, NpcState.ALERTED -> Color(0xFFD91E36).copy(alpha = 0.24f)
            NpcState.SUSPICIOUS -> Color(0xFFF59E0B).copy(alpha = 0.22f)
            else -> Color(0xFF38BDF8).copy(alpha = 0.13f)
        }
        drawPath(conePath, color = coneColor)
    }

    // Target ring when protagonist is within takedown range
    if (isTakedownTarget && npc.state != NpcState.KNOCKED_OUT) {
        val pulse = 26f + sin(tick * 8f) * 4f
        drawCircle(
            color = Color(0xFFD91E36).copy(alpha = 0.85f),
            radius = pulse,
            center = Offset(npc.x, npc.y + 8f),
            style = Stroke(width = 3f)
        )
    }

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.4f),
        topLeft = Offset(npc.x - 18f, npc.y + 18f),
        size = Size(36f, 12f)
    )

    val rotDegrees = npc.knockDownProgress * 88f
    withTransform({
        rotate(degrees = rotDegrees, pivot = Offset(npc.x, npc.y + 16f))
    }) {
        val stride = if (npc.state == NpcState.KNOCKED_OUT) 0f else sin(npc.animPhase * 7f) * 7f
        // Legs
        drawLine(Color(0xFF111827), Offset(npc.x - 5f, npc.y + 8f), Offset(npc.x - 6f - stride * 0.5f, npc.y + 24f), 6f, StrokeCap.Round)
        drawLine(Color(0xFF111827), Offset(npc.x + 5f, npc.y + 8f), Offset(npc.x + 6f + stride * 0.5f, npc.y + 24f), 6f, StrokeCap.Round)
        // Torso
        drawRoundRect(
            color = Color(npc.outfitColor),
            topLeft = Offset(npc.x - 13f, npc.y - 16f),
            size = Size(26f, 28f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Accent badge / scarf / vest stripe
        drawRect(
            color = Color(npc.accentColor),
            topLeft = Offset(npc.x - 7f, npc.y - 10f),
            size = Size(14f, 5f)
        )
        // Head
        drawCircle(Color(0xFFD6A888), 11f, Offset(npc.x, npc.y - 25f))
        // Hair / Police cap
        val hatColor = when (npc.role) {
            NpcRole.POLICE, NpcRole.GUARD -> Color(0xFF0F172A)
            NpcRole.DETECTIVE -> Color(0xFF451A03)
            else -> Color(0xFF1F2937)
        }
        drawArc(
            color = hatColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(npc.x - 11.5f, npc.y - 36.5f),
            size = Size(23f, 16f)
        )
    }

    // Status icon / awareness indicator above NPC head
    if (npc.state != NpcState.KNOCKED_OUT) {
        if (npc.isMissionTarget) {
            drawCircle(Color(0xFFD91E36), 5f, Offset(npc.x, npc.y - 45f))
        } else if (npc.role == NpcRole.VICTIM_FAMILY) {
            drawCircle(Color(0xFFF59E0B), 6f, Offset(npc.x, npc.y - 46f))
        }
        if (npc.awareness > 15f) {
            val barW = 34f
            val ratio = (npc.awareness / 100f).coerceIn(0f, 1f)
            drawRect(Color.Black.copy(alpha = 0.7f), Offset(npc.x - barW / 2f, npc.y - 54f), Size(barW, 5f))
            drawRect(
                color = if (ratio > 0.7f) Color(0xFFD91E36) else Color(0xFFF59E0B),
                topLeft = Offset(npc.x - barW / 2f, npc.y - 54f),
                size = Size(barW * ratio, 5f)
            )
        }
        npc.speechBubble?.let { msg ->
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 14f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                    setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                }
                drawText(msg, npc.x, npc.y - 62f, paint)
            }
        }
    }
}

private fun computeAmbientHeadTint(timeOfDay: Float, alertLevel: Float, tick: Float): Color {
    if (alertLevel > 60f) {
        return if (sin(tick * 10f) > 0f) Color(0xFFD91E36).copy(alpha = 0.11f) else Color(0xFF2D7FF9).copy(alpha = 0.11f)
    }
    return if (timeOfDay in 7f..17f) Color.Transparent else Color(0xFF1E293B).copy(alpha = 0.10f)
}

private fun computeDayNightOverlay(
    timeOfDay: Float,
    worldType: WorldMapType,
    escalatedHundred: Boolean
): Color {
    if (worldType == WorldMapType.SURAT) {
        return Color(0xFFE67E22).copy(alpha = 0.11f)
    }
    val base = when {
        timeOfDay < 5.5f || timeOfDay >= 21f -> Color(0xFF040712).copy(alpha = 0.36f)
        timeOfDay < 8f -> Color(0xFF1E293B).copy(alpha = 0.18f)
        timeOfDay < 17f -> Color(0xFF000000).copy(alpha = 0.03f)
        timeOfDay < 21f -> Color(0xFF1F1629).copy(alpha = 0.24f)
        else -> Color(0xFF040712).copy(alpha = 0.36f)
    }
    return if (escalatedHundred && worldType == WorldMapType.MAIN_CITY) {
        Color(0xFF2B0810).copy(alpha = (base.alpha + 0.12f).coerceAtMost(0.45f))
    } else {
        base
    }
}

private fun DrawScope.drawWeatherOverlay(
    weather: WeatherType,
    tick: Float,
    quality: GraphicsQuality
) {
    when (weather) {
        WeatherType.CLEAR -> Unit
        WeatherType.FOG -> {
            val drift = sin(tick * 0.4f) * 60f
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF94A3B8).copy(alpha = 0.12f),
                        Color(0xFFCBD5E1).copy(alpha = 0.20f),
                        Color(0xFF94A3B8).copy(alpha = 0.10f)
                    ),
                    startX = drift,
                    endX = size.width + drift
                ),
                size = size
            )
        }
        WeatherType.RAIN, WeatherType.STORM -> {
            val dropCount = when (quality) {
                GraphicsQuality.LOW -> 35
                GraphicsQuality.MEDIUM -> 70
                GraphicsQuality.HIGH -> if (weather == WeatherType.STORM) 130 else 95
            }
            val speedY = if (weather == WeatherType.STORM) 820f else 620f
            for (i in 0 until dropCount) {
                val seed = i * 97.31f
                val x = ((seed * 13.7f + tick * 160f) % (size.width + 80f)) - 40f
                val y = ((seed * 29.3f + tick * speedY) % (size.height + 60f)) - 30f
                drawLine(
                    color = Color(0xFFCBD5E1).copy(alpha = if (weather == WeatherType.STORM) 0.30f else 0.22f),
                    start = Offset(x, y),
                    end = Offset(x - 6f, y + 20f),
                    strokeWidth = 1.4f
                )
            }
            if (weather == WeatherType.STORM) {
                val flashPhase = (tick * 0.65f) % 5.0f
                if (flashPhase < 0.08f) {
                    drawRect(Color.White.copy(alpha = 0.20f), size = size)
                }
            }
        }
    }
}
