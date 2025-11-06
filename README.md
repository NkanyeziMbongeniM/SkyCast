# Weather App with Fragments

A comprehensive Android weather application that provides current weather conditions and 5-day forecasts using AccuWeather API.

## 🌟 Features

### ✅ Implemented Features

#### 1. **One-Day Weather Fragment** 
- ✅ Fully functional current weather display
- ✅ City search with real-time API integration
- ✅ Beautiful weather card UI with temperature, description, feels like, and humidity
- ✅ Search bar with keyboard action support
- ✅ Loading states and error handling

#### 2. **Five-Day Weather Fragment**
- ✅ 5-day weather forecast display
- ✅ Interactive city search with autocomplete
- ✅ Pull-to-refresh functionality
- ✅ Enhanced weather item cards with formatted dates
- ✅ Weather icons based on conditions

#### 3. **Home Fragment Navigation**
- ✅ Working navigation buttons
- ✅ "View Today's Forecast" button navigates to OneDayWeatherFragment
- ✅ "View 5-Day Forecast" button navigates to FiveDayWeatherFragment
- ✅ Location-based weather button

#### 4. **Search Functionality**
- ✅ Real-time city search with AccuWeather API
- ✅ Autocomplete suggestions
- ✅ Search by typing or dropdown selection
- ✅ Error handling for invalid cities

#### 5. **Location Services**
- ✅ GPS-based current location weather
- ✅ Location permissions handling
- ✅ Reverse geocoding to get location key from coordinates

#### 6. **Enhanced UI/UX**
- ✅ Modern Material Design components
- ✅ Swipe-to-refresh functionality
- ✅ Loading indicators and progress bars
- ✅ Error messages and user feedback
- ✅ Weather icons for different conditions
- ✅ Responsive layouts

## 🛠️ Technical Improvements

### Data Models
- Created comprehensive data models for current weather (`CurrentWeather.kt`)
- Location search models (`LocationSearchResult.kt`)
- Extended existing forecast models

### Weather Icons
- Added vector drawable weather icons:
  - `stormy.xml` - Thunderstorms
  - `snowy.xml` - Snow conditions  
  - `foggy.xml` - Fog and mist
  - `windy.xml` - Windy conditions
  - `partly_cloudy.xml` - Partly cloudy
  - `rainy_icon.xml` - Rainy weather

### Utility Classes
- `LocationHelper.kt` - GPS and location permissions management
- Enhanced `NetworkUtil.kt` for API calls

### Fragment Enhancements
- **OneDayWeatherFragment**: Complete rewrite with search and display functionality
- **FiveDayWeatherFragment**: Added search, refresh, and location support
- **HomeFragment**: Added navigation logic and location weather button

## 🌐 API Integration

### AccuWeather API Endpoints Used:
1. **Location Search**: `/locations/v1/cities/search`
2. **Current Weather**: `/currentconditions/v1/{locationKey}`
3. **5-Day Forecast**: `/forecasts/v1/daily/5day/{locationKey}`
4. **Reverse Geocoding**: `/locations/v1/cities/geoposition/search`

## 📱 User Interface

### Home Screen
- Welcome message and feature overview
- Three main action buttons
- Features list for user awareness

### One-Day Weather
- City search input with Material Design
- Weather card with current conditions
- Temperature, description, feels-like, humidity
- Error states and loading indicators

### Five-Day Forecast
- City search with autocomplete
- Swipe-to-refresh capability
- Weather cards with formatted dates
- Weather condition icons

## 🔒 Permissions
- `INTERNET` - For API calls
- `ACCESS_FINE_LOCATION` - For GPS location
- `ACCESS_COARSE_LOCATION` - For network location

## 📋 Usage Instructions

1. **Search Weather by City:**
   - Open any weather fragment
   - Type city name in search bar
   - Select from autocomplete suggestions or press search

2. **Get Current Location Weather:**
   - Press "📍 Weather at My Location" on home screen
   - Grant location permissions when prompted
   - View weather for your current location

3. **Refresh Weather Data:**
   - Pull down on the 5-day forecast list to refresh
   - Or use search to get updated data

4. **Navigate Between Screens:**
   - Use bottom navigation to switch between Home, 1-Day, and 5-Day
   - Use buttons on home screen for direct navigation

## 🎨 Design Features

- **Color Scheme**: Blue-based theme with white accents
- **Icons**: Weather-specific vector icons
- **Typography**: Material Design text styles
- **Layout**: Responsive design for different screen sizes
- **Animations**: Loading states and transitions

## 🚀 Additional Features Added

1. **Pull-to-refresh** functionality in 5-day forecast
2. **Location-based weather** with GPS integration
3. **Auto-complete search** with debounced API calls
4. **Weather condition icons** that change based on weather
5. **Formatted date display** in forecast items
6. **Enhanced error handling** with user-friendly messages
7. **Loading states** for better user experience
8. **Feature overview** on home screen

## 🔧 Architecture

- **MVVM Pattern** with data models
- **Fragment-based navigation** 
- **Coroutines** for asynchronous operations
- **Material Design Components**
- **RESTful API integration** with JSON parsing

## 📝 Code Quality

- Proper error handling throughout the app
- Clean separation of concerns
- Reusable utility classes
- Consistent coding style
- Comprehensive documentation

---

**Note**: Make sure you have a valid AccuWeather API key in `apikey.properties` for the app to function properly. The app uses real weather data and requires an internet connection. 