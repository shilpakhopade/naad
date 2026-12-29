package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.NaadLanguage
import com.example.model.NaadThemePalette
import com.example.model.NotationSystem
import com.example.model.SaTonic
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.naadDataStore by preferencesDataStore(name = "naad_preferences")

data class ServerAppConfig(
    val curriculumVersion: Int = 1,
    val featuredRaagId: String = "",
    val announcement: String = "",
    val activeExamTerm: String = "",
    val defaultSaTonic: String = SaTonic.G_SHARP.name,
    val lastSyncedMs: Long = 0L
)

data class NaadUserPreferences(
    val activeRole: UserRole = UserRole.STUDENT,
    val registeredRole: UserRole = UserRole.STUDENT,
    val themePalette: NaadThemePalette = NaadThemePalette.ROYAL_PURPLE_GOLD,
    val language: NaadLanguage = NaadLanguage.EN,
    val showRomanTransliteration: Boolean = false,
    val saTonic: SaTonic = SaTonic.G_SHARP,
    val notationSystem: NotationSystem = NotationSystem.BHATKHANDE,
    val activeStudentId: String = "stu_ananya",
    val activeParentChildId: String = "stu_ananya",
    val lastBackupEpochMs: Long = 0L,
    val selectedLevelFilter: Int? = null,
    val displayName: String = "",
    val serverConfig: ServerAppConfig = ServerAppConfig()
)

class NaadPreferencesStore(private val context: Context) {
    private object Keys {
        val ACTIVE_ROLE = stringPreferencesKey("active_role")
        val REGISTERED_ROLE = stringPreferencesKey("registered_role")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val LANGUAGE = stringPreferencesKey("language")
        val SHOW_ROMAN = booleanPreferencesKey("show_roman")
        val SA_TONIC = stringPreferencesKey("sa_tonic")
        val NOTATION_SYSTEM = stringPreferencesKey("notation_system")
        val ACTIVE_STUDENT_ID = stringPreferencesKey("active_student_id")
        val ACTIVE_PARENT_CHILD_ID = stringPreferencesKey("active_parent_child_id")
        val LAST_BACKUP_MS = longPreferencesKey("last_backup_ms")
        val SELECTED_LEVEL_FILTER = intPreferencesKey("selected_level_filter")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val SERVER_CURRICULUM_VERSION = intPreferencesKey("server_curriculum_version")
        val SERVER_FEATURED_RAAG_ID = stringPreferencesKey("server_featured_raag_id")
        val SERVER_ANNOUNCEMENT = stringPreferencesKey("server_announcement")
        val SERVER_ACTIVE_EXAM_TERM = stringPreferencesKey("server_active_exam_term")
        val SERVER_DEFAULT_SA_TONIC = stringPreferencesKey("server_default_sa_tonic")
        val SERVER_LAST_SYNC_MS = longPreferencesKey("server_last_sync_ms")
        val MIGRATED_ANANYA_VISHARAD_POORNA = booleanPreferencesKey("migrated_ananya_visharad_poorna")
    }

    val preferences: Flow<NaadUserPreferences> = context.naadDataStore.data.map { prefs ->
        val active = UserRole.entries.firstOrNull { it.name == prefs[Keys.ACTIVE_ROLE] }
            ?: UserRole.STUDENT
        val registered = UserRole.entries.firstOrNull { it.name == prefs[Keys.REGISTERED_ROLE] }
            ?: active
        NaadUserPreferences(
            activeRole = active,
            registeredRole = registered,
            themePalette = NaadThemePalette.entries.firstOrNull { it.name == prefs[Keys.THEME_PALETTE] }
                ?: NaadThemePalette.ROYAL_PURPLE_GOLD,
            language = NaadLanguage.fromName(prefs[Keys.LANGUAGE]),
            showRomanTransliteration = prefs[Keys.SHOW_ROMAN] ?: false,
            saTonic = SaTonic.fromName(prefs[Keys.SA_TONIC] ?: SaTonic.G_SHARP.name),
            notationSystem = NotationSystem.fromName(prefs[Keys.NOTATION_SYSTEM]),
            activeStudentId = prefs[Keys.ACTIVE_STUDENT_ID] ?: "stu_ananya",
            activeParentChildId = prefs[Keys.ACTIVE_PARENT_CHILD_ID] ?: "stu_ananya",
            lastBackupEpochMs = prefs[Keys.LAST_BACKUP_MS] ?: 0L,
            selectedLevelFilter = prefs[Keys.SELECTED_LEVEL_FILTER]?.takeIf { it > 0 },
            displayName = prefs[Keys.DISPLAY_NAME].orEmpty(),
            serverConfig = ServerAppConfig(
                curriculumVersion = prefs[Keys.SERVER_CURRICULUM_VERSION] ?: 1,
                featuredRaagId = prefs[Keys.SERVER_FEATURED_RAAG_ID].orEmpty(),
                announcement = prefs[Keys.SERVER_ANNOUNCEMENT].orEmpty(),
                activeExamTerm = prefs[Keys.SERVER_ACTIVE_EXAM_TERM].orEmpty(),
                defaultSaTonic = prefs[Keys.SERVER_DEFAULT_SA_TONIC] ?: SaTonic.G_SHARP.name,
                lastSyncedMs = prefs[Keys.SERVER_LAST_SYNC_MS] ?: 0L
            )
        )
    }

    suspend fun setActiveRole(role: UserRole) {
        context.naadDataStore.edit { it[Keys.ACTIVE_ROLE] = role.name }
    }

    suspend fun setRegisteredRole(role: UserRole) {
        context.naadDataStore.edit {
            it[Keys.REGISTERED_ROLE] = role.name
            it[Keys.ACTIVE_ROLE] = role.name
        }
    }

    suspend fun setThemePalette(palette: NaadThemePalette) {
        context.naadDataStore.edit { it[Keys.THEME_PALETTE] = palette.name }
    }

    suspend fun setLanguage(language: NaadLanguage) {
        context.naadDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setShowRoman(show: Boolean) {
        context.naadDataStore.edit { it[Keys.SHOW_ROMAN] = show }
    }

    suspend fun setSaTonic(tonic: SaTonic) {
        context.naadDataStore.edit { it[Keys.SA_TONIC] = tonic.name }
    }

    suspend fun setNotationSystem(system: NotationSystem) {
        context.naadDataStore.edit { it[Keys.NOTATION_SYSTEM] = system.name }
    }

    suspend fun setActiveStudentId(studentId: String) {
        context.naadDataStore.edit { it[Keys.ACTIVE_STUDENT_ID] = studentId }
    }

    suspend fun setActiveParentChildId(studentId: String) {
        context.naadDataStore.edit { it[Keys.ACTIVE_PARENT_CHILD_ID] = studentId }
    }

    suspend fun setLastBackupEpochMs(epochMs: Long) {
        context.naadDataStore.edit { it[Keys.LAST_BACKUP_MS] = epochMs }
    }

    suspend fun setSelectedLevelFilter(levelOrder: Int?) {
        context.naadDataStore.edit { prefs ->
            if (levelOrder == null || levelOrder <= 0) {
                prefs.remove(Keys.SELECTED_LEVEL_FILTER)
            } else {
                prefs[Keys.SELECTED_LEVEL_FILTER] = levelOrder.coerceIn(1, 7)
            }
        }
    }

    suspend fun setDisplayName(displayName: String) {
        val clean = displayName.trim().take(80)
        context.naadDataStore.edit { prefs ->
            if (clean.isBlank()) {
                prefs.remove(Keys.DISPLAY_NAME)
            } else {
                prefs[Keys.DISPLAY_NAME] = clean
            }
        }
    }

    suspend fun cacheServerConfig(config: ServerAppConfig) {
        context.naadDataStore.edit {
            it[Keys.SERVER_CURRICULUM_VERSION] = config.curriculumVersion
            it[Keys.SERVER_FEATURED_RAAG_ID] = config.featuredRaagId
            it[Keys.SERVER_ANNOUNCEMENT] = config.announcement
            it[Keys.SERVER_ACTIVE_EXAM_TERM] = config.activeExamTerm
            it[Keys.SERVER_DEFAULT_SA_TONIC] = config.defaultSaTonic
            it[Keys.SERVER_LAST_SYNC_MS] = config.lastSyncedMs
        }
    }

    suspend fun setLastCurriculumSyncMs(epochMs: Long) {
        context.naadDataStore.edit { it[Keys.SERVER_LAST_SYNC_MS] = epochMs }
    }

    suspend fun hasMigratedAnanyaToVisharadPoorna(): Boolean =
        context.naadDataStore.data.first()[Keys.MIGRATED_ANANYA_VISHARAD_POORNA] ?: false

    suspend fun markMigratedAnanyaToVisharadPoorna() {
        context.naadDataStore.edit { it[Keys.MIGRATED_ANANYA_VISHARAD_POORNA] = true }
    }
}
