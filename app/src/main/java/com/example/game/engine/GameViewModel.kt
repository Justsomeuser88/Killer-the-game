package com.example.game.engine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicMood
import com.example.audio.SfxType
import com.example.audio.SoundEngine
import com.example.data.GameRepository
import com.example.data.GameSaveEntity
import com.example.data.GameSettings
import com.example.game.model.ActiveDialogue
import com.example.game.model.AppScreen
import com.example.game.model.CutsceneId
import com.example.game.model.DifficultyLevel
import com.example.game.model.EndingType
import com.example.game.model.GameUiState
import com.example.game.model.NpcBehaviorMode
import com.example.game.model.NpcEntity
import com.example.game.model.NpcRole
import com.example.game.model.NpcState
import com.example.game.model.PlayerAnimState
import com.example.game.model.PrisonMiniGameType
import com.example.game.model.ProtagonistOutfit
import com.example.game.model.StoryCatalog
import com.example.game.model.TakedownVisualEffect
import com.example.game.model.TeleportLocation
import com.example.game.model.WeatherType
import com.example.game.model.WorldMapData
import com.example.game.model.WorldMapType
import com.example.game.world.WorldBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    val soundEngine = SoundEngine()

    private var currentWorldData: WorldMapData = WorldBuilder.buildWorld(WorldMapType.MAIN_CITY)
    fun getWorldData(): WorldMapData = currentWorldData

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _worldTickSeconds = MutableStateFlow(0f)
    val worldTickSeconds: StateFlow<Float> = _worldTickSeconds.asStateFlow()

    // Live touchscreen joystick vector (-1..1)
    @Volatile
    private var joyX: Float = 0f

    @Volatile
    private var joyY: Float = 0f

    private var gameLoopJob: Job? = null
    private var toastJob: Job? = null
    private var stepAudioAccumulator = 0f
    private var sirenAudioAccumulator = 0f
    private var pendingCutsceneQueue: ArrayDeque<CutsceneId> = ArrayDeque()
    private var onCutsceneQueueFinished: (() -> Unit)? = null
    private var takedownLockTimer = 0f

    init {
        observePersistence()
        soundEngine.setMood(MusicMood.MENU_NOIR, 0.35f)
        startSimulationLoop()
    }

    private fun observePersistence() {
        viewModelScope.launch {
            repository.settings.collect { settings ->
                soundEngine.musicVolume = settings.musicVolume
                soundEngine.sfxVolume = settings.sfxVolume
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            repository.allSaves.collect { saves ->
                _uiState.update {
                    it.copy(
                        saveSlots = saves,
                        hasContinueSave = saves.isNotEmpty()
                    )
                }
            }
        }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        viewModelScope.launch {
            repository.updateSettings(transform)
        }
    }

    fun setJoystickVector(dx: Float, dy: Float) {
        joyX = dx.coerceIn(-1f, 1f)
        joyY = dy.coerceIn(-1f, 1f)
    }

    fun toggleRun(enabled: Boolean? = null) {
        soundEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { state ->
            val next = enabled ?: !state.isRunning
            state.copy(isRunning = next, isCrouching = if (next) false else state.isCrouching)
        }
    }

    fun toggleCrouch() {
        soundEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { state ->
            val next = !state.isCrouching
            state.copy(isCrouching = next, isRunning = if (next) false else state.isRunning)
        }
    }

    fun togglePause() {
        soundEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { it.copy(isPaused = !it.isPaused) }
        if (_uiState.value.isPaused) {
            autoSave()
        }
    }

    fun toggleMinimap() {
        soundEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { it.copy(showMinimap = !it.showMinimap) }
    }

    fun openScreen(screen: AppScreen) {
        soundEngine.playSfx(SfxType.UI_CLICK)
        _uiState.update { state ->
            val prev = if (state.screen == AppScreen.PLAYING || state.screen == AppScreen.MAIN_MENU) {
                state.screen
            } else {
                state.previousScreenBeforeOverlay
            }
            state.copy(
                screen = screen,
                previousScreenBeforeOverlay = prev,
                isPaused = if (screen == AppScreen.PLAYING) false else state.isPaused
            )
        }
        if (screen == AppScreen.MAIN_MENU) {
            soundEngine.setMood(MusicMood.MENU_NOIR, 0.35f)
        } else if (screen == AppScreen.PLAYING) {
            syncMusicToWorld()
        }
    }

    fun navigateBack() {
        soundEngine.playSfx(SfxType.UI_CLICK)
        val current = _uiState.value
        when (current.screen) {
            AppScreen.DEVELOPER_MENU -> _uiState.update { it.copy(screen = AppScreen.SETTINGS) }
            AppScreen.SETTINGS, AppScreen.LOAD_GAME, AppScreen.ACHIEVEMENTS,
            AppScreen.CUTSCENE_GALLERY, AppScreen.ABOUT -> {
                _uiState.update { it.copy(screen = current.previousScreenBeforeOverlay) }
                if (current.previousScreenBeforeOverlay == AppScreen.PLAYING) syncMusicToWorld()
            }
            AppScreen.PLAYING -> {
                if (current.activeDialogue != null) {
                    _uiState.update { it.copy(activeDialogue = null) }
                } else if (current.activePrisonMiniGame != null) {
                    _uiState.update { it.copy(activePrisonMiniGame = null) }
                } else {
                    _uiState.update { it.copy(isPaused = !it.isPaused) }
                }
            }
            else -> _uiState.update { it.copy(screen = AppScreen.MAIN_MENU) }
        }
    }

    fun startNewGame() {
        soundEngine.playSfx(SfxType.UI_CLICK)
        currentWorldData = WorldBuilder.buildWorld(WorldMapType.MAIN_CITY, escalatedHundred = false)
        _uiState.update { state ->
            state.copy(
                screen = AppScreen.PLAYING,
                currentWorld = WorldMapType.MAIN_CITY,
                chapterIndex = 1,
                playerX = currentWorldData.spawnX,
                playerY = currentWorldData.spawnY,
                playerOutfit = ProtagonistOutfit.NOIR_COAT,
                health = 100f,
                stamina = 100f,
                isRunning = false,
                isCrouching = false,
                takedownCount = 0,
                hundredMilestoneTriggered = false,
                alertLevel = 0f,
                timeOfDay = 22.5f,
                weather = WeatherType.RAIN,
                currentDistrict = "Old Quarter Residential",
                activeMissionId = "m1_first_shadow",
                completedMissionIds = emptySet(),
                unlockedLocationIds = setOf("old_quarter", "neon_ave"),
                unlockedAchievementIds = state.unlockedAchievementIds + "ach_first_step",
                unlockedCutsceneIds = state.unlockedCutsceneIds + CutsceneId.INTRO_SHADOWS,
                npcs = currentWorldData.initialNpcs,
                vehicles = currentWorldData.vehicles,
                isPaused = false,
                activeDialogue = null,
                activePrisonMiniGame = null,
                prisonDay = 1,
                prisonReputation = 10,
                prisonTasksCompleted = 0,
                arrestCount = 0
            )
        }
        autoSave()
        playCutsceneSequence(
            cutscenes = listOf(CutsceneId.INTRO_SHADOWS),
            returnScreen = AppScreen.PLAYING
        )
    }

    fun continueGame() {
        viewModelScope.launch {
            val latest = repository.getMostRecentSave()
            if (latest != null) {
                loadFromEntity(latest)
            } else {
                startNewGame()
            }
        }
    }

    fun loadSlot(slotId: Int) {
        viewModelScope.launch {
            val entity = repository.getSaveBySlot(slotId)
            if (entity != null) {
                loadFromEntity(entity)
                showToast("Loaded ${entity.slotName}")
            }
        }
    }

    fun saveToSlot(slotId: Int, customName: String? = null) {
        val state = _uiState.value
        val name = customName ?: if (slotId == 0) "Auto-Save" else "Save Slot $slotId"
        val entity = GameSaveEntity(
            slotId = slotId,
            slotName = name,
            updatedAtMillis = System.currentTimeMillis(),
            chapterIndex = state.chapterIndex,
            currentWorld = state.currentWorld.name,
            playerX = state.playerX,
            playerY = state.playerY,
            health = state.health,
            stamina = state.stamina,
            takedownCount = state.takedownCount,
            alertLevel = state.alertLevel,
            timeOfDay = state.timeOfDay,
            weatherType = state.weather.name,
            difficulty = state.difficulty.name,
            activeMissionId = state.activeMissionId,
            completedMissionIds = state.completedMissionIds.joinToString(","),
            unlockedLocationIds = state.unlockedLocationIds.joinToString(","),
            unlockedAchievementIds = state.unlockedAchievementIds.joinToString(","),
            unlockedCutsceneIds = state.unlockedCutsceneIds.joinToString(",") { it.name },
            unlockedEndingIds = state.unlockedEndingIds.joinToString(",") { it.name },
            prisonDay = state.prisonDay,
            prisonReputation = state.prisonReputation,
            prisonTasksCompleted = state.prisonTasksCompleted,
            arrestCount = state.arrestCount,
            hundredMilestoneTriggered = state.hundredMilestoneTriggered,
            allAnimationsUnlocked = state.devCheats.allAnimationsUnlocked
        )
        viewModelScope.launch {
            repository.saveGame(entity)
            if (slotId != 0) showToast("Saved to $name")
        }
    }

    fun deleteSlot(slotId: Int) {
        viewModelScope.launch {
            repository.deleteSlot(slotId)
            showToast("Deleted save slot")
        }
    }

    fun autoSave() {
        saveToSlot(0, "Auto-Save")
    }

    private fun loadFromEntity(entity: GameSaveEntity) {
        val worldType = runCatching { WorldMapType.valueOf(entity.currentWorld) }.getOrDefault(WorldMapType.MAIN_CITY)
        currentWorldData = WorldBuilder.buildWorld(worldType, escalatedHundred = entity.hundredMilestoneTriggered)
        val outfit = when (worldType) {
            WorldMapType.MAIN_CITY -> ProtagonistOutfit.NOIR_COAT
            WorldMapType.PRISON -> ProtagonistOutfit.PRISON_UNIFORM
            WorldMapType.SURAT -> ProtagonistOutfit.SURAT_TRAVEL
        }
        _uiState.update { state ->
            state.copy(
                screen = AppScreen.PLAYING,
                currentWorld = worldType,
                chapterIndex = entity.chapterIndex,
                playerX = entity.playerX.coerceIn(40f, currentWorldData.width - 40f),
                playerY = entity.playerY.coerceIn(40f, currentWorldData.height - 40f),
                playerOutfit = outfit,
                health = entity.health.coerceIn(10f, 100f),
                stamina = entity.stamina.coerceIn(0f, 100f),
                takedownCount = entity.takedownCount,
                hundredMilestoneTriggered = entity.hundredMilestoneTriggered,
                alertLevel = entity.alertLevel,
                timeOfDay = entity.timeOfDay,
                weather = runCatching { WeatherType.valueOf(entity.weatherType) }.getOrDefault(WeatherType.RAIN),
                difficulty = runCatching { DifficultyLevel.valueOf(entity.difficulty) }.getOrDefault(DifficultyLevel.NORMAL),
                activeMissionId = entity.activeMissionId,
                completedMissionIds = entity.completedMissionIds.split(",").filter { it.isNotBlank() }.toSet(),
                unlockedLocationIds = entity.unlockedLocationIds.split(",").filter { it.isNotBlank() }.toSet(),
                unlockedAchievementIds = entity.unlockedAchievementIds.split(",").filter { it.isNotBlank() }.toSet(),
                unlockedCutsceneIds = entity.unlockedCutsceneIds.split(",")
                    .mapNotNull { runCatching { CutsceneId.valueOf(it) }.getOrNull() }
                    .toSet() + CutsceneId.INTRO_SHADOWS,
                unlockedEndingIds = entity.unlockedEndingIds.split(",")
                    .mapNotNull { runCatching { EndingType.valueOf(it) }.getOrNull() }
                    .toSet(),
                npcs = currentWorldData.initialNpcs,
                vehicles = currentWorldData.vehicles,
                prisonDay = entity.prisonDay,
                prisonReputation = entity.prisonReputation,
                prisonTasksCompleted = entity.prisonTasksCompleted,
                arrestCount = entity.arrestCount,
                isPaused = false,
                activeDialogue = null,
                activePrisonMiniGame = null
            )
        }
        syncMusicToWorld()
    }

    private fun startSimulationLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastTime = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
                lastTime = now
                _worldTickSeconds.value += dt

                val state = _uiState.value
                if (state.screen == AppScreen.PLAYING &&
                    !state.isPaused &&
                    state.activeDialogue == null &&
                    state.activePrisonMiniGame == null
                ) {
                    stepSimulation(dt)
                }
                delay(16L)
            }
        }
    }

    private fun stepSimulation(dt: Float) {
        val state = _uiState.value
        val world = currentWorldData
        val sensitivity = state.settings.joystickSensitivity

        // 1. Takedown timer & visual shockwave
        if (takedownLockTimer > 0f) {
            takedownLockTimer = (takedownLockTimer - dt).coerceAtLeast(0f)
        }
        val nextFx = state.takedownEffect?.let { fx ->
            val p = fx.progress + dt * 2.2f
            if (p >= 1f) null else fx.copy(progress = p)
        }

        // 2. Player movement & stamina
        val rawMag = hypot(joyX, joyY)
        val deadzone = 0.12f
        val moving = rawMag > deadzone && takedownLockTimer <= 0f
        val moveX = if (moving) (joyX / rawMag) * min(1f, rawMag * sensitivity) else 0f
        val moveY = if (moving) (joyY / rawMag) * min(1f, rawMag * sensitivity) else 0f

        val canSprint = state.isRunning && (state.stamina > 3f || state.devCheats.unlimitedStamina)
        val baseSpeed = when {
            state.isCrouching -> 96f
            canSprint -> 248f
            else -> 162f
        } * state.devCheats.speedMultiplier

        var nextX = state.playerX
        var nextY = state.playerY
        if (moving) {
            val candX = (nextX + moveX * baseSpeed * dt).coerceIn(32f, world.width - 32f)
            if (!collidesWithWorld(candX, nextY, world)) nextX = candX
            val candY = (nextY + moveY * baseSpeed * dt).coerceIn(32f, world.height - 32f)
            if (!collidesWithWorld(nextX, candY, world)) nextY = candY

            stepAudioAccumulator += dt * (if (canSprint) 3.4f else if (state.isCrouching) 1.3f else 2.2f)
            if (stepAudioAccumulator >= 1f) {
                stepAudioAccumulator = 0f
                soundEngine.playSfx(if (canSprint) SfxType.FOOTSTEP_RUN else SfxType.FOOTSTEP_SOFT)
            }
        }

        val nextStamina = when {
            state.devCheats.unlimitedStamina -> 100f
            moving && canSprint -> (state.stamina - 22f * dt).coerceAtLeast(0f)
            else -> (state.stamina + 16f * dt).coerceAtMost(100f)
        }
        val nextRunning = if (nextStamina <= 1f && !state.devCheats.unlimitedStamina) false else state.isRunning

        val nextAnimState = when {
            takedownLockTimer > 0f -> PlayerAnimState.TAKEDOWN
            moving && state.isCrouching -> PlayerAnimState.CROUCH_WALK
            moving && canSprint -> PlayerAnimState.RUN
            moving -> PlayerAnimState.WALK
            state.isCrouching -> PlayerAnimState.CROUCH_IDLE
            else -> PlayerAnimState.IDLE
        }

        val inParkOrCover = world.parks.any { it.contains(nextX, nextY) } ||
            world.buildings.any { it.isCoverZone && hypot(it.rect.centerX - nextX, it.rect.centerY - nextY) < 165f }

        // 3. Time of day progression
        val nextTime = if (state.devCheats.lockTimeOfDay || world.type == WorldMapType.SURAT) {
            state.timeOfDay
        } else {
            (state.timeOfDay + dt * 0.08f) % 24f
        }

        // 4. Update traffic vehicles
        val updatedVehicles = state.vehicles.map { v ->
            var vx = v.x + v.vx * dt
            var vy = v.y + v.vy * dt
            if (v.horizontal) {
                if (vx > v.maxBound) vx = v.minBound
                if (vx < v.minBound) vx = v.maxBound
            } else {
                if (vy > v.maxBound) vy = v.minBound
                if (vy < v.minBound) vy = v.maxBound
            }
            v.copy(x = vx, y = vy)
        }

        // 5. Update NPCs, Stealth Detection & Police Pursuit
        var alertDelta = -6.5f * dt * (if (inParkOrCover && state.isCrouching) 2.2f else 1f)
        var capturedByPolice = false
        var damageTaken = 0f
        var triggerSuratByProximity = false

        val escalatedBoost = if (state.hundredMilestoneTriggered) 1.25f else 1.0f
        val updatedNpcs = state.npcs.map { npc ->
            if (npc.state == NpcState.KNOCKED_OUT) {
                val kp = (npc.knockDownProgress + dt * 3.8f).coerceAtMost(1f)
                val rt = npc.respawnTimer - dt
                return@map if (rt <= 0f) {
                    npc.copy(state = NpcState.PATROL, knockDownProgress = 0f, awareness = 0f, speechBubble = null)
                } else {
                    npc.copy(knockDownProgress = kp, respawnTimer = rt)
                }
            }

            if (state.devCheats.freezeNpcs) {
                return@map npc
            }

            val distToPlayer = hypot(nextX - npc.x, nextY - npc.y)

            // Surat Ending automatic proximity confrontation with Rohan Mehta
            if (world.type == WorldMapType.SURAT && npc.role == NpcRole.VICTIM_FAMILY && distToPlayer < 135f) {
                triggerSuratByProximity = true
            }

            // Stealth awareness computation
            var awareness = npc.awareness
            val isLaw = npc.role == NpcRole.POLICE || npc.role == NpcRole.DETECTIVE || npc.role == NpcRole.GUARD
            val visibilityRange = when {
                state.isCrouching && inParkOrCover -> 95f
                state.isCrouching -> 150f
                canSprint -> 270f
                else -> 205f
            } * state.difficulty.detectionMultiplier * escalatedBoost

            val behaviorScale = when (state.devCheats.npcBehaviorMode) {
                NpcBehaviorMode.PASSIVE -> 0f
                NpcBehaviorMode.NORMAL -> 1f
                NpcBehaviorMode.AGGRESSIVE -> 1.6f
                NpcBehaviorMode.PANIC -> 1.3f
            }

            if (isLaw && behaviorScale > 0f) {
                val canSee = distToPlayer < visibilityRange && (
                    state.alertLevel > 25f ||
                        state.hundredMilestoneTriggered ||
                        distToPlayer < 120f ||
                        canSprint
                    )
                if (canSee) {
                    awareness = (awareness + 46f * dt * behaviorScale * state.difficulty.detectionMultiplier).coerceAtMost(100f)
                    alertDelta = max(alertDelta, 20f * dt * behaviorScale * escalatedBoost)
                } else {
                    awareness = (awareness - 18f * dt).coerceAtLeast(0f)
                }
            } else if (state.devCheats.npcBehaviorMode == NpcBehaviorMode.PANIC && distToPlayer < 220f) {
                awareness = 100f
            } else {
                awareness = (awareness - 15f * dt).coerceAtLeast(0f)
            }

            val nextNpcState = when {
                isLaw && (awareness >= 65f || state.alertLevel >= 65f) && behaviorScale > 0f -> NpcState.PURSUING
                isLaw && awareness >= 25f -> NpcState.SUSPICIOUS
                !isLaw && (state.alertLevel >= 75f || state.devCheats.npcBehaviorMode == NpcBehaviorMode.PANIC) && distToPlayer < 240f -> NpcState.FLEEING
                else -> NpcState.PATROL
            }

            var nx = npc.x
            var ny = npc.y
            var fx = npc.facingX
            var fy = npc.facingY
            var pIdx = npc.patrolIndex
            var animP = npc.animPhase

            when (nextNpcState) {
                NpcState.PURSUING -> {
                    val chaseSpeed = npc.speed * 1.36f * state.difficulty.policeSpeedMultiplier * escalatedBoost
                    if (distToPlayer > 1f) {
                        fx = (nextX - nx) / distToPlayer
                        fy = (nextY - ny) / distToPlayer
                        val cx = (nx + fx * chaseSpeed * dt).coerceIn(30f, world.width - 30f)
                        val cy = (ny + fy * chaseSpeed * dt).coerceIn(30f, world.height - 30f)
                        if (!collidesWithWorld(cx, ny, world)) nx = cx
                        if (!collidesWithWorld(nx, cy, world)) ny = cy
                        animP += dt * 1.4f
                    }
                    if (distToPlayer < 42f && !state.devCheats.godMode) {
                        damageTaken += 28f * dt * state.difficulty.damageMultiplier
                        if (distToPlayer < 30f && state.health - damageTaken <= 22f) {
                            capturedByPolice = true
                        }
                    }
                }
                NpcState.FLEEING -> {
                    val fleeSpeed = npc.speed * 1.25f
                    if (distToPlayer > 1f) {
                        fx = (nx - nextX) / distToPlayer
                        fy = (ny - nextY) / distToPlayer
                        val cx = (nx + fx * fleeSpeed * dt).coerceIn(30f, world.width - 30f)
                        val cy = (ny + fy * fleeSpeed * dt).coerceIn(30f, world.height - 30f)
                        if (!collidesWithWorld(cx, ny, world)) nx = cx
                        if (!collidesWithWorld(nx, cy, world)) ny = cy
                        animP += dt * 1.2f
                    }
                }
                else -> {
                    if (npc.patrolPoints.isNotEmpty()) {
                        val target = npc.patrolPoints[pIdx % npc.patrolPoints.size]
                        val pd = hypot(target.first - nx, target.second - ny)
                        if (pd < 14f) {
                            pIdx = (pIdx + 1) % npc.patrolPoints.size
                        } else {
                            fx = (target.first - nx) / pd
                            fy = (target.second - ny) / pd
                            nx += fx * npc.speed * dt
                            ny += fy * npc.speed * dt
                            animP += dt * 0.9f
                        }
                    }
                }
            }

            val nextSpeechTimer = (npc.speechTimer - dt).coerceAtLeast(0f)
            val nextBubble = if (nextSpeechTimer > 0f) {
                npc.speechBubble
            } else if (nextNpcState == NpcState.PURSUING && isLaw && distToPlayer < 190f) {
                "STOP! POLICE!"
            } else {
                null
            }

            npc.copy(
                x = nx,
                y = ny,
                facingX = fx,
                facingY = fy,
                state = nextNpcState,
                awareness = awareness,
                patrolIndex = pIdx,
                animPhase = animP,
                speechBubble = nextBubble,
                speechTimer = nextSpeechTimer
            )
        }

        val nextAlert = (state.alertLevel + alertDelta).coerceIn(0f, 100f)
        val nextHealth = if (state.devCheats.godMode) 100f else (state.health - damageTaken).coerceIn(0f, 100f)

        // Siren ping sound when pursued
        if (nextAlert >= 60f) {
            sirenAudioAccumulator += dt
            if (sirenAudioAccumulator >= 2.8f) {
                sirenAudioAccumulator = 0f
                soundEngine.playSfx(SfxType.POLICE_SIREN_PING)
            }
        }

        // 6. Contextual interaction & takedown proximity checks
        val nearestBuilding = world.buildings
            .filter { it.isInteractive }
            .minByOrNull { hypot(it.doorX - nextX, it.doorY - nextY) }
            ?.takeIf { hypot(it.doorX - nextX, it.doorY - nextY) < 92f }

        val nearestStandingNpc = updatedNpcs
            .filter { it.state != NpcState.KNOCKED_OUT }
            .minByOrNull { hypot(it.x - nextX, it.y - nextY) }

        val nearbyNpcDist = nearestStandingNpc?.let { hypot(it.x - nextX, it.y - nextY) } ?: Float.MAX_VALUE
        val nearbyTalkNpc = if (nearbyNpcDist < 90f) nearestStandingNpc else null
        val nearbyTakedownNpc = if (nearbyNpcDist < 84f && world.type != WorldMapType.SURAT) nearestStandingNpc else null

        val interactLabel = when {
            nearestBuilding != null -> nearestBuilding.interactionPrompt
            nearbyTalkNpc != null -> "Talk: ${nearbyTalkNpc.name}"
            else -> null
        }

        // District detection
        val district = world.districts.firstOrNull { it.rect.contains(nextX, nextY) }
        val districtName = district?.name ?: state.currentDistrict
        val updatedLocations = if (district != null) state.unlockedLocationIds + district.id else state.unlockedLocationIds
        var updatedAchievements = state.unlockedAchievementIds
        if (state.alertLevel >= 40f && nextAlert <= 1f) {
            updatedAchievements = updatedAchievements + "ach_shadow_walker"
        }
        val mainDistrictIds = setOf("old_quarter", "neon_ave", "precinct_9", "midtown_market", "ashvale_park", "harbor_docks")
        if (updatedLocations.containsAll(mainDistrictIds)) {
            updatedAchievements = updatedAchievements + "ach_explorer"
        }

        _uiState.update { cur ->
            cur.copy(
                playerX = nextX,
                playerY = nextY,
                playerFacingX = if (moving) moveX else cur.playerFacingX,
                playerFacingY = if (moving) moveY else cur.playerFacingY,
                playerAnimState = nextAnimState,
                playerAnimPhase = if (moving) cur.playerAnimPhase + dt else cur.playerAnimPhase + dt * 0.4f,
                health = nextHealth,
                stamina = nextStamina,
                isRunning = nextRunning,
                inShadowCover = inParkOrCover,
                alertLevel = nextAlert,
                timeOfDay = nextTime,
                currentDistrict = districtName,
                unlockedLocationIds = updatedLocations,
                unlockedAchievementIds = updatedAchievements,
                npcs = updatedNpcs,
                vehicles = updatedVehicles,
                nearbyInteractLabel = interactLabel,
                nearbyTakedownTargetId = nearbyTakedownNpc?.id,
                nearbyNpcId = nearbyTalkNpc?.id,
                takedownEffect = nextFx
            )
        }

        // Check mission reach-location completion
        checkMissionProgress(nextX, nextY)

        // Update music mood dynamically if pursuit starts/stops
        if (state.alertLevel < 60f && nextAlert >= 60f && world.type == WorldMapType.MAIN_CITY) {
            soundEngine.setMood(MusicMood.PURSUIT_SIREN, 0.45f)
        } else if (state.alertLevel >= 60f && nextAlert < 30f && world.type == WorldMapType.MAIN_CITY) {
            syncMusicToWorld()
        }

        // Trigger Surat Ending confrontation when walking up to Rohan Mehta
        if (triggerSuratByProximity) {
            triggerSuratConfrontation()
            return
        }

        // Trigger Police Capture if caught or HP depleted during pursuit
        if ((capturedByPolice || nextHealth <= 0f) && !state.devCheats.godMode) {
            if (world.type == WorldMapType.PRISON) {
                // Caught by prison guards -> solitary reset & day advance
                _uiState.update {
                    it.copy(
                        playerX = currentWorldData.spawnX,
                        playerY = currentWorldData.spawnY,
                        health = 100f,
                        alertLevel = 0f,
                        prisonDay = it.prisonDay + 1
                    )
                }
                showToast("Sent back to Cell D-104 by Ironwall Guards!")
            } else {
                triggerPoliceCaptureSequence()
            }
        }
    }

    private fun collidesWithWorld(x: Float, y: Float, world: WorldMapData): Boolean {
        val radius = 16f
        if (world.buildings.any { it.rect.contains(x, y, padding = radius) }) return true
        if (world.waterZones.any { it.contains(x, y, padding = radius) }) return true
        return false
    }

    fun performTakedown() {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAYING || state.isPaused || takedownLockTimer > 0f) return
        if (state.currentWorld == WorldMapType.SURAT) {
            showToast("Keep low in Surat—walk toward the Tapi Riverfront.")
            return
        }

        val targetId = state.nearbyTakedownTargetId
        if (targetId == null) {
            // Practice stylized combat swing
            takedownLockTimer = 0.35f
            soundEngine.playSfx(SfxType.FOOTSTEP_RUN)
            _uiState.update { it.copy(playerAnimState = PlayerAnimState.TAKEDOWN) }
            showToast("Move closer to an NPC to perform a takedown")
            return
        }

        val target = state.npcs.firstOrNull { it.id == targetId } ?: return
        takedownLockTimer = 0.65f
        soundEngine.playSfx(SfxType.TAKEDOWN_IMPACT)

        val stealthBonus = state.isCrouching || state.inShadowCover
        val alertAdded = if (stealthBonus) 12f else 28f
        val newTakedownCount = state.takedownCount + 1

        val updatedNpcs = state.npcs.map { npc ->
            if (npc.id == targetId) {
                npc.copy(
                    state = NpcState.KNOCKED_OUT,
                    knockDownProgress = 0.2f,
                    respawnTimer = 28f,
                    awareness = 0f,
                    speechBubble = "Oof..!"
                )
            } else {
                val dist = hypot(npc.x - target.x, npc.y - target.y)
                if (dist < 240f && npc.state != NpcState.KNOCKED_OUT) {
                    npc.copy(
                        awareness = (npc.awareness + if (stealthBonus) 25f else 65f).coerceAtMost(100f),
                        speechBubble = if (npc.role == NpcRole.POLICE || npc.role == NpcRole.DETECTIVE) "SUSPECT SPOTTED!" else "WHOA!",
                        speechTimer = 2.6f
                    )
                } else {
                    npc
                }
            }
        }

        var achievements = state.unlockedAchievementIds + "ach_first_takedown"
        if (newTakedownCount >= 10) achievements = achievements + "ach_ten_takedowns"
        if (newTakedownCount >= 50) achievements = achievements + "ach_fifty_takedowns"
        if (newTakedownCount >= 100) achievements = achievements + "ach_hundred_takedowns"

        val prisonRepBonus = if (state.currentWorld == WorldMapType.PRISON) 12 else 0

        _uiState.update { cur ->
            cur.copy(
                takedownCount = newTakedownCount,
                playerAnimState = PlayerAnimState.TAKEDOWN,
                alertLevel = (cur.alertLevel + alertAdded).coerceAtMost(100f),
                npcs = updatedNpcs,
                takedownEffect = TakedownVisualEffect(target.x, target.y, 0f),
                unlockedAchievementIds = achievements,
                prisonReputation = cur.prisonReputation + prisonRepBonus
            )
        }

        showToast(if (stealthBonus) "Stealth Takedown! (#$newTakedownCount)" else "Takedown Complete! (#$newTakedownCount)")

        // First takedown cutscene
        if (newTakedownCount == 1 && CutsceneId.FIRST_TAKEDOWN !in state.unlockedCutsceneIds) {
            playCutsceneSequence(listOf(CutsceneId.FIRST_TAKEDOWN), AppScreen.PLAYING)
        }

        // AUTOMATIC 100-TAKEDOWN MILESTONE ESCALATION!
        if (newTakedownCount >= 100 && !state.hundredMilestoneTriggered) {
            triggerHundredTakedownMilestone()
            return
        }

        checkMissionProgress(state.playerX, state.playerY)
        autoSave()
    }

    fun triggerHundredTakedownMilestone() {
        val state = _uiState.value
        currentWorldData = WorldBuilder.buildWorld(WorldMapType.MAIN_CITY, escalatedHundred = true)
        _uiState.update { cur ->
            cur.copy(
                takedownCount = max(100, cur.takedownCount),
                hundredMilestoneTriggered = true,
                chapterIndex = max(4, cur.chapterIndex),
                weather = WeatherType.STORM,
                alertLevel = max(75f, cur.alertLevel),
                activeMissionId = "m6_investigation_hunt",
                unlockedAchievementIds = cur.unlockedAchievementIds + "ach_hundred_takedowns",
                unlockedCutsceneIds = cur.unlockedCutsceneIds + CutsceneId.HUNDREDTH_MILESTONE + CutsceneId.CITYWIDE_MANHUNT,
                npcs = if (cur.currentWorld == WorldMapType.MAIN_CITY) currentWorldData.initialNpcs else cur.npcs,
                vehicles = if (cur.currentWorld == WorldMapType.MAIN_CITY) currentWorldData.vehicles else cur.vehicles
            )
        }
        autoSave()
        playCutsceneSequence(
            cutscenes = listOf(CutsceneId.HUNDREDTH_MILESTONE, CutsceneId.CITYWIDE_MANHUNT),
            returnScreen = AppScreen.PLAYING
        )
    }

    fun performInteract() {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAYING || state.isPaused) return
        soundEngine.playSfx(SfxType.DIALOGUE_BEEP)

        val world = currentWorldData
        val nearestBuilding = world.buildings
            .filter { it.isInteractive }
            .minByOrNull { hypot(it.doorX - state.playerX, it.doorY - state.playerY) }
            ?.takeIf { hypot(it.doorX - state.playerX, it.doorY - state.playerY) < 96f }

        if (nearestBuilding != null) {
            handleBuildingInteraction(nearestBuilding.interactionAction, nearestBuilding.name)
            return
        }

        val npc = state.nearbyNpcId?.let { id -> state.npcs.firstOrNull { it.id == id } }
        if (npc != null) {
            if (npc.role == NpcRole.VICTIM_FAMILY) {
                triggerSuratConfrontation()
                return
            }
            if (npc.id == "inmate_raju") {
                _uiState.update { it.copy(activePrisonMiniGame = PrisonMiniGameType.INMATE_INTEL) }
                return
            }
            val line = npc.dialogueLines.randomOrNull() ?: "..."
            val choices = mutableListOf<Pair<String, () -> Unit>>()
            if (npc.id == "npc_neon_informant") {
                choices.add("Ask about Surat Ferry" to {
                    _uiState.update { it.copy(activeDialogue = null) }
                    showToast("Informant: Pier 4 at Harbor Docks sails straight to Surat, Gujarat!")
                })
            }
            if (npc.id == "inmate_kabir") {
                choices.add("Ask about Breakout Plan" to {
                    _uiState.update { it.copy(activeDialogue = null) }
                    showToast("Kabir: Reach 50 Rep via Yard/Workshop/Intel, then hit the North Service Gate!")
                })
            }
            choices.add("Continue" to { _uiState.update { it.copy(activeDialogue = null) } })

            _uiState.update {
                it.copy(
                    activeDialogue = ActiveDialogue(
                        speakerName = npc.name,
                        speakerRole = npc.role.label,
                        text = line,
                        choices = choices
                    )
                )
            }
            return
        }

        showToast("Nothing nearby to interact with")
    }

    fun performContextualAction() {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAYING || state.isPaused) return
        soundEngine.playSfx(SfxType.UI_CLICK)

        if (state.inShadowCover) {
            _uiState.update {
                it.copy(
                    isCrouching = true,
                    alertLevel = (it.alertLevel - 22f).coerceAtLeast(0f)
                )
            }
            showToast("Blended into shadow cover (-22% Alert)")
        } else if (state.currentWorld == WorldMapType.PRISON) {
            _uiState.update { it.copy(activePrisonMiniGame = PrisonMiniGameType.YARD_ENDURANCE) }
        } else {
            // Distraction whistle / focus scan showing distance to objective
            val mission = StoryCatalog.getMissionById(state.activeMissionId)
            val dist = hypot(mission.targetX - state.playerX, mission.targetY - state.playerY).toInt()
            showToast("Objective '${mission.title}' is ${dist}m away in ${mission.targetDistrict}")
        }
    }

    private fun handleBuildingInteraction(action: String, buildingName: String) {
        when (action) {
            "heal_safehouse" -> {
                _uiState.update { it.copy(health = 100f, stamina = 100f) }
                showToast("$buildingName: Health & Stamina restored!")
            }
            "refill_stamina" -> {
                _uiState.update { it.copy(stamina = 100f) }
                showToast("Black coffee: Stamina 100%!")
            }
            "drop_alert" -> {
                _uiState.update {
                    it.copy(
                        alertLevel = 0f,
                        unlockedAchievementIds = it.unlockedAchievementIds + "ach_shadow_walker"
                    )
                }
                showToast("$buildingName: Lay low—Police Alert dropped to 0%!")
            }
            "reds_bar_intel" -> {
                showToast("Red's Bar Intel: Check Ashvale Park and Precinct 9 perimeter.")
                completeMissionIfActive("m2_neon_whisper")
            }
            "pawn_rumors" -> {
                _uiState.update {
                    it.copy(
                        activeDialogue = ActiveDialogue(
                            speakerName = "Pawn Broker",
                            speakerRole = "Underground Contact",
                            text = "Word on the street: Hit 100 takedowns and Precinct 9 brings out the High Court death mandate. If you finish the Ashvale trail, Pier 4 gets you to Surat.",
                            choices = listOf("Got it" to { _uiState.update { s -> s.copy(activeDialogue = null) } })
                        )
                    )
                }
            }
            "precinct_board" -> {
                completeMissionIfActive("m4_precinct_dossier")
                playCutsceneSequence(listOf(CutsceneId.DETECTIVE_TASKFORCE), AppScreen.PLAYING)
            }
            "launch_surat_escape" -> {
                val state = _uiState.value
                val ready = state.completedMissionIds.size >= 3 ||
                    state.takedownCount >= 10 ||
                    state.devCheats.allLocationsUnlocked ||
                    state.activeMissionId == "m7_escape_to_surat" ||
                    state.activeMissionId == "m6_investigation_hunt"
                if (ready) {
                    launchSuratEndingChapter()
                } else {
                    showToast("Complete more Ashvale missions (or reach 10 takedowns) to board the Surat Ferry!")
                }
            }
            "prison_advance_day" -> {
                val phases = listOf("Morning Roll Call", "Yard Hour", "Workshop Shift", "Mess Hall", "Evening Lockdown")
                _uiState.update { cur ->
                    val nextDay = cur.prisonDay + 1
                    cur.copy(
                        prisonDay = nextDay,
                        prisonRoutinePhase = phases[nextDay % phases.size],
                        health = 100f,
                        stamina = 100f
                    )
                }
                showToast("Ironwall Day ${_uiState.value.prisonDay}: ${_uiState.value.prisonRoutinePhase}")
                autoSave()
            }
            "minigame_yard" -> _uiState.update { it.copy(activePrisonMiniGame = PrisonMiniGameType.YARD_ENDURANCE) }
            "minigame_workshop" -> _uiState.update { it.copy(activePrisonMiniGame = PrisonMiniGameType.WORKSHOP_LOCKCRAFT) }
            "prison_breakout" -> {
                val state = _uiState.value
                if (state.prisonReputation >= 50 || state.devCheats.allLocationsUnlocked) {
                    soundEngine.playSfx(SfxType.MISSION_COMPLETE)
                    _uiState.update {
                        it.copy(
                            unlockedAchievementIds = it.unlockedAchievementIds + "ach_prison_escape",
                            unlockedEndingIds = it.unlockedEndingIds + EndingType.PRISON_BREAK_LEGEND,
                            activeEnding = EndingType.PRISON_BREAK_LEGEND,
                            screen = AppScreen.GAME_OVER
                        )
                    }
                    autoSave()
                } else {
                    showToast("Need 50 Reputation to break out (Current: ${state.prisonReputation}/50). Play Prison Activities!")
                }
            }
            "trigger_surat_ending" -> triggerSuratConfrontation()
        }
    }

    fun completePrisonMiniGame(type: PrisonMiniGameType, success: Boolean) {
        _uiState.update { it.copy(activePrisonMiniGame = null) }
        if (!success) {
            showToast("${type.title} failed—try again!")
            return
        }
        soundEngine.playSfx(SfxType.MISSION_COMPLETE)
        _uiState.update { cur ->
            val nextTasks = cur.prisonTasksCompleted + 1
            val nextRep = cur.prisonReputation + 20
            var achievements = cur.unlockedAchievementIds
            if (nextTasks >= 3) achievements = achievements + "ach_prison_survivor"
            val nextMission = if (nextTasks >= 2 && cur.activeMissionId == "m_prison_routine") {
                "m_prison_breakout"
            } else {
                cur.activeMissionId
            }
            cur.copy(
                prisonTasksCompleted = nextTasks,
                prisonReputation = nextRep,
                unlockedAchievementIds = achievements,
                activeMissionId = nextMission,
                completedMissionIds = if (nextTasks >= 2) cur.completedMissionIds + "m_prison_routine" else cur.completedMissionIds
            )
        }
        showToast("${type.title} Complete! +20 Prison Reputation (Total: ${_uiState.value.prisonReputation})")
        autoSave()
    }

    private fun checkMissionProgress(px: Float, py: Float) {
        val state = _uiState.value
        val active = StoryCatalog.getMissionById(state.activeMissionId)
        if (active.world != state.currentWorld) return

        val completed = when {
            active.requiredTakedowns > 0 -> state.takedownCount >= active.requiredTakedowns
            active.requiresReachLocation -> hypot(active.targetX - px, active.targetY - py) < 120f
            else -> false
        }
        if (completed) {
            completeMissionIfActive(active.id)
        }
    }

    fun completeMissionIfActive(missionId: String) {
        val state = _uiState.value
        if (state.activeMissionId != missionId) return
        soundEngine.playSfx(SfxType.MISSION_COMPLETE)

        val nextMissionId = when (missionId) {
            "m1_first_shadow" -> "m2_neon_whisper"
            "m2_neon_whisper" -> "m3_park_ambush"
            "m3_park_ambush" -> "m4_precinct_dossier"
            "m4_precinct_dossier" -> "m5_midtown_sweep"
            "m5_midtown_sweep" -> "m6_investigation_hunt"
            "m6_investigation_hunt" -> "m7_escape_to_surat"
            "m7_escape_to_surat" -> "m_surat_reckoning"
            else -> missionId
        }
        val nextMission = StoryCatalog.getMissionById(nextMissionId)

        _uiState.update { cur ->
            cur.copy(
                completedMissionIds = cur.completedMissionIds + missionId,
                activeMissionId = nextMissionId,
                chapterIndex = max(cur.chapterIndex, nextMission.chapter)
            )
        }
        showToast("Mission Complete! Next: ${nextMission.title}")
        if (missionId == "m3_park_ambush") {
            playCutsceneSequence(listOf(CutsceneId.DETECTIVE_TASKFORCE), AppScreen.PLAYING)
        } else if (missionId == "m7_escape_to_surat") {
            launchSuratEndingChapter()
        }
        autoSave()
    }

    // =========================================================================
    // POLICE CAPTURE -> COURTROOM -> PRISON / 100-TAKEDOWN VERDICT PIPELINE
    // =========================================================================

    fun triggerPoliceCaptureSequence() {
        soundEngine.playSfx(SfxType.HANDCUFF_CLICK)
        val state = _uiState.value
        val isHundredVerdict = state.takedownCount >= 100 || state.hundredMilestoneTriggered
        val years = (5 + state.takedownCount * 2 + state.arrestCount * 4).coerceIn(5, 99)

        _uiState.update { cur ->
            cur.copy(
                arrestCount = cur.arrestCount + 1,
                alertLevel = 0f,
                health = 100f,
                courtroomSentenceYears = years,
                courtroomIsDeathSentence = isHundredVerdict,
                unlockedAchievementIds = cur.unlockedAchievementIds + "ach_courtroom"
            )
        }

        playCutsceneSequence(
            cutscenes = listOf(
                CutsceneId.POLICE_CAPTURE,
                CutsceneId.POLICE_STATION_BOOKING,
                CutsceneId.COURT_TRANSPORT
            ),
            returnScreen = AppScreen.COURTROOM_SEQUENCE
        )
    }

    fun launchCourtroomDirectly(forceHundredVerdict: Boolean = false) {
        val state = _uiState.value
        val isDeath = forceHundredVerdict || state.takedownCount >= 100 || state.hundredMilestoneTriggered
        _uiState.update {
            it.copy(
                takedownCount = if (forceHundredVerdict) max(100, it.takedownCount) else it.takedownCount,
                hundredMilestoneTriggered = if (forceHundredVerdict) true else it.hundredMilestoneTriggered,
                courtroomIsDeathSentence = isDeath,
                courtroomSentenceYears = (10 + it.takedownCount * 2).coerceIn(10, 99),
                unlockedAchievementIds = it.unlockedAchievementIds + "ach_courtroom",
                screen = AppScreen.COURTROOM_SEQUENCE
            )
        }
        soundEngine.setMood(MusicMood.COURTROOM_SOLEMN, 0.1f)
    }

    fun hearCourtroomVerdict() {
        soundEngine.playSfx(SfxType.GAVEL_STRIKE)
        val state = _uiState.value
        if (state.courtroomIsDeathSentence || state.takedownCount >= 100) {
            // SPECIAL 100-TAKEDOWN PREDETERMINED VERDICT ENDING (Non-graphic, no execution depicted)
            _uiState.update {
                it.copy(
                    unlockedAchievementIds = it.unlockedAchievementIds + "ach_death_verdict",
                    unlockedEndingIds = it.unlockedEndingIds + EndingType.HUNDRED_DEATH_SENTENCE
                )
            }
            playCutsceneSequence(
                cutscenes = listOf(CutsceneId.COURTROOM_100_VERDICT),
                returnScreen = AppScreen.GAME_OVER,
                onFinished = {
                    _uiState.update {
                        it.copy(
                            activeEnding = EndingType.HUNDRED_DEATH_SENTENCE,
                            screen = AppScreen.GAME_OVER
                        )
                    }
                    autoSave()
                }
            )
        } else {
            // Standard sentence -> Transition to Explorable Ironwall Prison Chapter!
            playCutsceneSequence(
                cutscenes = listOf(CutsceneId.COURTROOM_TRIAL, CutsceneId.PRISON_ARRIVAL),
                returnScreen = AppScreen.PLAYING,
                onFinished = {
                    enterPrisonWorld()
                }
            )
        }
    }

    fun enterPrisonWorld() {
        currentWorldData = WorldBuilder.buildWorld(WorldMapType.PRISON)
        _uiState.update { cur ->
            cur.copy(
                screen = AppScreen.PLAYING,
                currentWorld = WorldMapType.PRISON,
                playerX = currentWorldData.spawnX,
                playerY = currentWorldData.spawnY,
                playerOutfit = ProtagonistOutfit.PRISON_UNIFORM,
                health = 100f,
                stamina = 100f,
                alertLevel = 0f,
                weather = WeatherType.CLEAR,
                timeOfDay = 14f,
                currentDistrict = "Ironwall Cellblock D",
                activeMissionId = "m_prison_routine",
                npcs = currentWorldData.initialNpcs,
                vehicles = currentWorldData.vehicles,
                isPaused = false,
                activeDialogue = null
            )
        }
        syncMusicToWorld()
        autoSave()
        showToast("Entered Ironwall Penitentiary — Complete Prison Activities!")
    }

    // =========================================================================
    // SURAT ENDING PIPELINE
    // =========================================================================

    fun launchSuratEndingChapter() {
        currentWorldData = WorldBuilder.buildWorld(WorldMapType.SURAT)
        _uiState.update { cur ->
            cur.copy(
                currentWorld = WorldMapType.SURAT,
                chapterIndex = 5,
                playerX = currentWorldData.spawnX,
                playerY = currentWorldData.spawnY,
                playerOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                health = 100f,
                stamina = 100f,
                alertLevel = 0f,
                weather = WeatherType.CLEAR,
                timeOfDay = 18.5f,
                currentDistrict = "Surat Textile Bazaar",
                activeMissionId = "m_surat_reckoning",
                npcs = currentWorldData.initialNpcs,
                vehicles = currentWorldData.vehicles,
                isPaused = false,
                activeDialogue = null
            )
        }
        playCutsceneSequence(
            cutscenes = listOf(CutsceneId.SURAT_ARRIVAL),
            returnScreen = AppScreen.PLAYING
        )
        autoSave()
    }

    fun triggerSuratConfrontation() {
        _uiState.update {
            it.copy(
                unlockedAchievementIds = it.unlockedAchievementIds + "ach_surat_ending",
                unlockedEndingIds = it.unlockedEndingIds + EndingType.SURAT_RECKONING
            )
        }
        playCutsceneSequence(
            cutscenes = listOf(CutsceneId.SURAT_CONFRONTATION),
            returnScreen = AppScreen.GAME_OVER,
            onFinished = {
                _uiState.update {
                    it.copy(
                        activeEnding = EndingType.SURAT_RECKONING,
                        screen = AppScreen.GAME_OVER
                    )
                }
                autoSave()
            }
        )
    }

    // =========================================================================
    // CUTSCENE ENGINE & CUTSCENE SELECTOR
    // =========================================================================

    fun playSingleCutscene(cutsceneId: CutsceneId, returnTo: AppScreen) {
        playCutsceneSequence(listOf(cutsceneId), returnTo)
    }

    fun playCutsceneSequence(
        cutscenes: List<CutsceneId>,
        returnScreen: AppScreen,
        onFinished: (() -> Unit)? = null
    ) {
        if (cutscenes.isEmpty()) return
        pendingCutsceneQueue.clear()
        cutscenes.drop(1).forEach { pendingCutsceneQueue.addLast(it) }
        onCutsceneQueueFinished = onFinished
        startCutscene(cutscenes.first(), returnScreen)
    }

    private fun startCutscene(id: CutsceneId, returnScreen: AppScreen) {
        val script = StoryCatalog.getCutsceneScript(id)
        soundEngine.setMood(script.musicMood, if (script.backdropResName == "menu") 0.35f else 0.1f)
        _uiState.update { cur ->
            cur.copy(
                screen = AppScreen.CUTSCENE_PLAYER,
                activeCutscene = id,
                cutsceneReturnScreen = returnScreen,
                unlockedCutsceneIds = cur.unlockedCutsceneIds + id,
                isPaused = false,
                activeDialogue = null
            )
        }
    }

    fun finishCurrentCutscene() {
        val next = pendingCutsceneQueue.removeFirstOrNull()
        val returnScreen = _uiState.value.cutsceneReturnScreen
        if (next != null) {
            startCutscene(next, returnScreen)
        } else {
            val callback = onCutsceneQueueFinished
            onCutsceneQueueFinished = null
            if (callback != null) {
                callback()
            } else {
                _uiState.update { it.copy(screen = returnScreen, activeCutscene = null) }
                if (returnScreen == AppScreen.PLAYING) {
                    syncMusicToWorld()
                } else if (returnScreen == AppScreen.COURTROOM_SEQUENCE) {
                    soundEngine.setMood(MusicMood.COURTROOM_SOLEMN, 0.1f)
                }
            }
        }
    }

    // =========================================================================
    // SECRET DEVELOPER CHEAT MENU (Password: dev1)
    // =========================================================================

    fun unlockDeveloperMenu(password: String): Boolean {
        if (password.trim() == "dev1") {
            soundEngine.playSfx(SfxType.MISSION_COMPLETE)
            _uiState.update {
                it.copy(
                    devCheats = it.devCheats.copy(unlocked = true),
                    screen = AppScreen.DEVELOPER_MENU
                )
            }
            return true
        }
        return false
    }

    fun toggleGodMode() = _uiState.update {
        it.copy(
            devCheats = it.devCheats.copy(godMode = !it.devCheats.godMode),
            health = 100f
        )
    }

    fun toggleUnlimitedStamina() = _uiState.update {
        it.copy(
            devCheats = it.devCheats.copy(unlimitedStamina = !it.devCheats.unlimitedStamina),
            stamina = 100f
        )
    }

    fun toggleFreezeNpcs() = _uiState.update {
        it.copy(devCheats = it.devCheats.copy(freezeNpcs = !it.devCheats.freezeNpcs))
    }

    fun setSpeedMultiplier(mult: Float) = _uiState.update {
        it.copy(devCheats = it.devCheats.copy(speedMultiplier = mult.coerceIn(0.5f, 3.0f)))
    }

    fun setDifficulty(level: DifficultyLevel) = _uiState.update { it.copy(difficulty = level) }

    fun setAlertLevel(level: Float) = _uiState.update { it.copy(alertLevel = level.coerceIn(0f, 100f)) }

    fun setNpcBehaviorMode(mode: NpcBehaviorMode) = _uiState.update {
        it.copy(devCheats = it.devCheats.copy(npcBehaviorMode = mode))
    }

    fun setTimeOfDay(hour: Float, lock: Boolean = true) = _uiState.update {
        it.copy(
            timeOfDay = hour.coerceIn(0f, 23.9f),
            devCheats = it.devCheats.copy(lockTimeOfDay = lock)
        )
    }

    fun setWeather(weather: WeatherType) {
        _uiState.update { it.copy(weather = weather) }
        syncMusicToWorld()
    }

    fun setTakedownCountDev(count: Int) {
        val clamped = count.coerceAtLeast(0)
        _uiState.update { it.copy(takedownCount = clamped) }
        if (clamped >= 100 && !_uiState.value.hundredMilestoneTriggered) {
            triggerHundredTakedownMilestone()
        } else {
            showToast("Takedown counter set to $clamped")
        }
    }

    fun unlockAllMissionsDev() {
        _uiState.update {
            it.copy(
                devCheats = it.devCheats.copy(allMissionsUnlocked = true),
                completedMissionIds = StoryCatalog.missions.map { m -> m.id }.toSet()
            )
        }
        showToast("All Missions Unlocked!")
    }

    fun unlockAllLocationsDev() {
        _uiState.update {
            it.copy(
                devCheats = it.devCheats.copy(allLocationsUnlocked = true),
                unlockedLocationIds = StoryCatalog.teleportLocations.map { loc -> loc.id }.toSet()
            )
        }
        showToast("All Locations Unlocked!")
    }

    fun unlockAllChaptersDev() {
        _uiState.update {
            it.copy(
                devCheats = it.devCheats.copy(allChaptersUnlocked = true),
                chapterIndex = 5
            )
        }
        showToast("All Story Chapters Unlocked!")
    }

    fun unlockAllAchievementsDev() {
        _uiState.update {
            it.copy(unlockedAchievementIds = StoryCatalog.achievements.map { a -> a.id }.toSet())
        }
        showToast("All 12 Achievements Unlocked!")
    }

    fun unlockAllAnimationsDev() {
        _uiState.update {
            it.copy(devCheats = it.devCheats.copy(allAnimationsUnlocked = true))
        }
        showToast("All Character Animations Unlocked!")
    }

    fun unlockAllEndingsDev() {
        _uiState.update {
            it.copy(
                unlockedEndingIds = EndingType.entries.toSet(),
                unlockedCutsceneIds = CutsceneId.entries.toSet()
            )
        }
        showToast("All Endings & Cutscenes Unlocked!")
    }

    fun skipCurrentMissionDev() {
        completeMissionIfActive(_uiState.value.activeMissionId)
    }

    fun launchSpecificMissionDev(missionId: String) {
        val m = StoryCatalog.getMissionById(missionId)
        teleportTo(TeleportLocation(m.id, m.targetDistrict, m.world, m.targetX, m.targetY))
        _uiState.update {
            it.copy(
                activeMissionId = m.id,
                chapterIndex = m.chapter,
                screen = AppScreen.PLAYING
            )
        }
        showToast("Launched: ${m.title}")
    }

    fun jumpToChapterDev(chapter: Int) {
        val m = StoryCatalog.missions.firstOrNull { it.chapter == chapter } ?: StoryCatalog.missions.first()
        launchSpecificMissionDev(m.id)
    }

    fun teleportTo(loc: TeleportLocation) {
        val state = _uiState.value
        if (loc.world != state.currentWorld) {
            currentWorldData = WorldBuilder.buildWorld(loc.world, escalatedHundred = state.hundredMilestoneTriggered)
        }
        val outfit = when (loc.world) {
            WorldMapType.MAIN_CITY -> ProtagonistOutfit.NOIR_COAT
            WorldMapType.PRISON -> ProtagonistOutfit.PRISON_UNIFORM
            WorldMapType.SURAT -> ProtagonistOutfit.SURAT_TRAVEL
        }
        _uiState.update { cur ->
            cur.copy(
                currentWorld = loc.world,
                playerX = loc.x,
                playerY = loc.y,
                playerOutfit = outfit,
                currentDistrict = loc.name,
                npcs = if (loc.world != state.currentWorld) currentWorldData.initialNpcs else cur.npcs,
                vehicles = if (loc.world != state.currentWorld) currentWorldData.vehicles else cur.vehicles,
                screen = AppScreen.PLAYING,
                isPaused = false
            )
        }
        syncMusicToWorld()
        showToast("Teleported to ${loc.name}")
    }

    fun resetProgressDev() {
        viewModelScope.launch {
            repository.clearAllSaves()
            startNewGame()
            showToast("All game progress reset!")
        }
    }

    private fun syncMusicToWorld() {
        val s = _uiState.value
        val rain = when (s.weather) {
            WeatherType.STORM -> 0.65f
            WeatherType.RAIN -> 0.42f
            WeatherType.FOG -> 0.15f
            WeatherType.CLEAR -> 0.05f
        }
        val mood = when (s.currentWorld) {
            WorldMapType.SURAT -> MusicMood.SURAT_DUSK
            WorldMapType.PRISON -> MusicMood.PRISON_INDUSTRIAL
            WorldMapType.MAIN_CITY -> when {
                s.alertLevel >= 60f -> MusicMood.PURSUIT_SIREN
                s.hundredMilestoneTriggered -> MusicMood.HUNDRED_ESCALATION
                else -> MusicMood.CITY_AMBIENT
            }
        }
        soundEngine.setMood(mood, rain)
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(activeToast = message) }
        toastJob = viewModelScope.launch {
            delay(3000L)
            _uiState.update { it.copy(activeToast = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        soundEngine.release()
    }
}
