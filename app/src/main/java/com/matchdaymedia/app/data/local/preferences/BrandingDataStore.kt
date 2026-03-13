package com.matchdaymedia.app.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.BrandingConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.brandingStore by preferencesDataStore(name = "branding_preferences")

class BrandingDataStore(private val context: Context) {
    val brandingFlow: Flow<BrandingConfig> = context.brandingStore.data.map { prefs ->
        BrandingConfig(
            clubId = prefs[KEY_CLUB_ID] ?: "primary",
            clubName = prefs[KEY_CLUB_NAME] ?: "St Peter's",
            primaryColor = prefs[KEY_PRIMARY_COLOR] ?: 0xFF144A86,
            secondaryColor = prefs[KEY_SECONDARY_COLOR] ?: 0xFFE5E9F0,
            accentColor = prefs[KEY_ACCENT_COLOR] ?: 0xFFE43F5A,
            clubBadgeUri = prefs[KEY_BADGE_URI],
            defaultSponsorName = prefs[KEY_SPONSOR] ?: "Matchday Sponsor",
            defaultExportAspect = enumValueOrDefault(
                prefs[KEY_EXPORT_ASPECT] ?: AspectRatioType.SQUARE.name,
                AspectRatioType.SQUARE,
            ),
            defaultStorageFolderUri = prefs[KEY_STORAGE_URI],
            socialHandle = prefs[KEY_SOCIAL_HANDLE],
        )
    }

    suspend fun update(config: BrandingConfig) {
        context.brandingStore.edit { prefs ->
            prefs[KEY_CLUB_ID] = config.clubId
            prefs[KEY_CLUB_NAME] = config.clubName
            prefs[KEY_PRIMARY_COLOR] = config.primaryColor
            prefs[KEY_SECONDARY_COLOR] = config.secondaryColor
            prefs[KEY_ACCENT_COLOR] = config.accentColor
            setNullable(prefs, KEY_BADGE_URI, config.clubBadgeUri)
            prefs[KEY_SPONSOR] = config.defaultSponsorName
            prefs[KEY_EXPORT_ASPECT] = config.defaultExportAspect.name
            setNullable(prefs, KEY_STORAGE_URI, config.defaultStorageFolderUri)
            setNullable(prefs, KEY_SOCIAL_HANDLE, config.socialHandle)
        }
    }

    private fun setNullable(
        prefs: MutablePreferences,
        key: Preferences.Key<String>,
        value: String?,
    ) {
        if (value == null) {
            prefs.remove(key)
        } else {
            prefs[key] = value
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, default: T): T {
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }

    private companion object {
        val KEY_CLUB_ID = stringPreferencesKey("club_id")
        val KEY_CLUB_NAME = stringPreferencesKey("club_name")
        val KEY_PRIMARY_COLOR = longPreferencesKey("primary_color")
        val KEY_SECONDARY_COLOR = longPreferencesKey("secondary_color")
        val KEY_ACCENT_COLOR = longPreferencesKey("accent_color")
        val KEY_BADGE_URI = stringPreferencesKey("badge_uri")
        val KEY_SPONSOR = stringPreferencesKey("sponsor")
        val KEY_EXPORT_ASPECT = stringPreferencesKey("export_aspect")
        val KEY_STORAGE_URI = stringPreferencesKey("storage_uri")
        val KEY_SOCIAL_HANDLE = stringPreferencesKey("social_handle")
    }
}
