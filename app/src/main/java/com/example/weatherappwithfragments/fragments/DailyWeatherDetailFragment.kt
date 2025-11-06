package com.example.weatherappwithfragments.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.weatherappwithfragments.databinding.FragmentDailyWeatherDetailBinding
import com.example.weatherappwithfragments.models.DailyForecast
import com.example.weatherappwithfragments.models.CurrentWeather
import com.example.weatherappwithfragments.api.ApiService
import com.example.weatherappwithfragments.utils.NetworkUtil
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.content.Context
import kotlinx.coroutines.*

class DailyWeatherDetailFragment : Fragment() {

    private var _binding: FragmentDailyWeatherDetailBinding? = null
    private val binding get() = _binding!!
    private var dailyForecast: DailyForecast? = null
    private var cityName: String? = null
    private var locationKey: String? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    companion object {
        private const val ARG_DAILY_FORECAST = "daily_forecast"
        private const val ARG_CITY_NAME = "city_name"
        private const val ARG_LOCATION_KEY = "location_key"
        
        fun newInstance(dailyForecast: DailyForecast, cityName: String, locationKey: String): DailyWeatherDetailFragment {
            val fragment = DailyWeatherDetailFragment()
            val args = Bundle()
            args.putSerializable(ARG_DAILY_FORECAST, dailyForecast)
            args.putString(ARG_CITY_NAME, cityName)
            args.putString(ARG_LOCATION_KEY, locationKey)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            dailyForecast = it.getSerializable(ARG_DAILY_FORECAST) as? DailyForecast
            cityName = it.getString(ARG_CITY_NAME)
            locationKey = it.getString(ARG_LOCATION_KEY)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDailyWeatherDetailBinding.inflate(inflater, container, false)
        
        setupUI()
        displayWeatherDetails()
        loadDetailedWeatherData()
        
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        scope.cancel()
        _binding = null
    }

    private fun setupUI() {
        // Setup back button
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun displayWeatherDetails() {
        val forecast = dailyForecast ?: return
        val city = cityName ?: "Unknown City"
        
        // Set header information
        binding.tvCityName.text = city
        binding.tvDate.text = formatDate(forecast.Date)
        
        // Day weather
        binding.tvDayDescription.text = forecast.Day.IconPhrase
        binding.tvDayTemp.text = "${forecast.Temperature.Maximum.Value.toInt()}°${forecast.Temperature.Maximum.Unit}"
        
        // Night weather
        binding.tvNightDescription.text = forecast.Night.IconPhrase
        binding.tvNightTemp.text = "${forecast.Temperature.Minimum.Value.toInt()}°${forecast.Temperature.Minimum.Unit}"
        
        // Detailed stats
        binding.tvMaxTemp.text = "${forecast.Temperature.Maximum.Value.toInt()}°${forecast.Temperature.Maximum.Unit}"
        binding.tvMinTemp.text = "${forecast.Temperature.Minimum.Value.toInt()}°${forecast.Temperature.Minimum.Unit}"
        
        // Detailed weather data will be loaded separately
        binding.tvWindSpeed.text = "Loading..."
        binding.tvWindDirection.text = "Loading..."
        binding.tvHumidity.text = "Loading..."
        binding.tvUVIndex.text = "Loading..."
        binding.tvVisibility.text = "Loading..."
        binding.tvPressure.text = "Loading..."
        binding.tvCloudCover.text = "Loading..."
        
        // Precipitation information (available in daily forecast)
        val hasPrecipitation = forecast.Day.HasPrecipitation
        if (hasPrecipitation) {
            val precipitationType = forecast.Day.PrecipitationType ?: "Rain"
            val precipitationIntensity = forecast.Day.PrecipitationIntensity ?: "Light"
            binding.tvPrecipitationChance.text = "Expected"
            binding.tvPrecipitationAmount.text = "$precipitationType ($precipitationIntensity)"
        } else {
            binding.tvPrecipitationChance.text = "0%"
            binding.tvPrecipitationAmount.text = "No precipitation"
        }
        
        // Load weather icons
        val dayIconResource = getWeatherIconResource(requireContext(), forecast.Day.Icon)
        binding.ivDayIcon.setImageResource(dayIconResource)
        
        val nightIconResource = getWeatherIconResource(requireContext(), forecast.Night.Icon)
        binding.ivNightIcon.setImageResource(nightIconResource)
        
        // Sunrise and Sunset (not available in daily forecast, show placeholder)
        binding.tvSunrise.text = "N/A"
        binding.tvSunset.text = "N/A"
    }

    private fun formatDate(isoString: String): String {
        return try {
            val parsed = LocalDate.parse(isoString.substring(0, 10))
            parsed.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))
        } catch (e: Exception) {
            isoString
        }
    }

    private fun getWeatherIconResource(context: Context, iconNumber: Int): Int {
        val resourceName = when (iconNumber) {
            1 -> "icon_01sunny"
            2 -> "icon_02mostlysunny"
            3 -> "icon_03partlysunny"
            4 -> "icon_04intermittentclouds"
            5 -> "icon_05hazy"
            6 -> "icon_06mostlycloudy"
            7 -> "icon_07cloudy"
            8 -> "icon_08dreary"
            11 -> "icon_11fog"
            12 -> "icon_12showers"
            13 -> "icon_13mostlycloudyshowers"
            14 -> "icon_14partlysunnyshowers"
            15 -> "icon_15thunderstorms"
            16 -> "icon_16mostlycloudytshow"
            17 -> "icon_17partlysunnytshow"
            18 -> "icon_18rain"
            19 -> "icon_19flurries"
            20 -> "icon_20mostlycloudyflurries"
            21 -> "icon_21partlysunnyflurries"
            22 -> "icon_22snow"
            23 -> "icon_23mostlycloudysnow"
            24 -> "icon_24ice"
            25 -> "icon_25sleet"
            26 -> "icon_26freezingrain"
            29 -> "icon_29rainsnowmix"
            30 -> "icon_30hot"
            31 -> "icon_31cold"
            32 -> "icon_32windy"
            33 -> "icon_33pmclear"
            34 -> "icon_34pmmostlyclear"
            35 -> "icon_35pmpartlycloudy"
            36 -> "icon_36pmintermittentclouds"
            37 -> "icon_37pmhazy"
            38 -> "icon_38pmmostlycloudy"
            39 -> "icon_39pmpartlycloudyshowers"
            40 -> "icon_40pmmostlycloudyshowers"
            41 -> "icon_41pmpartlycloudytshow"
            42 -> "icon_42pmmostlycloudytshow"
            43 -> "icon_43pmmostlylcloudyflurries"
            44 -> "icon_44pmmostlycloudysnow"
            else -> null
        }
        
        return if (resourceName != null) {
            val resourceId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
            if (resourceId != 0) resourceId else com.example.weatherappwithfragments.R.drawable.image
        } else {
            com.example.weatherappwithfragments.R.drawable.image
        }
    }
    
    private fun loadDetailedWeatherData() {
        val key = locationKey ?: return
        val isOnline = NetworkUtil.isNetworkAvailable(requireContext())
        
        if (isOnline) {
            scope.launch {
                try {
                    val result = ApiService.getCurrentConditions(key)
                    result.onSuccess { weatherList ->
                        if (weatherList.isNotEmpty()) {
                            val weather = weatherList[0]
                            updateDetailedWeatherUI(weather)
                        }
                    }.onFailure { error ->
                        // Show error or fallback data
                        updateDetailedWeatherUIWithFallback()
                    }
                } catch (e: Exception) {
                    updateDetailedWeatherUIWithFallback()
                }
            }
        } else {
            updateDetailedWeatherUIWithFallback()
        }
    }
    
    private fun updateDetailedWeatherUI(weather: CurrentWeather) {
        // Wind information
        val windSpeed = weather.Wind?.Speed?.Metric?.Value ?: 0.0
        val windUnit = weather.Wind?.Speed?.Metric?.Unit ?: "km/h"
        binding.tvWindSpeed.text = "${windSpeed.toInt()} $windUnit"
        binding.tvWindDirection.text = weather.Wind?.Direction?.Localized ?: "N/A"
        
        // Humidity
        binding.tvHumidity.text = "${weather.RelativeHumidity}%"
        
        // UV Index
        binding.tvUVIndex.text = weather.UVIndex.toString()
        
        // Visibility
        val visibility = weather.Visibility?.Metric?.Value ?: 0.0
        val visibilityUnit = weather.Visibility?.Metric?.Unit ?: "km"
        binding.tvVisibility.text = "${visibility} $visibilityUnit"
        
        // Pressure
        val pressure = weather.Pressure?.Metric?.Value ?: 0.0
        val pressureUnit = weather.Pressure?.Metric?.Unit ?: "mb"
        binding.tvPressure.text = "${pressure} $pressureUnit"
        
        // Cloud cover
        binding.tvCloudCover.text = "${weather.CloudCover}%"
    }
    
    private fun updateDetailedWeatherUIWithFallback() {
        binding.tvWindSpeed.text = "N/A"
        binding.tvWindDirection.text = "N/A"
        binding.tvHumidity.text = "N/A"
        binding.tvUVIndex.text = "N/A"
        binding.tvVisibility.text = "N/A"
        binding.tvPressure.text = "N/A"
        binding.tvCloudCover.text = "N/A"
    }
}
