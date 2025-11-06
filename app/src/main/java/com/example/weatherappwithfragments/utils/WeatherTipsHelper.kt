package com.example.weatherappwithfragments.utils

import com.example.weatherappwithfragments.models.CurrentWeather

object WeatherTipsHelper {
    
    fun generateWeatherTip(currentWeather: CurrentWeather?): String {
        if (currentWeather == null) {
            return "Welcome to SkyCast! Check the weather to get personalized tips."
        }
        
        val temperature = currentWeather.Temperature.Metric.Value
        val humidity = currentWeather.RelativeHumidity
        val weatherText = currentWeather.WeatherText.lowercase()
        val windSpeed = currentWeather.Wind?.Speed?.Metric?.Value ?: 0.0
        val uvIndex = currentWeather.UVIndex ?: 0
        
        // Temperature-based tips
        when {
            temperature > 30 -> return "🌡️ It's hot outside! Stay hydrated and avoid prolonged sun exposure."
            temperature < 5 -> return "🧥 Bundle up! It's quite cold. Wear warm layers and stay cozy."
            temperature < 10 -> return "🧣 Chilly weather ahead! Don't forget your jacket."
        }
        
        // Weather condition tips
        when {
            weatherText.contains("rain") || weatherText.contains("shower") -> 
                return "☔ Rain expected! Don't forget your umbrella and waterproof gear."
            
            weatherText.contains("storm") || weatherText.contains("thunder") -> 
                return "⛈️ Stormy conditions! Stay indoors if possible and avoid outdoor activities."
            
            weatherText.contains("snow") || weatherText.contains("blizzard") -> 
                return "❄️ Snow is falling! Drive carefully and dress warmly."
            
            weatherText.contains("fog") || weatherText.contains("mist") -> 
                return "🌫️ Foggy conditions! Drive slowly and use your headlights."
            
            weatherText.contains("wind") && windSpeed > 20 -> 
                return "💨 Very windy! Secure loose objects and be cautious outdoors."
            
            weatherText.contains("wind") && windSpeed > 10 -> 
                return "🌬️ Windy day ahead! Consider this when planning outdoor activities."
            
            weatherText.contains("clear") || weatherText.contains("sunny") -> 
                return "☀️ Beautiful clear day! Perfect weather for outdoor activities."
            
            weatherText.contains("cloud") -> 
                return "☁️ Cloudy skies today. Still great weather for most activities!"
        }
        
        // UV Index tips
        when {
            uvIndex >= 8 -> return "☀️ High UV levels! Wear sunscreen, a hat, and seek shade."
            uvIndex >= 6 -> return "🌞 Moderate UV levels. Sunscreen recommended for outdoor activities."
            uvIndex >= 3 -> return "☀️ Low UV levels. You can enjoy outdoor activities safely."
        }
        
        // Humidity tips
        when {
            humidity > 80 -> return "💧 High humidity! Stay hydrated and take breaks in air-conditioned areas."
            humidity < 30 -> return "🏜️ Low humidity! Keep your skin moisturized and drink plenty of water."
        }
        
        // Default tip
        return "🌤️ Check SkyCast regularly for the most accurate weather updates!"
    }
    
    fun getWeatherEmoji(weatherText: String): String {
        val text = weatherText.lowercase()
        return when {
            text.contains("sun") || text.contains("clear") -> "☀️"
            text.contains("cloud") -> "☁️"
            text.contains("rain") || text.contains("shower") -> "🌧️"
            text.contains("storm") || text.contains("thunder") -> "⛈️"
            text.contains("snow") -> "❄️"
            text.contains("fog") || text.contains("mist") -> "🌫️"
            text.contains("wind") -> "💨"
            else -> "🌤️"
        }
    }
    
    fun getTemperatureAdvice(temperature: Double): String {
        return when {
            temperature > 35 -> "Extreme heat - stay indoors"
            temperature > 30 -> "Very hot - stay hydrated"
            temperature > 25 -> "Warm weather"
            temperature > 15 -> "Pleasant weather"
            temperature > 5 -> "Cool weather"
            temperature > 0 -> "Cold weather"
            else -> "Very cold - dress warmly"
        }
    }
}
