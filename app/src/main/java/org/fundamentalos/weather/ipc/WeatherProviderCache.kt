/*
 * SPDX-FileCopyrightText: FundamentalOS
 */

package org.fundamentalos.weather.ipc

import android.content.Context
import androidx.core.content.edit
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The scalar weather values behind the IPC snapshot, persisted so that a fresh bind can answer
 * getCurrent() without waiting for a refresh. The system Parcelables (Icon, PendingIntent) are not
 * stored: they are rebuilt from [conditionCode] and the app package when a snapshot is handed out.
 */
@Serializable
data class CachedWeather(
    val temperature: Double,
    val useCelsius: Boolean,
    val wmoCode: Int,
    val isDay: Boolean,
    val description: String,
    val conditionCode: String,
    val locationName: String?,
    val observationTimeMillis: Long,
    val validUntilMillis: Long,
    // Today's range for the lock screen; null before a forecast is fetched. The day is there because a
    // cached range is wrong after midnight.
    val todayTempMaxCelsius: Int? = null,
    val todayTempMinCelsius: Int? = null,
    val todayEpochDay: Long? = null,
    val todayTimeZone: String? = null,
    // When rain or snow starts within the next two hours; null if it does not, already has, or is not known.
    val precipitationStartsAtMillis: Long? = null,
    val precipitationIsSnow: Boolean = false,
    // Tomorrow's forecast for the weather-clock at-a-glance; null before a forecast is fetched.
    val tomorrowTempMaxCelsius: Int? = null,
    val tomorrowTempMinCelsius: Int? = null,
    val tomorrowConditionCode: String? = null,
    val tomorrowDescription: String? = null,
)

/** Persists the latest [CachedWeather] in its own shared-preferences file, as JSON. */
class WeatherProviderCache(context: Context) {
    private val preferences =
        context.applicationContext.getSharedPreferences("weather_ipc_cache", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun load(): CachedWeather? {
        val stored = preferences.getString(KeyLatest, null) ?: return null
        return runCatching { json.decodeFromString<CachedWeather>(stored) }.getOrNull()
    }

    fun save(value: CachedWeather) {
        preferences.edit { putString(KeyLatest, json.encodeToString(value)) }
    }

    private companion object {
        const val KeyLatest = "latest"
    }
}
