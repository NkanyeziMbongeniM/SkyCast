package com.example.weatherappwithfragments.models

// Basic models matching AccuWeather responses (trimmed to used fields)

data class LocationSearchResult(
    val Key: String,
    val LocalizedName: String,
    val AdministrativeArea: AdministrativeArea,
    val Country: Country
)

data class AdministrativeArea(
    val LocalizedName: String
)

data class Country(
    val ID: String,
    val LocalizedName: String
)

data class GeoPositionResult(
    val Key: String,
    val LocalizedName: String
)

data class CurrentWeather(
    val WeatherText: String,
    val Temperature: TemperatureWrapper,
    val RealFeelTemperature: TemperatureWrapper,
    val RelativeHumidity: Int,
    val Wind: WindData? = null,
    val UVIndex: Int? = null,
    val WeatherIcon: Int? = null,
    val Visibility: VisibilityData? = null,
    val Pressure: PressureData? = null,
    val CloudCover: Int? = null
)

data class WindData(
    val Speed: WindSpeed,
    val Direction: WindDirection
)

data class WindSpeed(
    val Metric: WindSpeedValue
)

data class WindSpeedValue(
    val Value: Double,
    val Unit: String
)

data class WindDirection(
    val Degrees: Int,
    val Localized: String
)

data class TemperatureWrapper(
    val Metric: TemperatureValue
)

data class TemperatureValue(
    val Value: Double,
    val Unit: String
)

data class VisibilityData(
    val Metric: VisibilityValue
)

data class VisibilityValue(
    val Value: Double,
    val Unit: String
)

data class PressureData(
    val Metric: PressureValue
)

data class PressureValue(
    val Value: Double,
    val Unit: String
)

data class FiveDayForecastResponse(
    val DailyForecasts: List<DailyForecast>
)

data class DailyForecast(
    val Date: String,
    val Temperature: ForecastTemperature,
    val Day: ForecastIcon,
    val Night: ForecastIcon
) : java.io.Serializable

data class ForecastTemperature(
    val Minimum: TemperatureValue,
    val Maximum: TemperatureValue
) : java.io.Serializable

data class ForecastIcon(
    val Icon: Int,
    val IconPhrase: String,
    val HasPrecipitation: Boolean = false,
    val PrecipitationType: String? = null,
    val PrecipitationIntensity: String? = null
) : java.io.Serializable



