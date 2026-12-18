package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SaveData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.starfallDataStore: DataStore<Preferences> by preferencesDataStore(name = "starfall_prefs")

class StarfallRepository(private val context: Context) {
    private val saveKey = stringPreferencesKey("starfall_save_json")

    val saveFlow: Flow<SaveData> = context.starfallDataStore.data.map { prefs ->
        SaveCodec.parseLocalJson(prefs[saveKey].orEmpty())
    }

    suspend fun persist(saveData: SaveData) {
        val json = SaveCodec.saveDataToJson(saveData).toString()
        context.starfallDataStore.edit { prefs ->
            prefs[saveKey] = json
        }
    }
}
