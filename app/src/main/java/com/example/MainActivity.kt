package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.aistudio.nuclearfallout.game.ui.screens.*
import com.aistudio.nuclearfallout.game.viewmodel.GameViewModel
import com.example.ui.theme.NuclearFalloutTheme
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            Log.e("MainActivity", "Firebase initialization error", e)
        }
        enableEdgeToEdge()
        setContent {
            NuclearFalloutTheme {
                val gameState by viewModel.gameState.collectAsState()
                var currentScreen by remember { mutableStateOf(GameScreen.MENU) }
                val scope = rememberCoroutineScope()

                val performGoogleSignIn = {
                    scope.launch {
                        try {
                            val credentialManager = CredentialManager.create(this@MainActivity)
                            val webClientId = getString(R.string.default_web_client_id)
                            val googleIdOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build()
                            val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

                            val result = credentialManager.getCredential(this@MainActivity, request)
                            val credential = result.credential
                            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                                val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                                viewModel.onUserSignedIn(authResult.user?.email)
                            }
                        } catch (e: GetCredentialCancellationException) {
                            Log.w("Auth", "Google sign-in cancelled")
                        } catch (e: Exception) {
                            Log.e("Auth", "Google sign-in failed", e)
                        }
                    }
                }

                when (currentScreen) {
                    GameScreen.MENU -> MainMenuScreen(
                        onStartNewGame = { currentScreen = GameScreen.CHARACTER_CREATION },
                        onResumeGame = { currentScreen = GameScreen.GAMEPLAY },
                        onOpenChapterMap = { currentScreen = GameScreen.CHAPTER_MAP },
                        onOpenRecords = { currentScreen = GameScreen.RECORDS },
                        onOpenSettings = { currentScreen = GameScreen.SETTINGS },
                        onGoogleSignIn = { performGoogleSignIn() },
                        onSignOut = { viewModel.signOut() },
                        hasSave = gameState.currentChapterId > 1 || gameState.completedChapters.isNotEmpty(),
                        userEmail = gameState.userEmail
                    )
                    GameScreen.CHARACTER_CREATION -> CharacterCreationScreen(
                        onConfirmName = { name ->
                            viewModel.setPlayerName(name)
                            viewModel.restartGame()
                            currentScreen = GameScreen.GAMEPLAY
                        },
                        onBack = { currentScreen = GameScreen.MENU }
                    )
                    GameScreen.GAMEPLAY -> {
                        if (gameState.isGameOver) {
                            GameOverScreen(
                                reason = gameState.gameOverReason,
                                onRestart = { viewModel.restartGame() },
                                onHome = { currentScreen = GameScreen.MENU }
                            )
                        } else if (gameState.isGameWon) {
                            VictoryScreen(
                                playerName = gameState.playerName,
                                onRestart = { viewModel.restartGame() },
                                onHome = { currentScreen = GameScreen.MENU }
                            )
                        } else {
                            GamePlayScreen(
                                gameState = gameState,
                                currentChapter = viewModel.getCurrentChapter(),
                                onMakeChoice = { choice -> viewModel.makeChoice(choice) },
                                onOpenMap = { currentScreen = GameScreen.CHAPTER_MAP },
                                onOpenRecords = { currentScreen = GameScreen.RECORDS },
                                onPause = { currentScreen = GameScreen.SETTINGS }
                            )
                        }
                    }
                    GameScreen.CHAPTER_MAP -> ChapterMapScreen(
                        gameState = gameState,
                        onSelectChapter = { chapterId ->
                            viewModel.jumpToChapter(chapterId)
                            currentScreen = GameScreen.GAMEPLAY
                        },
                        onBack = { currentScreen = GameScreen.MENU }
                    )
                    GameScreen.RECORDS -> RecordsScreen(
                        gameState = gameState,
                        onBack = { currentScreen = GameScreen.MENU }
                    )
                    GameScreen.SETTINGS -> SettingsScreen(
                        onRestartGame = {
                            viewModel.restartGame()
                            currentScreen = GameScreen.MENU
                        },
                        onBack = { currentScreen = GameScreen.MENU }
                    )
                    GameScreen.GAME_OVER -> {}
                    GameScreen.VICTORY -> {}
                }
            }
        }
    }
}

enum class GameScreen {
    MENU, CHARACTER_CREATION, GAMEPLAY, CHAPTER_MAP, RECORDS, SETTINGS, GAME_OVER, VICTORY
}
