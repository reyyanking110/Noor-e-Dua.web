package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.localization.AppLanguage
import com.example.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_e_dua_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val translationLanguage: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val arabicFontSizeSp: Float = 26f,
    val translationFontSizeSp: Float = 15.5f,
    val hijriAdjustmentDays: Int = 0,
    val lastQuranSurahId: Int = 1,
    val lastQuranAyahNumber: Int = 1,
    val lastAudioId: String = "",
    val lastAudioTitle: String = "",
    val lastAudioPositionMs: Long = 0L,
    val profilePhotoPath: String? = null,
    val tasbihCount: Int = 0,
    val tasbihPhase: Int = 0,
    val reminderOccasionKeys: Set<String> = emptySet()
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val TRANSLATION_LANGUAGE = stringPreferencesKey("translation_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_FONT_SIZE = floatPreferencesKey("translation_font_size")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment_days")
        val LAST_QURAN_SURAH = intPreferencesKey("last_quran_surah")
        val LAST_QURAN_AYAH = intPreferencesKey("last_quran_ayah")
        val LAST_AUDIO_ID = stringPreferencesKey("last_audio_id")
        val LAST_AUDIO_TITLE = stringPreferencesKey("last_audio_title")
        val LAST_AUDIO_POS = longPreferencesKey("last_audio_pos")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_PHASE = intPreferencesKey("tasbih_phase")
        val REMINDER_KEYS = stringSetPreferencesKey("reminder_occasion_keys")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
            translationLanguage = AppLanguage.fromCode(prefs[Keys.TRANSLATION_LANGUAGE]),
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            arabicFontSizeSp = (prefs[Keys.ARABIC_FONT_SIZE] ?: 26f).coerceIn(18f, 42f),
            translationFontSizeSp = (prefs[Keys.TRANSLATION_FONT_SIZE] ?: 15.5f).coerceIn(12f, 24f),
            hijriAdjustmentDays = (prefs[Keys.HIJRI_ADJUSTMENT] ?: 0).coerceIn(-2, 2),
            lastQuranSurahId = (prefs[Keys.LAST_QURAN_SURAH] ?: 1).coerceIn(1, 114),
            lastQuranAyahNumber = (prefs[Keys.LAST_QURAN_AYAH] ?: 1).coerceAtLeast(1),
            lastAudioId = prefs[Keys.LAST_AUDIO_ID] ?: "",
            lastAudioTitle = prefs[Keys.LAST_AUDIO_TITLE] ?: "",
            lastAudioPositionMs = prefs[Keys.LAST_AUDIO_POS] ?: 0L,
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH],
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihPhase = prefs[Keys.TASBIH_PHASE] ?: 0,
            reminderOccasionKeys = prefs[Keys.REMINDER_KEYS] ?: emptySet()
        )
    }

    suspend fun completeOnboarding(language: AppLanguage, themeMode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.APP_LANGUAGE] = language.code
            prefs[Keys.TRANSLATION_LANGUAGE] = language.code
            prefs[Keys.THEME_MODE] = themeMode.key
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setTranslationLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.TRANSLATION_LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 42f) }
    }

    suspend fun setTranslationFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.TRANSLATION_FONT_SIZE] = sizeSp.coerceIn(12f, 24f) }
    }

    suspend fun setHijriAdjustmentDays(days: Int) {
        context.dataStore.edit { it[Keys.HIJRI_ADJUSTMENT] = days.coerceIn(-2, 2) }
    }

    suspend fun saveLastQuranPosition(surahId: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_QURAN_SURAH] = surahId
            it[Keys.LAST_QURAN_AYAH] = ayahNumber
        }
    }

    suspend fun saveLastAudioPlayback(audioId: String, title: String, positionMs: Long) {
        context.dataStore.edit {
            it[Keys.LAST_AUDIO_ID] = audioId
            it[Keys.LAST_AUDIO_TITLE] = title
            it[Keys.LAST_AUDIO_POS] = positionMs
        }
    }

    suspend fun setProfilePhotoPath(path: String?) {
        context.dataStore.edit {
            if (path == null) it.remove(Keys.PROFILE_PHOTO_PATH)
            else it[Keys.PROFILE_PHOTO_PATH] = path
        }
    }

    suspend fun saveTasbihProgress(count: Int, phase: Int) {
        context.dataStore.edit {
            it[Keys.TASBIH_COUNT] = count
            it[Keys.TASBIH_PHASE] = phase
        }
    }

    suspend fun toggleOccasionReminder(key: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.REMINDER_KEYS] ?: emptySet()
            prefs[Keys.REMINDER_KEYS] = if (key in current) current - key else current + key
        }
    }
}
