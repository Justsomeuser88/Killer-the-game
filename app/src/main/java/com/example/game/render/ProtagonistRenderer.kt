package com.example.game.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.PlayerAnimState
import com.example.game.model.ProtagonistOutfit
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NoirObsidian
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Draws the protagonist's layered 2D character body (coat/suit/prison/Surat outfit,
 * animated limbs, collar, shadow) and directly composites the user's ACTUAL uploaded
 * face photograph (protagonist_face_cutout.png) onto the character's head with zero AI alteration.
 */
fun DrawScope.drawProtagonistSprite(
    faceCutout: ImageBitmap,
    centerX: Float,
    centerY: Float,
    scale: Float = 1.0f,
    facingLeft: Boolean = false,
    animState: PlayerAnimState = PlayerAnimState.IDLE,
    animPhase: Float = 0f,
    outfit: ProtagonistOutfit = ProtagonistOutfit.NOIR_COAT,
    ambientTint: Color = Color.Transparent,
    defeatedOnGround: Boolean = false
) {
    val crouchDrop = if (animState == PlayerAnimState.CROUCH_IDLE || animState == PlayerAnimState.CROUCH_WALK) 9f * scale else 0f
    val stride = when (animState) {
        PlayerAnimState.WALK -> sin(animPhase * 7f) * 9f * scale
        PlayerAnimState.RUN -> sin(animPhase * 12f) * 14f * scale
        PlayerAnimState.CROUCH_WALK -> sin(animPhase * 5.5f) * 6f * scale
        PlayerAnimState.TAKEDOWN -> 14f * scale
        else -> 0f
    }
    val bob = when (animState) {
        PlayerAnimState.WALK -> abs(cos(animPhase * 7f)) * 2.5f * scale
        PlayerAnimState.RUN -> abs(cos(animPhase * 12f)) * 4.5f * scale
        PlayerAnimState.CROUCH_WALK -> abs(cos(animPhase * 5.5f)) * 1.8f * scale
        else -> sin(animPhase * 2f) * 1.1f * scale
    }
    val lungeX = if (animState == PlayerAnimState.TAKEDOWN) (if (facingLeft) -12f else 12f) * scale else 0f

    val (coatColor, coatHighlight, collarAccent, pantColor) = when (outfit) {
        ProtagonistOutfit.NOIR_COAT -> QuadColors(
            Color(0xFF161A22),
            Color(0xFF283040),
            Color(0xFF991B2B),
            Color(0xFF0E1117)
        )
        ProtagonistOutfit.COURT_SUIT -> QuadColors(
            Color(0xFF1E293B),
            Color(0xFF334155),
            Color(0xFFE2E8F0),
            Color(0xFF0F172A)
        )
        ProtagonistOutfit.PRISON_UNIFORM -> QuadColors(
            Color(0xFFEA580C),
            Color(0xFFFB923C),
            Color(0xFF9A3412),
            Color(0xFFC2410C)
        )
        ProtagonistOutfit.SURAT_TRAVEL -> QuadColors(
            Color(0xFF2D3A3A),
            Color(0xFF425454),
            Color(0xFFD97706),
            Color(0xFF1F2421)
        )
    }

    val baseX = centerX + lungeX
    val baseY = centerY

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(baseX - 24f * scale, baseY + 20f * scale),
        size = Size(48f * scale, 16f * scale)
    )

    if (defeatedOnGround) {
        // Stylized non-graphic defeated kneel/collapse pose in Surat ending
        withTransform({
            rotate(degrees = if (facingLeft) -55f else 55f, pivot = Offset(baseX, baseY + 12f * scale))
        }) {
            drawProtagonistBodyAndRealFace(
                faceCutout = faceCutout,
                baseX = baseX,
                baseY = baseY,
                scale = scale,
                facingLeft = facingLeft,
                stride = 2f * scale,
                crouchDrop = 6f * scale,
                bob = 0f,
                coatColor = coatColor,
                coatHighlight = coatHighlight,
                collarAccent = collarAccent,
                pantColor = pantColor,
                outfit = outfit,
                ambientTint = ambientTint
            )
        }
        return
    }

    drawProtagonistBodyAndRealFace(
        faceCutout = faceCutout,
        baseX = baseX,
        baseY = baseY,
        scale = scale,
        facingLeft = facingLeft,
        stride = stride,
        crouchDrop = crouchDrop,
        bob = bob,
        coatColor = coatColor,
        coatHighlight = coatHighlight,
        collarAccent = collarAccent,
        pantColor = pantColor,
        outfit = outfit,
        ambientTint = ambientTint
    )
}

private data class QuadColors(
    val primary: Color,
    val highlight: Color,
    val accent: Color,
    val pants: Color
)

private fun DrawScope.drawProtagonistBodyAndRealFace(
    faceCutout: ImageBitmap,
    baseX: Float,
    baseY: Float,
    scale: Float,
    facingLeft: Boolean,
    stride: Float,
    crouchDrop: Float,
    bob: Float,
    coatColor: Color,
    coatHighlight: Color,
    collarAccent: Color,
    pantColor: Color,
    outfit: ProtagonistOutfit,
    ambientTint: Color
) {
    val bodyTopY = baseY - 18f * scale + crouchDrop - bob

    // Animated legs & boots
    drawLine(
        color = pantColor,
        start = Offset(baseX - 6f * scale, bodyTopY + 28f * scale),
        end = Offset(baseX - 7f * scale - stride * 0.65f, baseY + 26f * scale),
        strokeWidth = 7f * scale,
        cap = StrokeCap.Round
    )
    drawLine(
        color = pantColor,
        start = Offset(baseX + 6f * scale, bodyTopY + 28f * scale),
        end = Offset(baseX + 7f * scale + stride * 0.65f, baseY + 26f * scale),
        strokeWidth = 7f * scale,
        cap = StrokeCap.Round
    )

    // Back arm swing
    val armSwing = -stride * 0.55f
    drawLine(
        color = coatColor,
        start = Offset(baseX - 13f * scale, bodyTopY + 6f * scale),
        end = Offset(baseX - 16f * scale + armSwing, bodyTopY + 24f * scale),
        strokeWidth = 6.5f * scale,
        cap = StrokeCap.Round
    )

    // Trench coat / outfit torso
    drawRoundRect(
        color = coatColor,
        topLeft = Offset(baseX - 15f * scale, bodyTopY),
        size = Size(30f * scale, 33f * scale - crouchDrop * 0.35f),
        cornerRadius = CornerRadius(7f * scale, 7f * scale)
    )
    // Coat lapels / vertical seam highlight
    drawRoundRect(
        color = coatHighlight,
        topLeft = Offset(baseX - 12f * scale, bodyTopY + 2f * scale),
        size = Size(10f * scale, 26f * scale - crouchDrop * 0.3f),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    // Upturned collar / tie / prison chest stripe
    drawLine(
        color = collarAccent,
        start = Offset(baseX - 9f * scale, bodyTopY + 2f * scale),
        end = Offset(baseX, bodyTopY + 12f * scale),
        strokeWidth = 3f * scale,
        cap = StrokeCap.Round
    )
    drawLine(
        color = collarAccent,
        start = Offset(baseX + 9f * scale, bodyTopY + 2f * scale),
        end = Offset(baseX, bodyTopY + 12f * scale),
        strokeWidth = 3f * scale,
        cap = StrokeCap.Round
    )
    if (outfit == ProtagonistOutfit.PRISON_UNIFORM) {
        drawRect(
            color = Color(0xFF1F2937),
            topLeft = Offset(baseX - 8f * scale, bodyTopY + 13f * scale),
            size = Size(16f * scale, 4f * scale)
        )
    }

    // Front arm
    drawLine(
        color = coatHighlight,
        start = Offset(baseX + 13f * scale, bodyTopY + 6f * scale),
        end = Offset(baseX + 16f * scale - armSwing, bodyTopY + 24f * scale),
        strokeWidth = 6.5f * scale,
        cap = StrokeCap.Round
    )

    // Shaded neck bridging outfit collar to the actual photographic head
    drawRoundRect(
        color = Color(0xFF4A3327),
        topLeft = Offset(baseX - 5.5f * scale, bodyTopY - 7f * scale),
        size = Size(11f * scale, 10f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale)
    )

    // ACTUAL UPLOADED FACE PHOTO COMPOSITED DIRECTLY ONTO CHARACTER HEAD
    val headW = (28f * scale).roundToInt().coerceAtLeast(12)
    val headH = (36f * scale).roundToInt().coerceAtLeast(16)
    val headLeft = (baseX - headW / 2f).roundToInt()
    val headTop = (bodyTopY - headH * 0.86f).roundToInt()

    withTransform({
        if (facingLeft) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(baseX, headTop + headH / 2f))
        }
    }) {
        drawImage(
            image = faceCutout,
            dstOffset = IntOffset(headLeft, headTop),
            dstSize = IntSize(headW, headH)
        )
        // Subtle ambient atmospheric blend so real face integrates with night/siren lighting
        if (ambientTint.alpha > 0.01f) {
            drawOval(
                color = ambientTint.copy(alpha = ambientTint.alpha.coerceAtMost(0.14f)),
                topLeft = Offset(headLeft.toFloat(), headTop.toFloat()),
                size = Size(headW.toFloat(), headH.toFloat())
            )
        }
    }
}

/**
 * Reusable composited protagonist character figure (body + real uploaded face)
 * for Main Menu, HUD badge, Dialogue portraits, Mugshots, Courtroom, and Cutscenes.
 */
@Composable
fun ProtagonistCompositeCard(
    outfit: ProtagonistOutfit = ProtagonistOutfit.NOIR_COAT,
    size: Dp = 84.dp,
    facingLeft: Boolean = false,
    circular: Boolean = false,
    borderColor: Color = CrimsonPrimary,
    modifier: Modifier = Modifier
) {
    val faceCutout = ImageBitmap.imageResource(id = R.drawable.protagonist_face_cutout)
    val shape = if (circular) CircleShape else RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B2333), NoirObsidian)
                )
            )
            .border(1.5.dp, borderColor.copy(alpha = 0.8f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = (this.size.minDimension / 72f)
            drawProtagonistSprite(
                faceCutout = faceCutout,
                centerX = this.size.width * 0.5f,
                centerY = this.size.height * 0.64f,
                scale = s * 1.15f,
                facingLeft = facingLeft,
                animState = PlayerAnimState.IDLE,
                animPhase = 0f,
                outfit = outfit
            )
        }
    }
}

@Composable
fun rememberProtagonistFaceBitmap(): ImageBitmap {
    // Kept as a composable helper so Canvas composables share the exact loaded real-face bitmap.
    LocalContext.current
    val bmp = ImageBitmap.imageResource(id = R.drawable.protagonist_face_cutout)
    return remember(bmp) { bmp }
}
