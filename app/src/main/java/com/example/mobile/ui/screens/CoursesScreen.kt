package com.example.mobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile.data.AppContainer
import com.example.mobile.data.model.CourseWithEnrollment
import com.example.mobile.ui.viewmodel.CoursesViewModel
import com.example.mobile.ui.viewmodel.CoursesViewModelFactory
import com.example.mobile.util.toMultipartImagePart
import okhttp3.MultipartBody

@Composable
fun CoursesScreen(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val vm: CoursesViewModel = viewModel(factory = CoursesViewModelFactory(container.coursesRepository))
    val state by vm.state.collectAsState()

    var applyCourse by remember { mutableStateOf<CourseWithEnrollment?>(null) }
    var detailsCourse by remember { mutableStateOf<CourseWithEnrollment?>(null) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            CategoryChip("all", "Все", state.category == "all") { vm.setCategory("all") }
            CategoryChip("technical", "Технические", state.category == "technical") { vm.setCategory("technical") }
            CategoryChip("agricultural", "С/х", state.category == "agricultural") { vm.setCategory("agricultural") }
            CategoryChip("professional", "Проф.", state.category == "professional") { vm.setCategory("professional") }
        }

        Spacer(Modifier.height(12.dp))

        state.error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            items(state.courses, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onApply = { applyCourse = course },
                    onCancel = { vm.cancelApplication(course.id) },
                    onUnenroll = { vm.unenroll(course.id) },
                    onDetails = { detailsCourse = course },
                )
            }
        }
    }

    if (applyCourse != null) {
        ApplyDialog(
            course = applyCourse!!,
            onDismiss = { applyCourse = null },
            onSubmit = { fullName, group, uri ->
                val part: MultipartBody.Part? = uri?.let { context.toMultipartImagePart(it) }
                vm.apply(
                    courseId = applyCourse!!.id,
                    fullName = fullName,
                    group = group,
                    receipt = part,
                )
                applyCourse = null
            },
        )
    }

    if (detailsCourse != null) {
        val c = detailsCourse!!
        AlertDialog(
            onDismissRequest = { detailsCourse = null },
            title = { Text(c.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(c.description)
                    Text("Категория: ${c.category}")
                    Text("Продолжительность: ${c.duration}")
                    Text("Уровень: ${c.level}")
                    if (c.registrationDeadline != null) Text("Запись до: ${c.registrationDeadline}")
                    if (c.courseEndDate != null) Text("Курс до: ${c.courseEndDate}")
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsCourse = null }) { Text("Ок") }
            }
        )
    }
}

@Composable
private fun CategoryChip(value: String, label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun CourseCard(
    course: CourseWithEnrollment,
    onApply: () -> Unit,
    onCancel: () -> Unit,
    onUnenroll: () -> Unit,
    onDetails: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetails() }
    ) {
        Text(text = "${course.icon ?: "📚"}  ${course.title}", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(text = course.description, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (course.price > 0) "💰 ${course.price} ₽" else "💰 Бесплатно",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "⏱ ${course.duration}", style = MaterialTheme.typography.bodySmall)
            Text(text = "📚 ${course.level}", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(10.dp))

        val status = course.applicationStatus
        when {
            course.isEnrolled || status == "approved" -> {
                OutlinedButton(onClick = onUnenroll) { Text("Отменить запись") }
            }
            status == "pending" -> {
                OutlinedButton(onClick = onCancel) { Text("Отменить заявку") }
            }
            else -> {
                Button(onClick = onApply) { Text("Подать заявку") }
            }
        }
    }
}

@Composable
private fun ApplyDialog(
    course: CourseWithEnrollment,
    onDismiss: () -> Unit,
    onSubmit: (fullName: String, group: String, receiptUri: Uri?) -> Unit,
) {
    var fullName by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var receiptUri by remember { mutableStateOf<Uri?>(null) }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        receiptUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Заявка: ${course.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("ФИО") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = group,
                    onValueChange = { group = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Группа") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { pickImage.launch("image/*") }) {
                        Text(if (receiptUri == null) "Добавить чек (необязательно)" else "Чек выбран")
                    }
                    if (receiptUri != null) {
                        TextButton(onClick = { receiptUri = null }) { Text("Убрать") }
                    }
                }
                Text(
                    text = "Чек можно загрузить после одобрения заявки администратором.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(fullName, group, receiptUri) }) {
                Text("Отправить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

