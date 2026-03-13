package com.matchdaymedia.app.data.config

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class ClubConfig(
    val clubName: String,
    val fixturesUrl: String,
    val resultsUrl: String,
    val badgeUri: String?,
    val primaryColor: String,
    val secondaryColor: String,
)

interface ClubConfigRepository {
    fun observeClubConfig(): Flow<ClubConfig>
    suspend fun getClubConfig(): ClubConfig
    suspend fun saveClubConfig(config: ClubConfig)
}

private val Context.clubConfigStore by preferencesDataStore(name = "club_setup_preferences")

@Singleton
class DataStoreClubConfigRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : ClubConfigRepository {

    override fun observeClubConfig(): Flow<ClubConfig> {
        return context.clubConfigStore.data.map { prefs ->
            val legacyUrl = prefs[KEY_WOSFL_URL] ?: ""
            ClubConfig(
                clubName = prefs[KEY_CLUB_NAME] ?: "St Peter's",
                fixturesUrl = prefs[KEY_FIXTURES_URL] ?: legacyUrl,
                resultsUrl = prefs[KEY_RESULTS_URL] ?: "",
                badgeUri = prefs[KEY_BADGE_URI],
                primaryColor = prefs[KEY_PRIMARY_COLOR] ?: "#144A86",
                secondaryColor = prefs[KEY_SECONDARY_COLOR] ?: "#E5E9F0",
            )
        }
    }

    override suspend fun getClubConfig(): ClubConfig {
        return observeClubConfig().first()
    }

    override suspend fun saveClubConfig(config: ClubConfig) {
        context.clubConfigStore.edit { prefs ->
            prefs[KEY_CLUB_NAME] = config.clubName
            prefs[KEY_FIXTURES_URL] = config.fixturesUrl
            prefs[KEY_RESULTS_URL] = config.resultsUrl
            // Backward-compatible key used by previous builds.
            prefs[KEY_WOSFL_URL] = config.fixturesUrl
            setNullable(prefs, KEY_BADGE_URI, config.badgeUri)
            prefs[KEY_PRIMARY_COLOR] = config.primaryColor
            prefs[KEY_SECONDARY_COLOR] = config.secondaryColor
        }
    }

    private fun setNullable(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        key: Preferences.Key<String>,
        value: String?,
    ) {
        if (value == null) {
            prefs.remove(key)
        } else {
            prefs[key] = value
        }
    }

    private companion object {
        val KEY_CLUB_NAME = stringPreferencesKey("club_name")
        val KEY_FIXTURES_URL = stringPreferencesKey("fixtures_url")
        val KEY_RESULTS_URL = stringPreferencesKey("results_url")
        val KEY_WOSFL_URL = stringPreferencesKey("wosfl_url")
        val KEY_BADGE_URI = stringPreferencesKey("badge_uri")
        val KEY_PRIMARY_COLOR = stringPreferencesKey("primary_color")
        val KEY_SECONDARY_COLOR = stringPreferencesKey("secondary_color")
    }
}
