package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AlarmItem
import com.example.model.ClockSettings
import com.example.model.SavedDesign
import com.example.widget.ClockWidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.clockDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_analog_clock_prefs")

class ClockPreferencesRepository(private val context: Context) {

    private val keySettings = stringPreferencesKey("clock_settings_json")
    private val keySavedDesigns = stringPreferencesKey("saved_designs_json")
    private val keyAlarms = stringPreferencesKey("alarms_json")

    val settingsFlow: Flow<ClockSettings> = context.clockDataStore.data.map { prefs ->
        ClockSettings.fromJson(prefs[keySettings])
    }

    val savedDesignsFlow: Flow<List<SavedDesign>> = context.clockDataStore.data.map { prefs ->
        SavedDesign.listFromJson(prefs[keySavedDesigns])
    }

    val alarmsFlow: Flow<List<AlarmItem>> = context.clockDataStore.data.map { prefs ->
        AlarmItem.listFromJson(prefs[keyAlarms])
    }

    suspend fun getSettingsSnapshot(): ClockSettings = settingsFlow.first()

    suspend fun getAlarmsSnapshot(): List<AlarmItem> = alarmsFlow.first()

    suspend fun updateSettings(transform: (ClockSettings) -> ClockSettings) {
        context.clockDataStore.edit { prefs ->
            val current = ClockSettings.fromJson(prefs[keySettings])
            val updated = transform(current)
            prefs[keySettings] = updated.toJson().toString()
        }
        ClockWidgetUpdater.updateAllWidgets(context)
    }

    suspend fun replaceSettings(settings: ClockSettings) {
        context.clockDataStore.edit { prefs ->
            prefs[keySettings] = settings.toJson().toString()
        }
        ClockWidgetUpdater.updateAllWidgets(context)
    }

    suspend fun saveDesigns(designs: List<SavedDesign>) {
        context.clockDataStore.edit { prefs ->
            prefs[keySavedDesigns] = SavedDesign.listToJson(designs)
        }
    }

    suspend fun saveAlarms(alarms: List<AlarmItem>) {
        context.clockDataStore.edit { prefs ->
            prefs[keyAlarms] = AlarmItem.listToJson(alarms)
        }
    }
}
