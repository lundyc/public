package com.matchdaymedia.app.data.config

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class CompetitionSeasonConfig(
    val id: String = UUID.randomUUID().toString(),
    val competitionName: String,
    val season: String,
    val standingsUrl: String,
    val isActive: Boolean = false,
)

interface CompetitionConfigRepository {
    fun observeConfigs(): Flow<List<CompetitionSeasonConfig>>
    suspend fun getConfigs(): List<CompetitionSeasonConfig>
    suspend fun getActiveConfig(): CompetitionSeasonConfig?
    suspend fun saveConfig(config: CompetitionSeasonConfig)
    suspend fun removeConfig(configId: String)
    suspend fun setActive(configId: String)
}

private val Context.competitionStore by preferencesDataStore(name = "competition_config_store")

@Singleton
class DataStoreCompetitionConfigRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : CompetitionConfigRepository {

    override fun observeConfigs(): Flow<List<CompetitionSeasonConfig>> {
        return context.competitionStore.data.map { prefs ->
            decode(prefs[KEY_CONFIGS_JSON].orEmpty())
        }
    }

    override suspend fun getConfigs(): List<CompetitionSeasonConfig> {
        return observeConfigs().first()
    }

    override suspend fun getActiveConfig(): CompetitionSeasonConfig? {
        return getConfigs().firstOrNull { it.isActive } ?: getConfigs().firstOrNull()
    }

    override suspend fun saveConfig(config: CompetitionSeasonConfig) {
        val existing = getConfigs().toMutableList()
        val index = existing.indexOfFirst { it.id == config.id }
        if (index >= 0) {
            existing[index] = config
        } else {
            existing += if (existing.isEmpty()) config.copy(isActive = true) else config
        }
        persist(existing)
    }

    override suspend fun removeConfig(configId: String) {
        val filtered = getConfigs().filterNot { it.id == configId }
        val normalized = if (filtered.none { it.isActive } && filtered.isNotEmpty()) {
            filtered.mapIndexed { index, item -> item.copy(isActive = index == 0) }
        } else {
            filtered
        }
        persist(normalized)
    }

    override suspend fun setActive(configId: String) {
        val updated = getConfigs().map { it.copy(isActive = it.id == configId) }
        persist(updated)
    }

    private suspend fun persist(configs: List<CompetitionSeasonConfig>) {
        context.competitionStore.edit { prefs ->
            prefs[KEY_CONFIGS_JSON] = encode(configs)
        }
    }

    private fun encode(configs: List<CompetitionSeasonConfig>): String {
        val array = JSONArray()
        configs.forEach { config ->
            array.put(
                JSONObject().apply {
                    put("id", config.id)
                    put("competitionName", config.competitionName)
                    put("season", config.season)
                    put("standingsUrl", config.standingsUrl)
                    put("isActive", config.isActive)
                },
            )
        }
        return array.toString()
    }

    private fun decode(raw: String): List<CompetitionSeasonConfig> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        CompetitionSeasonConfig(
                            id = item.optString("id", UUID.randomUUID().toString()),
                            competitionName = item.optString("competitionName"),
                            season = item.optString("season"),
                            standingsUrl = item.optString("standingsUrl"),
                            isActive = item.optBoolean("isActive", false),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        val KEY_CONFIGS_JSON = stringPreferencesKey("competition_configs_json")
    }
}

