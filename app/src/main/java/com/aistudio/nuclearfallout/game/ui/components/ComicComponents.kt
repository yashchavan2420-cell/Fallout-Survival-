package com.aistudio.nuclearfallout.game.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.ButtonGoldLip
import com.example.ui.theme.DangerRed
import com.example.ui.theme.InkOutline
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.SecondaryYellow
import com.example.ui.theme.TextPrimary

/**
 * Renders bold display text with a thick comic ink outline and zero background box.
 */
@Composable
fun OutlinedComicText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    outlineColor: Color = InkOutline,
    fontSize: TextUnit = 26.sp,
    lineHeight: TextUnit = 30.sp,
    strokeWidthPx: Float = 10f,
    fontFamily: FontFamily = AntonFontFamily,
    textAlign: TextAlign = TextAlign.Center,
    letterSpacing: TextUnit = 0.5.sp,
    shadowOffsetY: Dp = 2.dp,
    highlightLastWord: Boolean = false,
    highlightColor: Color = SecondaryYellow
) {
    val annotated = remember(text, highlightLastWord, color, highlightColor) {
        if (!highlightLastWord) {
            AnnotatedString(text)
        } else {
            val trimmed = text.trim()
            val lastSpace = trimmed.lastIndexOf(' ')
            if (lastSpace <= 0) {
                buildAnnotatedString {
                    pushStyle(SpanStyle(color = highlightColor))
                    append(trimmed)
                    pop()
                }
            } else {
                buildAnnotatedString {
                    append(trimmed.substring(0, lastSpace + 1))
                    pushStyle(SpanStyle(color = highlightColor))
                    append(trimmed.substring(lastSpace + 1))
                    pop()
                }
            }
        }
    }

    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontSize = fontSize,
        lineHeight = lineHeight,
        letterSpacing = letterSpacing,
        textAlign = textAlign
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Hard drop shadow layer
        Text(
            text = text,
            style = baseStyle.copy(
                color = outlineColor,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            ),
            modifier = Modifier.offset(y = shadowOffsetY)
        )
        // Thick ink stroke layer
        Text(
            text = text,
            style = baseStyle.copy(
                color = outlineColor,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            )
        )
        // Crisp foreground fill layer
        Text(
            text = annotated,
            style = baseStyle.copy(color = color)
        )
    }
}

/**
 * Slightly tilted red hazard warning banner with thick black cartoon edge.
 */
@Composable
fun ComicWarningBanner(
    text: String,
    modifier: Modifier = Modifier,
    rotationDeg: Float = -1.5f
) {
    Box(
        modifier = modifier.rotate(rotationDeg),
        contentAlignment = Alignment.Center
    ) {
        // Solid comic bottom/right shadow block
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 4.dp)
                .background(InkOutline, RoundedCornerShape(3.dp))
        )
        Box(
            modifier = Modifier
                .background(DangerRed, RoundedCornerShape(3.dp))
                .border(2.5.dp, InkOutline, RoundedCornerShape(3.dp))
                .padding(horizontal = 18.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                fontFamily = OswaldFontFamily,
                fontSize = 18.sp,
                letterSpacing = 0.8.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

/**
 * Chunky 3D comic button with ink border, solid lip shadow, and tactile press bounce.
 */
@Composable
fun ComicActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SecondaryYellow,
    lipColor: Color = ButtonGoldLip,
    cornerRadius: Dp = 14.dp,
    borderWidth: Dp = 3.dp,
    lipHeight: Dp = 5.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) lipHeight - 1.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "comic_btn_press"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .padding(bottom = lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Bottom 3D lip / ink base
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(lipColor)
                .border(borderWidth, InkOutline, shape)
        )
        // Main button face
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = pressOffset)
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, InkOutline, shape),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
