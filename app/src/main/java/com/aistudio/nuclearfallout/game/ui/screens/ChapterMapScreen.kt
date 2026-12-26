package com.aistudio.nuclearfallout.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nuclearfallout.game.data.GameRepository
import com.aistudio.nuclearfallout.game.model.Chapter
import com.aistudio.nuclearfallout.game.model.GameState
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterMapScreen(
    gameState: GameState,
    onSelectChapter: (Int) -> Unit,
    onBack: () -> Unit
) {
    val allChapters = GameRepository.getAllChapters()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chapter Map (90 Chapters)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(GameRepository.zones) { zone ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = zone.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = zone.description,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val zoneChapters = allChapters.filter { it.id in zone.startChapter..zone.endChapter }
                        
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            zoneChapters.forEach { chapter ->
                                val isUnlocked = chapter.id <= gameState.maxUnlockedChapterId
                                val isCompleted = gameState.completedChapters.contains(chapter.id)
                                val isCurrent = chapter.id == gameState.currentChapterId

                                Surface(
                                    onClick = { if (isUnlocked) onSelectChapter(chapter.id) },
                                    enabled = isUnlocked,
                                    color = if (isCurrent) PrimaryOrange.copy(alpha = 0.2f) else CardSurface,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isCompleted) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(20.dp))
                                            } else if (isUnlocked) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(20.dp))
                                            } else {
                                                Icon(Icons.Filled.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "Ch. ${chapter.id}: ${chapter.title}",
                                                fontSize = 14.sp,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isUnlocked) TextPrimary else TextSecondary
                                            )
                                        }

                                        if (isCurrent) {
                                            Surface(
                                                color = PrimaryOrange,
                                                shape = MaterialTheme.shapes.extraSmall
                                            ) {
                                                Text(
                                                    text = "CURRENT",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
