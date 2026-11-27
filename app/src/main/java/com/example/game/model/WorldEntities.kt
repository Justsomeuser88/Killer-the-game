package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.audio.MusicMood
import com.example.data.GameSaveEntity
import com.example.data.GameSettings

data class WorldRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
) {
    val right: Float get() = x + width
    val bottom: Float get() = y + height
    val centerX: Float get() = x + width * 0.5f
    val centerY: Float get() = y + height * 0.5f

    fun contains(px: Float, py: Float, padding: Float = 0f): Boolean {
        return px >= x - padding && px <= right + padding && py >= y - padding && py <= bottom + padding
    }
}

data class Building(
    val id: String,
    val name: String,
    val district: String,
    val rect: WorldRect,
    val roofColor: Long,
    val wallColor: Long,
    val neonSign: String? = null,
    val neonColor: Long = 0xFFD91E36,
    val isInteractive: Boolean = false,
    val interactionPrompt: String = "Enter",
    val interactionAction: String = "",
    val doorX: Float = rect.centerX,
    val doorY: Float = rect.bottom + 14f,
    val isCoverZone: Boolean = false
)

data class DistrictZone(
    val id: String,
    val name: String,
    val rect: WorldRect,
    val accentColor: Long
)

data class StreetLamp(
    val x: Float,
    val y: Float,
    val color: Long = 0xFFFFB74D,
    val radius: Float = 135f
)

data class AmbientVehicle(
    val id: String,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val width: Float,
    val height: Float,
    val bodyColor: Long,
    val isPoliceCruiser: Boolean = false,
    val isAutoRickshaw: Boolean = false,
    val minBound: Float,
    val maxBound: Float,
    val horizontal: Boolean = true
)

data class NpcEntity(
    val id: String,
    val name: String,
    val role: NpcRole,
    val x: Float,
    val y: Float,
    val facingX: Float = 1f,
    val facingY: Float = 0f,
    val state: NpcState = NpcState.PATROL,
    val awareness: Float = 0f, // 0..100
    val outfitColor: Long,
    val accentColor: Long,
    val patrolPoints: List<Pair<Float, Float>>,
    val patrolIndex: Int = 0,
    val speed: Float = 72f,
    val animPhase: Float = 0f,
    val knockDownProgress: Float = 0f, // 0 = standing, 1 = on ground
    val respawnTimer: Float = 0f,
    val dialogueLines: List<String>,
    val isMissionTarget: Boolean = false,
    val speechBubble: String? = null,
    val speechTimer: Float = 0f
)

data class WorldMapData(
    val type: WorldMapType,
    val width: Float,
    val height: Float,
    val spawnX: Float,
    val spawnY: Float,
    val groundColor: Long,
    val roadColor: Long,
    val buildings: List<Building>,
    val roads: List<WorldRect>,
    val parks: List<WorldRect>,
    val waterZones: List<WorldRect>,
    val districts: List<DistrictZone>,
    val lamps: List<StreetLamp>,
    val vehicles: List<AmbientVehicle>,
    val initialNpcs: List<NpcEntity>
)

data class MissionDef(
    val id: String,
    val chapter: Int,
    val title: String,
    val objective: String,
    val world: WorldMapType,
    val targetX: Float,
    val targetY: Float,
    val targetDistrict: String,
    val requiredTakedowns: Int = 0,
    val requiresReachLocation: Boolean = false,
    val requiresTalkNpcId: String? = null,
    val isInvestigationMission: Boolean = false,
    val isPrisonMission: Boolean = false,
    val isSuratMission: Boolean = false,
    val rewardText: String = ""
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: String
)

data class TeleportLocation(
    val id: String,
    val name: String,
    val world: WorldMapType,
    val x: Float,
    val y: Float
)

data class CutsceneBeat(
    val speaker: String,
    val dialogue: String,
    val showProtagonist: Boolean = true,
    val protagonistOutfit: ProtagonistOutfit = ProtagonistOutfit.NOIR_COAT,
    val secondaryActorName: String? = null,
    val secondaryActorColor: Long = 0xFF3B82F6,
    val cameraZoom: Float = 1.0f,
    val cameraPanX: Float = 0f,
    val showMugshotOverlay: Boolean = false,
    val flashSirens: Boolean = false,
    val gavelBang: Boolean = false,
    val protagonistDefeatedPose: Boolean = false
)

data class CutsceneScript(
    val id: CutsceneId,
    val backdropResName: String, // menu, court, prison, surat
    val musicMood: MusicMood,
    val previewTagline: String,
    val beats: List<CutsceneBeat>
)

data class ActiveDialogue(
    val speakerName: String,
    val speakerRole: String,
    val text: String,
    val isProtagonistSpeaking: Boolean = false,
    val choices: List<Pair<String, () -> Unit>> = emptyList()
)

data class DeveloperCheatsState(
    val unlocked: Boolean = false,
    val godMode: Boolean = false,
    val unlimitedStamina: Boolean = false,
    val freezeNpcs: Boolean = false,
    val speedMultiplier: Float = 1.0f,
    val npcBehaviorMode: NpcBehaviorMode = NpcBehaviorMode.NORMAL,
    val lockTimeOfDay: Boolean = false,
    val allMissionsUnlocked: Boolean = false,
    val allLocationsUnlocked: Boolean = false,
    val allChaptersUnlocked: Boolean = false,
    val allAnimationsUnlocked: Boolean = false
)

data class TakedownVisualEffect(
    val targetX: Float,
    val targetY: Float,
    val progress: Float // 0..1
)

data class GameUiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val previousScreenBeforeOverlay: AppScreen = AppScreen.MAIN_MENU,
    val currentWorld: WorldMapType = WorldMapType.MAIN_CITY,
    val chapterIndex: Int = 1,
    val playerX: Float = 520f,
    val playerY: Float = 520f,
    val playerFacingX: Float = 1f,
    val playerFacingY: Float = 0f,
    val playerAnimState: PlayerAnimState = PlayerAnimState.IDLE,
    val playerAnimPhase: Float = 0f,
    val playerOutfit: ProtagonistOutfit = ProtagonistOutfit.NOIR_COAT,
    val health: Float = 100f,
    val stamina: Float = 100f,
    val isRunning: Boolean = false,
    val isCrouching: Boolean = false,
    val inShadowCover: Boolean = false,
    val takedownCount: Int = 0,
    val hundredMilestoneTriggered: Boolean = false,
    val alertLevel: Float = 0f, // 0..100
    val timeOfDay: Float = 22.5f, // 0..24
    val weather: WeatherType = WeatherType.RAIN,
    val difficulty: DifficultyLevel = DifficultyLevel.NORMAL,
    val currentDistrict: String = "Old Quarter Residential",
    val activeMissionId: String = "m1_first_shadow",
    val completedMissionIds: Set<String> = emptySet(),
    val unlockedLocationIds: Set<String> = setOf("old_quarter", "neon_ave"),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val unlockedCutsceneIds: Set<CutsceneId> = setOf(CutsceneId.INTRO_SHADOWS),
    val unlockedEndingIds: Set<EndingType> = emptySet(),
    val npcs: List<NpcEntity> = emptyList(),
    val vehicles: List<AmbientVehicle> = emptyList(),
    val nearbyInteractLabel: String? = null,
    val nearbyTakedownTargetId: String? = null,
    val nearbyNpcId: String? = null,
    val takedownEffect: TakedownVisualEffect? = null,
    val isPaused: Boolean = false,
    val showMinimap: Boolean = true,
    val activeDialogue: ActiveDialogue? = null,
    val activeToast: String? = null,
    val activeCutscene: CutsceneId? = null,
    val cutsceneReturnScreen: AppScreen = AppScreen.PLAYING,
    val activeEnding: EndingType? = null,
    val activePrisonMiniGame: PrisonMiniGameType? = null,
    val prisonDay: Int = 1,
    val prisonRoutinePhase: String = "Morning Roll Call",
    val prisonReputation: Int = 10,
    val prisonTasksCompleted: Int = 0,
    val arrestCount: Int = 0,
    val courtroomSentenceYears: Int = 15,
    val courtroomIsDeathSentence: Boolean = false,
    val devCheats: DeveloperCheatsState = DeveloperCheatsState(),
    val settings: GameSettings = GameSettings(),
    val saveSlots: List<GameSaveEntity> = emptyList(),
    val hasContinueSave: Boolean = false
)
