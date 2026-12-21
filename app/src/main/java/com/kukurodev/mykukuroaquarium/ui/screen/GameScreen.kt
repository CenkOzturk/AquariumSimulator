package com.kukurodev.mykukuroaquarium.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kukurodev.mykukuroaquarium.managers.AquariumManager
import com.kukurodev.mykukuroaquarium.managers.BubbleManager
import com.kukurodev.mykukuroaquarium.managers.CoinLoop
import com.kukurodev.mykukuroaquarium.managers.DailyTaskManager
import com.kukurodev.mykukuroaquarium.managers.DirtManager
import com.kukurodev.mykukuroaquarium.managers.FishLifeManager
import com.kukurodev.mykukuroaquarium.managers.FishManager
import com.kukurodev.mykukuroaquarium.managers.GameManager
import com.kukurodev.mykukuroaquarium.managers.GameManager.initializeGameScreen
import com.kukurodev.mykukuroaquarium.managers.GoldFishManager
import com.kukurodev.mykukuroaquarium.managers.ScreenManager
import com.kukurodev.mykukuroaquarium.managers.TutorialManager
import com.kukurodev.mykukuroaquarium.managers.WelcomeGiftManager
import com.kukurodev.mykukuroaquarium.model.GameProgress
import com.kukurodev.mykukuroaquarium.model.calculateTier
import com.kukurodev.mykukuroaquarium.model.component.GameColors
import com.kukurodev.mykukuroaquarium.model.rememberGameUiState
import com.kukurodev.mykukuroaquarium.model.tutorial.TutorialStep
import com.kukurodev.mykukuroaquarium.ui.aquarium.AquariumView
import com.kukurodev.mykukuroaquarium.ui.component.BottomMenu
import com.kukurodev.mykukuroaquarium.ui.component.GameAlertBanner
import com.kukurodev.mykukuroaquarium.ui.component.GameHud
import com.kukurodev.mykukuroaquarium.ui.popup.PopupContainer
import com.kukurodev.mykukuroaquarium.ui.tutorial.TutorialOverlay
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.isActive

// Movement speeds were tuned for one step every 16 ms.
private const val FRAME_NANOS = 16_000_000f

// After a hitch, move at most this many steps at once so nothing jumps across the tank.
private const val MAX_FRAME_SCALE = 4f

@Composable
fun GameScreen() {
    val screenWidth = LocalConfiguration.current.screenWidthDp.toFloat()
    val screenHeight = LocalConfiguration.current.screenHeightDp.toFloat()
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState = rememberGameUiState()

    LaunchedEffect(Unit) {
        val fishDied = FishLifeManager.checkAndProcessDeathOnLaunch()
        initializeGameScreen()
        TutorialManager.initialize()
        WelcomeGiftManager.refreshIfNeeded()
        DailyTaskManager.refreshIfNeeded(GameProgress().calculateTier())
        DirtManager.initialize(AquariumManager.currentAquarium)
        CoinLoop.start(lifecycleOwner)
        if (fishDied || FishLifeManager.hasPendingDeathNotice) {
            uiState.openFishDeathPopup()
        }
    }

    // Game loop: one step per screen frame, only while the game is on screen.
    // Speeds are tuned per 16 ms, so each step gets how many 16 ms passed (frameScale).
    LaunchedEffect(screenWidth, screenHeight) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastFrameNanos = 0L
            while (isActive) {
                withFrameNanos { frameNanos ->
                    val frameScale = if (lastFrameNanos == 0L) {
                        1f
                    } else {
                        ((frameNanos - lastFrameNanos) / FRAME_NANOS).coerceAtMost(MAX_FRAME_SCALE)
                    }
                    lastFrameNanos = frameNanos

                    val aquarium = AquariumManager.currentAquarium
                    FishManager.fishMove(aquarium, frameScale)
                    GoldFishManager.update(screenWidth, screenHeight)
                    GoldFishManager.move(screenWidth, frameScale)
                    BubbleManager.update(aquarium, frameScale)
                    DirtManager.createDirt(aquarium, frameScale)
                }
            }
        }
    }

    ScreenManager.init(screenWidth, screenHeight)

    Box(modifier = Modifier.fillMaxSize()) {
        Background()

        AquariumView(AquariumManager.currentAquarium)

        GameHud(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(
                    top = 40.dp,
                    start = 16.dp),
            uiState = uiState
        )

        BottomMenu(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            uiState = uiState
        )

        PopupContainer(
            uiState = uiState
        )

        GameAlertBanner(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
        )

        if (!GameManager.state.tutorialCompleted &&
            GameManager.state.tutorialStep != TutorialStep.NONE.name)
            TutorialOverlay()
    }
}
