package com.example.game.model

import com.example.data.GameLanguage

enum class AppScreen {
    MAIN_MENU,
    PLAYING,
    LOAD_GAME,
    SETTINGS,
    DEVELOPER_MENU,
    ACHIEVEMENTS,
    CUTSCENE_GALLERY,
    ABOUT,
    CUTSCENE_PLAYER,
    COURTROOM_SEQUENCE,
    GAME_OVER
}

enum class WorldMapType(val displayName: String) {
    MAIN_CITY("Ashvale Metro"),
    PRISON("Ironwall Penitentiary"),
    SURAT("Surat, Gujarat")
}

enum class WeatherType(val label: String) {
    CLEAR("Clear Night"),
    RAIN("Heavy Rain"),
    FOG("Dense Fog"),
    STORM("Thunderstorm")
}

enum class DifficultyLevel(
    val label: String,
    val detectionMultiplier: Float,
    val policeSpeedMultiplier: Float,
    val damageMultiplier: Float
) {
    STORY("Story", 0.65f, 0.78f, 0.6f),
    NORMAL("Normal", 1.0f, 1.0f, 1.0f),
    HARD("Hard", 1.35f, 1.18f, 1.35f),
    NIGHTMARE("Nightmare", 1.75f, 1.35f, 1.75f)
}

enum class NpcBehaviorMode(val label: String) {
    PASSIVE("Passive"),
    NORMAL("Normal"),
    AGGRESSIVE("Aggressive"),
    PANIC("City Panic")
}

enum class NpcRole(val label: String) {
    CIVILIAN("Resident"),
    SHOPKEEPER("Merchant"),
    WITNESS("Witness"),
    TARGET("Mark"),
    POLICE("Officer"),
    DETECTIVE("Detective"),
    INMATE("Inmate"),
    GUARD("Prison Guard"),
    SURAT_LOCAL("Surat Local"),
    VICTIM_FAMILY("Victim's Brother")
}

enum class NpcState {
    IDLE,
    PATROL,
    SUSPICIOUS,
    ALERTED,
    PURSUING,
    FLEEING,
    KNOCKED_OUT
}

enum class PlayerAnimState {
    IDLE,
    WALK,
    RUN,
    CROUCH_IDLE,
    CROUCH_WALK,
    TAKEDOWN,
    INTERACT,
    STUNNED
}

enum class ProtagonistOutfit(val label: String) {
    NOIR_COAT("Dark Trench Coat"),
    COURT_SUIT("Courtroom Attire"),
    PRISON_UNIFORM("Inmate Uniform"),
    SURAT_TRAVEL("Travel Jacket")
}

enum class CutsceneId(val title: String, val chapterLabel: String, val category: String) {
    INTRO_SHADOWS("Shadows Over Ashvale", "Chapter 1", "Story"),
    FIRST_TAKEDOWN("First Trace in the Alley", "Chapter 1", "Story"),
    DETECTIVE_TASKFORCE("Taskforce Opened", "Chapter 2", "Investigation"),
    HUNDREDTH_MILESTONE("The 100th Mark", "Chapter 3", "100-Takedown"),
    CITYWIDE_MANHUNT("Precinct Lockdown", "Chapter 3", "Investigation"),
    POLICE_CAPTURE("Red & Blue Lights", "Capture", "Police"),
    POLICE_STATION_BOOKING("Precinct 9 Booking", "Capture", "Police"),
    COURT_TRANSPORT("Armored Convoy", "Court", "Courtroom"),
    COURTROOM_TRIAL("The High Court Trial", "Court", "Courtroom"),
    COURTROOM_100_VERDICT("The 100-Takedown Verdict", "Special Ending", "100-Takedown"),
    PRISON_ARRIVAL("Gates of Ironwall", "Prison Chapter", "Prison"),
    SURAT_ARRIVAL("Across the Tapi River", "Surat Ending", "Surat"),
    SURAT_CONFRONTATION("Reckoning in Surat", "Surat Ending", "Surat")
}

enum class EndingType(val title: String, val subtitle: String) {
    SURAT_RECKONING(
        "RECKONING IN SURAT",
        "You crossed rivers to outrun your shadow, only to meet a face that remembered."
    ),
    HUNDRED_DEATH_SENTENCE(
        "THE PREDETERMINED VERDICT",
        "After 100 takedowns, the High Court closed the ledger permanently."
    ),
    CAPTURED_FALL(
        "CAPTURED IN ASHVALE",
        "The sirens finally caught up. Reload or face the tribunal."
    ),
    PRISON_BREAK_LEGEND(
        "GHOST OF IRONWALL",
        "You survived Ironwall Penitentiary and carved your way back into the night."
    )
}

enum class PrisonMiniGameType(val title: String, val description: String) {
    YARD_ENDURANCE("Yard Endurance Drill", "Tap on the pulse ring to build strength and inmate respect."),
    WORKSHOP_LOCKCRAFT("Workshop Precision", "Stop the sliding tumbler inside the green zone 3 times."),
    INMATE_INTEL("Cellblock Intel Trade", "Choose the right answers to win allies and learn patrol routes.")
}

/**
 * Lightweight multi-language helper supporting English, Hindi, and Gujarati settings.
 */
object GameStrings {
    fun menuNewGame(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "New Game"
        GameLanguage.HINDI -> "नया खेल"
        GameLanguage.GUJARATI -> "નવી રમત"
    }

    fun menuContinue(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "Continue"
        GameLanguage.HINDI -> "जारी रखें"
        GameLanguage.GUJARATI -> "ચાલુ રાખો"
    }

    fun menuLoad(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "Load Game"
        GameLanguage.HINDI -> "गेम लोड करें"
        GameLanguage.GUJARATI -> "ગેમ લોડ કરો"
    }

    fun menuSettings(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "Settings"
        GameLanguage.HINDI -> "सेटिंग्स"
        GameLanguage.GUJARATI -> "સેટિંગ્સ"
    }

    fun menuAchievements(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "Achievements"
        GameLanguage.HINDI -> "उपलब्धियां"
        GameLanguage.GUJARATI -> "સિદ્ધિઓ"
    }

    fun menuCutscenes(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "Cutscene Gallery"
        GameLanguage.HINDI -> "कटसीन गैलरी"
        GameLanguage.GUJARATI -> "કટસીન ગેલેરી"
    }

    fun menuAbout(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "About"
        GameLanguage.HINDI -> "जानकारी"
        GameLanguage.GUJARATI -> "વિશે"
    }

    fun hudAlert(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "ALERT"
        GameLanguage.HINDI -> "अलर्ट"
        GameLanguage.GUJARATI -> "એલર્ટ"
    }

    fun hudTakedowns(lang: GameLanguage) = when (lang) {
        GameLanguage.ENGLISH -> "TAKEDOWNS"
        GameLanguage.HINDI -> "टेकडाउन"
        GameLanguage.GUJARATI -> "ટેકડાઉન"
    }
}
