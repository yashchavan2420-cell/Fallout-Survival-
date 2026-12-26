package com.aistudio.nuclearfallout.game.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.nuclearfallout.game.data.FirebaseRepository
import com.aistudio.nuclearfallout.game.data.GameRepository
import com.aistudio.nuclearfallout.game.model.Chapter
import com.aistudio.nuclearfallout.game.model.Choice
import com.aistudio.nuclearfallout.game.model.GameState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("nuclear_fallout_save", Context.MODE_PRIVATE)
    private val firebaseRepo: FirebaseRepository? = try {
        FirebaseRepository(application)
    } catch (e: Exception) {
        Log.e("GameViewModel", "Failed to initialize FirebaseRepository", e)
        null
    }

    private val _gameState = MutableStateFlow(loadGameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    val allChapters: List<Chapter> = GameRepository.getAllChapters()

    init {
        checkCloudSync()
    }

    private fun checkCloudSync() {
        val repo = firebaseRepo ?: return
        val user = repo.getCurrentUser()
        if (user != null) {
            viewModelScope.launch {
                try {
                    val cloudState = repo.loadGameStateFromCloud()
                    if (cloudState != null) {
                        _gameState.value = cloudState
                    }
                } catch (e: Exception) {
                    Log.e("GameViewModel", "Error in checkCloudSync", e)
                }
            }
        }
    }

    fun getCurrentChapter(): Chapter {
        val currentId = _gameState.value.currentChapterId
        return allChapters.firstOrNull { it.id == currentId } ?: allChapters.first()
    }

    fun setPlayerName(name: String) {
        val trimmed = name.ifBlank { "Survivor" }
        _gameState.update { it.copy(playerName = trimmed) }
        saveGameState()
    }

    fun makeChoice(choice: Choice) {
        val state = _gameState.value
        if (state.isGameOver || state.isGameWon) return

        val newHealth = (state.health + choice.healthDelta).coerceIn(0, 100)
        val newFood = (state.food + choice.foodDelta).coerceIn(0, 100)
        val newWater = (state.water + choice.waterDelta).coerceAtLeast(0.0)
        val newCoins = (state.coins + choice.coinsDelta).coerceAtLeast(0)
        val newBattery = (state.battery + choice.batteryDelta).coerceIn(0, 10)
        val newAir = (state.air + choice.airDelta).coerceIn(0, 100)
        val newHope = (state.hope + choice.hopeDelta).coerceIn(0, 100)
        val newRadiation = (state.radiation + choice.radiationDelta).coerceIn(0, 100)
        val newEnergy = (state.energy + choice.energyDelta).coerceIn(0, 100)
        val newTrust = (state.trust + choice.trustDelta).coerceIn(0, 100)
        val newSecurity = (state.shelterSecurity + choice.securityDelta).coerceIn(0, 100)

        val updatedInventory = if (choice.itemAdded != null && !state.inventory.contains(choice.itemAdded)) {
            state.inventory + choice.itemAdded
        } else {
            state.inventory
        }

        val updatedHistory = state.decisionsHistory + "Ch.${state.currentChapterId}: ${choice.text}"
        val updatedCompleted = (state.completedChapters + state.currentChapterId).distinct()

        var isOver = false
        var reason = ""
        if (newHealth <= 0) {
            isOver = true
            reason = "You succumbed to your injuries in the wasteland."
        } else if (newRadiation >= 100) {
            isOver = true
            reason = "Lethal radiation poisoning overwhelmed your body."
        } else if (newWater <= 0.0) {
            isOver = true
            reason = "Severe dehydration ended your journey."
        } else if (newFood <= 0) {
            isOver = true
            reason = "Extreme starvation depleted your final energy."
        } else if (newAir <= 0) {
            isOver = true
            reason = "Oxygen supplies ran out in the sealed vault."
        }

        val nextId = choice.nextChapterId
        val isWon = nextId >= 90 && !isOver && state.currentChapterId >= 90
        val newMaxUnlocked = maxOf(state.maxUnlockedChapterId, nextId)

        _gameState.value = state.copy(
            health = newHealth,
            food = newFood,
            water = newWater,
            coins = newCoins,
            battery = newBattery,
            air = newAir,
            hope = newHope,
            radiation = newRadiation,
            energy = newEnergy,
            trust = newTrust,
            shelterSecurity = newSecurity,
            inventory = updatedInventory,
            decisionsHistory = updatedHistory,
            completedChapters = updatedCompleted,
            currentChapterId = if (isOver) state.currentChapterId else nextId,
            maxUnlockedChapterId = newMaxUnlocked,
            isGameOver = isOver,
            gameOverReason = reason,
            isGameWon = isWon
        )
        saveGameState()
    }

    fun jumpToChapter(chapterId: Int) {
        val state = _gameState.value
        if (chapterId <= state.maxUnlockedChapterId) {
            _gameState.update { it.copy(currentChapterId = chapterId, isGameOver = false, isGameWon = false) }
            saveGameState()
        }
    }

    fun restartGame() {
        _gameState.update {
            GameState(
                playerName = it.playerName,
                coins = it.coins,
                userEmail = it.userEmail
            )
        }
        saveGameState()
    }

    fun signOut() {
        try {
            Firebase.auth.signOut()
        } catch (e: Exception) {
            Log.e("GameViewModel", "Sign out error", e)
        }
        _gameState.update { it.copy(isSignedOut = true, userEmail = null) }
        sharedPrefs.edit().clear().apply()
    }

    fun onUserSignedIn(email: String?) {
        _gameState.update { it.copy(isSignedOut = false, userEmail = email) }
        checkCloudSync()
    }

    private fun saveGameState() {
        val s = _gameState.value
        sharedPrefs.edit().apply {
            putString("player_name", s.playerName)
            putInt("current_chapter", s.currentChapterId)
            putInt("max_unlocked", s.maxUnlockedChapterId)
            putInt("coins", s.coins)
            putInt("health", s.health)
            putInt("food", s.food)
            putFloat("water", s.water.toFloat())
            putInt("battery", s.battery)
            putInt("air", s.air)
            putInt("hope", s.hope)
            putInt("radiation", s.radiation)
            putInt("energy", s.energy)
            putInt("trust", s.trust)
            putInt("security", s.shelterSecurity)
            putStringSet("inventory", s.inventory.toSet())
            putStringSet("completed", s.completedChapters.map { it.toString() }.toSet())
            apply()
        }

        val repo = firebaseRepo ?: return
        viewModelScope.launch {
            try {
                repo.saveGameStateToCloud(s)
            } catch (e: Exception) {
                Log.e("GameViewModel", "Error saving state to cloud", e)
            }
        }
    }

    private fun loadGameState(): GameState {
        val name = sharedPrefs.getString("player_name", "Survivor") ?: "Survivor"
        val current = sharedPrefs.getInt("current_chapter", 1)
        val maxUnl = sharedPrefs.getInt("max_unlocked", 1)
        val coins = sharedPrefs.getInt("coins", 72)
        val h = sharedPrefs.getInt("health", 100)
        val f = sharedPrefs.getInt("food", 16)
        val w = try {
            when (val raw = sharedPrefs.all["water"]) {
                is Float -> raw.toDouble()
                is Double -> raw
                is Int -> raw.toDouble()
                is Long -> raw.toDouble()
                else -> 6.5
            }
        } catch (e: Exception) {
            6.5
        }
        val batt = sharedPrefs.getInt("battery", 6)
        val air = sharedPrefs.getInt("air", 100)
        val hope = sharedPrefs.getInt("hope", 64)
        val r = sharedPrefs.getInt("radiation", 0)
        val e = sharedPrefs.getInt("energy", 100)
        val t = sharedPrefs.getInt("trust", 50)
        val sec = sharedPrefs.getInt("security", 50)
        val inv = sharedPrefs.getStringSet("inventory", setOf("Orange Helmet", "Yellow Jacket", "Pocket Knife"))?.toList() ?: listOf("Orange Helmet", "Yellow Jacket")
        val comp = sharedPrefs.getStringSet("completed", emptySet())?.mapNotNull { it.toIntOrNull() } ?: emptyList()

        val user = try {
            firebaseRepo?.getCurrentUser()
        } catch (e: Exception) {
            null
        }

        return GameState(
            playerName = name,
            currentChapterId = current,
            maxUnlockedChapterId = maxUnl,
            coins = coins,
            health = h,
            food = f,
            water = w,
            battery = batt,
            air = air,
            hope = hope,
            radiation = r,
            energy = e,
            trust = t,
            shelterSecurity = sec,
            inventory = inv,
            completedChapters = comp,
            userEmail = user?.email
        )
    }
}
