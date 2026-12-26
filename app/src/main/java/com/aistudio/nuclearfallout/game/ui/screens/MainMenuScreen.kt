package com.aistudio.nuclearfallout.game.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aistudio.nuclearfallout.game.ui.components.ComicActionButton
import com.aistudio.nuclearfallout.game.ui.components.OutlinedComicText
import com.aistudio.nuclearfallout.game.ui.components.SurvivorCharacter
import com.aistudio.nuclearfallout.game.ui.components.SurvivorViewMode
import com.example.R
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.ButtonGoldLip
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.InkOutline
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SecondaryYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    onStartNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onOpenChapterMap: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenSettings: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    hasSave: Boolean,
    userEmail: String?
) {
    val bgRes = R.drawable.img_bg_supermarket_1798283741483
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(bgRes)
    } else {
        null
    }

    val infiniteTransition = rememberInfiniteTransition(label = "menu_pulse")
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "play_btn_scale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-screen Supermarket Comic Illustration
        AsyncImage(
            model = bgRes,
            contentDescription = "Supermarket scene",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Subtle top & bottom gradient scrims for crystal-clear floating comic typography
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E141C).copy(alpha = 0.62f),
                        Color(0xFF0E141C).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.42f
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF0E141C).copy(alpha = 0.65f),
                        Color(0xFF0E141C).copy(alpha = 0.90f)
                    ),
                    startY = size.height * 0.56f,
                    endY = size.height
                )
            )
        }

        // 3. Survivor standing center-aisle facing the glass doors & parking lot (back view!)
        SurvivorCharacter(
            viewMode = SurvivorViewMode.BACK_IDLE,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.68f)
                .fillMaxHeight(0.55f)
                .offset(y = (-125).dp)
        )

        // 4. Foreground floating title, buttons, and utility icons
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with subtle Cloud chip on left & circular dark Settings/Theme icon on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(DarkSurface.copy(alpha = 0.72f))
                        .border(1.5.dp, InkOutline.copy(alpha = 0.8f), RoundedCornerShape(50))
                        .clickable {
                            if (userEmail != null) onSignOut() else onGoogleSignIn()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("cloud_auth_chip")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Cloud Sync",
                            tint = if (userEmail != null) SafeGreen else SecondaryYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (userEmail != null) "SYNCED" else "SIGN IN",
                            color = TextPrimary,
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DarkSurface.copy(alpha = 0.86f))
                            .border(2.dp, InkOutline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DarkMode,
                            contentDescription = "Settings",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bold stacked comic logo (exact reference match!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                OutlinedComicText(
                    text = "NUCLEAR",
                    color = SecondaryYellow,
                    fontSize = 44.sp,
                    lineHeight = 44.sp,
                    strokeWidthPx = 14f,
                    shadowOffsetY = 3.dp
                )
                OutlinedComicText(
                    text = "SHELTER",
                    color = SecondaryYellow,
                    fontSize = 44.sp,
                    lineHeight = 44.sp,
                    strokeWidthPx = 14f,
                    shadowOffsetY = 3.dp,
                    modifier = Modifier.offset(y = (-6).dp)
                )
                OutlinedComicText(
                    text = "SURVIVAL",
                    color = Color.White,
                    fontSize = 62.sp,
                    lineHeight = 62.sp,
                    strokeWidthPx = 18f,
                    shadowOffsetY = 4.dp,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.offset(y = (-12).dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom floating tagline + PLAY button (no background box!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Text(
                    text = "A missile alert. A supermarket.",
                    color = Color.White,
                    fontFamily = OswaldFontFamily,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = InkOutline,
                            offset = androidx.compose.ui.geometry.Offset(0f, 3f),
                            blurRadius = 4f
                        )
                    )
                )
                Text(
                    text = buildAnnotatedString {
                        append("Every choice decides if you reach day ")
                        withStyle(SpanStyle(color = SecondaryYellow, fontWeight = FontWeight.Bold)) {
                            append("90")
                        }
                        append(".")
                    },
                    color = Color.White,
                    fontFamily = OswaldFontFamily,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = InkOutline,
                            offset = androidx.compose.ui.geometry.Offset(0f, 3f),
                            blurRadius = 4f
                        )
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "9 ZONES  •  90 CHAPTERS  •  MULTIPLE ENDINGS",
                    color = TextSecondary,
                    fontFamily = BarlowCondensedFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                ComicActionButton(
                    onClick = if (hasSave) onResumeGame else onStartNewGame,
                    containerColor = SecondaryYellow,
                    lipColor = ButtonGoldLip,
                    cornerRadius = 16.dp,
                    borderWidth = 3.dp,
                    lipHeight = 6.dp,
                    modifier = Modifier
                        .width(196.dp)
                        .height(68.dp)
                        .scale(playPulse)
                        .testTag("play_button")
                ) {
                    Text(
                        text = "PLAY",
                        fontFamily = AntonFontFamily,
                        fontSize = 30.sp,
                        letterSpacing = 1.5.sp,
                        color = InkOutline
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Compact secondary action row (no crowding!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MenuMiniPill(
                        icon = Icons.Filled.Refresh,
                        label = "NEW",
                        onClick = onStartNewGame,
                        testTag = "new_game_button"
                    )
                    MenuMiniPill(
                        icon = Icons.Filled.Map,
                        label = "CHAPTERS",
                        onClick = onOpenChapterMap,
                        testTag = "chapter_map_button"
                    )
                    MenuMiniPill(
                        icon = Icons.Filled.Assessment,
                        label = "RECORDS",
                        onClick = onOpenRecords,
                        testTag = "records_button"
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun MenuMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface.copy(alpha = 0.72f))
            .border(1.5.dp, Color(0xFF475569).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = SecondaryYellow,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontFamily = OswaldFontFamily,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp
        )
    }
}
