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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val loadErrorFallback = stringResource(R.string.txt_ne_udalos_zagruzit_pogodu_proverte_podklyuchenie_k_internetu)
    val repository = remember { WeatherRepository(context) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.txt_pogoda_dlya_poezdki_2), color = WeatherBlue, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text(stringResource(R.string.txt_proverte_usloviya_pered_zanyatiem), color = MaterialTheme.colorScheme.onSurface,
            fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.txt_ukazhite_gorod_chtoby_poluchit_tekuschuyu),
            color = WeatherMuted, fontSize = 14.sp, lineHeight = 20.sp)

        OutlinedTextField(
            value = city,
            onValueChange = { city = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.txt_gorod)) },
            placeholder = { Text(stringResource(R.string.txt_naprimer_orel)) },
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
                            ?: loadErrorFallback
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
                Text(stringResource(R.string.txt_zagruzit_pogodu))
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
            stringResource(R.string.txt_dannye_predostavlyayutsya_open_meteo_progn),
            color = WeatherMuted, fontSize = 12.sp, lineHeight = 17.sp
        )
    }
}

@Composable
private fun WeatherResultCard(weather: DrivingWeather) {
    val advice = when {
        weather.weatherCode in 95..99 ->
            stringResource(R.string.txt_groza_po_vozmozhnosti_perenesite_poezdku_i)
        weather.weatherCode in 45..48 ->
            stringResource(R.string.txt_tuman_snizte_skorost_uvelichte_distantsiyu)
        weather.weatherCode in 51..86 || weather.precipitation >= 0.1 ->
            stringResource(R.string.txt_osadki_dvigaites_plavno_uvelichte_distants)
        weather.windSpeed >= 40.0 ->
            stringResource(R.string.txt_silnyi_veter_krepche_derzhite_rul_i_budte)
        else ->
            stringResource(R.string.txt_po_tekuschim_pogodnym_dannym_vyrazhennyh_o)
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
                    Text(stringResource(R.string.weather_apparent_temperature, weather.feelsLike.roundToInt()),
                        color = WeatherMuted, fontSize = 13.sp)
                }
            }
            WeatherMetric(stringResource(R.string.txt_vlazhnost), stringResource(R.string.weather_humidity_value, weather.humidity))
            WeatherMetric(stringResource(R.string.txt_osadki), stringResource(R.string.weather_precipitation_value, weather.precipitation))
            WeatherMetric(stringResource(R.string.txt_veter), stringResource(R.string.weather_wind_value, weather.windSpeed.roundToInt()))
            if (weather.observedAt.isNotBlank()) {
                Text(stringResource(R.string.weather_data_time, weather.observedAt.replace('T', ' ')),
                    color = WeatherMuted, fontSize = 11.sp)
            }
            Card(colors = CardDefaults.cardColors(
                containerColor = if (warning) WeatherSoftOrange else WeatherSoftGreen
            ), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(stringResource(R.string.txt_sovet_voditelyu), fontWeight = FontWeight.Bold)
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

@Composable
private fun Int.toWeatherDescription(): String = when (this) {
    0 -> stringResource(R.string.txt_yasno)
    1 -> stringResource(R.string.txt_preimuschestvenno_yasno)
    2 -> stringResource(R.string.txt_peremennaya_oblachnost)
    3 -> stringResource(R.string.txt_pasmurno)
    45, 48 -> stringResource(R.string.txt_tuman)
    in 51..55 -> stringResource(R.string.txt_moros)
    in 56..57 -> stringResource(R.string.txt_ledyanaya_moros)
    in 61..65 -> stringResource(R.string.txt_dozhd)
    in 66..67 -> stringResource(R.string.txt_ledyanoi_dozhd)
    in 71..77 -> stringResource(R.string.txt_sneg)
    in 80..82 -> stringResource(R.string.txt_livnevye_osadki)
    in 85..86 -> stringResource(R.string.txt_snegopad)
    in 95..99 -> stringResource(R.string.txt_groza)
    else -> stringResource(R.string.txt_peremennaya_pogoda)
}
