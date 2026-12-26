package com.aistudio.nuclearfallout.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.ui.theme.BeanieHighlight
import com.example.ui.theme.BeanieShadow
import com.example.ui.theme.GloveCharcoal
import com.example.ui.theme.InkOutline
import com.example.ui.theme.JacketShadow
import com.example.ui.theme.JacketYellow
import com.example.ui.theme.JeansBackBlue
import com.example.ui.theme.JeansBlue
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SkinPeach
import com.example.ui.theme.SkinShadow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

enum class SurvivorViewMode {
    BACK_IDLE,
    FRONT_WALK,
    FRONT_INJURED_WALK
}

enum class SurvivorExpression {
    NEUTRAL,
    WORRIED,
    DETERMINED,
    RELIEVED
}

/**
 * High-fidelity 2D cel-shaded cartoon survivor matching the reference images:
 * thick rounded dark outlines, orange knit beanie with folded ribbed cuff,
 * yellow quilted puffer jacket with zipper pull, black mittens, slate-blue trousers,
 * and smooth articulated hip/shoulder pivot animations.
 */
@Composable
fun SurvivorCharacter(
    modifier: Modifier = Modifier,
    viewMode: SurvivorViewMode = SurvivorViewMode.FRONT_WALK,
    expression: SurvivorExpression = SurvivorExpression.NEUTRAL
) {
    val transition = rememberInfiniteTransition(label = "survivor_anim")

    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (viewMode == SurvivorViewMode.BACK_IDLE) 2800 else 1350,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "walk_phase"
    )

    val drift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (viewMode == SurvivorViewMode.BACK_IDLE) 4000 else 3600,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "horizontal_drift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Reference coordinate system: 220 x 420 units centered horizontally
        val s = minOf(w / 220f, h / 420f)
        val strokeW = 5.2f

        val swayX = when (viewMode) {
            SurvivorViewMode.BACK_IDLE -> 0f
            SurvivorViewMode.FRONT_WALK -> drift * w * 0.035f
            SurvivorViewMode.FRONT_INJURED_WALK -> drift * w * 0.025f
        }

        val walkSin = sin(phase)
        val bobY = when (viewMode) {
            SurvivorViewMode.BACK_IDLE -> sin(phase) * 3.5f
            else -> -abs(walkSin) * 9.5f
        }

        val leftLegAngle = when (viewMode) {
            SurvivorViewMode.BACK_IDLE -> 0f
            SurvivorViewMode.FRONT_WALK -> walkSin * 20f
            SurvivorViewMode.FRONT_INJURED_WALK -> walkSin * 16f
        }

        val rightLegAngle = -leftLegAngle

        val bodyLean = when (viewMode) {
            SurvivorViewMode.BACK_IDLE -> 0f
            SurvivorViewMode.FRONT_WALK -> 2.5f + walkSin * 1.4f
            SurvivorViewMode.FRONT_INJURED_WALK -> 5.5f + walkSin * 1.6f
        }

        val shadowScale = 1f - abs(bobY) * 0.012f

        translate(left = w / 2f + swayX, top = h * 0.90f) {
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
                // Soft ground contact shadow
                drawOval(
                    color = InkOutline.copy(alpha = 0.28f),
                    topLeft = Offset(-64f * shadowScale, -16f),
                    size = Size(128f * shadowScale, 28f)
                )

                translate(left = 0f, top = bobY) {
                    if (viewMode == SurvivorViewMode.BACK_IDLE) {
                        drawBackSurvivor(strokeW, sin(phase))
                    } else {
                        drawFrontWalkingSurvivor(
                            strokeW = strokeW,
                            leftLegAngle = leftLegAngle,
                            rightLegAngle = rightLegAngle,
                            walkSin = walkSin,
                            bodyLean = bodyLean,
                            isInjuredPose = (viewMode == SurvivorViewMode.FRONT_INJURED_WALK),
                            expression = expression
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawBackSurvivor(strokeW: Float, breath: Float) {
    val ink = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val seam = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Feet / Shoes
    drawRoundRect(
        color = GloveCharcoal,
        topLeft = Offset(-46f, -20f),
        size = Size(34f, 18f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(-46f, -20f),
        size = Size(34f, 18f),
        cornerRadius = CornerRadius(8f, 8f),
        style = ink
    )
    drawRoundRect(
        color = GloveCharcoal,
        topLeft = Offset(12f, -20f),
        size = Size(34f, 18f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(12f, -20f),
        size = Size(34f, 18f),
        cornerRadius = CornerRadius(8f, 8f),
        style = ink
    )

    // Left Leg
    drawRoundRect(
        color = JeansBlue,
        topLeft = Offset(-44f, -155f),
        size = Size(34f, 142f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(-44f, -155f),
        size = Size(34f, 142f),
        cornerRadius = CornerRadius(10f, 10f),
        style = ink
    )

    // Right Leg
    drawRoundRect(
        color = JeansBlue,
        topLeft = Offset(10f, -155f),
        size = Size(34f, 142f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(10f, -155f),
        size = Size(34f, 142f),
        cornerRadius = CornerRadius(10f, 10f),
        style = ink
    )

    // Torso subtle breath expand
    val armSwing = breath * 2f
    // Left arm & mitten
    rotate(degrees = 4f + armSwing, pivot = Offset(-52f, -264f)) {
        drawRoundRect(
            color = JacketYellow,
            topLeft = Offset(-74f, -266f),
            size = Size(32f, 114f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(-74f, -266f),
            size = Size(32f, 114f),
            cornerRadius = CornerRadius(16f, 16f),
            style = ink
        )
        // Quilt lines on sleeve
        drawLine(JacketShadow, Offset(-72f, -225f), Offset(-44f, -225f), strokeWidth = 3f)
        drawLine(JacketShadow, Offset(-72f, -190f), Offset(-44f, -190f), strokeWidth = 3f)
        // Glove
        drawRoundRect(
            color = GloveCharcoal,
            topLeft = Offset(-72f, -162f),
            size = Size(28f, 26f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(-72f, -162f),
            size = Size(28f, 26f),
            cornerRadius = CornerRadius(12f, 12f),
            style = ink
        )
    }

    // Right arm & mitten
    rotate(degrees = -4f - armSwing, pivot = Offset(52f, -264f)) {
        drawRoundRect(
            color = JacketYellow,
            topLeft = Offset(42f, -266f),
            size = Size(32f, 114f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(42f, -266f),
            size = Size(32f, 114f),
            cornerRadius = CornerRadius(16f, 16f),
            style = ink
        )
        drawLine(JacketShadow, Offset(44f, -225f), Offset(72f, -225f), strokeWidth = 3f)
        drawLine(JacketShadow, Offset(44f, -190f), Offset(72f, -190f), strokeWidth = 3f)
        drawRoundRect(
            color = GloveCharcoal,
            topLeft = Offset(44f, -162f),
            size = Size(28f, 26f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(44f, -162f),
            size = Size(28f, 26f),
            cornerRadius = CornerRadius(12f, 12f),
            style = ink
        )
    }

    // Back Jacket Torso
    val torsoPath = Path().apply {
        moveTo(-46f, -278f)
        quadraticBezierTo(0f, -290f, 46f, -278f)
        lineTo(54f, -148f)
        quadraticBezierTo(0f, -140f, -54f, -148f)
        close()
    }
    drawPath(torsoPath, color = JacketYellow)
    // Right cel shadow
    val shadowStrip = Path().apply {
        moveTo(28f, -280f)
        lineTo(46f, -278f)
        lineTo(54f, -148f)
        lineTo(34f, -145f)
        close()
    }
    drawPath(shadowStrip, color = JacketShadow.copy(alpha = 0.55f))

    // Center back seam & horizontal quilting seams
    drawLine(InkOutline.copy(alpha = 0.55f), Offset(0f, -276f), Offset(0f, -145f), strokeWidth = 3f)
    for (y in listOf(-244f, -208f, -172f)) {
        drawLine(
            InkOutline.copy(alpha = 0.55f),
            Offset(-48f, y),
            Offset(48f, y),
            strokeWidth = 2.8f
        )
    }
    drawPath(torsoPath, color = InkOutline, style = ink)

    // Neck base
    drawRect(color = SkinShadow, topLeft = Offset(-18f, -292f), size = Size(36f, 16f))
    // Head back / ears
    drawCircle(color = SkinPeach, radius = 40f, center = Offset(0f, -326f))
    drawCircle(color = InkOutline, radius = 40f, center = Offset(0f, -326f), style = ink)

    // Orange Knit Beanie (Back View)
    drawOrangeBeanie(centerX = 0f, baseY = -326f, ink = ink, seam = seam, showHighlight = true)
}

private fun DrawScope.drawFrontWalkingSurvivor(
    strokeW: Float,
    leftLegAngle: Float,
    rightLegAngle: Float,
    walkSin: Float,
    bodyLean: Float,
    isInjuredPose: Boolean,
    expression: SurvivorExpression
) {
    val ink = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val seam = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // --- BACK LEG (right leg behind left for crossing stride depth) ---
    rotate(degrees = rightLegAngle, pivot = Offset(10f, -150f)) {
        drawLeg(
            hipX = 10f,
            hipY = -150f,
            pantColor = JeansBackBlue,
            ink = ink
        )
    }

    // --- FRONT LEG ---
    rotate(degrees = leftLegAngle, pivot = Offset(-12f, -150f)) {
        drawLeg(
            hipX = -12f,
            hipY = -150f,
            pantColor = JeansBlue,
            ink = ink
        )
    }

    // --- UPPER BODY (leaned forward slightly like the screenshot) ---
    rotate(degrees = bodyLean, pivot = Offset(0f, -150f)) {
        // Right/back arm hanging downward or swinging back
        val backArmAngle = if (isInjuredPose) -12f - walkSin * 7f else -walkSin * 18f - 8f
        rotate(degrees = backArmAngle, pivot = Offset(34f, -258f)) {
            drawSimpleArm(
                shoulderX = 36f,
                shoulderY = -260f,
                length = 110f,
                armColor = JacketShadow,
                ink = ink
            )
        }

        // Quilted Yellow Puffer Jacket Torso
        val torsoPath = Path().apply {
            moveTo(-42f, -278f)
            quadraticBezierTo(0f, -290f, 44f, -276f)
            quadraticBezierTo(56f, -210f, 48f, -142f)
            quadraticBezierTo(0f, -132f, -46f, -142f)
            quadraticBezierTo(-52f, -210f, -42f, -278f)
            close()
        }
        drawPath(torsoPath, color = JacketYellow)

        // Subtle right-side cel shade on jacket
        val shadePath = Path().apply {
            moveTo(18f, -278f)
            quadraticBezierTo(40f, -276f, 44f, -276f)
            quadraticBezierTo(56f, -210f, 48f, -142f)
            lineTo(22f, -138f)
            quadraticBezierTo(30f, -210f, 18f, -278f)
            close()
        }
        drawPath(shadePath, color = JacketShadow.copy(alpha = 0.55f))

        // Horizontal quilt seams across chest/stomach
        for (y in listOf(-240f, -205f, -172f)) {
            val qPath = Path().apply {
                moveTo(-46f, y)
                quadraticBezierTo(0f, y + 6f, 46f, y)
            }
            drawPath(qPath, color = InkOutline.copy(alpha = 0.5f), style = seam)
        }

        // Center dark zipper seam
        drawLine(
            color = InkOutline.copy(alpha = 0.75f),
            start = Offset(4f, -278f),
            end = Offset(4f, -137f),
            strokeWidth = 3.2f
        )

        // Silver/white rectangular zipper pull on chest (exact screenshot detail!)
        drawRoundRect(
            color = Color(0xFFEDF2F7),
            topLeft = Offset(0f, -264f),
            size = Size(11f, 18f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(0f, -264f),
            size = Size(11f, 18f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = 2.6f)
        )

        // Outer jacket ink outline
        drawPath(torsoPath, color = InkOutline, style = ink)

        // Front / Left arm: bent clutching chest/arm in injured pose OR natural swinging walk
        if (isInjuredPose) {
            drawBentInjuredArm(ink = ink)
        } else {
            val frontArmAngle = walkSin * 18f + 8f
            rotate(degrees = frontArmAngle, pivot = Offset(-36f, -258f)) {
                drawSimpleArm(
                    shoulderX = -38f,
                    shoulderY = -260f,
                    length = 108f,
                    armColor = JacketYellow,
                    ink = ink
                )
            }
        }

        // Head
        drawOval(
            color = SkinPeach,
            topLeft = Offset(-46f, -372f),
            size = Size(92f, 88f)
        )
        // Soft bottom chin cel shadow
        drawOval(
            color = SkinShadow.copy(alpha = 0.45f),
            topLeft = Offset(-38f, -320f),
            size = Size(76f, 34f)
        )
        drawOval(
            color = InkOutline,
            topLeft = Offset(-46f, -372f),
            size = Size(92f, 88f),
            style = ink
        )

        // Eyes (matching screenshot simple clean oval dark dots!)
        drawOval(
            color = InkOutline,
            topLeft = Offset(-18f, -328f),
            size = Size(9f, 11f)
        )
        drawOval(
            color = InkOutline,
            topLeft = Offset(10f, -328f),
            size = Size(9f, 11f)
        )

        // Mouth matching expression
        val mouthPath = Path().apply {
            when (expression) {
                SurvivorExpression.NEUTRAL -> {
                    moveTo(-10f, -304f)
                    lineTo(12f, -304f)
                }
                SurvivorExpression.WORRIED -> {
                    moveTo(-11f, -302f)
                    quadraticBezierTo(1f, -309f, 13f, -302f)
                }
                SurvivorExpression.DETERMINED -> {
                    moveTo(-12f, -304f)
                    lineTo(13f, -306f)
                }
                SurvivorExpression.RELIEVED -> {
                    moveTo(-12f, -306f)
                    quadraticBezierTo(1f, -296f, 13f, -306f)
                }
            }
        }
        drawPath(mouthPath, color = InkOutline, style = Stroke(width = 4.2f, cap = StrokeCap.Round))

        // Optional subtle brow furrow when worried/determined
        if (expression == SurvivorExpression.WORRIED || expression == SurvivorExpression.DETERMINED) {
            val tilt = if (expression == SurvivorExpression.WORRIED) -5f else 5f
            drawLine(
                color = InkOutline,
                start = Offset(-22f, -335f + tilt * 0.4f),
                end = Offset(-8f, -335f - tilt * 0.4f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = InkOutline,
                start = Offset(8f, -335f - tilt * 0.4f),
                end = Offset(22f, -335f + tilt * 0.4f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }

        // Iconic Orange Knit Beanie with Folded Ribbed Cuff
        drawOrangeBeanie(centerX = 0f, baseY = -336f, ink = ink, seam = seam, showHighlight = true)
    }
}

private fun DrawScope.drawLeg(
    hipX: Float,
    hipY: Float,
    pantColor: Color,
    ink: Stroke
) {
    // Tapered trouser leg
    val legPath = Path().apply {
        moveTo(hipX - 18f, hipY)
        lineTo(hipX + 18f, hipY)
        lineTo(hipX + 14f, hipY + 132f)
        lineTo(hipX - 14f, hipY + 132f)
        close()
    }
    drawPath(legPath, color = pantColor)
    drawPath(legPath, color = InkOutline, style = ink)

    // Rounded dark shoe/boot
    drawRoundRect(
        color = GloveCharcoal,
        topLeft = Offset(hipX - 17f, hipY + 128f),
        size = Size(38f, 18f),
        cornerRadius = CornerRadius(9f, 9f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(hipX - 17f, hipY + 128f),
        size = Size(38f, 18f),
        cornerRadius = CornerRadius(9f, 9f),
        style = ink
    )
}

private fun DrawScope.drawSimpleArm(
    shoulderX: Float,
    shoulderY: Float,
    length: Float,
    armColor: Color,
    ink: Stroke
) {
    drawRoundRect(
        color = armColor,
        topLeft = Offset(shoulderX - 15f, shoulderY),
        size = Size(30f, length),
        cornerRadius = CornerRadius(15f, 15f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(shoulderX - 15f, shoulderY),
        size = Size(30f, length),
        cornerRadius = CornerRadius(15f, 15f),
        style = ink
    )
    // Black mitten/glove
    drawRoundRect(
        color = GloveCharcoal,
        topLeft = Offset(shoulderX - 15f, shoulderY + length - 12f),
        size = Size(30f, 28f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(shoulderX - 15f, shoulderY + length - 12f),
        size = Size(30f, 28f),
        cornerRadius = CornerRadius(14f, 14f),
        style = ink
    )
}

private fun DrawScope.drawBentInjuredArm(ink: Stroke) {
    // Upper arm angled outward then bent across lower chest (exact match to screenshot pose!)
    val armPath = Path().apply {
        moveTo(-40f, -262f)
        quadraticBezierTo(-80f, -228f, -72f, -196f)
        lineTo(-22f, -172f)
        quadraticBezierTo(-10f, -168f, -8f, -184f)
        quadraticBezierTo(-8f, -196f, -22f, -202f)
        lineTo(-42f, -210f)
        quadraticBezierTo(-34f, -234f, -22f, -250f)
        close()
    }
    drawPath(armPath, color = JacketYellow)
    drawPath(armPath, color = InkOutline, style = ink)

    // Black mitten resting on chest/stomach
    drawRoundRect(
        color = GloveCharcoal,
        topLeft = Offset(-36f, -204f),
        size = Size(34f, 28f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(-36f, -204f),
        size = Size(34f, 28f),
        cornerRadius = CornerRadius(14f, 14f),
        style = ink
    )
}

private fun DrawScope.drawOrangeBeanie(
    centerX: Float,
    baseY: Float,
    ink: Stroke,
    seam: Stroke,
    showHighlight: Boolean
) {
    // Main rounded beanie dome
    val domePath = Path().apply {
        moveTo(centerX - 48f, baseY - 12f)
        cubicTo(
            centerX - 50f, baseY - 76f,
            centerX + 50f, baseY - 76f,
            centerX + 48f, baseY - 12f
        )
        close()
    }
    drawPath(domePath, color = PrimaryOrange)

    if (showHighlight) {
        // Subtle top-left highlight arc
        drawOval(
            color = BeanieHighlight.copy(alpha = 0.65f),
            topLeft = Offset(centerX - 30f, baseY - 56f),
            size = Size(34f, 18f)
        )
    }

    // Bottom shadow strip inside dome
    drawRect(
        color = BeanieShadow.copy(alpha = 0.45f),
        topLeft = Offset(centerX - 46f, baseY - 22f),
        size = Size(92f, 12f)
    )
    drawPath(domePath, color = InkOutline, style = ink)

    // Folded ribbed cuff
    drawRoundRect(
        color = PrimaryOrange,
        topLeft = Offset(centerX - 51f, baseY - 18f),
        size = Size(102f, 22f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = BeanieShadow.copy(alpha = 0.45f),
        topLeft = Offset(centerX - 49f, baseY - 6f),
        size = Size(98f, 10f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawRoundRect(
        color = InkOutline,
        topLeft = Offset(centerX - 51f, baseY - 18f),
        size = Size(102f, 22f),
        cornerRadius = CornerRadius(10f, 10f),
        style = ink
    )

    // Horizontal crease seam across cuff (like screenshot!)
    drawLine(
        color = InkOutline.copy(alpha = 0.35f),
        start = Offset(centerX - 44f, baseY - 7f),
        end = Offset(centerX + 44f, baseY - 7f),
        strokeWidth = 2.5f
    )
    // Subtle vertical knit ribs on cuff
    for (x in listOf(-32f, -16f, 0f, 16f, 32f)) {
        drawLine(
            color = InkOutline.copy(alpha = 0.25f),
            start = Offset(centerX + x, baseY - 16f),
            end = Offset(centerX + x, baseY + 1f),
            strokeWidth = 2.2f
        )
    }
    // Keep seam parameter used cleanly
    drawLine(
        color = Color.Transparent,
        start = Offset.Zero,
        end = Offset.Zero,
        strokeWidth = seam.width
    )
}
