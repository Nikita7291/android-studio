package ru.nikita.autoexam

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import ru.nikita.autoexam.navigation.AppNavigation
import ru.nikita.autoexam.notifications.NotificationHelper
import ru.nikita.autoexam.settings.UserPreferences
import ru.nikita.autoexam.data.ChecklistItem
import ru.nikita.autoexam.data.DrivingExercise
import ru.nikita.autoexam.data.QuizQuestion

private val AppBackground = Color(0xFFF5F7FC)
private val PrimaryBlue = Color(0xFF315CE8)
private val DarkText = Color(0xFF17233F)
private val MutedText = Color(0xFF68748C)
private val SoftBlue = Color(0xFFEAF0FF)
private val SoftGreen = Color(0xFFE8F6EF)
private val SoftOrange = Color(0xFFFFF2E2)

class MainActivity : ComponentActivity() {
    private lateinit var userPreferences: UserPreferences
    private var pendingQuizResult: Pair<Int, Int>? = null

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val result = pendingQuizResult
            pendingQuizResult = null
            if (granted && result != null && userPreferences.notificationsEnabled) {
                NotificationHelper.showQuizResult(this, result.first, result.second)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userPreferences = UserPreferences(this)
        NotificationHelper.createChannel(this)

        setContent {
            AutoExamTheme {
                AppNavigation(onQuizCompleted = ::showQuizCompletedNotification)
            }
        }
    }

    private fun showQuizCompletedNotification(score: Int, total: Int) {
        if (!userPreferences.notificationsEnabled) return

        NotificationHelper.createChannel(this)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            pendingQuizResult = score to total
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            NotificationHelper.showQuizResult(this, score, total)
        }
    }
}

@Composable
private fun AutoExamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PrimaryBlue,
            onPrimary = Color.White,
            secondary = Color(0xFF16A078),
            background = AppBackground,
            surface = Color.White,
            onSurface = DarkText
        ),
        content = content
    )
}

@Composable
internal fun HomeScreen(
    onOpenExercises: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenExercise: (Int) -> Unit,
    onOpenDataManagement: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWeather: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_podgotovka_k_vozhdeniyu),
            color = PrimaryBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Text(
            text = stringResource(R.string.txt_prakticheskiinekzamen_gibdd),
            color = DarkText,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.txt_razbiraite_uprazhneniya_povtoryaite_vazhny),
            color = MutedText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.txt_vasha_podgotovka), color = Color(0xFFDCE5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    stringResource(R.string.txt_treniruites_spokoino_i_po_shagam),
                    color = Color.White,
                    fontSize = 22.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.txt_pyat_razborov_uprazhnenii_i_korotkii_test),
                    color = Color(0xFFE9EEFF),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Button(
                    onClick = onOpenExercises,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PrimaryBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.txt_pereiti_k_uprazhneniyam), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(5, stringResource(R.string.txt_uprazhnenii), Modifier.weight(1f))
            MetricCard(8, stringResource(R.string.txt_punktov_pamyatki), Modifier.weight(1f))
            MetricCard(5, stringResource(R.string.txt_voprosov), Modifier.weight(1f))
        }

        SectionHeading(stringResource(R.string.txt_bystryi_dostup), stringResource(R.string.txt_vyberite_s_chego_nachat))
        ActionCard(
            icon = stringResource(R.string.txt_icon_car),
            title = stringResource(R.string.txt_razobrat_uprazhnenie),
            subtitle = stringResource(R.string.txt_poryadok_deistvii_i_chastye_oshibki),
            onClick = { onOpenExercise(1) }
        )
        ActionCard(
            icon = stringResource(R.string.txt_icon_checklist),
            title = stringResource(R.string.txt_proverit_sebya_pered_startom),
            subtitle = stringResource(R.string.txt_korotkaya_pamyatka_voditelya),
            onClick = onOpenChecklist
        )
        ActionCard(
            icon = stringResource(R.string.txt_icon_brain),
            title = stringResource(R.string.txt_proiti_mini_test),
            subtitle = stringResource(R.string.txt_pyat_voprosov_dlya_povtoreniya),
            onClick = onOpenQuiz
        )

        ActionCard(
            icon = stringResource(R.string.txt_icon_weather),
            title = stringResource(R.string.txt_pogoda_dlya_poezdki),
            subtitle = stringResource(R.string.txt_tekuschie_usloviya_i_rekomendatsii_voditel),
            onClick = onOpenWeather
        )
        ActionCard(
            icon = stringResource(R.string.txt_icon_folder),
            title = stringResource(R.string.txt_upravlenie_dannymi),
            subtitle = stringResource(R.string.txt_dobavlenie_izmenenie_i_udalenie_zapisei),
            onClick = onOpenDataManagement
        )
        ActionCard(
            icon = "⚙️",
            title = stringResource(R.string.txt_nastroiki),
            subtitle = stringResource(R.string.txt_imya_polzovatelya_i_uvedomleniya),
            onClick = onOpenSettings
        )

        Text(
            text = stringResource(R.string.txt_uchebnye_materialy_vypolnyaite_uprazhneniy),
            color = MutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun MetricCard(value: Int, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value.toString(), color = PrimaryBlue, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, color = MutedText, fontSize = 10.sp, textAlign = TextAlign.Center, lineHeight = 13.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = DarkText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) {
            Text(subtitle, color = MutedText, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ActionCard(icon: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(SoftBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 23.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = DarkText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MutedText, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Text("›", color = PrimaryBlue, fontSize = 28.sp)
        }
    }
}

@Composable
internal fun ExerciseListScreen(
    exercises: List<DrivingExercise>,
    onOpenExercise: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
            Text(stringResource(R.string.txt_trenirovka), color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(6.dp))
            SectionHeading(stringResource(R.string.txt_uprazhneniya), stringResource(R.string.txt_vyberite_temu_dlya_povtoreniya))
        }
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(exercises, key = { it.id }) { exercise ->
                ExerciseListCard(exercise = exercise, onClick = { onOpenExercise(exercise.id) })
            }
        }
    }
}

@Composable
private fun ExerciseListCard(exercise: DrivingExercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(exercise.icon, fontSize = 25.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(exercise.title, color = DarkText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(exercise.description, color = MutedText, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 2)
                Text(exercise.duration, color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            Text("›", color = PrimaryBlue, fontSize = 28.sp)
        }
    }
}

@Composable
internal fun ExerciseDetailScreen(exercise: DrivingExercise, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Text(stringResource(R.string.txt_nazad), color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
        }
        Text(exercise.icon, fontSize = 34.sp)
        Text(exercise.title, color = DarkText, fontSize = 28.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
        Text(exercise.description, color = MutedText, fontSize = 14.sp, lineHeight = 21.sp)
        InfoPanel(title = stringResource(R.string.txt_tsel_uprazhneniya), text = exercise.goal, background = SoftBlue)
        if (exercise.id == 1) {
            ParkingManeuverAnimation()
        }
        SectionHeading(stringResource(R.string.txt_poryadok_vypolneniya), stringResource(R.string.txt_uchebnyi_algoritm_dlya_razbora_s_instrukto))
        exercise.steps.forEachIndexed { index, step ->
            StepCard(number = index + 1, text = step)
        }
        InfoPanel(
            title = stringResource(R.string.txt_chastye_oshibki),
            text = exercise.mistakes.joinToString(separator = "\n") { "•  $it" },
            background = SoftOrange
        )
        InfoPanel(title = stringResource(R.string.txt_poleznyi_sovet), text = exercise.tip, background = SoftGreen)
        ExercisePhotoSection(exerciseId = exercise.id)
        Text(
            stringResource(R.string.txt_vazhno_konkretnye_trebovaniya_i_poryadok_v),
            color = MutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StepCard(number: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(SoftBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(number.toString(), color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Text(text, modifier = Modifier.weight(1f), color = DarkText, fontSize = 14.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun InfoPanel(title: String, text: String, background: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = background),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(title, color = DarkText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text, color = DarkText, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
internal fun ChecklistScreen(
    items: List<ChecklistItem>,
    onCheckedChange: (ChecklistItem, Boolean) -> Unit
) {
    val completedCount = items.count { it.isChecked }
    val progress = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size.toFloat()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.txt_pamyatka), color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        SectionHeading(stringResource(R.string.txt_pered_nachalom_dvizheniya), stringResource(R.string.txt_otmechaite_punkty_po_mere_proverki))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.txt_vypolneno), color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text(stringResource(R.string.checklist_progress, completedCount, items.size), color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = PrimaryBlue,
                    trackColor = SoftBlue
                )
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { onCheckedChange(item, !item.isChecked) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isChecked,
                            onCheckedChange = { checked -> onCheckedChange(item, checked) }
                        )
                        Text(
                            item.title,
                            modifier = Modifier.weight(1f),
                            color = if (item.isChecked) MutedText else DarkText,
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        )
                    }
                    if (index != items.lastIndex) Divider(color = Color(0xFFEEF1F7))
                }
            }
        }
        if (items.isNotEmpty() && completedCount == items.size) {
            Text(stringResource(R.string.txt_vse_punkty_otmecheny), color = Color(0xFF16845D), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        InfoPanel(
            title = stringResource(R.string.txt_pomnite),
            text = stringResource(R.string.txt_otmetki_sohranyayutsya_v_lokalnoi_baze_dan),
            background = SoftGreen
        )
    }
}

@Composable
internal fun QuizScreen(questions: List<QuizQuestion>, onQuizCompleted: (Int, Int) -> Unit) {
    if (questions.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.txt_voprosy_zagruzhayutsya), color = MutedText)
        }
        return
    }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var answerChecked by rememberSaveable { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.txt_proverka_znanii), color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        if (finished) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(stringResource(R.string.txt_icon_finish), fontSize = 42.sp)
                    Text(stringResource(R.string.txt_test_zavershen), color = DarkText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.quiz_score, score, questions.size), color = PrimaryBlue, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.txt_povtoryaite_materialy_i_razbiraite_slozhny),
                        color = MutedText,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Button(
                        onClick = {
                            questionIndex = 0
                            selectedAnswer = -1
                            score = 0
                            answerChecked = false
                            finished = false
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.txt_proiti_esche_raz))
                    }
                }
            }
        } else {
            val question = questions[questionIndex]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.quiz_question_progress, questionIndex + 1, questions.size), color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.quiz_score_label, score), color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = (questionIndex + 1).toFloat() / questions.size.toFloat(),
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = PrimaryBlue,
                trackColor = SoftBlue
            )
            Text(question.question, color = DarkText, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
            question.answers.forEachIndexed { index, answer ->
                val isSelected = selectedAnswer == index
                val isCorrectAnswer = index == question.correctAnswerIndex
                val cardColor = when {
                    answerChecked && isCorrectAnswer -> SoftGreen
                    answerChecked && isSelected && !isCorrectAnswer -> SoftOrange
                    isSelected -> SoftBlue
                    else -> Color.White
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !answerChecked) { selectedAnswer = index },
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { if (!answerChecked) selectedAnswer = index },
                            enabled = !answerChecked
                        )
                        Text(answer, modifier = Modifier.weight(1f), color = DarkText, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
            if (answerChecked) {
                InfoPanel(
                    title = if (selectedAnswer == question.correctAnswerIndex) stringResource(R.string.txt_verno) else stringResource(R.string.txt_pravilnyi_otvet_otmechen_zelenym),
                    text = question.explanation,
                    background = if (selectedAnswer == question.correctAnswerIndex) SoftGreen else SoftOrange
                )
            }
            Button(
                onClick = {
                    if (!answerChecked) {
                        if (selectedAnswer == question.correctAnswerIndex) score += 1
                        answerChecked = true
                    } else if (questionIndex == questions.lastIndex) {
                        finished = true
                        onQuizCompleted(score, questions.size)
                    } else {
                        questionIndex += 1
                        selectedAnswer = -1
                        answerChecked = false
                    }
                },
                enabled = answerChecked || selectedAnswer >= 0,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    when {
                        !answerChecked -> stringResource(R.string.txt_proverit_otvet)
                        questionIndex == questions.lastIndex -> stringResource(R.string.txt_posmotret_rezultat)
                        else -> stringResource(R.string.txt_sleduyuschii_vopros)
                    }
                )
            }
        }
        Text(
            stringResource(R.string.txt_test_uchebnyi_i_ne_yavlyaetsya_ofitsialnym),
            color = MutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}
