package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.engine.GameViewModel
import com.example.game.model.AppScreen
import com.example.game.model.StoryCatalog
import com.example.game.render.WorldCanvas
import com.example.ui.hud.GameHud
import com.example.ui.hud.PrisonMiniGameOverlay
import com.example.ui.hud.TouchControlsOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CourtroomScreen
import com.example.ui.screens.CutsceneGalleryScreen
import com.example.ui.screens.CutscenePlayerScreen
import com.example.ui.screens.DeveloperMenuScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.LoadGameScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DarkReckoningTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DarkReckoningTheme {
                DarkReckoningApp()
            }
        }
    }
}

@Composable
fun DarkReckoningApp(viewModel: GameViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val worldTick by viewModel.worldTickSeconds.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.screen != AppScreen.MAIN_MENU) {
        viewModel.navigateBack()
    }

    when (uiState.screen) {
        AppScreen.MAIN_MENU -> {
            MainMenuScreen(
                uiState = uiState,
                worldTickSeconds = worldTick,
                onNewGame = { viewModel.startNewGame() },
                onContinue = { viewModel.continueGame() },
                onLoadGame = { viewModel.openScreen(AppScreen.LOAD_GAME) },
                onSettings = { viewModel.openScreen(AppScreen.SETTINGS) },
                onAchievements = { viewModel.openScreen(AppScreen.ACHIEVEMENTS) },
                onCutsceneGallery = { viewModel.openScreen(AppScreen.CUTSCENE_GALLERY) },
                onAbout = { viewModel.openScreen(AppScreen.ABOUT) }
            )
        }

        AppScreen.PLAYING -> {
            val worldData = viewModel.getWorldData()
            Box(modifier = Modifier.fillMaxSize()) {
                WorldCanvas(
                    uiState = uiState,
                    worldData = worldData,
                    worldTickSeconds = worldTick
                )

                if (!uiState.isPaused && uiState.activeDialogue == null && uiState.activePrisonMiniGame == null) {
                    TouchControlsOverlay(
                        uiState = uiState,
                        onJoystickChange = { dx, dy -> viewModel.setJoystickVector(dx, dy) },
                        onToggleRun = { viewModel.toggleRun() },
                        onToggleCrouch = { viewModel.toggleCrouch() },
                        onInteract = { viewModel.performInteract() },
                        onAction = { viewModel.performContextualAction() },
                        onTakedown = { viewModel.performTakedown() }
                    )
                }

                GameHud(
                    uiState = uiState,
                    worldData = worldData,
                    onPause = { viewModel.togglePause() },
                    onOpenSettings = { viewModel.openScreen(AppScreen.SETTINGS) },
                    onQuickSave = { viewModel.saveToSlot(1, "Manual Save 1") },
                    onToggleMinimap = { viewModel.toggleMinimap() },
                    onResume = { viewModel.togglePause() },
                    onOpenLoad = { viewModel.openScreen(AppScreen.LOAD_GAME) },
                    onExitToMenu = {
                        viewModel.autoSave()
                        viewModel.openScreen(AppScreen.MAIN_MENU)
                    }
                )

                uiState.activePrisonMiniGame?.let { miniGame ->
                    PrisonMiniGameOverlay(
                        type = miniGame,
                        onResult = { success -> viewModel.completePrisonMiniGame(miniGame, success) },
                        onCancel = { viewModel.completePrisonMiniGame(miniGame, false) }
                    )
                }
            }
        }

        AppScreen.CUTSCENE_PLAYER -> {
            val cutscene = uiState.activeCutscene ?: StoryCatalog.cutscenes.first().id
            CutscenePlayerScreen(
                cutsceneId = cutscene,
                worldTickSeconds = worldTick,
                onPlaySfx = { viewModel.soundEngine.playSfx(it) },
                onFinished = { viewModel.finishCurrentCutscene() }
            )
        }

        AppScreen.COURTROOM_SEQUENCE -> {
            CourtroomScreen(
                uiState = uiState,
                onHearVerdict = { viewModel.hearCourtroomVerdict() }
            )
        }

        AppScreen.GAME_OVER -> {
            GameOverScreen(
                uiState = uiState,
                onContinueInAshvale = {
                    viewModel.teleportTo(StoryCatalog.teleportLocations.first())
                },
                onLoadGame = { viewModel.openScreen(AppScreen.LOAD_GAME) },
                onMainMenu = { viewModel.openScreen(AppScreen.MAIN_MENU) }
            )
        }

        AppScreen.LOAD_GAME -> {
            LoadGameScreen(
                uiState = uiState,
                canSaveHere = uiState.previousScreenBeforeOverlay == AppScreen.PLAYING,
                onLoadSlot = { viewModel.loadSlot(it) },
                onSaveSlot = { viewModel.saveToSlot(it) },
                onDeleteSlot = { viewModel.deleteSlot(it) },
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.SETTINGS -> {
            SettingsScreen(
                uiState = uiState,
                onUpdateSettings = { viewModel.updateSettings(it) },
                onQuickSave = { viewModel.saveToSlot(1, "Manual Save 1") },
                onOpenLoadScreen = { viewModel.openScreen(AppScreen.LOAD_GAME) },
                onUnlockDeveloper = { password -> viewModel.unlockDeveloperMenu(password) },
                onOpenDeveloperMenu = { viewModel.openScreen(AppScreen.DEVELOPER_MENU) },
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.DEVELOPER_MENU -> {
            DeveloperMenuScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.ACHIEVEMENTS -> {
            AchievementsScreen(
                uiState = uiState,
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.CUTSCENE_GALLERY -> {
            CutsceneGalleryScreen(
                uiState = uiState,
                onPlayCutscene = { id -> viewModel.playSingleCutscene(id, AppScreen.CUTSCENE_GALLERY) },
                onBack = { viewModel.navigateBack() }
            )
        }

        AppScreen.ABOUT -> {
            AboutScreen(onBack = { viewModel.navigateBack() })
        }
    }
}
