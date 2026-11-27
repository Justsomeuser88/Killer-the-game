package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_saves")
data class GameSaveEntity(
    @PrimaryKey val slotId: Int, // 0 = Auto-Save, 1..3 = Manual Slots
    val slotName: String,
    val updatedAtMillis: Long,
    val chapterIndex: Int,
    val currentWorld: String, // MAIN_CITY, PRISON, SURAT
    val playerX: Float,
    val playerY: Float,
    val health: Float,
    val stamina: Float,
    val takedownCount: Int,
    val alertLevel: Float,
    val timeOfDay: Float, // 0f..24f
    val weatherType: String, // CLEAR, RAIN, FOG, STORM
    val difficulty: String, // STORY, NORMAL, HARD, NIGHTMARE
    val activeMissionId: String,
    val completedMissionIds: String, // comma-separated
    val unlockedLocationIds: String,
    val unlockedAchievementIds: String,
    val unlockedCutsceneIds: String,
    val unlockedEndingIds: String,
    val prisonDay: Int,
    val prisonReputation: Int,
    val prisonTasksCompleted: Int,
    val arrestCount: Int,
    val hundredMilestoneTriggered: Boolean,
    val allAnimationsUnlocked: Boolean
)
