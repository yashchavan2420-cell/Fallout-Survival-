package com.aistudio.nuclearfallout.game.model

data class GameState(
    val playerName: String = "Survivor",
    val currentChapterId: Int = 1,
    val maxUnlockedChapterId: Int = 1,
    val coins: Int = 72,
    val health: Int = 100, // 0 - 100
    val food: Int = 16, // 0 - 100
    val water: Double = 6.5, // Liters
    val battery: Int = 6, // 0 - 10
    val air: Int = 100, // percentage
    val hope: Int = 64, // 0 - 100
    val outsideStatus: String = "RISKY",
    val radiation: Int = 0, // 0 - 100
    val energy: Int = 100, // 0 - 100
    val trust: Int = 50, // 0 - 100
    val shelterSecurity: Int = 50, // 0 - 100
    val inventory: List<String> = listOf("Orange Helmet", "Yellow Jacket", "Pocket Knife"),
    val decisionsHistory: List<String> = emptyList(),
    val completedChapters: List<Int> = emptyList(),
    val isGameOver: Boolean = false,
    val gameOverReason: String = "",
    val isGameWon: Boolean = false,
    val isSignedOut: Boolean = false,
    val userEmail: String? = null
)

data class Chapter(
    val id: Int,
    val zoneId: Int,
    val zoneName: String,
    val title: String,
    val subtitle: String,
    val narrative: String,
    val environmentType: EnvironmentType,
    val choices: List<Choice>
)

enum class EnvironmentType {
    SUPERMARKET, STREETS, SHELTER_ENTRANCE, UNDERGROUND_SHELTER, WASTELAND, DEAD_CITY,
    UNDERGROUND_BUNKER, RESEARCH_LAB, DEAD_ZONE, RESISTANCE_HQ, LAST_HOPE
}

data class Choice(
    val id: String,
    val text: String,
    val description: String,
    val healthDelta: Int = 0,
    val foodDelta: Int = 0,
    val waterDelta: Double = 0.0,
    val coinsDelta: Int = 0,
    val batteryDelta: Int = 0,
    val airDelta: Int = 0,
    val hopeDelta: Int = 0,
    val radiationDelta: Int = 0,
    val energyDelta: Int = 0,
    val trustDelta: Int = 0,
    val securityDelta: Int = 0,
    val itemAdded: String? = null,
    val nextChapterId: Int
)

data class Zone(
    val id: Int,
    val title: String,
    val description: String,
    val startChapter: Int,
    val endChapter: Int
)
