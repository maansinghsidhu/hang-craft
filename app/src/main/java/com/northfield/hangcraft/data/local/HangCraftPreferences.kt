package com.northfield.hangcraft.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.hangcraft.domain.MeasurementUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.hangCraftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hangcraft_studio_prefs",
)

data class StudioPreferences(
    val activeWallId: String = "wall-living-triptych",
    val unit: MeasurementUnit = MeasurementUnit.INCHES,
    val dynamicColorEnabled: Boolean = false,
    val calibratedPixelsPerInch: Double = 14.0,
    val debugProPreview: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
)

class HangCraftPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_WALL_ID = stringPreferencesKey("active_wall_id")
        val UNIT = stringPreferencesKey("measurement_unit")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val CALIBRATED_PPI = doublePreferencesKey("calibrated_ppi")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_CLOUD_SYNC = longPreferencesKey("last_cloud_sync")
    }

    val preferencesFlow: Flow<StudioPreferences> = context.hangCraftDataStore.data.map { prefs ->
        val unit = runCatching {
            MeasurementUnit.valueOf(prefs[Keys.UNIT] ?: MeasurementUnit.INCHES.name)
        }.getOrDefault(MeasurementUnit.INCHES)
        StudioPreferences(
            activeWallId = prefs[Keys.ACTIVE_WALL_ID] ?: "wall-living-triptych",
            unit = unit,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            calibratedPixelsPerInch = prefs[Keys.CALIBRATED_PPI] ?: 14.0,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            lastCloudSyncEpochMs = prefs[Keys.LAST_CLOUD_SYNC] ?: 0L,
        )
    }

    suspend fun snapshot(): StudioPreferences =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setActiveWallId(wallId: String) {
        withContext(Dispatchers.IO) {
            context.hangCraftDataStore.edit { it[Keys.ACTIVE_WALL_ID] = wallId }
        }
    }

    suspend fun setMeasurementUnit(unit: MeasurementUnit) {
        withContext(Dispatchers.IO) {
            context.hangCraftDataStore.edit { it[Keys.UNIT] = unit.name }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.hangCraftDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setCalibratedPixelsPerInch(ppi: Double) {
        withContext(Dispatchers.IO) {
            context.hangCraftDataStore.edit { it[Keys.CALIBRATED_PPI] = ppi.coerceIn(2.0, 400.0) }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.hangCraftDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setLastCloudSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.hangCraftDataStore.edit { it[Keys.LAST_CLOUD_SYNC] = epochMs }
        }
    }
}
