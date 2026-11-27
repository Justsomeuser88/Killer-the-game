package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "dark_reckoning_settings")

enum class GraphicsQuality(val label: String) {
    LOW("Low (Fast)"),
    MEDIUM("Medium"),
    HIGH("High (Cinematic)")
}

enum class GameLanguage(val displayName: String, val code: String) {
    ENGLISH("English", "EN"),
    HINDI("हिन्दी (Hindi)", "HI"),
    GUJARATI("ગુજરાતી (Gujarati)", "GU")
}

data class GameSettings(
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.80f,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val resolutionScale: Float = 1.0f, // 0.75f, 1.0f, 1.25f
    val joystickSensitivity: Float = 1.0f, // 0.5f..2.0f
    val buttonScale: Float = 1.0f, // 0.8f..1.25f
    val swapControlsLayout: Boolean = false,
    val joystickOffsetX: Float = 0f, // -40f..40f dp
    val joystickOffsetY: Float = 0f, // -40f..40f dp
    val actionOffsetX: Float = 0f,
    val actionOffsetY: Float = 0f,
    val language: GameLanguage = GameLanguage.ENGLISH
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val RESOLUTION_SCALE = floatPreferencesKey("resolution_scale")
        val JOYSTICK_SENSITIVITY = floatPreferencesKey("joystick_sensitivity")
        val BUTTON_SCALE = floatPreferencesKey("button_scale")
        val SWAP_CONTROLS = booleanPreferencesKey("swap_controls")
        val JOYSTICK_OFFSET_X = floatPreferencesKey("joystick_offset_x")
        val JOYSTICK_OFFSET_Y = floatPreferencesKey("joystick_offset_y")
        val ACTION_OFFSET_X = floatPreferencesKey("action_offset_x")
        val ACTION_OFFSET_Y = floatPreferencesKey("action_offset_y")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val settingsFlow: Flow<GameSettings> = context.settingsDataStore.data.map { prefs ->
        GameSettings(
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.65f,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.80f,
            graphicsQuality = prefs[Keys.GRAPHICS_QUALITY]
                ?.let { runCatching { GraphicsQuality.valueOf(it) }.getOrNull() }
                ?: GraphicsQuality.HIGH,
            resolutionScale = prefs[Keys.RESOLUTION_SCALE] ?: 1.0f,
            joystickSensitivity = prefs[Keys.JOYSTICK_SENSITIVITY] ?: 1.0f,
            buttonScale = prefs[Keys.BUTTON_SCALE] ?: 1.0f,
            swapControlsLayout = prefs[Keys.SWAP_CONTROLS] ?: false,
            joystickOffsetX = prefs[Keys.JOYSTICK_OFFSET_X] ?: 0f,
            joystickOffsetY = prefs[Keys.JOYSTICK_OFFSET_Y] ?: 0f,
            actionOffsetX = prefs[Keys.ACTION_OFFSET_X] ?: 0f,
            actionOffsetY = prefs[Keys.ACTION_OFFSET_Y] ?: 0f,
            language = prefs[Keys.LANGUAGE]
                ?.let { runCatching { GameLanguage.valueOf(it) }.getOrNull() }
                ?: GameLanguage.ENGLISH
        )
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = GameSettings(
                musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.65f,
                sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.80f,
                graphicsQuality = prefs[Keys.GRAPHICS_QUALITY]
                    ?.let { runCatching { GraphicsQuality.valueOf(it) }.getOrNull() }
                    ?: GraphicsQuality.HIGH,
                resolutionScale = prefs[Keys.RESOLUTION_SCALE] ?: 1.0f,
                joystickSensitivity = prefs[Keys.JOYSTICK_SENSITIVITY] ?: 1.0f,
                buttonScale = prefs[Keys.BUTTON_SCALE] ?: 1.0f,
                swapControlsLayout = prefs[Keys.SWAP_CONTROLS] ?: false,
                joystickOffsetX = prefs[Keys.JOYSTICK_OFFSET_X] ?: 0f,
                joystickOffsetY = prefs[Keys.JOYSTICK_OFFSET_Y] ?: 0f,
                actionOffsetX = prefs[Keys.ACTION_OFFSET_X] ?: 0f,
                actionOffsetY = prefs[Keys.ACTION_OFFSET_Y] ?: 0f,
                language = prefs[Keys.LANGUAGE]
                    ?.let { runCatching { GameLanguage.valueOf(it) }.getOrNull() }
                    ?: GameLanguage.ENGLISH
            )
            val updated = transform(current)
            prefs[Keys.MUSIC_VOLUME] = updated.musicVolume.coerceIn(0f, 1f)
            prefs[Keys.SFX_VOLUME] = updated.sfxVolume.coerceIn(0f, 1f)
            prefs[Keys.GRAPHICS_QUALITY] = updated.graphicsQuality.name
            prefs[Keys.RESOLUTION_SCALE] = updated.resolutionScale.coerceIn(0.75f, 1.25f)
            prefs[Keys.JOYSTICK_SENSITIVITY] = updated.joystickSensitivity.coerceIn(0.5f, 2.0f)
            prefs[Keys.BUTTON_SCALE] = updated.buttonScale.coerceIn(0.8f, 1.25f)
            prefs[Keys.SWAP_CONTROLS] = updated.swapControlsLayout
            prefs[Keys.JOYSTICK_OFFSET_X] = updated.joystickOffsetX.coerceIn(-48f, 48f)
            prefs[Keys.JOYSTICK_OFFSET_Y] = updated.joystickOffsetY.coerceIn(-48f, 48f)
            prefs[Keys.ACTION_OFFSET_X] = updated.actionOffsetX.coerceIn(-48f, 48f)
            prefs[Keys.ACTION_OFFSET_Y] = updated.actionOffsetY.coerceIn(-48f, 48f)
            prefs[Keys.LANGUAGE] = updated.language.name
        }
    }
}
