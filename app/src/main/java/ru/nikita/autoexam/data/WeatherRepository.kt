package ru.nikita.autoexam.data

import android.content.Context
import ru.nikita.autoexam.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class DrivingWeather(
    val city: String,
    val country: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val precipitation: Double,
    val windSpeed: Double,
    val weatherCode: Int,
    val observedAt: String
)

class WeatherRepository(context: Context) {
    private val appContext = context.applicationContext
    suspend fun getCurrentWeather(city: String): DrivingWeather = withContext(Dispatchers.IO) {
        require(city.isNotBlank()) { appContext.getString(R.string.txt_vvedite_nazvanie_goroda) }

        val encodedCity = URLEncoder.encode(city.trim(), "UTF-8")
        val geocodingUrl = "https://geocoding-api.open-meteo.com/v1/search" +
            "?name=$encodedCity&count=1&language=ru&format=json"
        val geocoding = getJson(geocodingUrl)
        val location = geocoding.optJSONArray("results")?.optJSONObject(0)
            ?: throw IllegalArgumentException(appContext.getString(R.string.txt_gorod_ne_naiden_proverte_nazvanie_i_poprobuite_esche_raz))

        val latitude = location.getDouble("latitude")
        val longitude = location.getDouble("longitude")
        val cityName = location.optString("name", city.trim())
        val country = location.optString("country", "")
        val forecastUrl = String.format(
            Locale.US,
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=%.4f&longitude=%.4f" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature," +
                "precipitation,weather_code,wind_speed_10m&timezone=auto",
            latitude,
            longitude
        )
        val forecast = getJson(forecastUrl)
        val current = forecast.optJSONObject("current")
            ?: throw IOException(appContext.getString(R.string.txt_servis_ne_vernul_tekuschie_pogodnye_usloviya))

        DrivingWeather(
            city = cityName,
            country = country,
            temperature = current.getDouble("temperature_2m"),
            feelsLike = current.getDouble("apparent_temperature"),
            humidity = current.getInt("relative_humidity_2m"),
            precipitation = current.optDouble("precipitation", 0.0),
            windSpeed = current.optDouble("wind_speed_10m", 0.0),
            weatherCode = current.getInt("weather_code"),
            observedAt = current.optString("time", "")
        )
    }

    private fun getJson(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 12_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("Accept", "application/json")
        try {
            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (statusCode !in 200..299) {
                throw IOException(appContext.getString(R.string.weather_http_error, statusCode))
            }
            return JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }
}
