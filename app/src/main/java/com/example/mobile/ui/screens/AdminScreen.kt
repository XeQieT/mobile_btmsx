package com.example.mobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile.data.AppContainer
import com.example.mobile.data.model.ApplicationResponse
import com.example.mobile.data.model.CourseCreate
import com.example.mobile.data.model.CourseWithEnrollment
import com.example.mobile.data.model.EnrolledUserResponse
import com.example.mobile.ui.viewmodel.AdminTab
import com.example.mobile.ui.viewmodel.AdminViewModel
import com.example.mobile.ui.viewmodel.AdminViewModelFactory

@Composable
fun AdminScreen(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModelFactory(container.coursesRepository))
    val state by vm.state.collectAsState()

    var rejectForId by remember { mutableStateOf<Int?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    var createCourseDialog by remember { mutableStateOf(false) }
    var editCourse by remember { mutableStateOf<CourseWithEnrollment?>(null) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        state.error?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        TabRow(selectedTabIndex = state.tab.ordinal) {
            AdminTab.entries.forEach { tab ->
                Tab(
                    selected = state.tab == tab,
                    onClick = { vm.setTab(tab) },
                    text = { Text(tab.title) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        when (state.tab) {
            AdminTab.APPLICATIONS -> {
                ApplicationsTab(
                    statusFilter = state.applicationStatusFilter,
                    onStatusFilter = vm::setApplicationStatusFilter,
                    courseIdFilter = state.applicationCourseIdFilter,
                    onCourseIdFilter = vm::setApplicationCourseIdFilter,
                    applications = state.applications,
                    onApprove = vm::approve,
                    onReject = { id ->
                        rejectForId = id
                        rejectReason = ""
                    },
                )
            }
            AdminTab.ENROLLED -> {
                EnrolledTab(
                    courseIdFilter = state.enrolledCourseIdFilter,
                    onCourseIdFilter = vm::setEnrolledCourseIdFilter,
                    enrolled = state.enrolledUsers,
                )
            }
            AdminTab.COURSES -> {
                CoursesTab(
                    courses = state.courses,
                    onDelete = vm::deleteCourse,
                    onCreate = { createCourseDialog = true },
                    onEdit = { editCourse = it },
                )
            }
        }
    }

    if (rejectForId != null) {
        AlertDialog(
            onDismissRequest = { rejectForId = null },
            title = { Text("Причина отказа") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Укажите причину") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = rejectForId!!
                        vm.reject(id, rejectReason.trim())
                        rejectForId = null
                    },
                    enabled = rejectReason.trim().isNotEmpty()
                ) { Text("Отклонить") }
            },
            dismissButton = { TextButton(onClick = { rejectForId = null }) { Text("Отмена") } }
        )
    }

    if (createCourseDialog) {
        CourseEditorDialog(
            title = "Создать курс",
            initial = null,
            onDismiss = { createCourseDialog = false },
            onSubmit = { course ->
                vm.createCourse(course)
                createCourseDialog = false
            }
        )
    }

    if (editCourse != null) {
        CourseEditorDialog(
            title = "Редактировать курс",
            initial = editCourse,
            onDismiss = { editCourse = null },
            onSubmit = { course ->
                vm.updateCourse(editCourse!!.id, course)
                editCourse = null
            }
        )
    }
}

@Composable
private fun ApplicationsTab(
    statusFilter: String,
    onStatusFilter: (String) -> Unit,
    courseIdFilter: Int?,
    onCourseIdFilter: (Int?) -> Unit,
    applications: List<ApplicationResponse>,
    onApprove: (Int) -> Unit,
    onReject: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatusChip("all", "Все", statusFilter == "all") { onStatusFilter("all") }
            StatusChip("pending", "Ожидают", statusFilter == "pending") { onStatusFilter("pending") }
            StatusChip("approved", "Одобр.", statusFilter == "approved") { onStatusFilter("approved") }
            StatusChip("rejected", "Откл.", statusFilter == "rejected") { onStatusFilter("rejected") }
        }

        OutlinedTextField(
            value = courseIdFilter?.toString() ?: "",
            onValueChange = { txt ->
                val v = txt.trim()
                onCourseIdFilter(v.toIntOrNull())
            },
            label = { Text("Фильтр course_id (необязательно)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            items(applications, key = { it.id }) { app ->
                ApplicationAdminCard(app = app, onApprove = onApprove, onReject = onReject)
            }
        }
    }
}

@Composable
private fun StatusChip(value: String, label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun ApplicationAdminCard(
    app: ApplicationResponse,
    onApprove: (Int) -> Unit,
    onReject: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = app.courseTitle ?: "Курс #${app.courseId}", style = MaterialTheme.typography.titleSmall)
        Text(text = "Пользователь: ${app.userName ?: app.userId}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "Email: ${app.userEmail ?: "—"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "ФИО: ${app.fullName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "Группа: ${app.group}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "Статус: ${app.status}", color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (app.status == "pending") {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onApprove(app.id) }) { Text("Принять") }
                OutlinedButton(onClick = { onReject(app.id) }) { Text("Отклонить") }
            }
        }
    }
}

@Composable
private fun EnrolledTab(
    courseIdFilter: Int?,
    onCourseIdFilter: (Int?) -> Unit,
    enrolled: List<EnrolledUserResponse>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = courseIdFilter?.toString() ?: "",
            onValueChange = { txt -> onCourseIdFilter(txt.trim().toIntOrNull()) },
            label = { Text("Фильтр course_id (пусто = все)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            items(enrolled, key = { "${it.courseId}_${it.userId}" }) { e ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = e.courseTitle, style = MaterialTheme.typography.titleSmall)
                    Text(text = "Имя: ${e.userName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "Email: ${e.userEmail}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    e.fullName?.let { Text(text = "ФИО: $it", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    e.group?.let { Text(text = "Группа: $it", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
private fun CoursesTab(
    courses: List<CourseWithEnrollment>,
    onDelete: (Int) -> Unit,
    onCreate: () -> Unit,
    onEdit: (CourseWithEnrollment) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
            Text("Создать курс")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            items(courses, key = { it.id }) { c ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "${c.icon ?: "📚"}  ${c.title}", style = MaterialTheme.typography.titleSmall)
                    Text(text = c.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(c) }) { Text("Редактировать") }
                        OutlinedButton(onClick = { onDelete(c.id) }) { Text("Удалить") }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseEditorDialog(
    title: String,
    initial: CourseWithEnrollment?,
    onDismiss: () -> Unit,
    onSubmit: (CourseCreate) -> Unit,
) {
    var courseTitle by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "technical") }
    var duration by remember { mutableStateOf(initial?.duration ?: "") }
    var level by remember { mutableStateOf(initial?.level ?: "Базовый") }
    var icon by remember { mutableStateOf(initial?.icon ?: "") }
    var price by remember { mutableStateOf((initial?.price ?: 0.0).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = courseTitle,
                    onValueChange = { courseTitle = it },
                    label = { Text("Название") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Категория (technical/agricultural/professional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Продолжительность") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = level,
                    onValueChange = { level = it },
                    label = { Text("Уровень") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = { Text("Иконка (эмодзи)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Цена (руб.)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        CourseCreate(
                            title = courseTitle.trim(),
                            description = description.trim(),
                            category = category.trim(),
                            duration = duration.trim(),
                            level = level.trim(),
                            icon = icon.trim().ifBlank { null },
                            price = price.trim().toDoubleOrNull() ?: 0.0,
                            registrationDeadline = null,
                            courseEndDate = null,
                        )
                    )
                },
                enabled = courseTitle.trim().isNotEmpty() &&
                    description.trim().isNotEmpty() &&
                    category.trim().isNotEmpty() &&
                    duration.trim().isNotEmpty() &&
                    level.trim().isNotEmpty()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

