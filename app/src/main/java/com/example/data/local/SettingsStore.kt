package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CameraAngle
import com.example.data.model.CommentaryStyle
import com.example.data.model.ControlType
import com.example.data.model.CursorChangeMode
import com.example.data.model.FormationType
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import com.example.data.model.MatchDifficulty
import com.example.data.model.StadiumLighting
import com.example.data.model.TeamPlaystyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "epitch_settings")

data class UserEconomyAndTactics(
    val coins: Long = 999_999_999L,
    val goldGp: Long = 999_999_999L,
    val formation: FormationType = FormationType.F_4_2_1_3,
    val playstyle: TeamPlaystyle = TeamPlaystyle.POSSESSION_GAME,
    val favoriteTeamId: String = "argentina",
    val lastLiveUpdateTimestamp: Long = 0L,
    val lastLiveUpdateLabel: String = "Offline Seeded v26.1"
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val CONTROL_TYPE = stringPreferencesKey("control_type")
        val CURSOR_CHANGE = stringPreferencesKey("cursor_change")
        val BUTTON_OPACITY = floatPreferencesKey("button_opacity")
        val BUTTON_SIZE = floatPreferencesKey("button_size")
        val DIRECTIONAL_GUIDE = booleanPreferencesKey("directional_guide")
        val MATCH_DURATION = intPreferencesKey("match_duration")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val EXTRA_TIME_PENALTIES = booleanPreferencesKey("extra_time_penalties")
        val STADIUM_LIGHTING = stringPreferencesKey("stadium_lighting")
        val CAMERA_ANGLE = stringPreferencesKey("camera_angle")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val COMMENTARY_VOLUME = floatPreferencesKey("commentary_volume")
        val CROWD_VOLUME = floatPreferencesKey("crowd_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val COMMENTARY_STYLE = stringPreferencesKey("commentary_style")
        val COMMENTARY_ENABLED = booleanPreferencesKey("commentary_enabled")
        val COMMENTARY_SUBTITLES = booleanPreferencesKey("commentary_subtitles")
        val UNLIMITED_REFILL = booleanPreferencesKey("unlimited_refill")
        val LIVE_UPDATE_URL = stringPreferencesKey("live_update_url")

        val COINS = longPreferencesKey("coins")
        val GOLD_GP = longPreferencesKey("gold_gp")
        val FORMATION = stringPreferencesKey("formation")
        val PLAYSTYLE = stringPreferencesKey("playstyle")
        val FAVORITE_TEAM_ID = stringPreferencesKey("favorite_team_id")
        val LAST_LIVE_UPDATE_TS = longPreferencesKey("last_live_update_ts")
        val LAST_LIVE_UPDATE_LABEL = stringPreferencesKey("last_live_update_label")
    }

    private fun readSettings(prefs: Preferences): GameSettings = GameSettings(
        controlType = prefs[Keys.CONTROL_TYPE]?.let { n -> ControlType.entries.firstOrNull { it.name == n } }
            ?: ControlType.CLASSIC_BUTTONS,
        cursorChange = prefs[Keys.CURSOR_CHANGE]?.let { n -> CursorChangeMode.entries.firstOrNull { it.name == n } }
            ?: CursorChangeMode.ASSISTED,
        buttonOpacity = prefs[Keys.BUTTON_OPACITY] ?: 0.82f,
        buttonSize = prefs[Keys.BUTTON_SIZE] ?: 1.0f,
        showDirectionalGuide = prefs[Keys.DIRECTIONAL_GUIDE] ?: true,
        matchDurationMinutes = prefs[Keys.MATCH_DURATION] ?: 5,
        difficulty = prefs[Keys.DIFFICULTY]?.let { n -> MatchDifficulty.entries.firstOrNull { it.name == n } }
            ?: MatchDifficulty.PROFESSIONAL,
        extraTimeAndPenalties = prefs[Keys.EXTRA_TIME_PENALTIES] ?: true,
        stadiumLighting = prefs[Keys.STADIUM_LIGHTING]?.let { n -> StadiumLighting.entries.firstOrNull { it.name == n } }
            ?: StadiumLighting.NIGHT_FLOODLIGHTS,
        cameraAngle = prefs[Keys.CAMERA_ANGLE]?.let { n -> CameraAngle.entries.firstOrNull { it.name == n } }
            ?: CameraAngle.BROADCAST_PES,
        graphicsQuality = prefs[Keys.GRAPHICS_QUALITY]?.let { n -> GraphicsQuality.entries.firstOrNull { it.name == n } }
            ?: GraphicsQuality.HIGH,
        targetFps = prefs[Keys.TARGET_FPS] ?: 60,
        masterVolume = prefs[Keys.MASTER_VOLUME] ?: 0.90f,
        commentaryVolume = prefs[Keys.COMMENTARY_VOLUME] ?: 0.90f,
        crowdVolume = prefs[Keys.CROWD_VOLUME] ?: 0.78f,
        sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.85f,
        musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.55f,
        commentaryStyle = prefs[Keys.COMMENTARY_STYLE]?.let { n -> CommentaryStyle.entries.firstOrNull { it.name == n } }
            ?: CommentaryStyle.PETER_DRURY,
        commentaryEnabled = prefs[Keys.COMMENTARY_ENABLED] ?: true,
        commentarySubtitlesEnabled = prefs[Keys.COMMENTARY_SUBTITLES] ?: true,
        unlimitedFreeRefill = prefs[Keys.UNLIMITED_REFILL] ?: true,
        liveUpdateEndpoint = prefs[Keys.LIVE_UPDATE_URL]
            ?: "https://raw.githubusercontent.com/epitch-community/rosters/main/live_update.json"
    )

    val settingsFlow: Flow<GameSettings> = context.settingsDataStore.data.map(::readSettings)

    val economyAndTacticsFlow: Flow<UserEconomyAndTactics> = context.settingsDataStore.data.map { prefs ->
        val unlimited = prefs[Keys.UNLIMITED_REFILL] ?: true
        UserEconomyAndTactics(
            coins = if (unlimited) 999_999_999L else (prefs[Keys.COINS] ?: 999_999_999L),
            goldGp = if (unlimited) 999_999_999L else (prefs[Keys.GOLD_GP] ?: 999_999_999L),
            formation = prefs[Keys.FORMATION]?.let { n -> FormationType.entries.firstOrNull { it.name == n } }
                ?: FormationType.F_4_2_1_3,
            playstyle = prefs[Keys.PLAYSTYLE]?.let { n -> TeamPlaystyle.entries.firstOrNull { it.name == n } }
                ?: TeamPlaystyle.POSSESSION_GAME,
            favoriteTeamId = prefs[Keys.FAVORITE_TEAM_ID] ?: "argentina",
            lastLiveUpdateTimestamp = prefs[Keys.LAST_LIVE_UPDATE_TS] ?: 0L,
            lastLiveUpdateLabel = prefs[Keys.LAST_LIVE_UPDATE_LABEL] ?: "Offline Seeded v26.1"
        )
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.settingsDataStore.edit { prefs ->
            val updated = transform(readSettings(prefs))
            prefs[Keys.CONTROL_TYPE] = updated.controlType.name
            prefs[Keys.CURSOR_CHANGE] = updated.cursorChange.name
            prefs[Keys.BUTTON_OPACITY] = updated.buttonOpacity
            prefs[Keys.BUTTON_SIZE] = updated.buttonSize
            prefs[Keys.DIRECTIONAL_GUIDE] = updated.showDirectionalGuide
            prefs[Keys.MATCH_DURATION] = updated.matchDurationMinutes
            prefs[Keys.DIFFICULTY] = updated.difficulty.name
            prefs[Keys.EXTRA_TIME_PENALTIES] = updated.extraTimeAndPenalties
            prefs[Keys.STADIUM_LIGHTING] = updated.stadiumLighting.name
            prefs[Keys.CAMERA_ANGLE] = updated.cameraAngle.name
            prefs[Keys.GRAPHICS_QUALITY] = updated.graphicsQuality.name
            prefs[Keys.TARGET_FPS] = updated.targetFps
            prefs[Keys.MASTER_VOLUME] = updated.masterVolume
            prefs[Keys.COMMENTARY_VOLUME] = updated.commentaryVolume
            prefs[Keys.CROWD_VOLUME] = updated.crowdVolume
            prefs[Keys.SFX_VOLUME] = updated.sfxVolume
            prefs[Keys.MUSIC_VOLUME] = updated.musicVolume
            prefs[Keys.COMMENTARY_STYLE] = updated.commentaryStyle.name
            prefs[Keys.COMMENTARY_ENABLED] = updated.commentaryEnabled
            prefs[Keys.COMMENTARY_SUBTITLES] = updated.commentarySubtitlesEnabled
            prefs[Keys.UNLIMITED_REFILL] = updated.unlimitedFreeRefill
            prefs[Keys.LIVE_UPDATE_URL] = updated.liveUpdateEndpoint
            if (updated.unlimitedFreeRefill) {
                prefs[Keys.COINS] = 999_999_999L
                prefs[Keys.GOLD_GP] = 999_999_999L
            }
        }
    }

    suspend fun refillCurrencies() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.COINS] = 999_999_999L
            prefs[Keys.GOLD_GP] = 999_999_999L
        }
    }

    suspend fun updateFormation(formation: FormationType) {
        context.settingsDataStore.edit { it[Keys.FORMATION] = formation.name }
    }

    suspend fun updatePlaystyle(playstyle: TeamPlaystyle) {
        context.settingsDataStore.edit { it[Keys.PLAYSTYLE] = playstyle.name }
    }

    suspend fun updateFavoriteTeam(teamId: String) {
        context.settingsDataStore.edit { it[Keys.FAVORITE_TEAM_ID] = teamId }
    }

    suspend fun recordLiveUpdate(timestamp: Long, label: String) {
        context.settingsDataStore.edit {
            it[Keys.LAST_LIVE_UPDATE_TS] = timestamp
            it[Keys.LAST_LIVE_UPDATE_LABEL] = label
        }
    }
}
