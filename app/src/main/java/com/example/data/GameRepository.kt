package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class GameRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val dao = db.gameSaveDao()
    private val settingsStore = SettingsDataStore(context)

    val allSaves: Flow<List<GameSaveEntity>> = dao.observeAllSaves()
    val settings: Flow<GameSettings> = settingsStore.settingsFlow

    suspend fun getMostRecentSave(): GameSaveEntity? = dao.getMostRecentSave()

    suspend fun getSaveBySlot(slotId: Int): GameSaveEntity? = dao.getSaveBySlot(slotId)

    suspend fun saveGame(entity: GameSaveEntity) = dao.upsertSave(entity)

    suspend fun deleteSlot(slotId: Int) = dao.deleteSlot(slotId)

    suspend fun clearAllSaves() = dao.deleteAllSaves()

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        settingsStore.updateSettings(transform)
    }
}
