package ru.nikita.autoexam

import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.Button as AndroidButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import ru.nikita.autoexam.data.ChecklistItem
import ru.nikita.autoexam.data.DrivingExercise
import ru.nikita.autoexam.data.DrivingRepository
import ru.nikita.autoexam.data.QuizQuestion
import ru.nikita.autoexam.settings.UserPreferences

private enum class DataSection(val label: String) {
    EXERCISES("Упражнения"),
    QUESTIONS("Вопросы"),
    CHECKLIST("Памятка")
}

@Composable
internal fun DataManagementScreen(
    exercises: List<DrivingExercise>,
    questions: List<QuizQuestion>,
    checklistItems: List<ChecklistItem>,
    repository: DrivingRepository
) {
    var selectedSection by rememberSaveable { mutableStateOf(DataSection.EXERCISES.name) }
    var exerciseToEdit by remember { mutableStateOf<DrivingExercise?>(null) }
    var questionToEdit by remember { mutableStateOf<QuizQuestion?>(null) }
    var checklistToEdit by remember { mutableStateOf<ChecklistItem?>(null) }
    var showExerciseDialog by rememberSaveable { mutableStateOf(false) }
    var showQuestionDialog by rememberSaveable { mutableStateOf(false) }
    var showChecklistDialog by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val section = DataSection.valueOf(selectedSection)

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Управление данными")
        Text("Записи хранятся локально в базе Room. Выберите раздел для просмотра и редактирования.")

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DataSection.values().forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = { selectedSection = item.name },
                    label = { Text(item.label) }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                when (section) {
                    DataSection.EXERCISES -> "Записей: ${exercises.size}"
                    DataSection.QUESTIONS -> "Записей: ${questions.size}"
                    DataSection.CHECKLIST -> "Записей: ${checklistItems.size}"
                }
            )
            Button(
                onClick = {
                    when (section) {
                        DataSection.EXERCISES -> { exerciseToEdit = null; showExerciseDialog = true }
                        DataSection.QUESTIONS -> { questionToEdit = null; showQuestionDialog = true }
                        DataSection.CHECKLIST -> { checklistToEdit = null; showChecklistDialog = true }
                    }
                }
            ) { Text("Добавить") }
        }

        when (section) {
            DataSection.EXERCISES -> EntityRecyclerView(
                items = exercises, title = { it.title }, details = { it.description },
                onEdit = { exerciseToEdit = it; showExerciseDialog = true },
                onDelete = { item -> scope.launch { repository.deleteExercise(item) } },
                modifier = Modifier.weight(1f)
            )
            DataSection.QUESTIONS -> EntityRecyclerView(
                items = questions, title = { it.question }, details = { "${it.answers.size} варианта ответа" },
                onEdit = { questionToEdit = it; showQuestionDialog = true },
                onDelete = { item -> scope.launch { repository.deleteQuestion(item) } },
                modifier = Modifier.weight(1f)
            )
            DataSection.CHECKLIST -> EntityRecyclerView(
                items = checklistItems, title = { it.title },
                details = { if (it.isChecked) "Выполнено" else "Не выполнено" },
                onEdit = { checklistToEdit = it; showChecklistDialog = true },
                onDelete = { item -> scope.launch { repository.deleteChecklistItem(item) } },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showExerciseDialog) {
        ExerciseEditorDialog(item = exerciseToEdit, onDismiss = { showExerciseDialog = false }) { item ->
            scope.launch {
                if (item.id == 0) repository.addExercise(item) else repository.updateExercise(item)
            }
            showExerciseDialog = false
        }
    }
    if (showQuestionDialog) {
        QuestionEditorDialog(item = questionToEdit, onDismiss = { showQuestionDialog = false }) { item ->
            scope.launch {
                if (item.id == 0) repository.addQuestion(item) else repository.updateQuestion(item)
            }
            showQuestionDialog = false
        }
    }
    if (showChecklistDialog) {
        ChecklistEditorDialog(item = checklistToEdit, onDismiss = { showChecklistDialog = false }) { item ->
            scope.launch {
                if (item.id == 0) repository.addChecklistItem(item) else repository.updateChecklistItem(item)
            }
            showChecklistDialog = false
        }
    }
}

private class EntityViewHolder(
    container: LinearLayout,
    val title: TextView,
    val details: TextView,
    val editButton: AndroidButton,
    val deleteButton: AndroidButton
) : RecyclerView.ViewHolder(container)

@Composable
private fun <T : Any> EntityRecyclerView(
    items: List<T>,
    title: (T) -> String,
    details: (T) -> String,
    onEdit: (T) -> Unit,
    onDelete: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val adapter = remember { EntityAdapter(title, details, onEdit, onDelete) }
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            RecyclerView(context).apply {
                layoutManager = LinearLayoutManager(context)
                this.adapter = adapter
                clipToPadding = false
            }
        },
        update = { adapter.submitList(items) }
    )
}

private class EntityAdapter<T : Any>(
    private val titleText: (T) -> String,
    private val detailsText: (T) -> String,
    private val onEdit: (T) -> Unit,
    private val onDelete: (T) -> Unit
) : RecyclerView.Adapter<EntityViewHolder>() {

    private val rows = mutableListOf<T>()

    fun submitList(newItems: List<T>) {
        rows.clear()
        rows.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntityViewHolder {
        val context = parent.context
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 10))
            background = GradientDrawable().apply {
                setColor(AndroidColor.WHITE)
                cornerRadius = dp(context, 16).toFloat()
                setStroke(dp(context, 1), AndroidColor.rgb(232, 236, 245))
            }
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(context, 2), dp(context, 4), dp(context, 2), dp(context, 8))
            }
        }
        val title = TextView(context).apply {
            textSize = 16f
            setTextColor(AndroidColor.rgb(23, 35, 63))
        }
        val details = TextView(context).apply {
            textSize = 13f
            setTextColor(AndroidColor.rgb(104, 116, 140))
            setPadding(0, dp(context, 5), 0, dp(context, 6))
        }
        val buttons = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val edit = AndroidButton(context).apply { text = "Изменить" }
        val delete = AndroidButton(context).apply { text = "Удалить" }
        buttons.addView(edit, LinearLayout.LayoutParams(0, dp(context, 44), 1f))
        buttons.addView(delete, LinearLayout.LayoutParams(0, dp(context, 44), 1f))
        root.addView(title)
        root.addView(details)
        root.addView(buttons)
        return EntityViewHolder(root, title, details, edit, delete)
    }

    override fun onBindViewHolder(holder: EntityViewHolder, position: Int) {
        val item = rows[position]
        holder.title.text = titleText(item)
        holder.details.text = detailsText(item)
        holder.editButton.setOnClickListener {
            val current = rows.getOrNull(holder.bindingAdapterPosition) ?: return@setOnClickListener
            onEdit(current)
        }
        holder.deleteButton.setOnClickListener {
            val current = rows.getOrNull(holder.bindingAdapterPosition) ?: return@setOnClickListener
            onDelete(current)
        }
    }

    override fun getItemCount(): Int = rows.size

    private fun dp(context: android.content.Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}

@Composable
private fun ExerciseEditorDialog(
    item: DrivingExercise?,
    onDismiss: () -> Unit,
    onSave: (DrivingExercise) -> Unit
) {
    var title by remember(item) { mutableStateOf(item?.title.orEmpty()) }
    var icon by remember(item) { mutableStateOf(item?.icon ?: "🚗") }
    var duration by remember(item) { mutableStateOf(item?.duration ?: "5 минут") }
    var description by remember(item) { mutableStateOf(item?.description.orEmpty()) }
    var goal by remember(item) { mutableStateOf(item?.goal.orEmpty()) }
    var steps by remember(item) { mutableStateOf(item?.steps?.joinToString("\n").orEmpty()) }
    var mistakes by remember(item) { mutableStateOf(item?.mistakes?.joinToString("\n").orEmpty()) }
    var tip by remember(item) { mutableStateOf(item?.tip.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Новое упражнение" else "Изменить упражнение") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().height(440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Название") }, singleLine = true)
                OutlinedTextField(icon, { icon = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Значок") }, singleLine = true)
                OutlinedTextField(duration, { duration = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Время") }, singleLine = true)
                OutlinedTextField(description, { description = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Описание") })
                OutlinedTextField(goal, { goal = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Цель") })
                OutlinedTextField(steps, { steps = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Шаги — каждый с новой строки") })
                OutlinedTextField(mistakes, { mistakes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Ошибки — каждая с новой строки") })
                OutlinedTextField(tip, { tip = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Совет") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && description.isNotBlank(),
                onClick = {
                    onSave(
                        DrivingExercise(
                            id = item?.id ?: 0,
                            title = title.trim(),
                            icon = icon.ifBlank { "🚗" },
                            duration = duration.ifBlank { "5 минут" },
                            description = description.trim(),
                            goal = goal.trim(),
                            steps = steps.lines().map { it.trim() }.filter { it.isNotEmpty() },
                            mistakes = mistakes.lines().map { it.trim() }.filter { it.isNotEmpty() },
                            tip = tip.trim()
                        )
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun QuestionEditorDialog(
    item: QuizQuestion?,
    onDismiss: () -> Unit,
    onSave: (QuizQuestion) -> Unit
) {
    var question by remember(item) { mutableStateOf(item?.question.orEmpty()) }
    var answers by remember(item) { mutableStateOf(item?.answers?.joinToString("\n").orEmpty()) }
    var correctAnswer by remember(item) { mutableStateOf(((item?.correctAnswerIndex ?: 0) + 1).toString()) }
    var explanation by remember(item) { mutableStateOf(item?.explanation.orEmpty()) }
    val answerList = answers.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val correctIndex = correctAnswer.toIntOrNull()?.minus(1)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Новый вопрос" else "Изменить вопрос") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().height(360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(question, { question = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Вопрос") })
                OutlinedTextField(answers, { answers = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Варианты — каждый с новой строки") })
                OutlinedTextField(correctAnswer, { correctAnswer = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Номер правильного ответа") }, singleLine = true)
                OutlinedTextField(explanation, { explanation = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Пояснение") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = question.isNotBlank() && answerList.size >= 2 &&
                    correctIndex != null && correctIndex in answerList.indices,
                onClick = {
                    onSave(
                        QuizQuestion(
                            question = question.trim(),
                            answers = answerList,
                            correctAnswerIndex = correctIndex ?: 0,
                            explanation = explanation.trim(),
                            id = item?.id ?: 0
                        )
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun ChecklistEditorDialog(
    item: ChecklistItem?,
    onDismiss: () -> Unit,
    onSave: (ChecklistItem) -> Unit
) {
    var title by remember(item) { mutableStateOf(item?.title.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Новый пункт" else "Изменить пункт") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Название пункта") }
            )
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        ChecklistItem(
                            id = item?.id ?: 0,
                            title = title.trim(),
                            isChecked = item?.isChecked ?: false
                        )
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
internal fun SettingsScreen(preferences: UserPreferences) {
    var userName by remember { mutableStateOf(preferences.userName) }
    var notificationsEnabled by remember { mutableStateOf(preferences.notificationsEnabled) }
    var saved by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Настройки пользователя")
        Card(colors = CardDefaults.cardColors()) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it; saved = false },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Имя пользователя") },
                    singleLine = true
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Уведомления")
                        Text("Сохранённое предпочтение пользователя")
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it; saved = false }
                    )
                }
                Button(
                    onClick = {
                        preferences.userName = userName.trim()
                        preferences.notificationsEnabled = notificationsEnabled
                        saved = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Сохранить настройки")
                }
                if (saved) Text("Настройки сохранены")
            }
        }
        Text("Параметры сохраняются на устройстве с помощью SharedPreferences.")
    }
}
