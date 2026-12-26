package com.aistudio.nuclearfallout.game.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nuclearfallout.game.model.Chapter
import com.aistudio.nuclearfallout.game.model.Choice
import com.aistudio.nuclearfallout.game.model.GameState
import com.aistudio.nuclearfallout.game.ui.components.ComicActionButton
import com.aistudio.nuclearfallout.game.ui.components.ComicWarningBanner
import com.aistudio.nuclearfallout.game.ui.components.IllustratedEnvironment
import com.aistudio.nuclearfallout.game.ui.components.OutlinedComicText
import com.aistudio.nuclearfallout.game.ui.components.SurvivorExpression
import com.aistudio.nuclearfallout.game.ui.components.SurvivorViewMode
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.ButtonGoldLip
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.InkOutline
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.SecondaryYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun GamePlayScreen(
    gameState: GameState,
    currentChapter: Chapter,
    onMakeChoice: (Choice) -> Unit,
    onOpenMap: () -> Unit,
    onOpenRecords: () -> Unit,
    onPause: () -> Unit
) {
    // Cinematic narrative beat first (matches exact screenshot!), tap reveals choices
    var showChoices by remember(currentChapter.id) { mutableStateOf(false) }

    // Live countdown clock ticking every second
    val initialSeconds = remember(currentChapter.id) {
        val remainingHours = (91 - currentChapter.id).coerceAtLeast(1)
        val total = remainingHours * 3600 + 53 * 60 + 44
        if (currentChapter.id == 1) 49 * 3600 + 53 * 60 + 44 else total
    }
    var secondsLeft by remember(currentChapter.id) { mutableIntStateOf(initialSeconds) }
    LaunchedEffect(currentChapter.id) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }
    val timerText = remember(secondsLeft) {
        val hrs = secondsLeft / 3600
        val mins = (secondsLeft % 3600) / 60
        val secs = secondsLeft % 60
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    }

    // Character pose & expression respond dynamically to story state
    val viewMode = remember(currentChapter.id, gameState.health, gameState.radiation) {
        if (gameState.health < 75 || gameState.radiation >= 25 || currentChapter.id in listOf(7, 17, 22, 28, 32, 47, 55, 61)) {
            SurvivorViewMode.FRONT_INJURED_WALK
        } else {
            SurvivorViewMode.FRONT_WALK
        }
    }
    val expression = remember(gameState.hope, gameState.health, gameState.radiation) {
        when {
            gameState.health < 55 || gameState.radiation >= 40 -> SurvivorExpression.WORRIED
            gameState.hope >= 75 -> SurvivorExpression.RELIEVED
            gameState.radiation >= 15 -> SurvivorExpression.DETERMINED
            else -> SurvivorExpression.NEUTRAL
        }
    }

    // Short punchy headline matching screenshot's floating caption style
    val headlineText = remember(currentChapter.id, currentChapter.subtitle, currentChapter.narrative) {
        val firstSentence = currentChapter.narrative
            .substringBefore('.')
            .trim()
        val chosen = if (firstSentence.length in 14..56) "$firstSentence." else currentChapter.subtitle
        chosen.uppercase()
    }

    val tapAlpha by rememberInfiniteTransition(label = "tap_hint").animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tap_alpha"
    )

    val outsideColor = when (gameState.outsideStatus.uppercase()) {
        "SAFE" -> Color(0xFF4ADE80)
        "DEADLY", "LETHAL" -> DangerRed
        else -> Color(0xFFE86673)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!showChoices) showChoices = true
            }
            .testTag("gameplay_canvas")
    ) {
        // 1. Full-screen Cel-Shaded Cartoon Environment + Large Animated Survivor
        IllustratedEnvironment(
            environmentType = currentChapter.environmentType,
            showCharacter = true,
            viewMode = viewMode,
            expression = expression,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Exact Screenshot HUD & Transparent Floating Typography
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- TOP HUD ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Row 1: Coins Pill | Red-Bordered Survive Timer | Cart & Audio Circular Icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Coins Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(DarkSurface.copy(alpha = 0.92f))
                            .border(1.5.dp, BorderSlate.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .clickable(onClick = onOpenRecords)
                            .padding(start = 5.dp, end = 5.dp, top = 4.dp, bottom = 4.dp)
                            .testTag("coins_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(SecondaryYellow)
                                .border(1.5.dp, ButtonGoldLip, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "90",
                                fontFamily = AntonFontFamily,
                                fontSize = 10.sp,
                                color = InkOutline
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${gameState.coins}",
                            color = Color.White,
                            fontFamily = OswaldFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(SecondaryYellow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Records",
                                tint = InkOutline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Center Red-Bordered SURVIVE Countdown
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface.copy(alpha = 0.95f))
                            .border(2.5.dp, DangerRed, RoundedCornerShape(12.dp))
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SURVIVE",
                            color = DangerRed,
                            fontFamily = OswaldFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 2.6.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = timerText,
                            color = Color.White,
                            fontFamily = OswaldFontFamily,
                            fontSize = 23.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Right Circular Yellow Shop/Map & Dark Music/Settings Buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenMap,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("map_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryYellow)
                                    .border(2.dp, InkOutline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = "Chapter Map",
                                    tint = Color(0xFF4B3700),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onPause,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_pause_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurface.copy(alpha = 0.92f))
                                    .border(1.5.dp, BorderSlate.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = "Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Row 2: 6 Individual Dark Navy Stat Tiles (exact screenshot layout!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val waterStr = String.format(Locale.US, "%.1f L", gameState.water)
                    HudStatTile("WATER", waterStr, Color.White, Modifier.weight(1f))
                    HudStatTile("FOOD", "${gameState.food}", Color.White, Modifier.weight(0.95f))
                    HudStatTile("BATT", "${gameState.battery}", Color.White, Modifier.weight(0.95f))
                    HudStatTile("AIR", "${gameState.air}%", Color.White, Modifier.weight(1f))
                    HudStatTile("HOPE", "${gameState.hope}", Color.White, Modifier.weight(0.95f))
                    HudStatTile("OUTSIDE", gameState.outsideStatus.uppercase(), outsideColor, Modifier.weight(1.05f))
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Slightly Tilted Red Warning Banner floating right above the shelter door
                ComicWarningBanner(
                    text = "CH ${currentChapter.id}: ${currentChapter.title}",
                    rotationDeg = -1.6f,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // Open center playfield so the room & animated walking survivor shine completely unobstructed!
            Spacer(modifier = Modifier.weight(1f))

            // --- BOTTOM FLOATING COMIC TEXT & CHOICES (NO BACKGROUND CARD BEHIND TEXT!) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Floating Bold Outlined Story Caption (matches "THE CUT FROM THE BLAST IS INFECTED.")
                OutlinedComicText(
                    text = headlineText,
                    color = Color.White,
                    outlineColor = InkOutline,
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    strokeWidthPx = 12f,
                    shadowOffsetY = 3.dp,
                    highlightLastWord = true,
                    highlightColor = SecondaryYellow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Show "TAP TO CONTINUE" in cinematic view, OR crisp comic choice buttons once tapped!
                AnimatedVisibility(
                    visible = !showChoices,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(150))
                ) {
                    Text(
                        text = "TAP TO CONTINUE",
                        color = TextPrimary.copy(alpha = 0.85f),
                        fontFamily = BarlowCondensedFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.4.sp,
                        modifier = Modifier
                            .alpha(tapAlpha)
                            .clickable { showChoices = true }
                            .padding(vertical = 8.dp, horizontal = 16.dp)
                            .testTag("tap_to_continue_label")
                    )
                }

                AnimatedVisibility(
                    visible = showChoices,
                    enter = fadeIn(tween(220)) + slideInVertically { it / 2 },
                    exit = fadeOut(tween(150)) + slideOutVertically { it / 2 }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentChapter.choices.forEachIndexed { idx, choice ->
                            val isPrimary = idx == 0
                            ComicActionButton(
                                onClick = {
                                    showChoices = false
                                    onMakeChoice(choice)
                                },
                                containerColor = if (isPrimary) SecondaryYellow else CardSurface.copy(alpha = 0.96f),
                                lipColor = if (isPrimary) ButtonGoldLip else InkOutline,
                                cornerRadius = 12.dp,
                                borderWidth = 2.5.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(62.dp)
                                    .testTag("choice_button_$idx")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = choice.text.uppercase(),
                                        fontFamily = OswaldFontFamily,
                                        fontSize = 14.sp,
                                        color = if (isPrimary) InkOutline else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = choice.description,
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontSize = 12.sp,
                                        color = if (isPrimary) InkOutline.copy(alpha = 0.78f) else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun HudStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurface.copy(alpha = 0.92f))
            .border(1.dp, BorderSlate.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
            .padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = BarlowCondensedFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = TextSecondary,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = OswaldFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
    }
}
