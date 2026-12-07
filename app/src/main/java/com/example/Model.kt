package com.example

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Place(
    val name: String,
    val lat: Double,
    val lon: Double
)

@Serializable
data class ForecastResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("timezone") val timezone: String? = null,
    @SerialName("elevation") val elevation: Double? = null,
    @SerialName("hourly_units") val hourlyUnits: Map<String, String>? = null,
    val hourly: HourlyData? = null,
    @SerialName("daily_units") val dailyUnits: Map<String, String>? = null,
    val daily: DailyData? = null
)

@Serializable
data class HourlyData(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature2m: List<Double>? = null,
    val precipitation: List<Double>? = null,
    @SerialName("wind_speed_10m") val windSpeed10m: List<Double>? = null,
    @SerialName("cloud_cover") val cloudCover: List<Double>? = null,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: List<Double>? = null
)

@Serializable
data class DailyData(
    val time: List<String>,
    @SerialName("precipitation_sum") val precipitationSum: List<Double>? = null,
    @SerialName("temperature_2m_max") val temperature2mMax: List<Double>? = null,
    @SerialName("temperature_2m_min") val temperature2mMin: List<Double>? = null,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Double>? = null,
    @SerialName("wind_speed_10m_max") val windSpeed10mMax: List<Double>? = null
)
