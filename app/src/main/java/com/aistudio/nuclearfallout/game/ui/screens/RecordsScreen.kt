package com.aistudio.nuclearfallout.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nuclearfallout.game.model.GameState
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    gameState: GameState,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Survival Records") },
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
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Survivor Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Name: ${gameState.playerName}", fontSize = 14.sp, color = TextPrimary)
                        Text(text = "Current Chapter: ${gameState.currentChapterId} / 90", fontSize = 14.sp, color = TextPrimary)
                        Text(text = "Completed Chapters: ${gameState.completedChapters.size}", fontSize = 14.sp, color = TextPrimary)
                        Text(text = "Shelter Trust: ${gameState.trust}%", fontSize = 14.sp, color = TextPrimary)
                        Text(text = "Shelter Security: ${gameState.shelterSecurity}%", fontSize = 14.sp, color = TextPrimary)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Inventory (${gameState.inventory.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SecondaryYellow)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (gameState.inventory.isEmpty()) {
                            Text(text = "No items collected yet.", fontSize = 14.sp, color = TextSecondary)
                        } else {
                            gameState.inventory.forEach { item ->
                                Text(text = "• $item", fontSize = 14.sp, color = TextPrimary, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Decision History", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (gameState.decisionsHistory.isEmpty()) {
                            Text(text = "No decisions recorded yet.", fontSize = 14.sp, color = TextSecondary)
                        } else {
                            gameState.decisionsHistory.takeLast(10).reversed().forEach { decision ->
                                Text(text = "• $decision", fontSize = 13.sp, color = TextPrimary, modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
