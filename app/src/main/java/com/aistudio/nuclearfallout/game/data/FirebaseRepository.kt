package com.aistudio.nuclearfallout.game.data

import android.content.Context
import android.util.Log
import com.aistudio.nuclearfallout.game.model.GameState
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository(private val context: Context) {
    private val firestore: FirebaseFirestore by lazy {
        try {
            val dbId = context.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Failed to get named firestore instance, falling back", e)
            try {
                FirebaseFirestore.getInstance()
            } catch (ex: Exception) {
                throw IllegalStateException("Firebase Firestore not initialized", ex)
            }
        }
    }

    fun getCurrentUser() = try {
        Firebase.auth.currentUser
    } catch (e: Exception) {
        null
    }

    suspend fun saveGameStateToCloud(state: GameState) {
        val user = getCurrentUser() ?: return
        val data = mapOf(
            "userId" to user.uid,
            "playerName" to state.playerName,
            "currentChapterId" to state.currentChapterId,
            "maxUnlockedChapterId" to state.maxUnlockedChapterId,
            "coins" to state.coins,
            "health" to state.health,
            "food" to state.food,
            "water" to state.water,
            "battery" to state.battery,
            "air" to state.air,
            "hope" to state.hope,
            "radiation" to state.radiation,
            "energy" to state.energy,
            "trust" to state.trust,
            "shelterSecurity" to state.shelterSecurity,
            "inventory" to state.inventory,
            "completedChapters" to state.completedChapters,
            "updatedAt" to com.google.firebase.Timestamp.now()
        )
        try {
            firestore.collection("users")
                .document(user.uid)
                .collection("saves")
                .document("current_save")
                .set(data)
                .await()
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error saving game state", e)
        }
    }

    suspend fun loadGameStateFromCloud(): GameState? {
        val user = getCurrentUser() ?: return null
        return try {
            val doc = firestore.collection("users")
                .document(user.uid)
                .collection("saves")
                .document("current_save")
                .get()
                .await()

            if (doc.exists()) {
                GameState(
                    playerName = doc.getString("playerName") ?: "Survivor",
                    currentChapterId = (doc.getLong("currentChapterId") ?: 1).toInt(),
                    maxUnlockedChapterId = (doc.getLong("maxUnlockedChapterId") ?: 1).toInt(),
                    coins = (doc.getLong("coins") ?: 72).toInt(),
                    health = (doc.getLong("health") ?: 100).toInt(),
                    food = (doc.getLong("food") ?: 16).toInt(),
                    water = doc.getDouble("water") ?: 6.5,
                    battery = (doc.getLong("battery") ?: 6).toInt(),
                    air = (doc.getLong("air") ?: 100).toInt(),
                    hope = (doc.getLong("hope") ?: 64).toInt(),
                    radiation = (doc.getLong("radiation") ?: 0).toInt(),
                    energy = (doc.getLong("energy") ?: 100).toInt(),
                    trust = (doc.getLong("trust") ?: 50).toInt(),
                    shelterSecurity = (doc.getLong("shelterSecurity") ?: 50).toInt(),
                    inventory = doc.get("inventory") as? List<String> ?: listOf("Orange Helmet", "Yellow Jacket"),
                    completedChapters = (doc.get("completedChapters") as? List<*>)?.mapNotNull { (it as? Long)?.toInt() } ?: emptyList(),
                    userEmail = user.email
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error loading game state", e)
            null
        }
    }
}
