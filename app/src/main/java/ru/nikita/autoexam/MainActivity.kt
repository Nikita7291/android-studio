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
            text = "ПОДГОТОВКА К ВОЖДЕНИЮ",
            color = PrimaryBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Text(
            text = "Практический\nэкзамен ГИБДД",
            color = DarkText,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Разбирайте упражнения, повторяйте важные действия и проверяйте свои знания перед экзаменом.",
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
                Text("ВАША ПОДГОТОВКА", color = Color(0xFFDCE5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Тренируйтесь спокойно и по шагам",
                    color = Color.White,
                    fontSize = 22.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Пять разборов упражнений и короткий тест помогут систематизировать материал.",
                    color = Color(0xFFE9EEFF),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Button(
                    onClick = onOpenExercises,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PrimaryBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Перейти к упражнениям", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("5", "упражнений", Modifier.weight(1f))
            MetricCard("8", "пунктов памятки", Modifier.weight(1f))
            MetricCard("5", "вопросов", Modifier.weight(1f))
        }

        SectionHeading("Быстрый доступ", "Выберите, с чего начать")
        ActionCard(
            icon = "🚗",
            title = "Разобрать упражнение",
            subtitle = "Порядок действий и частые ошибки",
            onClick = { onOpenExercise(1) }
        )
        ActionCard(
            icon = "📋",
            title = "Проверить себя перед стартом",
            subtitle = "Короткая памятка водителя",
            onClick = onOpenChecklist
        )
        ActionCard(
            icon = "🧠",
            title = "Пройти мини-тест",
            subtitle = "Пять вопросов для повторения",
            onClick = onOpenQuiz
        )

        ActionCard(
            icon = "🌦️",
            title = "Погода для поездки",
            subtitle = "Текущие условия и рекомендации водителю",
            onClick = onOpenWeather
        )
        ActionCard(
            icon = "🗂️",
            title = "Управление данными",
            subtitle = "Добавление, изменение и удаление записей",
            onClick = onOpenDataManagement
        )
        ActionCard(
            icon = "⚙️",
            title = "Настройки",
            subtitle = "Имя пользователя и уведомления",
            onClick = onOpenSettings
        )

        Text(
            text = "Учебные материалы. Выполняйте упражнения на автомобиле только под контролем инструктора.",
            color = MutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun MetricCard(value: String, label: String, modifier: Modifier = Modifier) {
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
            Text(value, color = PrimaryBlue, fontSize = 23.sp, fontWeight = FontWeight.Bold)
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
            Text("ТРЕНИРОВКА", color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(6.dp))
            SectionHeading("Упражнения", "Выберите тему для повторения")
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
            Text("←  Назад", color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
        }
        Text(exercise.icon, fontSize = 34.sp)
        Text(exercise.title, color = DarkText, fontSize = 28.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
        Text(exercise.description, color = MutedText, fontSize = 14.sp, lineHeight = 21.sp)
        InfoPanel(title = "Цель упражнения", text = exercise.goal, background = SoftBlue)
        if (exercise.id == 1) {
            ParkingManeuverAnimation()
        }
        SectionHeading("Порядок выполнения", "Учебный алгоритм для разбора с инструктором")
        exercise.steps.forEachIndexed { index, step ->
            StepCard(number = index + 1, text = step)
        }
        InfoPanel(
            title = "Частые ошибки",
            text = exercise.mistakes.joinToString(separator = "\n") { "•  $it" },
            background = SoftOrange
        )
        InfoPanel(title = "Полезный совет", text = exercise.tip, background = SoftGreen)
        ExercisePhotoSection(exerciseId = exercise.id)
        Text(
            "Важно: конкретные требования и порядок выполнения упражнений уточняйте у инструктора и по актуальным материалам автошколы.",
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
        Text("ПАМЯТКА", color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        SectionHeading("Перед началом движения", "Отмечайте пункты по мере проверки")
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Выполнено", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("$completedCount из ${items.size}", color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
            Text("Все пункты отмечены", color = Color(0xFF16845D), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        InfoPanel(
            title = "Помните",
            text = "Отметки сохраняются в локальной базе данных и остаются после закрытия приложения.",
            background = SoftGreen
        )
    }
}

@Composable
internal fun QuizScreen(questions: List<QuizQuestion>, onQuizCompleted: (Int, Int) -> Unit) {
    if (questions.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Вопросы загружаются…", color = MutedText)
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
        Text("ПРОВЕРКА ЗНАНИЙ", color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        if (finished) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🏁", fontSize = 42.sp)
                    Text("Тест завершён", color = DarkText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("$score из ${questions.size}", color = PrimaryBlue, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Повторяйте материалы и разбирайте сложные моменты с инструктором.",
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
                        Text("Пройти ещё раз")
                    }
                }
            }
        } else {
            val question = questions[questionIndex]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Вопрос ${questionIndex + 1} из ${questions.size}", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("Счёт: $score", color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                    title = if (selectedAnswer == question.correctAnswerIndex) "Верно!" else "Правильный ответ отмечен зелёным",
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
                        !answerChecked -> "Проверить ответ"
                        questionIndex == questions.lastIndex -> "Посмотреть результат"
                        else -> "Следующий вопрос"
                    }
                )
            }
        }
        Text(
            "Тест учебный и не является официальным экзаменационным билетом.",
            color = MutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}
