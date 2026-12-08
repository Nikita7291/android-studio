package ru.nikita.autoexam

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.nikita.autoexam.data.DrivingWeather
import ru.nikita.autoexam.data.WeatherRepository
import kotlin.math.roundToInt

private val WeatherBlue = Color(0xFF315CE8)
private val WeatherMuted = Color(0xFF68748C)
private val WeatherSoftGreen = Color(0xFFE8F6EF)
private val WeatherSoftOrange = Color(0xFFFFF2E2)

@Composable
internal fun WeatherScreen() {
    var city by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf<DrivingWeather?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val repository = remember { WeatherRepository() }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ПОГОДА ДЛЯ ПОЕЗДКИ", color = WeatherBlue, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text("Проверьте условия перед занятием", color = MaterialTheme.colorScheme.onSurface,
            fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
        Text("Укажите город, чтобы получить текущую погоду и рекомендации для водителя.",
            color = WeatherMuted, fontSize = 14.sp, lineHeight = 20.sp)

        OutlinedTextField(
            value = city,
            onValueChange = { city = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Город") },
            placeholder = { Text("Например, Орёл") },
            singleLine = true,
            enabled = !isLoading
        )
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    errorMessage = null
                    try {
                        weather = repository.getCurrentWeather(city)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        errorMessage = error.message
                            ?: "Не удалось загрузить погоду. Проверьте подключение к интернету."
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && city.isNotBlank(),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.height(20.dp),
                    color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Загрузить погоду")
            }
        }

        if (errorMessage != null) {
            Card(colors = CardDefaults.cardColors(containerColor = WeatherSoftOrange),
                shape = RoundedCornerShape(18.dp)) {
                Text(errorMessage.orEmpty(), modifier = Modifier.padding(16.dp),
                    color = Color(0xFF8A4B08), fontSize = 14.sp, lineHeight = 20.sp)
            }
        }

        weather?.let { WeatherResultCard(it) }
        Spacer(Modifier.height(8.dp))
        Text(
            "Данные предоставляются Open-Meteo. Прогноз является справочной информацией и не заменяет оценку реальной дорожной обстановки.",
            color = WeatherMuted, fontSize = 12.sp, lineHeight = 17.sp
        )
    }
}

@Composable
private fun WeatherResultCard(weather: DrivingWeather) {
    val advice = when {
        weather.weatherCode in 95..99 ->
            "Гроза: по возможности перенесите поездку и следите за официальными предупреждениями."
        weather.weatherCode in 45..48 ->
            "Туман: снизьте скорость, увеличьте дистанцию и учитывайте ограниченную видимость."
        weather.weatherCode in 51..86 || weather.precipitation >= 0.1 ->
            "Осадки: двигайтесь плавно, увеличьте дистанцию и избегайте резких манёвров."
        weather.windSpeed >= 40.0 ->
            "Сильный ветер: крепче держите руль и будьте внимательны на открытых участках дороги."
        else ->
            "По текущим погодным данным выраженных осадков не наблюдается. Перед выездом оцените обстановку на дороге."
    }
    val warning = weather.weatherCode in 45..99 ||
        weather.precipitation >= 0.1 || weather.windSpeed >= 40.0
    Card(modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(listOf(weather.city, weather.country).filter { it.isNotBlank() }.joinToString(", "),
                color = MaterialTheme.colorScheme.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("${weather.temperature.roundToInt()}°", color = WeatherBlue,
                    fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(weather.weatherCode.toWeatherDescription(), fontWeight = FontWeight.SemiBold)
                    Text("Ощущается как ${weather.feelsLike.roundToInt()}°",
                        color = WeatherMuted, fontSize = 13.sp)
                }
            }
            WeatherMetric("Влажность", "${weather.humidity}%")
            WeatherMetric("Осадки", String.format("%.1f мм", weather.precipitation))
            WeatherMetric("Ветер", "${weather.windSpeed.roundToInt()} км/ч")
            if (weather.observedAt.isNotBlank()) {
                Text("Время данных: ${weather.observedAt.replace('T', ' ')}",
                    color = WeatherMuted, fontSize = 11.sp)
            }
            Card(colors = CardDefaults.cardColors(
                containerColor = if (warning) WeatherSoftOrange else WeatherSoftGreen
            ), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Совет водителю", fontWeight = FontWeight.Bold)
                    Text(advice, fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = WeatherMuted, fontSize = 13.sp)
        Text(value, color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun Int.toWeatherDescription(): String = when (this) {
    0 -> "Ясно"
    1 -> "Преимущественно ясно"
    2 -> "Переменная облачность"
    3 -> "Пасмурно"
    45, 48 -> "Туман"
    in 51..55 -> "Морось"
    in 56..57 -> "Ледяная морось"
    in 61..65 -> "Дождь"
    in 66..67 -> "Ледяной дождь"
    in 71..77 -> "Снег"
    in 80..82 -> "Ливневые осадки"
    in 85..86 -> "Снегопад"
    in 95..99 -> "Гроза"
    else -> "Переменная погода"
}
